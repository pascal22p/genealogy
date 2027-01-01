package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import anorm.BatchSql
import anorm.NamedParameter
import cats.data.Ior
import models.gedcom.GedcomMediaRecordBlock
import models.gedcom.GedcomNode

@Singleton
class GedcomMediaRecordParser @Inject() (
    gedcomCommonParser: GedcomCommonParser,
    gedcomChanParser: GedcomChanParser,
    gedcomHashIdTable: GedcomHashIdTable
) {

  /* Only the file name is kept, media are served from the media folder of the database */
  private def baseName(path: String): String =
    path.split("[/\\\\]").lastOption.filterNot(name => name == "." || name == "..").getOrElse("")

  def readMediaRecordBlock(node: GedcomNode, jobId: String): Ior[Seq[String], GedcomMediaRecordBlock] = {
    /*
    n @<XREF:OBJE>@ OBJE {1:1}
      +1 FILE <MULTIMEDIA_FILE_REFN> {1:M} // Only the first one
        +2 FORM <MULTIMEDIA_FORMAT> {1:1}
          +3 TYPE <SOURCE_MEDIA_TYPE> {0:1} // Not supported
        +2 TITL <DESCRIPTIVE_TITLE> {0:1}
      +1 REFN <USER_REFERENCE_NUMBER> {0:M} // Not supported
      +1 RIN <AUTOMATED_RECORD_ID> {0:1} // Not supported
      +1 <<NOTE_STRUCTURE>> {0:M} // Not supported
      +1 <<SOURCE_CITATION>> {0:M} // Not supported
      +1 <<CHANGE_DATE>> {0:1} // Not supported
    Gedcom 5.5 has FORM and TITL directly under OBJE
     */

    val xref     = gedcomCommonParser.requireXref(node, "OBJE")
    val fileNode = node.children.find(_.name == "FILE")

    val fieldsIor = gedcomCommonParser.readChildren(
      Some(node),
      supported = Set("FILE", "TITL", "FORM"),
      handledElsewhere = Set("CHAN")
    )
    val fileIor = gedcomCommonParser.readChildren(fileNode, supported = Set("FORM", "TITL"))
    val formIor =
      gedcomCommonParser.readChildren(fileNode.flatMap(_.children.find(_.name == "FORM")), supported = Set.empty)

    val chanTimeIor = gedcomChanParser.readChanRecordBlock(node)

    val result = for {
      fields <- fieldsIor
      file   <- fileIor
      chan   <- chanTimeIor
      _      <- formIor
    } yield GedcomMediaRecordBlock(
      gedcomHashIdTable.getMediaIdFromString(jobId, xref),
      file.get("TITL").orElse(fields.get("TITL")).getOrElse(""),
      file.get("FORM").orElse(fields.get("FORM")).getOrElse(""),
      baseName(fields.getOrElse("FILE", "")),
      chan
    )

    val fileWarnings = result.right.toList.flatMap { media =>
      val path = fileNode.map(_.line).getOrElse("")
      if (media.file.isEmpty) {
        List(s"Line ${node.lineNumber}: `${node.line}` has no FILE and is not imported")
      } else if (path.contains("/") || path.contains("\\")) {
        List(s"Line ${node.lineNumber}: `$path` only the file name is kept")
      } else {
        List.empty
      }
    }

    if (fileWarnings.isEmpty) result else result.addLeft(fileWarnings)
  }

  /* A file name can only be used once per database */
  def readDuplicateWarnings(nodes: Seq[GedcomNode], jobId: String): Iterator[String] = {
    val medias = nodes
      .filter(_.name == "OBJE")
      .flatMap(node => readMediaRecordBlock(node, jobId).right.toList.map(node -> _))
      .filter { case (_, media) => media.file.nonEmpty }

    val kept = distinctFiles(medias.map { case (_, media) => media }).map(_.id).toSet

    medias.iterator.collect {
      case (node, media) if !kept.contains(media.id) =>
        s"Line ${node.lineNumber}: `${node.line}` uses the file `${media.file}` again and is not imported"
    }
  }

  def distinctFiles(medias: Seq[GedcomMediaRecordBlock]): Seq[GedcomMediaRecordBlock] =
    medias.filter(_.file.nonEmpty).distinctBy(_.file)

  def gedcomMediaRecordBlock2Sql(nodes: Seq[GedcomMediaRecordBlock], base: Int): Option[BatchSql] = {
    val sqlStatement =
      """INSERT INTO `genea_multimedia` (`media_id`, `base`, `media_title`, `media_format`, `media_file`, `media_timestamp`)
        |VALUES ({media_id} + @startMedia, {base}, {media_title}, {media_format}, {media_file}, {media_timestamp})""".stripMargin

    val parameters = nodes.map { media =>
      Seq[NamedParameter](
        "media_id"        -> media.id,
        "base"            -> base,
        "media_title"     -> media.title,
        "media_format"    -> media.format,
        "media_file"      -> media.file,
        "media_timestamp" -> media.chan.flatMap(_.toInstant)
      )
    }

    parameters.headOption.map(head => BatchSql(sqlStatement, head, parameters.drop(1)*))
  }
}
