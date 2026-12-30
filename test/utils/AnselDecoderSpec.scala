package utils

import testUtils.BaseSpec

import java.text.Normalizer

class AnselDecoderSpec extends BaseSpec {

  private val diacritics: Map[Int, String] = Map(
    0xE0 -> "\u0309", // hook above
    0xE1 -> "\u0300", // grave
    0xE2 -> "\u0301", // acute
    0xE3 -> "\u0302", // circumflex
    0xE4 -> "\u0303", // tilde
    0xE5 -> "\u0304", // macron
    0xE6 -> "\u0306", // breve
    0xE7 -> "\u0307", // dot above
    0xE8 -> "\u0308", // diaeresis
    0xE9 -> "\u030C", // caron
    0xEA -> "\u030A", // ring above
    0xEB -> "\uFE20", // ligature left half
    0xEC -> "\uFE21", // ligature right half
    0xED -> "\u0315", // comma above right
    0xEE -> "\u030B", // double acute
    0xEF -> "\u0310", // candrabindu
    0xF0 -> "\u0327", // cedilla
    0xF1 -> "\u0328", // ogonek
    0xF2 -> "\u0323", // dot below
    0xF3 -> "\u0324", // diaeresis below
    0xF4 -> "\u0325", // ring below
    0xF5 -> "\u0333", // double low line
    0xF6 -> "\u0332", // low line
    0xF7 -> "\u0326", // comma below
    0xF8 -> "\u031C", // left half ring below
    0xF9 -> "\u032E", // breve below
    0xFA -> "\uFE22", // double tilde left half
    0xFB -> "\uFE23", // double tilde right half
    0xFC -> "\u0338", // slash-through extension
    0xFE -> "\u0313"  // comma above
  )

  "ANSEL conversion" must {
    "decode every combining diacritic" in {
      diacritics.foreach { case (code, mark) =>
        val actual = AnselDecoder.decode(Array(code.toByte, 'A'.toByte))
        val expected = Normalizer.normalize(s"A$mark", Normalizer.Form.NFC)

        withClue(f"ANSEL byte 0x$code%02X: ") {
          actual mustBe expected
        }
      }
    }

    "attach consecutive diacritics to the following character" in {
      AnselDecoder.decode(Array(0xE2.toByte, 0xE8.toByte, 'e'.toByte)) mustBe
        Normalizer.normalize("e\u0301\u0308", Normalizer.Form.NFC)
    }
  }
}
