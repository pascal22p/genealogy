package models.gedcom

import models.ResnType.ResnType

final case class GedcomIndiBlock(
    nameStructure: GedcomPersonalNameStructure,
    resn: Option[ResnType],
    sex: String,
    id: Int,
    events: List[GedcomEventBlock],
    famcLinks: Set[Int],
    famsLinks: Set[Int],
    noteXrefs: Seq[String] = Seq.empty
)
