package services.gedcom

import testUtils.BaseSpec

class GedcomSourRecordParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomSourRecordParser(gedcomCommonParser, new GedcomHashIdTable)

  private def read(gedcom: String) = {
    val node = gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq.head
    sut.readSourRecordBlock(node, "jobId")
  }

  private def warnings(gedcom: String): Seq[String] = read(gedcom).left.getOrElse(Seq.empty)

  "readSourRecordBlock" must {

    "fail when the xref is missing" in {
      val error = intercept[RuntimeException](read("0 SOUR"))
      error.getMessage must include("xref is missing")
    }

    "fail when the tag is not SOUR" in {
      val error = intercept[RuntimeException](read("0 @N1@ NOTE"))
      error.getMessage must include("tag name is invalid SOUR is expected")
    }

    "fail when the tag is not SOUR and there is no xref" in {
      val error = intercept[RuntimeException](read("0 NOTE"))
      error.getMessage must include("SOUR is expected and xref is missing")
    }

    "warn about unsupported tags and keep the supported ones" in {
      val gedcom =
        """0 @S1@ SOUR
          |1 TITL A title
          |1 _UNKNOWN x
          |1 NOTE a note"""

      read(gedcom).right.map(_.title) mustBe Some("A title")

      val result = warnings(gedcom)
      result must have size 2
      warnings(gedcom) mustBe Seq(
        "Line 3: `1 _UNKNOWN x` in SOUR is not supported",
        "Line 4: `1 NOTE a note` in SOUR is not supported"
      )
    }

    "warn about unsupported tags under DATA and keep AGNC" in {
      val gedcom =
        """0 @S1@ SOUR
          |1 DATA
          |2 EVEN BIRT
          |2 AGNC An agency"""

      read(gedcom).right.map(_.dataAgnc) mustBe Some("An agency")

      val result = warnings(gedcom)
      result must have size 1
      result.head must include("2 EVEN BIRT")
      result.head must include("in DATA is not supported")
    }

    "not warn about DATA when it only holds AGNC" in {
      val gedcom =
        """0 @S1@ SOUR
          |1 DATA
          |2 AGNC An agency"""

      read(gedcom).right.map(_.dataAgnc) mustBe Some("An agency")
      warnings(gedcom) mustBe empty
    }

    "warn about a repeated tag and keep the first value" in {
      val gedcom =
        """0 @S1@ SOUR
          |1 TITL First
          |1 TITL Second"""

      read(gedcom).right.map(_.title) mustBe Some("First")
      warnings(gedcom) mustBe Seq("Line 3: `1 TITL Second` in SOUR is repeated and has been ignored")
    }

    "warn when a supported tag has no content" in {
      val result = warnings(
        """0 @S1@ SOUR
          |1 TITL"""
      )

      result.mkString must include("TITL content is missing")
    }
  }
}
