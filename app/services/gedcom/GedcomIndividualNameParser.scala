package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import cats.data.Ior
import models.gedcom.GedcomNode
import models.gedcom.GedcomPersonalNameStructure

@Singleton
class GedcomIndividualNameParser @Inject() (
    gedcomCommonParser: GedcomCommonParser
) {

  def readNameBlock(parentNode: GedcomNode): Ior[Seq[String], GedcomPersonalNameStructure] = {
    /*
    n NAME <NAME_PERSONAL> {1:1} p.54 //only one supported
      +1 TYPE <NAME_TYPE> {0:1} p.56
      +1 <<PERSONAL_NAME_PIECES>> {0:1} p.37
      +1 FONE <NAME_PHONETIC_VARIATION> {0:M} p.55
      +2 TYPE <PHONETIC_TYPE> {1:1} p.57
      +2 <<PERSONAL_NAME_PIECES>> {0:1} p.37
      +1 ROMN <NAME_ROMANIZED_VARIATION> {0:M} p.56
      +2 TYPE <ROMANIZED_TYPE> {1:1} p.61 // Not supported
      +2 <<PERSONAL_NAME_PIECES>> {0:1} p.37 // Not supported
     */

    parentNode.children.toList.filter(_.name == "NAME") match {
      case Nil =>
        Ior.Both(
          Seq(s"Line ${parentNode.lineNumber}: no NAME tag in block"),
          GedcomPersonalNameStructure("", "", "", "", "", "", "")
        )

      case first :: others =>
        val name     = readPersonalNameStructure(first)
        val warnings = others.map { n =>
          s"Line ${n.lineNumber}: `${n.line}` in INDI is repeated and has been ignored"
        }

        if (warnings.isEmpty) name
        else Ior.Both(warnings: Seq[String], ()).flatMap(_ => name)
    }
  }

  def readPersonalNameStructure(
      node: GedcomNode
  ): Ior[Seq[String], GedcomPersonalNameStructure] = {

    if (node.name != "NAME") {
      Ior.Left(List(s"Node `$node` is not a name structure"))
    } else {
      val nameIor: Ior[List[String], Map[String, String]] = gedcomCommonParser.readTagContent(node)

      val fieldsIor = gedcomCommonParser.readChildren(
        Some(node),
        supported = Set("NPFX", "GIVN", "NICK", "SPFX", "NSFX", "SURN"),
        handledElsewhere = Set("CONC", "CONT")
      )

      for {
        name   <- nameIor
        fields <- fieldsIor
      } yield {
        GedcomPersonalNameStructure(
          name.getOrElse("NAME", ""),
          fields.getOrElse("NPFX", ""),
          fields.getOrElse("GIVN", ""),
          fields.getOrElse("NICK", ""),
          fields.getOrElse("SPFX", ""),
          fields.getOrElse("NSFX", ""),
          fields.getOrElse("SURN", ""),
        )
      }
    }
  }

}
