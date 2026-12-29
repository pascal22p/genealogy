package services.gedcom

import javax.inject.Inject

import cats.data.Ior
import com.google.inject.Singleton
import models.gedcom.GedcomNode
import models.gedcom.GedcomSourCitationBlock

@Singleton
class GedcomSourCitationParser @Inject() (
    gedcomCommonParser: GedcomCommonParser
) {

  def readSourCitationBlock(node: GedcomNode): Ior[Seq[String], GedcomSourCitationBlock] = {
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

    /*
    `sour_citations_page` varchar(248) NOT NULL DEFAULT '',
                                        `sour_citations_even` varchar(15) NOT NULL DEFAULT '',
                                        `sour_citations_even_role` varchar(15) NOT NULL DEFAULT '',
                                        `sour_citations_data_dates` varchar(90) NOT NULL DEFAULT '',
                                        `sour_citations_data_text` mediumtext NOT NULL,
                                        `sour_citations_quay` tinyint(1) unsigned DEFAULT NULL,
                                        `sour_citations_subm` varchar(255) NOT NULL DEFAULT '',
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

    val pageIor: Ior[List[String], Map[String, String]] =
      node.children.find(_.name == "PAGE").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val evenIor: Ior[List[String], Map[String, String]] =
      node.children.find(_.name == "EVEN").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val evenRoleIor                                     = gedcomCommonParser.readChildren(node.children.find(_.name == "EVEN"), Set("ROLE"))
    val dataIor                                         = gedcomCommonParser.readChildren(node.children.find(_.name == "DATA"), Set("DATE", "TEXT"))
    val quayIor: Ior[List[String], Map[String, String]] =
      node.children.find(_.name == "QUAY").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)
    val submIor: Ior[List[String], Map[String, String]] =
      node.children.find(_.name == "_SUBM").fold(Ior.Right(Map.empty))(gedcomCommonParser.readTagContent)

    val allTags = Seq("PAGE", "EVEN", "DATA", "QUAY", "_SUBM")

    val ignoredContent: Ior[Seq[String], Map[String, String]] = node.children
      .filterNot(node => allTags.contains(node.name))
      .map { node =>
        Ior.Left(Seq(s"Line ${node.lineNumber}: `${node.line}` in source record is not supported"))
      }
      .foldLeft(Ior.Right(Map.empty): Ior[Seq[String], Map[String, String]]) {
        case (result, element) =>
          result.combine(element)
      }

    for {
      page     <- pageIor
      even     <- evenIor
      evenRole <- evenRoleIor
      data     <- dataIor
      quay     <- quayIor
      subm     <- submIor
      _        <- ignoredContent
    } yield {
      GedcomSourCitationBlock(
        xref,
        page.getOrElse("PAGE", ""),
        even.getOrElse("EVEN", ""),
        evenRole.getOrElse("ROLE", ""),
        data.getOrElse("DATE", ""),
        data.getOrElse("TEXT", ""),
        quay.get("QUAY").map(_.toInt),
        subm.getOrElse("_SUBM", "")
      )
    }
  }
}
