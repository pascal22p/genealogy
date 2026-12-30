package utils

import java.text.Normalizer

import testUtils.BaseSpec

class AnselDecoderSpec extends BaseSpec {

  private val diacritics: Map[Int, String] = Map(
    0xe0 -> "\u0309", // hook above
    0xe1 -> "\u0300", // grave
    0xe2 -> "\u0301", // acute
    0xe3 -> "\u0302", // circumflex
    0xe4 -> "\u0303", // tilde
    0xe5 -> "\u0304", // macron
    0xe6 -> "\u0306", // breve
    0xe7 -> "\u0307", // dot above
    0xe8 -> "\u0308", // diaeresis
    0xe9 -> "\u030C", // caron
    0xea -> "\u030A", // ring above
    0xeb -> "\uFE20", // ligature left half
    0xec -> "\uFE21", // ligature right half
    0xed -> "\u0315", // comma above right
    0xee -> "\u030B", // double acute
    0xef -> "\u0310", // candrabindu
    0xf0 -> "\u0327", // cedilla
    0xf1 -> "\u0328", // ogonek
    0xf2 -> "\u0323", // dot below
    0xf3 -> "\u0324", // diaeresis below
    0xf4 -> "\u0325", // ring below
    0xf5 -> "\u0333", // double low line
    0xf6 -> "\u0332", // low line
    0xf7 -> "\u0326", // comma below
    0xf8 -> "\u031C", // left half ring below
    0xf9 -> "\u032E", // breve below
    0xfa -> "\uFE22", // double tilde left half
    0xfb -> "\uFE23", // double tilde right half
    0xfc -> "\u0338", // slash-through extension
    0xfe -> "\u0313"  // comma above
  )

  "ANSEL conversion" must {
    "decode every combining diacritic" in {
      diacritics.foreach {
        case (code, mark) =>
          val actual   = AnselDecoder.decode(Array(code.toByte, 'A'.toByte))
          val expected = Normalizer.normalize(s"A$mark", Normalizer.Form.NFC)

          withClue(f"ANSEL byte 0x$code%02X: ") {
            actual mustBe expected
          }
      }
    }

    "attach consecutive diacritics to the following character" in {
      AnselDecoder.decode(
        Array(0xe2.toByte, 0xe8.toByte, 'u'.toByte)
      ) mustBe "ǘ"
    }
  }
}
