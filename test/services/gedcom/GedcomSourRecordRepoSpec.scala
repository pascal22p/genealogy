package services.gedcom

import testUtils.BaseSpec

class GedcomSourRecordRepoSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomSourRecordParser(gedcomCommonParser, new GedcomHashIdTable)

  private def parse(gedcom: String) =
    gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq

  "readSourRecordBlock" must {
    "read the repository pointer, call number and media type" in {
      val node = parse(
        """0 @S1@ SOUR
          |1 REPO @R1@
          |2 CALN 13B-1234.01
          |3 MEDI Microfilm"""
      ).head

      sut.readSourRecordBlock(node, "jobId").right.map(s => (s.repoXref, s.repoCaln, s.repoMedi)) mustBe
        Some((Some("R1"), "13B-1234.01", "Microfilm"))
    }
  }

  "readMissingRepoWarnings" must {
    "warn about a pointer to a missing repository only" in {
      val nodes = parse(
        """0 @S1@ SOUR
          |1 REPO @R1@
          |0 @S2@ SOUR
          |1 REPO @R2@
          |0 @R1@ REPO"""
      )

      sut.readMissingRepoWarnings(nodes).toSeq mustBe Seq("Line 4: `1 REPO @R2@` points to a missing repository")
    }
  }
}
