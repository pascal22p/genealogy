package models.gedcom

final case class GedcomRepoRecordBlock(
    id: Int,
    name: String,
    rin: String,
    address: Option[GedcomAddressBlock],
    noteXrefs: Seq[String] = Seq.empty
)
