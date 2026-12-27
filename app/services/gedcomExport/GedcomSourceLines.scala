package services.gedcomExport

import scala.annotation.tailrec

import models.SourCitation
import models.SourRecord

/** GEDCOM 5.5.1 lines for source citations and source records. */
object GedcomSourceLines {

  // keeps each line under the 255 character limit
  private val maxValueLength = 200

  def citations(level: Int, sourCitations: List[SourCitation]): String =
    sourCitations.flatMap(citation(level, _)).mkString("\n")

  def records(sourRecords: Seq[SourRecord]): String =
    sourRecords.flatMap(record).mkString("\n")

  private def citation(level: Int, citation: SourCitation): List[String] = {
    val quay = citation.quay.filter(q => q >= 0 && q <= 3).map(q => s"${level + 1} QUAY $q").toList

    citation.record match {
      case Some(record) =>
        val even =
          if (citation.even.trim.isEmpty) Nil
          else value(level + 1, "EVEN", citation.even) ++ value(level + 2, "ROLE", citation.role)

        val data = value(level + 2, "DATE", citation.dates) ++ value(level + 2, "TEXT", citation.text)

        List(s"$level SOUR @S${record.id}@") ++
          value(level + 1, "PAGE", citation.page) ++
          even ++
          (if (data.isEmpty) Nil else s"${level + 1} DATA" :: data) ++
          quay

      // a citation without a source record uses the inline description form
      case None =>
        val description = Option(citation.page).filter(_.trim.nonEmpty).getOrElse("Unknown source")

        value(level, "SOUR", description) ++ value(level + 1, "TEXT", citation.text) ++ quay
    }
  }

  private def record(record: SourRecord): List[String] = {
    val agency = value(2, "AGNC", record.agnc)

    List(s"0 @S${record.id}@ SOUR") ++
      (if (agency.isEmpty) Nil else "1 DATA" :: agency) ++
      value(1, "AUTH", record.auth) ++
      value(1, "TITL", record.title) ++
      value(1, "ABBR", record.abbr) ++
      value(1, "PUBL", record.publ) ++
      value(1, "RIN", record.rin)
  }

  /** New lines become CONT and long lines are split with CONC. Returns nothing for a blank value. */
  private def value(level: Int, tag: String, text: String): List[String] =
    if (text.trim.isEmpty) Nil
    else {
      text.trim.linesIterator.toList.zipWithIndex.flatMap {
        case (line, lineIndex) =>
          split(line.trim).zipWithIndex.map {
            case (chunk, chunkIndex) =>
              val (lineLevel, lineTag) =
                if (chunkIndex > 0) (level + 1, "CONC")
                else if (lineIndex > 0) (level + 1, "CONT")
                else (level, tag)

              s"$lineLevel $lineTag ${chunk.replace("@", "@@")}".trim
          }
      }
    }

  // never cut next to a space: the controller trims lines, so the space would be lost
  private def split(line: String): List[String] = {
    @tailrec
    def loop(rest: String, acc: List[String]): List[String] =
      if (rest.length <= maxValueLength) (rest :: acc).reverse
      else {
        val cut = (maxValueLength to 1 by -1)
          .find(i => !rest(i - 1).isWhitespace && !rest(i).isWhitespace && !rest(i - 1).isHighSurrogate)
          .getOrElse(maxValueLength)

        loop(rest.substring(cut), rest.substring(0, cut) :: acc)
      }

    loop(line, Nil)
  }
}
