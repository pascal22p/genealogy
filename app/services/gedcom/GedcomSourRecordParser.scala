package services.gedcom

import javax.inject.Inject

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import com.google.inject.Singleton
import models.gedcom.GedcomNode
import models.gedcom.GedcomSourRecordBlock

@Singleton
class GedcomSourRecordParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable
) {

  def readDataBlock(node: GedcomNode): Ior[Seq[String], Map[String, String]] = {
    /*
      +1 DATA {0:1}
        +2 EVEN <EVENTS_RECORDED> {0:M} p.50
        +3 DATE <DATE_PERIOD> {0:1} p.46
        +3 PLAC <SOURCE_JURISDICTION_PLACE> {0:1} p.62
        +2 AGNC <RESPONSIBLE_AGENCY> {0:1} p.60
        +2 <<NOTE_STRUCTURE>> {0:M} p.37
     */
    val agncIor: Ior[List[String], Map[String, String]] =
      node.children.find(_.name == "AGNC").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)

    val ignoredContent: Ior[Seq[String], Map[String, String]] = node.children
      .filterNot(_.name == "AGNC")
      .map { node =>
        Ior.Left(Seq(s"Line ${node.lineNumber}: `${node.line}` in source record is not supported"))
      }
      .foldLeft(Ior.Right(Map.empty): Ior[Seq[String], Map[String, String]]) {
        case (result, element) =>
          result.combine(element)
      }

    for {
      agnc <- agncIor
      _    <- ignoredContent
    } yield {
      agnc
    }
  }

  def readSourRecordBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomSourRecordBlock] = {
    /*
    n @<XREF:SOUR>@ SOUR {1:1}
      +1 DATA {0:1}
      +2 EVEN <EVENTS_RECORDED> {0:M} p.50
      +3 DATE <DATE_PERIOD> {0:1} p.46
      +3 PLAC <SOURCE_JURISDICTION_PLACE> {0:1} p.62
      +2 AGNC <RESPONSIBLE_AGENCY> {0:1} p.60
      +2 <<NOTE_STRUCTURE>> {0:M} p.37
      +1 AUTH <SOURCE_ORIGINATOR> {0:1} p.62
      +2 [CONC|CONT] <SOURCE_ORIGINATOR> {0:M} p.62
      +1 TITL <SOURCE_DESCRIPTIVE_TITLE> {0:1} p.62
      +2 [CONC|CONT] <SOURCE_DESCRIPTIVE_TITLE> {0:M} p.62
      +1 ABBR <SOURCE_FILED_BY_ENTRY> {0:1} p.62
      +1 PUBL <SOURCE_PUBLICATION_FACTS> {0:1} p.62
      +2 [CONC|CONT] <SOURCE_PUBLICATION_FACTS> {0:M} p.62
      +1 TEXT <TEXT_FROM_SOURCE> {0:1} p.63
      +2 [CONC|CONT] <TEXT_FROM_SOURCE> {0:M} p.63
      +1 <<SOURCE_REPOSITORY_CITATION>> {0:M} p.40
      +1 REFN <USER_REFERENCE_NUMBER> {0:M} p.63, 64
      +2 TYPE <USER_REFERENCE_TYPE> {0:1} p.64
      +1 RIN <AUTOMATED_RECORD_ID> {0:1} p.43
      +1 <<CHANGE_DATE>> {0:1} p.31
      +1 <<NOTE_STRUCTURE>> {0:M} p.37
      +1 <<MULTIMEDIA_LINK>> {0:M} p.37, 26
     */

    val xref = (node.name, node.xref) match {
      case ("SOUR", Some(xref)) => xref
      case ("SOUR", None)       => gedcomCommonParser.failWithException(node.lineNumber, node.line, "xref is missing")
      case (_, Some(_))         =>
        gedcomCommonParser.failWithException(node.lineNumber, node.line, "tag name is invalid SOUR is expected")
      case (_, None) =>
        gedcomCommonParser.failWithException(
          node.lineNumber,
          node.line,
          "tag name is invalid SOUR is expected and xref is missing"
        )
    }

    val titleIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "TITL").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val abbrIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "ABBR").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val rinIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "RIN").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val refnIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "REFN").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val authIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "AUTH").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val publIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "PUBL").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val textIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "TEXT").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val dataIor: Ior[Seq[String], Map[String, String]] =
      node.children.find(_.name == "DATA").fold(Ior.Right(Map.empty))(readDataBlock)

    val allTagList =
      List("TITL", "ABBR", "RIN", "REFN", "AUTH", "PUBL", "TEXT", "AGNC")

    val ignoredContent: Ior[Seq[String], Map[String, String]] = node.children
      .filterNot(child => allTagList.contains(child.name))
      .map { node =>
        Ior.Left(Seq(s"Line ${node.lineNumber}: `${node.line}` in source record is not supported"))
      }
      .foldLeft(Ior.Right(Map.empty): Ior[Seq[String], Map[String, String]]) {
        case (result, element) =>
          result.combine(element)
      }

    for {
      title <- titleIor
      abbr  <- abbrIor
      rin   <- rinIor
      refn  <- refnIor
      auth  <- authIor
      publ  <- publIor
      text  <- textIor
      data  <- dataIor
      _     <- ignoredContent
    } yield {
      GedcomSourRecordBlock(
        gedcomHashIdTable.getSourRecordIdFromString(jobId, xref),
        "",
        "",
        "",
        data.getOrElse("AGNC", ""),
        auth.getOrElse("AUTH", ""),
        title.getOrElse("TITL", ""),
        abbr.getOrElse("ABBR", ""),
        publ.getOrElse("PUBL", ""),
        text.getOrElse("TEXT", ""),
        None,
        refn.getOrElse("REFN", ""),
        rin.getOrElse("RIN", "")
      )
    }
  }

  def gedcomSourRecordBlock2Sql(nodes: Seq[GedcomSourRecordBlock], base: Int): BatchSql = {
    val sqlStatement =
      """INSERT INTO `genea_sour_records` (`sour_records_id`, `sour_records_auth`, `sour_records_title`, `sour_records_abbr`, `sour_records_publ`, `sour_records_agnc`, `sour_records_rin`, `repo_id`, `base`)
        |VALUES ({sour_records_id} + @startSourRecord, {sour_records_auth}, {sour_records_title}, {sour_records_abbr}, {sour_records_publ}, {sour_records_agnc}, {sour_records_rin}, {repo_id}, {base})""".stripMargin

    val parameters = nodes.map { node =>
      Seq[NamedParameter](
        "sour_records_id"    -> node.id,
        "sour_records_auth"  -> node.auth,
        "sour_records_title" -> node.title,
        "sour_records_abbr"  -> node.abbr,
        "sour_records_publ"  -> node.publ,
        "sour_records_agnc"  -> node.dataAgnc,
        "sour_records_rin"   -> node.rin,
        "repo_id"            -> node.repo,
        "base"               -> base
      )
    }

    BatchSql(sqlStatement, parameters.head, parameters.tail*)
  }
}
