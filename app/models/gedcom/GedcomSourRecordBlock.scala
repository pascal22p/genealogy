package models.gedcom

final case class GedcomSourRecordBlock(
    id: Int,
    dataEven: String,
    dataEvenDate: String,
    dataEvenPlac: String,
    dataAgnc: String,
    auth: String,
    title: String,
    abbr: String,
    publ: String,
    text: String,
    repo: Option[Int],
    refn: String,
    rin: String
)
