package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import anorm.BatchSql
import anorm.NamedParameter
import models.gedcom.GedcomNode

@Singleton
class GedcomNoteLinkParser @Inject() (
    gedcomCommonParser: GedcomCommonParser
) {

  def readWarnings(nodes: Seq[GedcomNode]): Iterator[String] = {
    val noteRecords: Set[String] = nodes.filter(_.name == "NOTE").flatMap(_.xref.toList).toSet

    def descendants(node: GedcomNode): Iterator[GedcomNode] =
      node.children.iterator.flatMap(child => Iterator.single(child) ++ descendants(child))

    nodes.iterator.flatMap(descendants).filter(gedcomCommonParser.isNoteLink).flatMap { link =>
      val missing = link.xref
        .filterNot(noteRecords.contains)
        .map(_ => s"Line ${link.lineNumber}: `${link.line}` points to a missing note")
      val ignored = link.children.map(child => s"Line ${child.lineNumber}: `${child.line}` in NOTE is not supported")
      missing.toList ++ ignored
    }
  }

  /* links are (owner id, note xref). Links to notes missing from noteIds are dropped */
  def noteLinks2Sql(
      table: String,
      ownerColumn: String,
      ownerOffset: String,
      links: Seq[(Int, String)],
      noteIds: Map[String, Int]
  ): Iterator[BatchSql] = {
    val sqlStatement =
      s"""INSERT INTO `$table` (`$ownerColumn`, `notes_id`)
         |VALUES ({owner_id} + $ownerOffset, {notes_id} + @startNote)""".stripMargin

    val rows = links.flatMap { case (ownerId, xref) => noteIds.get(xref).toList.map(ownerId -> _) }.distinct

    rows.grouped(100).flatMap { group =>
      val parameters = group.map {
        case (ownerId, noteId) => Seq[NamedParameter]("owner_id" -> ownerId, "notes_id" -> noteId)
      }
      parameters.headOption.map(head => BatchSql(sqlStatement, head, parameters.drop(1)*))
    }
  }
}
