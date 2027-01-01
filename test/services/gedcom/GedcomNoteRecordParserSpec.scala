package services.gedcom

import java.time.Instant

import testUtils.BaseSpec

class GedcomNoteRecordParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val gedcomChanParser   = new GedcomChanParser(gedcomCommonParser)
  val sut                = new GedcomNoteRecordParser(gedcomCommonParser, gedcomChanParser, new GedcomHashIdTable)

  private def read(gedcom: String) =
    sut.readNoteRecordBlock(
      gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq.head,
      "jobId"
    )

  "readNoteRecordBlock" must {
    "read text on the record line with CONC and CONT" in {
      val result = read(
        """0 @N1@ NOTE First line, 
          |1 CONC same line
          |1 CONT second line
          |1 CONT
          |1 CONT fourth line
          |1 CHAN
          |2 DATE 23 MAR 2013
          |3 TIME 23:00:13"""
      )

      result.right.map(_.text) mustBe Some("First line, same line\nsecond line\n\nfourth line")
      result.right.flatMap(_.chan) mustBe Some(Instant.parse("2013-03-23T23:00:13Z"))
      result.left.getOrElse(Seq.empty) mustBe empty
    }

    "read a note starting on a CONT line" in {
      val result = read(
        """0 @N1@ NOTE
          |1 CONT text"""
      )

      result.right.map(_.text) mustBe Some("\ntext")
    }

    "warn about an unsupported tag" in {
      val result = read(
        """0 @N1@ NOTE text
          |1 RIN 1"""
      )

      result.left.getOrElse(Seq.empty) mustBe Seq("Line 2: `1 RIN 1` in NOTE is not supported")
    }

    "warn when the note is empty" in {
      val result = read("0 @N1@ NOTE")

      result.left.getOrElse(Seq.empty) mustBe Seq("Line 1: `0 @N1@ NOTE`. NOTE content is missing")
    }

    "fail when the xref is missing" in {
      val error = intercept[RuntimeException](read("0 NOTE text"))

      error.getMessage mustBe "line 1: `0 NOTE text` xref is missing"
    }
  }
}
