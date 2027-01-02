package models.gedcom

final case class GedcomSourCitationBlock(
    id: String,
    page: String,
    even: String,
    evenRole: String,
    dataDate: String,
    dataText: String,
    quay: Option[Int],
    subm: String,
    noteXrefs: Seq[String],
    medias: Seq[GedcomMediaRecordBlock]
)
