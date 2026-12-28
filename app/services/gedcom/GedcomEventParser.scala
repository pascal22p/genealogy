package services.gedcom

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import cats.implicits.toTraverseOps
import com.google.inject.Inject
import com.google.inject.Singleton
import models.gedcom.GedcomEventBlock
import models.gedcom.GedcomFamilyBlock
import models.gedcom.GedcomIndiBlock
import models.gedcom.GedcomNode

@Singleton
class GedcomEventParser @Inject() (
    gedcomSourCitationParser: GedcomSourCitationParser,
    gedcomHashIdTable: GedcomHashIdTable,
    gedcomPlaceParser: GedcomPlaceParser
) {

  private case class FamilyEventWithId(
      family: GedcomFamilyBlock,
      event: GedcomEventBlock,
      eventId: Int
  )

  private case class IndividualEventWithId(
      indi: GedcomIndiBlock,
      event: GedcomEventBlock,
      eventId: Int
  )

  def readEventBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomEventBlock] = {
    /*
      EVENT_DETAIL:=
        n TYPE <EVENT_OR_FACT_CLASSIFICATION> {0:1} p.49
        n DATE <DATE_VALUE> {0:1} p.47, 46
        n <<PLACE_STRUCTURE>> {0:1} p.38
        n <<ADDRESS_STRUCTURE>> {0:1} p.31
        n AGNC <RESPONSIBLE_AGENCY> {0:1} p.60
        n RELI <RELIGIOUS_AFFILIATION> {0:1} p.60
        n CAUS <CAUSE_OF_EVENT> {0:1} p.43
        n RESN <RESTRICTION_NOTICE> {0:1} p.60
        n <<NOTE_STRUCTURE>> {0:M} p.37
        n <<SOURCE_CITATION>> {0:M} p.39
        n <<MULTIMEDIA_LINK>> {0:M} p.37, 26
     */

    val eventTag   = node.name
    val eventDate  = node.children.find(_.name == "DATE").flatMap(_.content)
    val eventPlace =
      node.children.find(_.name == "PLAC").flatTraverse(node => gedcomPlaceParser.readPlaceBlock(node, jobId))

    val sourCitations = node.children
      .filter(_.name == "SOUR")
      .traverse(gedcomSourCitationParser.readSourCitationBlock)

    val ignoredContent: Seq[String] = node.children
      .filterNot(child => Seq("DATE", "PLAC", "SOUR").contains(child.name))
      .map { node =>
        s"Line ${node.lineNumber}: `${node.line}` " +
          s"in event is not supported"
      }
    val ignoredPlaceContent: Seq[String] = node.children.filter(_.name == "PLAC").flatMap { place =>
      place.children.map { node =>
        s"Line ${node.lineNumber}: `${node.line}` in place from event is not supported"
      }
    }

    Ior.Both(
      ignoredContent ++ ignoredPlaceContent ++ eventPlace.left.getOrElse(Seq.empty) ++ sourCitations.left.getOrElse(
        Seq.empty
      ),
      GedcomEventBlock(
        eventTag,
        eventDate.getOrElse(""),
        eventPlace.right.flatten,
        sourCitations.right.getOrElse(Seq.empty)
      )
    )
  }

  def gedcomIndividualEventBlock2Sql(listIndis: Seq[GedcomIndiBlock], base: Int, jobId: String): Iterator[BatchSql] = {
    val indiEvents = listIndis.flatMap { indi =>
      indi.events.map { event =>
        IndividualEventWithId(
          indi,
          event,
          gedcomHashIdTable.getEventId(jobId)
        )
      }
    }

    gedcomIndividualEvents2Sql(indiEvents, base) ++
      gedcomIndividualEventSources2Sql(indiEvents, base, jobId)
  }

  private def gedcomIndividualEvents2Sql(
      indiEvents: Seq[IndividualEventWithId],
      base: Int
  ): Iterator[BatchSql] = {
    val eventDetailsStatement =
      "INSERT INTO `genea_events_details` (`events_details_id`, `place_id`, `addr_id`, `events_details_descriptor`, `events_details_gedcom_date`, `events_details_age`, `events_details_cause`, `jd_count`, `jd_precision`, `jd_calendar`, `events_details_famc`, `events_details_adop`, `base`) " +
        "VALUES ({events_details_id} + @startEvent, {place_id} + @startPlace, {addr_id}, {events_details_descriptor}, {events_details_gedcom_date}, {events_details_age}, {events_details_cause}, {jd_count}, {jd_precision}, {jd_calendar}, {events_details_famc}, {events_details_adop}, {base})"
    val linkEventStatement =
      "INSERT INTO `rel_indi_events` (`events_details_id`, `indi_id`, `events_tag`, `events_attestation`)" +
        "VALUES ({events_details_id}+ @startEvent, {indi_id} + @startIndi, {events_tag}, {events_attestation})"

    val (eventDetailsParameters, linkEventsParameters) = indiEvents.map { indiEvent =>
      (
        Seq[NamedParameter](
          "events_details_id"          -> indiEvent.eventId,
          "place_id"                   -> indiEvent.event.place.map(_.id),
          "addr_id"                    -> Option.empty[String],
          "events_details_descriptor"  -> "",
          "events_details_gedcom_date" -> indiEvent.event.date,
          "events_details_age"         -> "",
          "events_details_cause"       -> "",
          "jd_count"                   -> Option.empty[String],
          "jd_precision"               -> Option.empty[String],
          "jd_calendar"                -> Option.empty[String],
          "events_details_famc"        -> Option.empty[String],
          "events_details_adop"        -> Option.empty[String],
          "base"                       -> base,
        ),
        Seq[NamedParameter](
          "events_details_id"  -> indiEvent.eventId,
          "indi_id"            -> indiEvent.indi.id,
          "events_tag"         -> indiEvent.event.tag,
          "events_attestation" -> Option.empty[String]
        )
      )
    }.unzip

    if (eventDetailsParameters.isEmpty) {
      Iterator.empty
    } else {
      Iterator(
        BatchSql(eventDetailsStatement, eventDetailsParameters.head, eventDetailsParameters.tail*),
        BatchSql(linkEventStatement, linkEventsParameters.head, linkEventsParameters.tail*)
      )
    }
  }

  private def gedcomIndividualEventSources2Sql(
      individualEvents: Seq[IndividualEventWithId],
      base: Int,
      jobId: String
  ): Iterator[BatchSql] = {
    val sourCitationStatement =
      "INSERT INTO `genea_sour_citations` (`sour_citations_id`, `sour_records_id`, `sour_citations_page`, `sour_citations_even`, `sour_citations_even_role`, `sour_citations_data_dates`, `sour_citations_data_text`, `sour_citations_quay`, `sour_citations_subm`, `base`) " +
        "VALUES ({sour_citations_id} + @startSourCitation, {sour_records_id} + @startSourRecord, {sour_citations_page}, {sour_citations_even}, {sour_citations_even_role}, {sour_citations_data_dates}, {sour_citations_data_text}, {sour_citations_quay}, {sour_citations_subm}, {base})"

    val linkEventToSourceStatement =
      "INSERT INTO `rel_events_sources` (`events_details_id`, `sour_citations_id`) " +
        "VALUES ({events_details_id} + @startEvent, {sour_citations_id} + @startSourCitation)"

    val citations = individualEvents.flatMap { individualEvent =>
      individualEvent.event.sourCitations.map { citation =>
        val citationId = gedcomHashIdTable.getSourCitationId(jobId)

        (
          Seq[NamedParameter](
            "sour_citations_id"         -> citationId,
            "sour_records_id"           -> gedcomHashIdTable.getSourRecordIdFromString(jobId, citation.id),
            "sour_citations_page"       -> citation.page,
            "sour_citations_even"       -> citation.even,
            "sour_citations_even_role"  -> citation.evenRole,
            "sour_citations_data_dates" -> citation.dataDate,
            "sour_citations_data_text"  -> citation.dataText,
            "sour_citations_quay"       -> citation.quay,
            "sour_citations_subm"       -> citation.subm,
            "base"                      -> base
          ),
          Seq[NamedParameter](
            "events_details_id" -> individualEvent.eventId,
            "sour_citations_id" -> citationId
          )
        )
      }
    }

    if (citations.isEmpty) {
      Iterator.empty
    } else {
      val (citationParameters, linkParameters) = citations.unzip

      Iterator(
        BatchSql(sourCitationStatement, citationParameters.head, citationParameters.tail*),
        BatchSql(linkEventToSourceStatement, linkParameters.head, linkParameters.tail*)
      )
    }
  }

  def gedcomFamilyEventBlock2Sql(
      listFamilies: Seq[GedcomFamilyBlock],
      base: Int,
      jobId: String
  ): Iterator[BatchSql] = {
    val familyEvents = listFamilies.flatMap { family =>
      family.events.map { event =>
        FamilyEventWithId(
          family,
          event,
          gedcomHashIdTable.getEventId(jobId)
        )
      }
    }

    gedcomFamilyEvents2Sql(familyEvents, base) ++
      gedcomFamilyEventSources2Sql(familyEvents, base, jobId)
  }

  private def gedcomFamilyEvents2Sql(
      familyEvents: Seq[FamilyEventWithId],
      base: Int
  ): Iterator[BatchSql] = {
    val eventDetailsStatement =
      "INSERT INTO `genea_events_details` (`events_details_id`, `place_id`, `addr_id`, `events_details_descriptor`, `events_details_gedcom_date`, `events_details_age`, `events_details_cause`, `jd_count`, `jd_precision`, `jd_calendar`, `events_details_famc`, `events_details_adop`, `base`) " +
        "VALUES ({events_details_id} + @startEvent, {place_id} + @startPlace, {addr_id}, {events_details_descriptor}, {events_details_gedcom_date}, {events_details_age}, {events_details_cause}, {jd_count}, {jd_precision}, {jd_calendar}, {events_details_famc}, {events_details_adop}, {base})"

    val linkEventsStatement =
      "INSERT INTO `rel_familles_events` (`events_details_id`, `familles_id`, `events_tag`, `events_attestation`)" +
        "VALUES ({events_details_id}+ @startEvent, {familles_id} + @startFamily, {events_tag}, {events_attestation})"

    val (eventDetailsParameters, linkEventsParameters) = familyEvents.map { familyEvent =>
      (
        Seq[NamedParameter](
          "events_details_id"          -> familyEvent.eventId,
          "place_id"                   -> familyEvent.event.place.map(_.id),
          "addr_id"                    -> Option.empty[String],
          "events_details_descriptor"  -> "",
          "events_details_gedcom_date" -> familyEvent.event.date,
          "events_details_age"         -> "",
          "events_details_cause"       -> "",
          "jd_count"                   -> Option.empty[String],
          "jd_precision"               -> Option.empty[String],
          "jd_calendar"                -> Option.empty[String],
          "events_details_famc"        -> Option.empty[String],
          "events_details_adop"        -> Option.empty[String],
          "base"                       -> base
        ),
        Seq[NamedParameter](
          "events_details_id"  -> familyEvent.eventId,
          "familles_id"        -> familyEvent.family.id,
          "events_tag"         -> familyEvent.event.tag,
          "events_attestation" -> Option.empty[String]
        )
      )
    }.unzip

    if (eventDetailsParameters.isEmpty) {
      Iterator.empty
    } else {
      Iterator(
        BatchSql(eventDetailsStatement, eventDetailsParameters.head, eventDetailsParameters.tail*),
        BatchSql(linkEventsStatement, linkEventsParameters.head, linkEventsParameters.tail*)
      )
    }
  }

  private def gedcomFamilyEventSources2Sql(
      familyEvents: Seq[FamilyEventWithId],
      base: Int,
      jobId: String
  ): Iterator[BatchSql] = {
    val sourCitationStatement =
      "INSERT INTO `genea_sour_citations` (`sour_citations_id`, `sour_records_id`, `sour_citations_page`, `sour_citations_even`, `sour_citations_even_role`, `sour_citations_data_dates`, `sour_citations_data_text`, `sour_citations_quay`, `sour_citations_subm`, `base`) " +
        "VALUES ({sour_citations_id} + @startSourCitation, {sour_records_id} + @startSourRecord, {sour_citations_page}, {sour_citations_even}, {sour_citations_even_role}, {sour_citations_data_dates}, {sour_citations_data_text}, {sour_citations_quay}, {sour_citations_subm}, {base})"

    val linkEventToSourceStatement =
      "INSERT INTO `rel_events_sources` (`events_details_id`, `sour_citations_id`) " +
        "VALUES ({events_details_id} + @startEvent, {sour_citations_id} + @startSourCitation)"

    val citations = familyEvents.flatMap { familyEvent =>
      familyEvent.event.sourCitations.map { citation =>
        val citationId = gedcomHashIdTable.getSourCitationId(jobId)

        (
          Seq[NamedParameter](
            "sour_citations_id"         -> citationId,
            "sour_records_id"           -> gedcomHashIdTable.getSourRecordIdFromString(jobId, citation.id),
            "sour_citations_page"       -> citation.page,
            "sour_citations_even"       -> citation.even,
            "sour_citations_even_role"  -> citation.evenRole,
            "sour_citations_data_dates" -> citation.dataDate,
            "sour_citations_data_text"  -> citation.dataText,
            "sour_citations_quay"       -> citation.quay,
            "sour_citations_subm"       -> citation.subm,
            "base"                      -> base
          ),
          Seq[NamedParameter](
            "events_details_id" -> familyEvent.eventId,
            "sour_citations_id" -> citationId
          )
        )
      }
    }

    if (citations.isEmpty) {
      Iterator.empty
    } else {
      val (citationParameters, linkParameters) = citations.unzip

      Iterator(
        BatchSql(sourCitationStatement, citationParameters.head, citationParameters.tail*),
        BatchSql(linkEventToSourceStatement, linkParameters.head, linkParameters.tail*)
      )
    }
  }

}
