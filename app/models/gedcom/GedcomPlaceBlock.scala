package models.gedcom

final case class GedcomPlaceBlock(
    id: Int,
    placeLine: String,
    placeDivisions: Map[PlaceSubdivisionMapping, String],
    insee: Option[Int],
    latitude: Option[Double],
    longitude: Option[Double],
    noteXrefs: Seq[String] = Seq.empty
)
