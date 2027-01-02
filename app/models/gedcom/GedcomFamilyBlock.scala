package models.gedcom

import java.time.Instant

import models.ResnType.ResnType

final case class GedcomFamilyBlock(
    id: Int,
    wife: Option[Int],
    husb: Option[Int],
    children: Set[Int],
    events: Seq[GedcomEventBlock],
    resn: Option[ResnType],
    sourCitations: Seq[GedcomSourCitationBlock],
    noteXrefs: Seq[String],
    chan: Option[Instant],

)
