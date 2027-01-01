package services.gedcom

import java.time.Instant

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
    gedcomPlaceParser: GedcomPlaceParser,
    gedcomCommonParser: GedcomCommonParser,
    gedcomChanParser: GedcomChanParser,
    gedcomNoteLinkParser: GedcomNoteLinkParser
) {

  private case class EventLink(table: String, ownerColumn: String, ownerOffset: String)

  private val individualLink = EventLink("rel_indi_events", "indi_id", "@startIndi")
  private val familyLink     = EventLink("rel_familles_events", "familles_id", "@startFamily")

  private val eventStatement =
    """INSERT INTO `genea_events_details` (`events_details_id`, `place_id`, `addr_id`, `events_details_descriptor`, `events_details_gedcom_date`, `events_details_age`, `events_details_cause`, `jd_count`, `jd_precision`, `jd_calendar`, `events_details_famc`, `events_details_adop`, `base`, `events_details_timestamp`)
      |VALUES ({events_details_id} + @startEvent, {place_id} + @startPlace, {addr_id}, {events_details_descriptor}, {events_details_gedcom_date}, {events_details_age}, {events_details_cause}, {jd_count}, {jd_precision}, {jd_calendar}, {events_details_famc}, {events_details_adop}, {base}, {events_details_timestamp})""".stripMargin

  private val citationStatement =
    """INSERT INTO `genea_sour_citations` (`sour_citations_id`, `sour_records_id`, `sour_citations_page`, `sour_citations_even`, `sour_citations_even_role`, `sour_citations_data_dates`, `sour_citations_data_text`, `sour_citations_quay`, `sour_citations_subm`, `base`, `sour_citations_timestamp`)
      |VALUES ({sour_citations_id} + @startSourCitation, {sour_records_id} + @startSourRecord, {sour_citations_page}, {sour_citations_even}, {sour_citations_even_role}, {sour_citations_data_dates}, {sour_citations_data_text}, {sour_citations_quay}, {sour_citations_subm}, {base}, {sour_citations_timestamp})""".stripMargin

  private val citationLinkStatement =
    """INSERT INTO `rel_events_sources` (`events_details_id`, `sour_citations_id`)
      |VALUES ({events_details_id} + @startEvent, {sour_citations_id} + @startSourCitation)""".stripMargin

  def readEventBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomEventBlock] = {
    val place = node.children
      .find(_.name == "PLAC")
      .flatTraverse(gedcomPlaceParser.readPlaceBlock(_, jobId))

    val citations = node.children
      .filter(_.name == "SOUR")
      .traverse(gedcomSourCitationParser.readSourCitationBlock)

    val unsupported = node.children
      .filterNot(child => Set("DATE", "PLAC", "SOUR").contains(child.name) || gedcomCommonParser.isNoteLink(child))
      .map(child => s"Line ${child.lineNumber}: `${child.line}` in event is not supported")

    val chanTimeIor = gedcomChanParser.readChanRecordBlock(node)

    Ior.Both(
      unsupported ++ place.left.getOrElse(Seq.empty) ++ citations.left.getOrElse(Seq.empty) ++ chanTimeIor.left
        .getOrElse(Seq.empty),
      GedcomEventBlock(
        node.name,
        node.children.find(_.name == "DATE").flatMap(_.content).getOrElse(""),
        place.right.flatten,
        citations.right.getOrElse(Seq.empty),
        gedcomCommonParser.readNoteLinks(node),
        chanTimeIor.right.fold(None)(_.flatMap(_.toInstant))
      )
    )
  }

  def gedcomIndividualEventBlock2Sql(
      indis: Seq[GedcomIndiBlock],
      base: Int,
      jobId: String,
      noteIds: Map[String, Int] = Map.empty
  ): Iterator[BatchSql] =
    events2Sql(indis.flatMap(i => i.events.map(i.id -> _)), individualLink, base, jobId, noteIds)

  def gedcomFamilyEventBlock2Sql(
      families: Seq[GedcomFamilyBlock],
      base: Int,
      jobId: String,
      noteIds: Map[String, Int] = Map.empty
  ): Iterator[BatchSql] =
    events2Sql(families.flatMap(f => f.events.map(f.id -> _)), familyLink, base, jobId, noteIds)

  private def events2Sql(
      events: Seq[(Int, GedcomEventBlock)],
      link: EventLink,
      base: Int,
      jobId: String,
      noteIds: Map[String, Int]
  ): Iterator[BatchSql] = {
    val eventsWithId = events.map {
      case (ownerId, event) => (gedcomHashIdTable.getEventId(jobId), ownerId, event)
    }

    val citations = for {
      (eventId, _, event) <- eventsWithId
      citation            <- event.sourCitations
    } yield (eventId, gedcomHashIdTable.getSourCitationId(jobId), citation)

    val linkStatement =
      s"""INSERT INTO `${link.table}` (`events_details_id`, `${link.ownerColumn}`, `events_tag`, `events_attestation`, `timestamp`)
         |VALUES ({events_details_id} + @startEvent, {owner_id} + ${link.ownerOffset}, {events_tag}, {events_attestation}, {timestamp})""".stripMargin

    val eventRows = eventsWithId.map {
      case (eventId, _, event) =>
        Seq[NamedParameter](
          "events_details_id"          -> eventId,
          "place_id"                   -> event.place.map(_.id),
          "addr_id"                    -> Option.empty[String],
          "events_details_descriptor"  -> "",
          "events_details_gedcom_date" -> event.date,
          "events_details_age"         -> "",
          "events_details_cause"       -> "",
          "jd_count"                   -> Option.empty[String],
          "jd_precision"               -> Option.empty[String],
          "jd_calendar"                -> Option.empty[String],
          "events_details_famc"        -> Option.empty[String],
          "events_details_adop"        -> Option.empty[String],
          "base"                       -> base,
          "events_details_timestamp"   -> event.chan
        )
    }

    val linkRows = eventsWithId.map {
      case (eventId, ownerId, event) =>
        Seq[NamedParameter](
          "events_details_id"  -> eventId,
          "owner_id"           -> ownerId,
          "events_tag"         -> event.tag,
          "events_attestation" -> Option.empty[String],
          "timestamp"          -> event.chan
        )
    }

    val citationRows = citations.map {
      case (_, citationId, citation) =>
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
          "base"                      -> base,
          "sour_citations_timestamp"  -> Option.empty[Instant]
        )
    }

    val citationLinkRows = citations.map {
      case (eventId, citationId, _) =>
        Seq[NamedParameter]("events_details_id" -> eventId, "sour_citations_id" -> citationId)
    }

    Seq(
      batch(eventStatement, eventRows),
      batch(linkStatement, linkRows),
      batch(citationStatement, citationRows),
      batch(citationLinkStatement, citationLinkRows)
    ).flatten.iterator ++
      gedcomNoteLinkParser.noteLinks2Sql(
        "rel_events_notes",
        "events_details_id",
        "@startEvent",
        eventsWithId.flatMap { case (eventId, _, event) => event.noteXrefs.map(eventId -> _) },
        noteIds
      ) ++
      gedcomNoteLinkParser.noteLinks2Sql(
        "rel_sour_citations_notes",
        "sour_citations_id",
        "@startSourCitation",
        citations.flatMap { case (_, citationId, citation) => citation.noteXrefs.map(citationId -> _) },
        noteIds
      )
  }

  private def batch(sql: String, rows: Seq[Seq[NamedParameter]]): Option[BatchSql] =
    rows.headOption.map(head => BatchSql(sql, head, rows.drop(1)*))
}
