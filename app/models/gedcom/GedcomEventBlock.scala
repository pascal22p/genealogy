package models.gedcom

import java.time.Instant

final case class GedcomEventBlock(
    tag: String,
    date: String,
    place: Option[GedcomPlaceBlock],
    sourCitations: Seq[GedcomSourCitationBlock],
    noteXrefs: Seq[String] = Seq.empty,
    chan: Option[Instant]
)
