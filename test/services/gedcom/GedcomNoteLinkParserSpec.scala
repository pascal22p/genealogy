package services.gedcom

import testUtils.BaseSpec

class GedcomNoteLinkParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomNoteLinkParser(gedcomCommonParser)

  private def parse(gedcom: String) =
    gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq

  "readNoteLinks" must {
    "return distinct pointers and ignore inline notes" in {
      val node = parse(
        """0 @I1@ INDI
          |1 NOTE @N1@
          |1 NOTE an inline note
          |1 NOTE @N2@
          |1 NOTE @N1@"""
      ).head

      gedcomCommonParser.readNoteLinks(node) mustBe Seq("N1", "N2")
      gedcomCommonParser.withoutNoteLinks(node).children.map(_.line) mustBe Seq("1 NOTE an inline note")
    }
  }

  "readWarnings" must {
    "warn about a pointer to a missing note" in {
      val nodes = parse(
        """0 @I1@ INDI
          |1 NOTE @N1@
          |1 BIRT
          |2 NOTE @N2@
          |0 @N1@ NOTE text"""
      )

      sut.readWarnings(nodes).toSeq mustBe Seq("Line 4: `2 NOTE @N2@` points to a missing note")
    }
  }

  "noteLinks2Sql" must {
    "return no statement when no link points to a known note" in {
      sut
        .noteLinks2Sql("rel_indi_notes", "indi_id", "@startIndi", Seq(0 -> "N2"), Map("N1" -> 0))
        .toSeq mustBe empty
    }

    "return one statement for links to known notes" in {
      sut
        .noteLinks2Sql("rel_indi_notes", "indi_id", "@startIndi", Seq(0 -> "N1", 0 -> "N1"), Map("N1" -> 0))
        .toSeq must have size 1
    }
  }
}
