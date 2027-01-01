package services.gedcom

import javax.inject.Inject
import javax.inject.Singleton

import cats.data.Ior
import cats.implicits.toTraverseOps
import models.gedcom.GedcomChanBlock
import models.gedcom.GedcomNode

@Singleton
class GedcomChanParser @Inject() (
    gedcomCommonParser: GedcomCommonParser
) {

  def readChanRecordBlock(node: GedcomNode): Ior[Seq[String], Option[GedcomChanBlock]] = {
    /*
    nCHANGE_DATE:=
      n CHAN {1:1}
      +1 DATE <CHANGE_DATE> {1:1} p.44
      +2 TIME <TIME_VALUE> {0:1} p.63
      +1 <<NOTE_STRUCTURE>> {0:M} p.37 // Not supported
     */

    node.children.find(_.name == "CHAN").traverse { childNode =>
      val dateIor = gedcomCommonParser.readChildren(
        Some(childNode),
        supported = Set("DATE")
      )

      val timeIor = node.children.find(_.name == "CHAN").fold(Ior.Right(Map.empty)) { nodeChild =>
        nodeChild.children
          .find(_.name == "DATE")
          .fold(Ior.Right(Map.empty))(childNode =>
            gedcomCommonParser.readChildren(
              Some(childNode),
              supported = Set("TIME")
            )
          )
      }

      for {
        date <- dateIor
        time <- timeIor
      } yield {
        GedcomChanBlock(date.get("DATE"), time.get("TIME"))
      }
    }
  }
}
