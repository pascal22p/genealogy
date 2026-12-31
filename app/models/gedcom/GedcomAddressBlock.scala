package models.gedcom

final case class GedcomAddressBlock(
    id: Int,
    address: String = "",
    city: String = "",
    state: String = "",
    postcode: String = "",
    country: String = "",
    phones: Seq[String] = Seq.empty,
    emails: Seq[String] = Seq.empty,
    faxes: Seq[String] = Seq.empty,
    websites: Seq[String] = Seq.empty
)
