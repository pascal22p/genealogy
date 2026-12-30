package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import models.gedcom.GedcomNode
import models.gedcom.GedcomNoteRecordBlock

@Singleton
class GedcomNoteRecordParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomHashIdTable: GedcomHashIdTable
) {

  def readNoteRecordBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomNoteRecordBlock] = {
    /*
    n @<XREF:NOTE>@ NOTE <SUBMITTER_TEXT> {1:1}
      +1 [CONC|CONT] <SUBMITTER_TEXT> {0:M}
      +1 REFN <USER_REFERENCE_NUMBER> {0:M} // Not supported
      +1 RIN <AUTOMATED_RECORD_ID> {0:1} // Not supported
      +1 <<SOURCE_CITATION>> {0:M} // Not supported
      +1 <<CHANGE_DATE>> {0:1} // Not supported
     */

    val xref = gedcomCommonParser.requireXref(node, "NOTE")

    val textIor = gedcomCommonParser.readTagContent(node)

    val unsupportedIor = gedcomCommonParser.readChildren(
      Some(node),
      supported = Set.empty,
      handledElsewhere = Set("CONC", "CONT")
    )

    for {
      text <- textIor
      _    <- unsupportedIor
    } yield GedcomNoteRecordBlock(
      gedcomHashIdTable.getNoteIdFromString(jobId, xref),
      text.getOrElse("NOTE", "")
    )
  }

  def gedcomNoteRecordBlock2Sql(nodes: Seq[GedcomNoteRecordBlock], base: Int): BatchSql = {
    val sqlStatement =
      """INSERT INTO `genea_notes` (`notes_id`, `notes_text`, `base`)
        |VALUES ({notes_id} + @startNote, {notes_text}, {base})""".stripMargin

    val parameters = nodes.map { node =>
      Seq[NamedParameter](
        "notes_id"   -> node.id,
        "notes_text" -> node.text,
        "base"       -> base
      )
    }

    BatchSql(sqlStatement, parameters.head, parameters.drop(1)*)
  }
}
