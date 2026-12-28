package models.gedcom

final case class GedcomEventBlock(
    tag: String,
    date: String,
    place: Option[GedcomPlaceBlock],
    sourCitations: Seq[GedcomSourCitationBlock]
)
