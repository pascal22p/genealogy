package services.gedcomExport

import testUtils.BaseSpec

class GedcomSourceLinesSpec extends BaseSpec {

  private def textChunks(text: String): List[String] =
    GedcomSourceLines
      .citations(1, List(fakeSourCitation(1)(text = text)))
      .linesIterator
      .filter(line => line.startsWith("3 TEXT ") || line.startsWith("4 CONC "))
      .map(_.split(" ", 3)(2))
      .toList

  "GedcomSourceLines.citations" should {

    "return nothing for an empty list" in {
      GedcomSourceLines.citations(1, Nil) mustBe ""
    }

    "skip empty fields, including ROLE without EVEN" in {
      val citation = fakeSourCitation(1)(page = "", even = "", dates = "", text = "  ", quay = None)

      GedcomSourceLines.citations(1, List(citation)) mustBe "1 SOUR @S1@"
    }

    "keep QUAY only between 0 and 3" in {
      def output(quay: Int) = GedcomSourceLines.citations(1, List(fakeSourCitation(1)(quay = Some(quay))))

      output(0) must include("2 QUAY 0")
      output(3) must include("2 QUAY 3")
      (output(-1) must not).include("QUAY")
      (output(4) must not).include("QUAY")
    }

    "write a citation without a record inline" in {
      GedcomSourceLines.citations(1, List(fakeSourCitation(1)(record = None))) mustBe
        """1 SOUR page
          |2 TEXT text
          |2 QUAY 3""".stripMargin
    }

    "use a default description for an inline citation without a page" in {
      val citation = fakeSourCitation(1)(record = None, page = " ", text = "", quay = None)

      GedcomSourceLines.citations(1, List(citation)) mustBe "1 SOUR Unknown source"
    }

    "write new lines as CONT, keeping blank lines" in {
      GedcomSourceLines.citations(1, List(fakeSourCitation(1)(text = "one\r\ntwo\n\nfour"))) must include(
        """3 TEXT one
          |4 CONT two
          |4 CONT
          |4 CONT four""".stripMargin
      )
    }

    "escape @" in {
      textChunks("a@b") mustBe List("a@@b")
    }

    "not split a value of 200 characters" in {
      textChunks("a" * 200) mustBe List("a" * 200)
    }

    "split a value of 201 characters" in {
      textChunks("a" * 201) mustBe List("a" * 200, "a")
    }

    "not split next to a space" in {
      textChunks("a" * 199 + " " + "b" * 10) mustBe List("a" * 198, "a " + "b" * 10)
    }
  }

  "GedcomSourceLines.records" should {

    "write all the fields of a record" in {
      GedcomSourceLines.records(Seq(fakeSourRecord(1)())) mustBe
        """0 @S1@ SOUR
          |1 DATA
          |2 AGNC agnc
          |1 AUTH auth
          |1 TITL title
          |1 ABBR abbr
          |1 PUBL publ
          |1 RIN rin""".stripMargin
    }

    "skip empty fields" in {
      val record = fakeSourRecord(1)(auth = "", title = "", abbr = "", publ = "", agnc = "", rin = "")

      GedcomSourceLines.records(Seq(record)) mustBe "0 @S1@ SOUR"
    }
  }
}
