package services.gedcom

import cats.data.Ior
import models.gedcom.GedcomNode
import models.gedcom.GedcomSourCitationBlock
import testUtils.BaseSpec

class GedcomSourCitationParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomSourCitationParser(gedcomCommonParser)

  // Level 2, as under an event. At level 0 the parser would not read `@S1@` as the xref of SOUR.
  private def parse(gedcom: String): GedcomNode =
    gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator, level = 2).toSeq.head

  private def read(gedcom: String) = sut.readSourCitationBlock(parse(gedcom))

  private val emptyCitation = GedcomSourCitationBlock("S1", "", "", "", "", "", None, "")

  "readSourCitationBlock" must {

    "return empty fields and no warning when there is only an xref" in {
      read("2 SOUR @S1@") mustBe Ior.Right(emptyCitation)
    }

    "extract every supported field" in {
      val result = read(
        """2 SOUR @S1@
          |3 PAGE p. 42
          |3 EVEN BIRT
          |4 ROLE CHIL
          |3 DATA
          |4 DATE 1 JAN 1900
          |4 TEXT Fir
          |5 CONC st part
          |5 CONT Second line
          |3 QUAY 3
          |3 _SUBM someone@@example.com"""
      )

      result mustBe Ior.Right(
        GedcomSourCitationBlock(
          "S1",
          "p. 42",
          "BIRT",
          "CHIL",
          "1 JAN 1900",
          "First part\nSecond line",
          Some(3),
          "someone@example.com"
        )
      )
    }

    "warn about unsupported tags and keep the supported ones" in {
      val result = read(
        """2 SOUR @S1@
          |3 PAGE p. 42
          |3 NOTE a note
          |3 OBJE @M1@"""
      )

      result.right mustBe Some(emptyCitation.copy(page = "p. 42"))
      val warnings = result.left.getOrElse(Seq.empty)
      warnings must have size 2
      warnings.head must include("3 NOTE a note")
      warnings(1) must include("3 OBJE @M1@")
    }

    "warn about an unsupported tag under DATA" in {
      val result = read(
        """2 SOUR @S1@
          |3 DATA
          |4 FOO bar"""
      )

      result.right mustBe Some(emptyCitation)
      result.left.getOrElse(Seq.empty).mkString must include("in DATA is not supported")
    }

    "warn about a repeated tag under DATA and keep the first value" in {
      val result = read(
        """2 SOUR @S1@
          |3 DATA
          |4 DATE 1 JAN 1900
          |4 DATE 2 FEB 1901"""
      )

      result.right mustBe Some(emptyCitation.copy(dataDate = "1 JAN 1900"))
      result.left.getOrElse(Seq.empty).mkString must include("is repeated and has been ignored")
    }

    "warn when a tag has no content" in {
      val result = read(
        """2 SOUR @S1@
          |3 PAGE"""
      )

      result.right mustBe Some(emptyCitation)
      result.left.getOrElse(Seq.empty).mkString must include("PAGE content is missing")
    }

    "fail when the xref is missing" in {
      val error = intercept[RuntimeException](read("2 SOUR some text"))
      error.getMessage must include("xref is missing")
    }

    "fail when the tag is not SOUR" in {
      val error = intercept[RuntimeException](read("2 NOTE @N1@"))
      error.getMessage must include("tag name is invalid SOUR is expected")
    }

    "fail when the tag is not SOUR and there is no xref" in {
      val error = intercept[RuntimeException](read("2 NOTE text"))
      error.getMessage must include("SOUR is expected and xref is missing")
    }
  }
}
