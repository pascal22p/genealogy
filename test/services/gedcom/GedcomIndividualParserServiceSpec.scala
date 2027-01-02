package services.gedcom

import java.time.Instant

import scala.concurrent.ExecutionContext
import scala.concurrent.ExecutionContext.global

import cats.data.Ior
import models.gedcom.GedcomEventBlock
import models.gedcom.GedcomIndiBlock
import models.gedcom.GedcomNode
import models.gedcom.GedcomPersonalNameStructure
import models.gedcom.GedcomPlaceBlock
import models.gedcom.GedcomSourCitationBlock
import repositories.JourneyCacheRepository
import testUtils.BaseSpec

class GedcomIndividualParserServiceSpec extends BaseSpec {
  given ExecutionContext = global

  val mockJourneyCacheRepository: JourneyCacheRepository = mock[JourneyCacheRepository]
  val gedcomCommonParser                                 = new GedcomCommonParser
  val gedcomChanParser                                   = new GedcomChanParser(gedcomCommonParser)
  val gedcomHashIdTable                                  = new GedcomHashIdTable
  val gedcomMediaRecordParser                            = new GedcomMediaRecordParser(gedcomCommonParser, gedcomChanParser, gedcomHashIdTable)
  val gedcomSourCitationParser                           =
    new GedcomSourCitationParser(gedcomCommonParser, gedcomHashIdTable, gedcomMediaRecordParser)
  val gedcomIndividualNameParser           = new GedcomIndividualNameParser(gedcomCommonParser)
  val gedcomPlaceParser: GedcomPlaceParser =
    new GedcomPlaceParser(gedcomCommonParser, gedcomHashIdTable, mockJourneyCacheRepository)
  val gedcomEventParser = new GedcomEventParser(
    gedcomSourCitationParser,
    gedcomHashIdTable,
    gedcomPlaceParser,
    gedcomCommonParser,
    gedcomChanParser,
    new GedcomNoteLinkParser(gedcomCommonParser)
  )
  val sut = new GedcomIndividualParser(
    gedcomCommonParser,
    gedcomHashIdTable,
    gedcomEventParser,
    gedcomChanParser,
    gedcomIndividualNameParser,
    gedcomSourCitationParser
  )

  "readIndiBlock" must {
    def read(gedcom: String) =
      sut.readIndiBlock(gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq.head, "readHelperJobId")

    "join a NAME split with CONC without warning" in {
      val result = read(
        """0 @I1@ INDI
          |1 NAME Caroline /Ba
          |2 CONC den/"""
      )

      result.right.map(_.nameStructure.name) mustBe Some("Caroline /Baden/")
      result.left.getOrElse(Seq.empty) mustBe empty
    }

    "warn about a repeated tag and keep the first value" in {
      val result = read(
        """0 @I1@ INDI
          |1 NAME Caroline /Baden/
          |1 SEX F
          |1 SEX M"""
      )

      result.right.map(_.sex) mustBe Some("F")
      result.left.getOrElse(Seq.empty) mustBe Seq("Line 4: `1 SEX M` in INDI is repeated and has been ignored")
    }

    "warn about an unsupported tag" in {
      val result = read(
        """0 @I1@ INDI
          |1 NAME Caroline /Baden/
          |1 OCCU Duchess
          |1 FOO bar"""
      )

      result.left.getOrElse(Seq.empty).mkString must include("`1 FOO bar` in INDI is not supported")
    }

    "parse a source citation on an individual event" in {
      val gedcom =
        """0 @I1@ INDI
          |1 NAME John /Doe/
          |1 BIRT
          |2 DATE 13 JUL 1776
          |2 SOUR @S1@
          |3 PAGE p. 42
          |3 QUAY 3""".stripMargin

      val input  = gedcomCommonParser.getListNodes(gedcom.linesIterator).toSeq.head
      val result = sut.readIndiBlock(input, "citationJob")

      result.right.map(_.events.flatMap(_.sourCitations)) mustBe Some(
        List(GedcomSourCitationBlock("S1", "p. 42", "", "", "", "", Some(3), "", Seq.empty, Seq.empty))
      )
    }

    "parse a INDI structure with no warning" in {
      /*
      """0 @I626@ INDI
           |1 NAME Caroline of_Baden //
           |2 GIVN given
           |2 NICK nickname
           |1 SEX F
           |1 BIRT
           |2 DATE 13 JUL 1776
           |2 PLAC Karlsruhe
           |1 DEAT
           |2 DATE 13 NOV 1841
           |2 PLAC Munich,Germany
           |1 BURI
           |1 FAMS @F232@
           |1 FAMC @F226@
           |""".stripMargin
       */

      val input = GedcomNode(
        "INDI",
        "0 @I626@ INDI",
        0,
        0,
        Some("I626"),
        None,
        List(
          fakeChanNode(),
          GedcomNode(
            "NAME",
            "1 NAME Caroline of_Baden //",
            1,
            1,
            None,
            Some("Caroline of_Baden //"),
            List(
              GedcomNode("GIVN", "2 GIVN given", 2, 2, None, Some("given"), List()),
              GedcomNode("NICK", "2 NICK nickname", 3, 2, None, Some("nickname"), List()),
            )
          ),
          GedcomNode("SEX", "1 SEX F", 2, 1, None, Some("F"), List()),
          GedcomNode(
            "BIRT",
            "1 BIRT",
            3,
            1,
            None,
            None,
            List(
              GedcomNode(
                "DATE",
                "2 DATE 13 JUL 1776",
                3,
                2,
                None,
                Some("13 JUL 1776"),
                List()
              ),
              GedcomNode("PLAC", "2 PLAC Karlsruhe", 4, 2, None, Some("Karlsruhe"), List()),
              GedcomNode(
                "SOUR",
                "3 SOUR @S1@",
                4,
                3,
                Some("S1"),
                None,
                List(
                  GedcomNode("PAGE", "4 PAGE Page", 5, 4, None, Some("Page"), List()),
                  GedcomNode(
                    "EVEN",
                    "4 EVEN Even",
                    6,
                    4,
                    None,
                    Some("Even"),
                    List(GedcomNode("ROLE", "5 ROLE Role", 7, 5, None, Some("Role"), List()))
                  ),
                  GedcomNode(
                    "DATA",
                    "4 DATA",
                    7,
                    4,
                    None,
                    None,
                    List(
                      GedcomNode("DATE", "5 DATE 13 JUL 1776", 8, 5, None, Some("13 JUL 1776"), List()),
                      GedcomNode(
                        "TEXT",
                        "5 TEXT Some text",
                        9,
                        5,
                        None,
                        Some("Some text"),
                        List(
                          GedcomNode(
                            "CONT",
                            "6 CONT More text on new line",
                            10,
                            6,
                            None,
                            Some("More text on new line"),
                            List()
                          )
                        )
                      )
                    )
                  ),
                  GedcomNode("QUAY", "Page", 11, 5, None, Some("3"), List())
                )
              )
            )
          ),
          GedcomNode(
            "DEAT",
            "1 DEAT",
            6,
            1,
            None,
            None,
            List(
              GedcomNode("DATE", "2 DATE 13 NOV 1841", 6, 2, None, Some("13 NOV 1841"), List()),
              GedcomNode("PLAC", "2 PLAC Munich,Germany", 7, 2, None, Some("Munich,Germany"), List())
            )
          ),
          GedcomNode(
            "BURI",
            "1 BURI",
            9,
            1,
            None,
            None,
            List()
          ),
          GedcomNode("FAMS", "1 FAMS @F232@", 11, 1, Some("F232"), None, List()),
          GedcomNode("FAMC", "1 FAMC @F226@", 12, 1, Some("F226"), None, List())
        )
      )

      val expected = Ior.Both(
        List(),
        GedcomIndiBlock(
          GedcomPersonalNameStructure("Caroline of_Baden //", "", "given", "nickname", "", "", ""),
          None,
          "F",
          0,
          Some(Instant.parse("2026-03-12T12:13:14Z")),
          List(
            GedcomEventBlock(
              "BIRT",
              "13 JUL 1776",
              Some(GedcomPlaceBlock(id = 0, placeLine = "Karlsruhe", Map.empty, None, None, None)),
              List(
                GedcomSourCitationBlock(
                  "S1",
                  "Page",
                  "Even",
                  "Role",
                  "13 JUL 1776",
                  "Some text\nMore text on new line",
                  Some(3),
                  "",
                  Seq.empty,
                  Seq.empty
                )
              ),
              Seq.empty,
              None
            ),
            GedcomEventBlock(
              "DEAT",
              "13 NOV 1841",
              Some(GedcomPlaceBlock(id = 1, placeLine = "Munich,Germany", Map.empty, None, None, None)),
              Seq.empty,
              Seq.empty,
              None
            ),
            GedcomEventBlock(
              "BURI",
              "",
              None,
              Seq.empty,
              Seq.empty,
              None
            )
          ),
          Set(1),
          Set(0),
          Seq.empty,
          Seq.empty
        )
      )

      val result = sut.readIndiBlock(input, "jobId")
      result mustBe expected
    }

    "fail when the xref is missing" in {
      val error = intercept[RuntimeException](read("0 INDI"))
      error.getMessage mustBe "line 1: `0 INDI` xref is missing"
    }

    "fail when the tag is not FAM" in {
      val error = intercept[RuntimeException](read("0 @N1@ NOTE"))
      error.getMessage mustBe "line 1: `0 @N1@ NOTE` tag name is invalid INDI is expected"
    }

    "fail when the tag is not FAM and there is no xref" in {
      val error = intercept[RuntimeException](read("0 NOTE"))
      error.getMessage mustBe "line 1: `0 NOTE` tag name is invalid INDI is expected and xref is missing"
    }
  }

  "readIndiBlock without a NAME" must {
    "keep the individual with an empty name and warn" in {
      val node = gedcomCommonParser
        .getListNodes("""0 @I1@ INDI
                        |1 SEX F""".stripMargin.linesIterator)
        .toSeq
        .head

      val result = sut.readIndiBlock(node, "noNameJobId")

      result.right.map(_.nameStructure) mustBe Some(GedcomPersonalNameStructure("", "", "", "", "", "", ""))
      result.right.map(_.sex) mustBe Some("F")
      result.left.getOrElse(Seq.empty) mustBe Seq("Line 1: no NAME tag in block")
    }
  }

  "readIndiBlock with NAME warnings" must {
    "pass on warnings for repeated NAME and unsupported sub-tags" in {
      val node = gedcomCommonParser
        .getListNodes("""0 @I1@ INDI
                        |1 NAME First /Name/
                        |2 TYPE birth
                        |1 NAME Second /Name/""".stripMargin.linesIterator)
        .toSeq
        .head

      val result = sut.readIndiBlock(node, "nameWarningsJobId")

      result.right.map(_.nameStructure.name) mustBe Some("First /Name/")
      result.left.getOrElse(Seq.empty) must contain theSameElementsAs Seq(
        "Line 3: `2 TYPE birth` in NAME is not supported",
        "Line 4: `1 NAME Second /Name/` in INDI is repeated and has been ignored"
      )
    }
  }

}
