package models.gedcom

final case class GedcomEventBlock(
    tag: String,
    date: String,
    place: Option[GedcomPlaceBlock],
    sourCitations: Seq[GedcomSourCitationBlock],
    noteXrefs: Seq[String] = Seq.empty
)
