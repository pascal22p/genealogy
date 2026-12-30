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

    val xref = gedcomCommonParser.requireXref(node, "SOUR")

    val fieldsIor = gedcomCommonParser.readChildren(
      Some(gedcomCommonParser.withoutNoteLinks(node)),
      supported = Set("PAGE", "QUAY", "_SUBM", "EVEN"),
      handledElsewhere = Set("DATA")
    )

    val fieldsEvenIor = gedcomCommonParser.readChildren(
      node.children.find(_.name == "EVEN"),
      supported = Set("ROLE")
    )

    val fieldsDataIor = gedcomCommonParser.readChildren(
      node.children.find(_.name == "DATA"),
      supported = Set("DATE", "TEXT")
    )

    for {
      fields     <- fieldsIor
      fieldsEven <- fieldsEvenIor
      fieldsData <- fieldsDataIor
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
        gedcomCommonParser.readNoteLinks(node)
      )
    }
  }
}
