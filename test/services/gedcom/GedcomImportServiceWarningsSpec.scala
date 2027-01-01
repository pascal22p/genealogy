package services.gedcom

import testUtils.BaseSpec

class GedcomImportServiceWarningsSpec extends BaseSpec {

  lazy val sut: GedcomImportService   = app.injector.instanceOf[GedcomImportService]
  lazy val parser: GedcomCommonParser = app.injector.instanceOf[GedcomCommonParser]

  "convertTree2SQLWarnings" must {
    "report an unsupported tag at every level where children are read" in {
      val gedcom =
        """0 @I1@ INDI
          |1 NAME John /Doe/
          |2 _NAME x
          |1 _INDI x
          |1 BIRT
          |2 _EVENT x
          |2 PLAC Town
          |3 _PLAC x
          |3 MAP
          |4 _MAP x
          |2 SOUR @S1@
          |3 _CITATION x
          |3 EVEN BIRT
          |4 _CITEVEN x
          |3 DATA
          |4 _CITDATA x
          |1 NOTE @N1@
          |2 _POINTER x
          |0 @F1@ FAM
          |1 _FAM x
          |1 MARR
          |2 _MARR x
          |0 @S1@ SOUR
          |1 _SOUR x
          |1 DATA
          |2 _SOURDATA x
          |1 REPO @R1@
          |2 _SOURREPO x
          |2 CALN 1
          |3 _CALN x
          |1 REPO @R9@
          |0 @N1@ NOTE text
          |1 _NOTE x
          |0 @R1@ REPO
          |1 NAME Library
          |1 _REPO x
          |1 ADDR Street
          |2 _ADDR x
          |1 PHON 1
          |1 PHON 2
          |1 PHON 3
          |1 PHON 4
          |0 @M1@ OBJE
          |1 _OBJE x
          |1 FILE a.jpg
          |2 _FILE x
          |2 FORM jpg
          |3 _FORM x
          |0 _ROOT"""

      val nodes    = parser.getListNodes(gedcom.stripMargin.linesIterator).toSeq
      val warnings = sut.convertTree2SQLWarnings(nodes, "warningsJobId").map(_.replaceFirst("^Line \\d+: ", "")).toSeq

      warnings must contain theSameElementsAs Seq(
        "`2 _NAME x` in NAME is not supported",
        "`1 _INDI x` in INDI is not supported",
        "`2 _EVENT x` in event is not supported",
        "`3 _PLAC x` in Place is not supported",
        "`4 _MAP x` in Place is not supported",
        "`3 _CITATION x` in SOUR is not supported",
        "`4 _CITEVEN x` in EVEN is not supported",
        "`4 _CITDATA x` in DATA is not supported",
        "`2 _POINTER x` in NOTE is not supported",
        "`1 _FAM x` in family is not supported",
        "`2 _MARR x` in event is not supported",
        "`1 _SOUR x` in SOUR is not supported",
        "`2 _SOURDATA x` in DATA is not supported",
        "`2 _SOURREPO x` in REPO is not supported",
        "`3 _CALN x` in CALN is not supported",
        "`1 REPO @R9@` only one REPO is supported",
        "`1 REPO @R9@` points to a missing repository",
        "`1 _NOTE x` in NOTE is not supported",
        "`1 _REPO x` in REPO is not supported",
        "`2 _ADDR x` in ADDR is not supported",
        "`1 PHON 4` only 3 PHON are supported",
        "`1 _OBJE x` in OBJE is not supported",
        "`2 _FILE x` in FILE is not supported",
        "`3 _FORM x` in FORM is not supported",
        "`0 _ROOT` in root is not supported"
      )
    }
  }
}
