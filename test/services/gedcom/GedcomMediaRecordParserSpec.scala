package services.gedcom

import testUtils.BaseSpec

class GedcomMediaRecordParserSpec extends BaseSpec {

  val gedcomCommonParser = new GedcomCommonParser
  val gedcomChanParser   = new GedcomChanParser(gedcomCommonParser)
  val sut                = new GedcomMediaRecordParser(gedcomCommonParser, gedcomChanParser, new GedcomHashIdTable)

  private def parse(gedcom: String) =
    gedcomCommonParser.getListNodes(gedcom.stripMargin.linesIterator).toSeq

  private def read(gedcom: String) = sut.readMediaRecordBlock(parse(gedcom).head, "jobId")

  "readMediaRecordBlock" must {
    "read the file, format and title" in {
      val result = read(
        """0 @M1@ OBJE
          |1 FILE photo.jpg
          |2 FORM jpg
          |2 TITL A photo"""
      )

      result.left.getOrElse(Seq.empty) mustBe empty
      result.right.map(m => (m.file, m.format, m.title)) mustBe Some(("photo.jpg", "jpg", "A photo"))
    }

    "keep only the file name" in {
      Seq("../../etc/passwd", "C:\\photos\\passwd", "/etc/passwd").foreach { path =>
        read(s"0 @M1@ OBJE\n1 FILE $path").right.map(_.file) mustBe Some("passwd")
      }
    }

    "warn when there is no file" in {
      read("0 @M1@ OBJE\n1 TITL A photo").left.getOrElse(Seq.empty) mustBe Seq(
        "Line 1: `0 @M1@ OBJE` has no FILE and is not imported"
      )
    }
  }

  "readDuplicateWarnings" must {
    "warn about a file used twice" in {
      val nodes = parse(
        """0 @M1@ OBJE
          |1 FILE photo.jpg
          |0 @M2@ OBJE
          |1 FILE photo.jpg"""
      )

      sut.readDuplicateWarnings(nodes, "jobId").toSeq mustBe Seq(
        "Line 3: `0 @M2@ OBJE` uses the file `photo.jpg` again and is not imported"
      )
    }
  }
}
