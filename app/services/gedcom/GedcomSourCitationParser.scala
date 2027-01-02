package services.gedcom

import java.time.Instant
import javax.inject.Inject

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import cats.implicits.toTraverseOps
import com.google.inject.Singleton
import models.gedcom.GedcomNode
import models.gedcom.GedcomSourCitationBlock

@Singleton
class GedcomSourCitationParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable,
    gedcomMediaRecordParser: GedcomMediaRecordParser
) {

  def readSourCitationBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomSourCitationBlock] = {
    /*
    n SOUR @<XREF:SOUR>@ {1:1} p.27
      +1 PAGE <WHERE_WITHIN_SOURCE> {0:1} p.64
      +1 EVEN <EVENT_TYPE_CITED_FROM> {0:1} p.49
      +2 ROLE <ROLE_IN_EVENT> {0:1} p.61
      +1 DATA {0:1}
      +2 DATE <ENTRY_RECORDING_DATE> {0:1} p.48
      +2 TEXT <TEXT_FROM_SOURCE> {0:M} p.63
      +3 [CONC|CONT] <TEXT_FROM_SOURCE> {0:M}
      +1 <<MULTIMEDIA_LINK>> {0:M} p.37, 26
      +1 <<NOTE_STRUCTURE>> {0:M} p.37
      +1 QUAY <CERTAINTY_ASSESSMENT> {0:1} p.43
     */

    val xref = gedcomCommonParser.requireXref(node, "SOUR")

    val fieldsIor = gedcomCommonParser.readChildren(
      Some(gedcomCommonParser.withoutNoteLinks(node)),
      supported = Set("PAGE", "QUAY", "_SUBM", "EVEN"),
      handledElsewhere = Set("DATA", "OBJE")
    )

    val fieldsEvenIor = gedcomCommonParser.readChildren(
      node.children.find(_.name == "EVEN"),
      supported = Set("ROLE")
    )

    val fieldsDataIor = gedcomCommonParser.readChildren(
      node.children.find(_.name == "DATA"),
      supported = Set("DATE", "TEXT")
    )

    val mediasIor =
      node.children.filter(_.name == "OBJE").traverse(gedcomMediaRecordParser.readMediaRecordBlock(_, jobId))

    for {
      fields     <- fieldsIor
      fieldsEven <- fieldsEvenIor
      fieldsData <- fieldsDataIor
      medias     <- mediasIor
    } yield {
      GedcomSourCitationBlock(
        xref,
        fields.getOrElse("PAGE", ""),
        fields.getOrElse("EVEN", ""),
        fieldsEven.getOrElse("ROLE", ""),
        fieldsData.getOrElse("DATE", ""),
        fieldsData.getOrElse("TEXT", ""),
        fields.get("QUAY").map(_.toInt),
        fields.getOrElse("_SUBM", ""),
        gedcomCommonParser.readNoteLinks(node),
        medias
      )
    }
  }

  private def batch(sql: String, rows: Seq[Seq[NamedParameter]]): Option[BatchSql] =
    rows.headOption.map(head => BatchSql(sql, head, rows.drop(1)*))

  def sourCitationLinks2Sql(
      citations: Seq[(ownerId: Int, sourCitationId: Int, sourCitationBlock: GedcomSourCitationBlock)],
      jobId: String,
      base: Int,
      table: String,
      ownerColumn: String,
      ownerOffset: String,
  ): Iterator[BatchSql] = {

    val citationStatement =
      """INSERT INTO `genea_sour_citations` (`sour_citations_id`, `sour_records_id`, `sour_citations_page`, `sour_citations_even`, `sour_citations_even_role`, `sour_citations_data_dates`, `sour_citations_data_text`, `sour_citations_quay`, `sour_citations_subm`, `base`, `sour_citations_timestamp`)
        |VALUES ({sour_citations_id} + @startSourCitation, {sour_records_id} + @startSourRecord, {sour_citations_page}, {sour_citations_even}, {sour_citations_even_role}, {sour_citations_data_dates}, {sour_citations_data_text}, {sour_citations_quay}, {sour_citations_subm}, {base}, {sour_citations_timestamp})""".stripMargin

    val citationLinkStatement =
      s"""INSERT INTO `$table` (`$ownerColumn`, `sour_citations_id`)
         |VALUES ({$ownerColumn} + $ownerOffset, {sour_citations_id} + @startSourCitation)""".stripMargin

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
      case (ownerId, citationId, _) =>
        Seq[NamedParameter](ownerColumn -> ownerId, "sour_citations_id" -> citationId)
    }

    Seq(batch(citationStatement, citationRows), batch(citationLinkStatement, citationLinkRows)).flatten.iterator
  }
}
