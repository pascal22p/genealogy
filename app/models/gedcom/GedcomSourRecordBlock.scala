package models.gedcom

final case class GedcomSourRecordBlock(
    id: Int,
    dataEven: String,     // Not used
    dataEvenDate: String, // Not used
    dataEvenPlac: String, // Not used
    dataAgnc: String,
    auth: String,
    title: String,
    abbr: String,
    publ: String,
    text: String,
    repo: Option[Int],
    refn: String,
    rin: String,
    noteXrefs: Seq[String] = Seq.empty
)
