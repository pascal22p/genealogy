package services.gedcom

import java.time.Instant

import scala.concurrent.ExecutionContext
import scala.concurrent.ExecutionContext.global

import anorm.NamedParameter
import cats.data.Ior
import models.gedcom.GedcomEventBlock
import models.gedcom.GedcomFamilyBlock
import models.gedcom.GedcomNode
import models.gedcom.GedcomPlaceBlock
import models.gedcom.GedcomSourCitationBlock
import repositories.JourneyCacheRepository
import testUtils.BaseSpec

class GedcomFamilyParserSpec extends BaseSpec {

  given ExecutionContext = global

  val mockJourneyCacheRepository: JourneyCacheRepository = mock[JourneyCacheRepository]
  val gedcomCommonParser                                 = new GedcomCommonParser
  val gedcomHashIdTable                                  = new GedcomHashIdTable
  val gedcomChanParser                                   = new GedcomChanParser(gedcomCommonParser)
  val gedcomMediaRecordParser                            = new GedcomMediaRecordParser(gedcomCommonParser, gedcomChanParser, gedcomHashIdTable)
  val gedcomSourCitationParser                           =
    new GedcomSourCitationParser(gedcomCommonParser, gedcomHashIdTable, gedcomMediaRecordParser)
  val gedcomPlaceParser: GedcomPlaceParser =
    new GedcomPlaceParser(gedcomCommonParser, gedcomHashIdTable, mockJourneyCacheRepository)
  val gedcomEventParser =
    new GedcomEventParser(
      gedcomSourCitationParser,
      gedcomHashIdTable,
      gedcomPlaceParser,
      gedcomCommonParser,
      gedcomChanParser,
      new GedcomNoteLinkParser(gedcomCommonParser)
    )

  val sut = new GedcomFamilyParser(
    gedcomCommonParser,
    gedcomHashIdTable,
    gedcomEventParser,
    gedcomChanParser,
    gedcomSourCitationParser
  )

  "readFamilyBlock" must {

    "parse a FAM structure with no warning" in {
      /*
      """0 @F1@ FAM
         |1 HUSB @I1@
         |1 WIFE @I2@
         |1 CHIL @I3@
         |1 MARR
         |2 DATE 1 JAN 1900
         |2 PLAC London
         |""".stripMargin
       */

      val input = GedcomNode(
        "FAM",
        "0 @F1@ FAM",
        0,
        0,
        Some("F1"),
        None,
        List(
          fakeChanNode(),
          GedcomNode("HUSB", "1 HUSB @I1@", 1, 1, Some("I1"), None, List()),
          GedcomNode("WIFE", "1 WIFE @I2@", 2, 1, Some("I2"), None, List()),
          GedcomNode("CHIL", "1 CHIL @I3@", 3, 1, Some("I3"), None, List()),
          GedcomNode(
            "MARR",
            "1 MARR",
            4,
            1,
            None,
            None,
            List(
              GedcomNode("DATE", "2 DATE 1 JAN 1900", 5, 2, None, Some("1 JAN 1900"), List()),
              GedcomNode("PLAC", "2 PLAC London", 6, 2, None, Some("London"), List()),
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
          )
        )
      )

      val expected = Ior.Both(
        List(),
        GedcomFamilyBlock(
          id = 0,
          wife = Some(0),
          husb = Some(1),
          children = Set(2),
          events = Seq(
            GedcomEventBlock(
              "MARR",
              "1 JAN 1900",
              Some(GedcomPlaceBlock(id = 0, placeLine = "London", Map.empty, None, None, None)),
              Seq(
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
              chan = None
            )
          ),
          resn = None,
          sourCitations = Seq.empty,
          noteXrefs = Seq.empty,
          chan = Some(Instant.parse("2026-03-12T12:13:14Z"))
        )
      )

      val result = sut.readFamilyBlock(input, "jobId")
      result mustBe expected
    }

    "return a warning for an unsupported family tag" in {
      val input = GedcomNode(
        "FAM",
        "0 @F1@ FAM",
        0,
        0,
        Some("F1"),
        None,
        List(
          GedcomNode("NCHI", "1 NCHI 1", 1, 1, None, Some("1"), List())
        )
      )

      val expected = Ior.Both(
        List("Line 1: `1 NCHI 1` in family is not supported"),
        GedcomFamilyBlock(
          id = 0,
          wife = None,
          husb = None,
          children = Set.empty,
          events = Seq.empty,
          resn = None,
          sourCitations = Seq.empty,
          noteXrefs = Seq.empty,
          chan = None
        )
      )

      val result = sut.readFamilyBlock(input, "jobId")
      result mustBe expected
    }

    "return a warning when a family event contains an unsupported tag" in {
      val input = GedcomNode(
        "FAM",
        "0 @F1@ FAM",
        0,
        0,
        Some("F1"),
        None,
        List(
          GedcomNode(
            "MARR",
            "1 MARR",
            1,
            1,
            None,
            None,
            List(
              GedcomNode("DATE", "2 DATE 1 JAN 1900", 2, 2, None, Some("1 JAN 1900"), List()),
              GedcomNode("NOTE", "2 NOTE Not supported", 3, 2, None, Some("Not supported"), List())
            )
          )
        )
      )

      val expected = Ior.Both(
        List("Line 3: `2 NOTE Not supported` in event is not supported"),
        GedcomFamilyBlock(
          id = 0,
          wife = None,
          husb = None,
          children = Set.empty,
          events = Seq(
            GedcomEventBlock("MARR", "1 JAN 1900", None, Seq.empty, Seq.empty, None)
          ),
          resn = None,
          sourCitations = Seq.empty,
          noteXrefs = Seq.empty,
          chan = None
        )
      )

      val result = sut.readFamilyBlock(input, "jobId")
      result mustBe expected
    }

    def read(gedcom: String) =
      sut.readFamilyBlock(gedcomCommonParser.getListNodes(Iterator(gedcom)).toSeq.head, "errorJobId")

    "fail when the xref is missing" in {
      val error = intercept[RuntimeException](read("0 FAM"))
      error.getMessage mustBe "line 1: `0 FAM` xref is missing"
    }

    "fail when the tag is not FAM" in {
      val error = intercept[RuntimeException](read("0 @N1@ NOTE"))
      error.getMessage mustBe "line 1: `0 @N1@ NOTE` tag name is invalid FAM is expected"
    }

    "fail when the tag is not FAM and there is no xref" in {
      val error = intercept[RuntimeException](read("0 NOTE"))
      error.getMessage mustBe "line 1: `0 NOTE` tag name is invalid FAM is expected and xref is missing"
    }
  }

  "gedcomChildren2Sql" must {
    def family(id: Int, children: Set[Int]) =
      GedcomFamilyBlock(id, None, None, children, Seq.empty, None, Seq.empty, Seq.empty, None)

    "return None when no family has children" in {
      sut.gedcomChildren2Sql(Seq(family(0, Set.empty), family(1, Set.empty)), "jobId", 1).toSeq mustBe Seq.empty
    }

    "return None for no families" in {
      sut.gedcomChildren2Sql(Seq.empty, "jobId", 1).toSeq mustBe Seq.empty
    }

    "create one row per child, skipping childless families" in {
      val result = sut.gedcomChildren2Sql(Seq(family(0, Set.empty), family(1, Set(2, 3))), "jobId", 1)

      def value(n: Int) = {
        val parameter: NamedParameter = "value" -> n
        parameter.value
      }

      val rows = result.toSeq.flatMap(_.params).map(row => (row("familles_id"), row("indi_id")))

      rows must contain theSameElementsAs Seq((value(1), value(2)), (value(1), value(3)))
    }
  }
}
