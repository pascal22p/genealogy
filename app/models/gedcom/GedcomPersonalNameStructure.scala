package models.gedcom

final case class GedcomPersonalNameStructure(
    name: String,
    npfx: String,
    givn: String,
    nick: String,
    spfx: String,
    nsfx: String,
    surn: String
)
