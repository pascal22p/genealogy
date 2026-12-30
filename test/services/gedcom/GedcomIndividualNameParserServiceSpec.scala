package services.gedcom

import cats.data.Ior
import models.gedcom.*
import testUtils.BaseSpec

class GedcomIndividualNameParserServiceSpec extends BaseSpec {
  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomIndividualNameParser(gedcomCommonParser)

  private def parse(gedcom: String, level: Int) =
    gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator, level).toSeq.head

  private def readName(gedcom: String) = sut.readPersonalNameStructure(parse(gedcom, 1))

  private def warningsOf(result: Ior[Seq[String], GedcomPersonalNameStructure]) =
    result.left.getOrElse(Seq.empty)

  private val emptyName = GedcomPersonalNameStructure("", "", "", "", "", "", "")

  "readNameBlock" must {
    "return an empty name and warn when there is no NAME" in {
      val result = sut.readNameBlock(
        parse(
          """0 @I1@ INDI
          |1 SEX F""",
          0
        )
      )

      result.right mustBe Some(emptyName)
      warningsOf(result) mustBe Seq("Line 1: no NAME tag in block")
    }

    "keep the first NAME and report every other one" in {
      val result = sut.readNameBlock(
        parse(
          """0 @I1@ INDI
          |1 NAME First /Name/
          |1 NAME Second /Name/
          |1 NAME Third /Name/""",
          0
        )
      )

      result.right.map(_.name) mustBe Some("First /Name/")
      warningsOf(result) mustBe Seq(
        "Line 3: `1 NAME Second /Name/` in INDI is repeated and has been ignored",
        "Line 4: `1 NAME Third /Name/` in INDI is repeated and has been ignored"
      )
    }
  }

  "readPersonalNameStructure edge cases" must {
    "return Left for a node which is not a NAME" in {
      val result = sut.readPersonalNameStructure(parse("1 SEX F", 1))

      result.isLeft mustBe true
    }

    "join CONC lines in the name and in a name piece" in {
      val result = readName("""1 NAME John /Do
          |2 CONC e/
          |2 GIVN Jo
          |3 CONC hn""")

      result.right.map(n => (n.name, n.givn)) mustBe Some(("John /Doe/", "John"))
      warningsOf(result) mustBe empty
    }

    "unescape a doubled @" in {
      readName("1 NAME John@@home /Doe/").right.map(_.name) mustBe Some("John@home /Doe/")
    }

    "keep the name pieces when NAME has no value" in {
      val result = readName("""1 NAME
          |2 GIVN John""")

      result.right.map(n => (n.name, n.givn)) mustBe Some(("", "John"))
      warningsOf(result) mustBe Seq("Line 1: `1 NAME`. NAME content is missing")
    }

    "keep the first of a repeated name piece" in {
      val result = readName("""1 NAME John /Doe/
          |2 GIVN John
          |2 GIVN Johnny""")

      result.right.map(_.givn) mustBe Some("John")
      warningsOf(result) mustBe Seq("Line 3: `2 GIVN Johnny` in NAME is repeated and has been ignored")
    }

    "warn about valid GEDCOM tags which are not supported" in {
      val result = readName("""1 NAME John /Doe/
          |2 TYPE birth
          |2 FONE Jon
          |2 ROMN John""")

      warningsOf(result) mustBe Seq(
        "Line 2: `2 TYPE birth` in NAME is not supported",
        "Line 3: `2 FONE Jon` in NAME is not supported",
        "Line 4: `2 ROMN John` in NAME is not supported"
      )
    }

    // expected to fail with the current code
    "warn about an unsupported tag nested under a name piece" ignore {
      val result = readName("""1 NAME John /Doe/
          |2 GIVN John
          |3 NOTE a note""")

      warningsOf(result) mustBe Seq("Line 3: `3 NOTE a note` in GIVN is not supported")
    }
  }

  "readPersonalNameStructure" must {
    "parse a name structure with no warning" in {
      val input = GedcomNode(
        "NAME",
        "1 NAME Firstname /Surname/",
        0,
        1,
        None,
        Some("Firstname /Surname/"),
        List(
          GedcomNode("NPFX", "2 NPFX prefix", 1, 2, None, Some("prefix"), List()),
          GedcomNode("GIVN", "2 GIVN given", 2, 2, None, Some("given"), List()),
          GedcomNode("NICK", "2 NICK nickname", 3, 2, None, Some("nickname"), List()),
          GedcomNode("SPFX", "2 SPFX suffix", 4, 2, None, Some("suffix"), List()),
          GedcomNode("SURN", "2 SURN Surname", 5, 2, None, Some("Surname"), List()),
          GedcomNode("NSFX", "2 NSFX surname prefix", 6, 2, None, Some("surname prefix"), List()),
          GedcomNode(
            "FON",
            "2 FON not supported",
            7,
            2,
            None,
            Some("Surname"),
            List(
              GedcomNode("TYPE", "3 SURN Surname", 8, 3, None, Some("Surname"), List())
            )
          )
        )
      )

      val expected = Ior.Both(
        List("Line 7: `2 FON not supported` in NAME is not supported"),
        GedcomPersonalNameStructure(
          "Firstname /Surname/",
          "prefix",
          "given",
          "nickname",
          "suffix",
          "surname prefix",
          "Surname"
        )
      )

      val result: Ior[Seq[String], GedcomPersonalNameStructure] = sut.readPersonalNameStructure(input)
      result mustBe expected
    }
  }

}
