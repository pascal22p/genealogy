package models.gedcom

import java.time.Instant

import models.ResnType.ResnType

final case class GedcomIndiBlock(
    nameStructure: GedcomPersonalNameStructure,
    resn: Option[ResnType],
    sex: String,
    id: Int,
    chan: Option[Instant],
    events: List[GedcomEventBlock],
    famcLinks: Set[Int],
    famsLinks: Set[Int],
    noteXrefs: Seq[String],
    sourCitations: Seq[GedcomSourCitationBlock]
)
