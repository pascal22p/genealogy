package models.gedcom

final case class GedcomMediaRecordBlock(
    id: Int,
    title: String,
    format: String,
    file: String,
    chan: Option[GedcomChanBlock]
)
