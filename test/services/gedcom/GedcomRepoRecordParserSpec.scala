package services.gedcom

import testUtils.BaseSpec

class GedcomRepoRecordParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val sut                = new GedcomRepoRecordParser(gedcomCommonParser, new GedcomHashIdTable)

  private def read(gedcom: String) =
    sut.readRepoRecordBlock(
      gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq.head,
      "jobId"
    )

  "readRepoRecordBlock" must {
    "read the name, rin and address" in {
      val result = read(
        """0 @R1@ REPO
          |1 NAME Library
          |1 ADDR 1 Street
          |2 CONT Town
          |2 CITY Town
          |1 PHON 1
          |1 PHON 2
          |1 RIN 3"""
      )

      result.left.getOrElse(Seq.empty) mustBe empty
      result.right.map(repo => (repo.name, repo.rin)) mustBe Some(("Library", "3"))
      result.right.flatMap(_.address).map(a => (a.address, a.city, a.phones)) mustBe
        Some(("1 Street\nTown", "Town", Seq("1", "2")))
    }

    "have no address when there is none" in {
      read(
        """0 @R1@ REPO
          |1 NAME Library"""
      ).right.flatMap(_.address) mustBe None
    }

    "create an address when there are contacts but no ADDR" in {
      val address = read(
        """0 @R1@ REPO
          |1 NAME Library
          |1 PHON 1
          |1 PHON 2"""
      ).right.flatMap(_.address)

      address.map(a => (a.address, a.city, a.state, a.postcode, a.country)) mustBe Some(("", "", "", "", ""))
      address.map(_.phones) mustBe Some(Seq("1", "2"))
    }

    "read the pointers to note records" in {
      read(
        """0 @R1@ REPO
          |1 NAME Library
          |1 NOTE @N1@"""
      ).right.map(_.noteXrefs) mustBe Some(Seq("N1"))
    }

    "warn about unsupported tags" in {
      val result = read(
        """0 @R1@ REPO
          |1 REFN 1"""
      )

      result.left.getOrElse(Seq.empty) mustBe Seq(
        "Line 2: `1 REFN 1` in REPO is not supported"
      )
    }
  }
}
