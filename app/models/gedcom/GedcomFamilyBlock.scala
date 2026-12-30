package models.gedcom

import models.ResnType.ResnType

final case class GedcomFamilyBlock(
    id: Int,
    wife: Option[Int],
    husb: Option[Int],
    children: Set[Int],
    events: Seq[GedcomEventBlock],
    resn: Option[ResnType],
    noteXrefs: Seq[String] = Seq.empty
)
