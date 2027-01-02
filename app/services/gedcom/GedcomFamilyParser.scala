package services.gedcom

import javax.inject.Inject

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import cats.implicits.toTraverseOps
import com.google.inject.Singleton
import models.gedcom.GedcomEventBlock
import models.gedcom.GedcomFamilyBlock
import models.gedcom.GedcomNode
import models.ResnType
import utils.Constants

@Singleton
class GedcomFamilyParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable,
    gedcomEventParser: GedcomEventParser,
    gedcomChanParser: GedcomChanParser,
    gedcomSourCitationParser: GedcomSourCitationParser
) {

  def readFamilyBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomFamilyBlock] = {
    /*
    n @<XREF:FAM>@ FAM
      +1 RESN <RESTRICTION_NOTICE>
      +1 <<FAMILY_EVENT_STRUCTURE>>
      +1 HUSB @<XREF:INDI>@
      +1 WIFE @<XREF:INDI>@
      +1 CHIL @<XREF:INDI>@
      +1 NCHI <COUNT_OF_CHILDREN>
      +1 SUBM @<XREF:SUBM>@
      +1 <<LDS_SPOUSE_SEALING>>
      +1 REFN <USER_REFERENCE_NUMBER>
        +2 TYPE <USER_REFERENCE_TYPE>
      +1 RIN <AUTOMATED_RECORD_ID>
      +1 <<CHANGE_DATE>>
      +1 <<NOTE_STRUCTURE>>
      +1 <<SOURCE_CITATION>>
      +1 <<MULTIMEDIA_LINK>>
     */

    val xref = gedcomCommonParser.requireXref(node, "FAM")

    val resnIor: Ior[Seq[String], Option[ResnType.ResnType]] =
      node.children
        .find(_.name == "RESN")
        .fold(Ior.right(None): Ior[Seq[String], Option[ResnType.ResnType]]) { node =>
          gedcomCommonParser.readTagContent(node).map(resn => resn.get("RESN").flatMap(ResnType.fromString))
        }

    val husbIor: Ior[Seq[String], Option[String]] =
      node.children.find(_.name == "HUSB").fold(Ior.Right(None): Ior[Seq[String], Option[String]]) { node =>
        node.xref.fold(
          Ior.left(Seq(s"line ${node.lineNumber}: `${node.line}` HUSB is invalid xref is expected"))
        )(node => Ior.Right(Some(node)))
      }
    val wifeIor: Ior[List[String], Option[String]] =
      node.children.find(_.name == "WIFE").fold(Ior.Right(None): Ior[List[String], Option[String]]) { node =>
        node.xref.fold(
          Ior.left(List(s"line ${node.lineNumber}: `${node.line}` WIFE is invalid xref is expected"))
        )(node => Ior.Right(Some(node)))
      }
    val childrenIor: Ior[List[String], List[String]] =
      node.children.filter(_.name == "CHIL").foldLeft(Ior.Right(List.empty): Ior[List[String], List[String]]) {
        case (children, node) =>
          val child: Ior[List[String], List[String]] = node.xref.fold(
            Ior.left(List(s"line ${node.lineNumber}: `${node.line}` HUSB is invalid xref is expected"))
          )(child => Ior.Right(List(child)))
          children.combine(child)
      }

    val eventsIor: Ior[Seq[String], Seq[GedcomEventBlock]] = node.children
      .filter { child =>
        Constants.familyEvents.contains(child.name)
      }
      .foldLeft(Ior.Right(Seq.empty): Ior[Seq[String], Seq[GedcomEventBlock]]) {
        case (result, node) =>
          result.combine(gedcomEventParser.readEventBlock(node, jobId).map(Seq(_)))
      }

    val citationsIor = node.children
      .filter(_.name == "SOUR")
      .traverse(gedcomSourCitationParser.readSourCitationBlock(_, jobId))

    val chanIor = gedcomChanParser.readChanRecordBlock(node)

    val allTagList =
      List("RESN", "HUSB", "WIFE", "CHIL", "CHAN", "SOUR") ++ eventsIor.right.fold(List.empty[String])(_.map(_.tag))

    val ignoredContent: Ior[Seq[String], Map[String, String]] = {
      val warnings = node.children
        .filterNot(child => allTagList.contains(child.name) || gedcomCommonParser.isNoteLink(child))
        .map(node => s"Line ${node.lineNumber}: `${node.line}` in family is not supported")

      if (warnings.isEmpty) {
        Ior.Right(Map.empty)
      } else {
        Ior.Both(warnings, Map.empty)
      }
    }

    for {
      resn      <- resnIor
      husb      <- husbIor
      wife      <- wifeIor
      children  <- childrenIor
      events    <- eventsIor
      chan      <- chanIor
      citations <- citationsIor
      _         <- ignoredContent
    } yield {
      GedcomFamilyBlock(
        gedcomHashIdTable.getFamilyIdFromString(jobId, xref),
        wife.map(gedcomHashIdTable.getIndividualIdFromString(jobId, _)),
        husb.map(gedcomHashIdTable.getIndividualIdFromString(jobId, _)),
        children.toSet.map(gedcomHashIdTable.getIndividualIdFromString(jobId, _)),
        events,
        resn,
        citations,
        gedcomCommonParser.readNoteLinks(node),
        chan.flatMap(_.toInstant)
      )
    }

  }

  def gedcomFamilyBlock2Sql(nodes: Seq[GedcomFamilyBlock], base: Int): BatchSql = {
    val sqlStatement =
      s"""INSERT INTO `genea_familles` (`familles_id`, `base`, `familles_wife`, `familles_husb`, `familles_resn`, `familles_refn`, `familles_refn_type`, `familles_timestamp`)
         |VALUES ({familles_id} + @startFamily, {base}, {familles_wife} + @startIndi, {familles_husb} + @startIndi, {familles_resn}, {familles_refn}, {familles_refn_type}, {familles_timestamp})""".stripMargin

    val parameters = nodes.map { node =>
      Seq[NamedParameter](
        "familles_id"        -> node.id,
        "base"               -> base,
        "familles_wife"      -> node.wife,
        "familles_husb"      -> node.husb,
        "familles_resn"      -> node.resn.map(resn => s"$resn"),
        "familles_refn"      -> "",
        "familles_refn_type" -> "",
        "familles_timestamp" -> node.chan
      )
    }

    BatchSql(sqlStatement, parameters.head, parameters.tail*)
  }

  def gedcomChildren2Sql(nodes: Seq[GedcomFamilyBlock], jobId: String, base: Int): Iterator[BatchSql] = {
    val sqlStatement =
      s"""INSERT INTO `rel_familles_indi` (`familles_id`, `indi_id`, `rela_type`, `rela_stat`)
         |VALUES ({familles_id} + @startFamily, {indi_id} + @startIndi, {rela_type}, {rela_stat})""".stripMargin

    val parameters = nodes.flatMap { node =>
      node.children.toList.map { child =>
        Seq[NamedParameter](
          "familles_id" -> node.id,
          "indi_id"     -> child,
          "rela_type"   -> "",
          "rela_stat"   -> Option.empty[String]
        )
      }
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
        "rel_familles_sources",
        "familles_id",
        "@startFamily"
      )
  }
}
