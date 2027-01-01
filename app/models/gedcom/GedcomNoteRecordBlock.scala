package models.gedcom

import java.time.Instant

final case class GedcomNoteRecordBlock(id: Int, text: String, chan: Option[Instant])
