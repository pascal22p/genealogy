package services.gedcom

import javax.inject.Inject

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import cats.implicits.toTraverseOps
import com.google.inject.Singleton
import models.gedcom.GedcomEventBlock
import models.gedcom.GedcomIndiBlock
import models.gedcom.GedcomNode
import models.ResnType
import utils.Constants

@Singleton
class GedcomIndividualParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable,
    gedcomEventParser: GedcomEventParser,
    gedcomChanParser: GedcomChanParser,
    gedcomIndividualNameParser: GedcomIndividualNameParser,
    gedcomSourCitationParser: GedcomSourCitationParser
) {

  def readIndiBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomIndiBlock] = {
    /*
    @XREF:INDI@ INDI {1:1}
        +1 RESN <RESTRICTION_NOTICE> {0:1} p.60
        +1 <<PERSONAL_NAME_STRUCTURE>> {0:M} p.38
        +1 SEX <SEX_VALUE> {0:1} p.61
        +1 <<INDIVIDUAL_EVENT_STRUCTURE>> {0:M} p.34
        +1 <<INDIVIDUAL_ATTRIBUTE_STRUCTURE>> {0:M} p.33
        +1 <<LDS_INDIVIDUAL_ORDINANCE>> {0:M} p.35, 36
        +1 <<CHILD_TO_FAMILY_LINK>> {0:M} p.31
        +1 <<SPOUSE_TO_FAMILY_LINK>> {0:M} p.40
        +1 SUBM @<XREF:SUBM>@ {0:M} p.28
        +1 <<ASSOCIATION_STRUCTURE>> {0:M} p.31
        +1 ALIA @<XREF:INDI>@ {0:M} p.25
        +1 ANCI @<XREF:SUBM>@ {0:M} p.28
        +1 DESI @<XREF:SUBM>@ {0:M} p.28
        +1 RFN <PERMANENT_RECORD_FILE_NUMBER> {0:1} p.57
        +1 AFN <ANCESTRAL_FILE_NUMBER> {0:1} p.42
        +1 REFN <USER_REFERENCE_NUMBER> {0:M} p.63, 64
        +2 TYPE <USER_REFERENCE_TYPE> {0:1} p.64
        +1 RIN <AUTOMATED_RECORD_ID> {0:1} p.43
        +1 <<CHANGE_DATE>> {0:1} p.31
        +1 <<NOTE_STRUCTURE>> {0:M} p.37
        +1 <<SOURCE_CITATION>> {0:M} p.39
        +1 <<MULTIMEDIA_LINK>> {0:M} p.37, 26
     */

    val xref = gedcomCommonParser.requireXref(node, "INDI")

    val nameIor = gedcomIndividualNameParser.readNameBlock(node)

    val fieldsIor = gedcomCommonParser.readChildren(
      Some(gedcomCommonParser.withoutNoteLinks(node)),
      supported = Set("RESN", "SEX"),
      handledElsewhere = Set("FAMS", "FAMC", "NAME", "CHAN", "SOUR") ++ Constants.individualsEvents.toSet
    )

    val chanTimeIor = gedcomChanParser.readChanRecordBlock(node)

    val eventsIor: Ior[Seq[String], List[GedcomEventBlock]] = node.children
      .filter { child =>
        Constants.individualsEvents.contains(child.name)
      }
      .foldLeft(Ior.Right(List.empty): Ior[Seq[String], List[GedcomEventBlock]]) {
        case (result, node) =>
          result.combine(gedcomEventParser.readEventBlock(node, jobId).map(List(_)))
      }

    val famsLinksIor: Ior[Seq[String], Set[Int]] = node.children
      .filter(_.name == "FAMS")
      .map { node =>
        node.xref.fold(
          Ior.left(Seq(s"line ${node.lineNumber}: `${node.line}` FAMS in INDI is invalid xref is expected"))
        )(xref => Ior.right(gedcomHashIdTable.getFamilyIdFromString(jobId, xref)))
      }
      .sequence
      .map(_.toSet)

    val famcLinksIor: Ior[Seq[String], Set[Int]] = node.children
      .filter(_.name == "FAMC")
      .map { node =>
        node.xref.fold(
          Ior.left(Seq(s"line ${node.lineNumber}: `${node.line}` FAMC in INDI is invalid xref is expected"))
        )(xref => Ior.right(gedcomHashIdTable.getFamilyIdFromString(jobId, xref)))
      }
      .sequence
      .map(_.toSet)

    val citationsIor = node.children
      .filter(node => node.name == "SOUR" && node.xref.isDefined)
      .traverse(gedcomSourCitationParser.readSourCitationBlock(_, jobId))

    for {
      name      <- nameIor
      fields    <- fieldsIor
      chanTime  <- chanTimeIor
      events    <- eventsIor
      famcLinks <- famcLinksIor
      famsLinks <- famsLinksIor
      citations <- citationsIor
    } yield {
      GedcomIndiBlock(
        name,
        fields.get("RESN").flatMap(ResnType.fromString),
        fields.getOrElse("SEX", ""),
        gedcomHashIdTable.getIndividualIdFromString(jobId, xref),
        chanTime.flatMap(_.toInstant),
        events,
        famcLinks,
        famsLinks,
        gedcomCommonParser.readNoteLinks(node),
        citations
      )
    }

  }

  def gedcomIndiBlock2Sql(nodes: Seq[GedcomIndiBlock], jobId: String, base: Int): Iterator[BatchSql] = {
    val sqlStatement =
      s"""INSERT INTO genea_individuals (indi_id, base, indi_nom, indi_prenom, indi_sexe, indi_npfx, indi_givn, indi_nick, indi_spfx, indi_nsfx, indi_resn, indi_timestamp) VALUES
         | ({indi_id} + @startIndi, {base}, {surname}, {firstname}, {indi_sex}, {indi_npfx}, {indi_givn}, {indi_nick}, {indi_spfx}, {indi_nsfx}, {indi_resn}, {indi_timestamp})""".stripMargin

    val parameters: Seq[Seq[NamedParameter]] = nodes.map { node =>
      val nameRegex            = "([^/]*)/([^/]*)/(.*)".r
      val (firstname, surname) = node.nameStructure.name match {
        case nameRegex(firstname, surname, other) => (firstname, surname + " " + other)
        case _                                    => ("", "")
      }

      Seq[NamedParameter](
        "indi_id"        -> node.id,
        "base"           -> base,
        "surname"        -> surname,
        "firstname"      -> firstname,
        "indi_sex"       -> node.sex,
        "indi_npfx"      -> node.nameStructure.npfx,
        "indi_givn"      -> node.nameStructure.givn,
        "indi_nick"      -> node.nameStructure.nick,
        "indi_spfx"      -> node.nameStructure.spfx,
        "indi_nsfx"      -> node.nameStructure.nsfx,
        "indi_resn"      -> node.resn.map(resn => s"$resn"),
        "indi_timestamp" -> node.chan
      )
    }

    val citations = nodes.flatMap { node =>
      node.sourCitations.map { citation =>
        (node.id, gedcomHashIdTable.getSourCitationId(jobId), citation)
      }
    }

    parameters.headOption.iterator.map(head => BatchSql(sqlStatement, head, parameters.drop(1)*)) ++
      gedcomSourCitationParser.sourCitationLinks2Sql(
        citations,
        jobId,
        base,
        "rel_indi_sources",
        "indi_id",
        "@startIndi"
      )
  }
}
