package services.gedcom

import java.time.Instant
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

    val xref = gedcomCommonParser.requireXref(node, "SOUR")

    val fieldsIor = gedcomCommonParser.readChildren(
      Some(gedcomCommonParser.withoutNoteLinks(node)),
      supported = Set("TITL", "ABBR", "RIN", "REFN", "AUTH", "PUBL", "TEXT"),
      handledElsewhere = Set("DATA", "REPO")
    )

    // Only one repository can be stored per source record
    val repoNodes    = node.children.filter(_.name == "REPO")
    val repoNode     = repoNodes.headOption
    val ignoredRepos = repoNodes.toList
      .drop(1)
      .map(child => s"Line ${child.lineNumber}: `${child.line}` only one REPO is supported")
    val repoChildrenIor = gedcomCommonParser.readChildren(repoNode, Set("CALN"))
    val calnIor         =
      gedcomCommonParser.readChildren(repoNode.flatMap(_.children.find(_.name == "CALN")), Set("MEDI"))
    val dataNode = node.children.find(_.name == "DATA")
    val dataIor  = gedcomCommonParser.readChildren(dataNode.map(gedcomCommonParser.withoutNoteLinks), Set("AGNC"))

    val result = for {
      fields <- fieldsIor
      data   <- dataIor
      repo   <- repoChildrenIor
      caln   <- calnIor
    } yield {
      GedcomSourRecordBlock(
        gedcomHashIdTable.getSourRecordIdFromString(jobId, xref),
        "",
        "",
        "",
        data.getOrElse("AGNC", ""),
        fields.getOrElse("AUTH", ""),
        fields.getOrElse("TITL", ""),
        fields.getOrElse("ABBR", ""),
        fields.getOrElse("PUBL", ""),
        fields.getOrElse("TEXT", ""),
        None,
        fields.getOrElse("REFN", ""),
        fields.getOrElse("RIN", ""),
        (gedcomCommonParser.readNoteLinks(node) ++ dataNode.toList.flatMap(gedcomCommonParser.readNoteLinks)).distinct,
        repoNode.flatMap(_.xref),
        repo.getOrElse("CALN", ""),
        caln.getOrElse("MEDI", "")
      )
    }

    if (ignoredRepos.isEmpty) result else result.addLeft(ignoredRepos)
  }

  def readMissingRepoWarnings(nodes: Seq[GedcomNode]): Iterator[String] = {
    val repoRecords: Set[String] = nodes.filter(_.name == "REPO").flatMap(_.xref.toList).toSet

    nodes.iterator
      .filter(_.name == "SOUR")
      .flatMap(_.children.filter(_.name == "REPO"))
      .filter(_.xref.exists(xref => !repoRecords.contains(xref)))
      .map(child => s"Line ${child.lineNumber}: `${child.line}` points to a missing repository")
  }

  def gedcomSourRecordBlock2Sql(nodes: Seq[GedcomSourRecordBlock], base: Int): BatchSql = {
    val sqlStatement =
      """INSERT INTO `genea_sour_records` (`sour_records_id`, `sour_records_auth`, `sour_records_title`, `sour_records_abbr`, `sour_records_publ`, `sour_records_agnc`, `sour_records_rin`, `repo_id`, `repo_caln`, `repo_medi`, `base`, `sour_records_timestamp`)
        |VALUES ({sour_records_id} + @startSourRecord, {sour_records_auth}, {sour_records_title}, {sour_records_abbr}, {sour_records_publ}, {sour_records_agnc}, {sour_records_rin}, {repo_id} + @startRepo, {repo_caln}, {repo_medi}, {base}, {sour_records_timestamp})""".stripMargin

    val parameters = nodes.map { node =>
      Seq[NamedParameter](
        "sour_records_id"        -> node.id,
        "sour_records_auth"      -> node.auth,
        "sour_records_title"     -> node.title,
        "sour_records_abbr"      -> node.abbr,
        "sour_records_publ"      -> node.publ,
        "sour_records_agnc"      -> node.dataAgnc,
        "sour_records_rin"       -> node.rin,
        "repo_id"                -> node.repo,
        "repo_caln"              -> node.repoCaln,
        "repo_medi"              -> node.repoMedi,
        "base"                   -> base,
        "sour_records_timestamp" -> Option.empty[Instant]
      )
    }

    BatchSql(sqlStatement, parameters.head, parameters.tail*)
  }
}
