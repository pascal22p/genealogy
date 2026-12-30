package utils

import java.nio.charset.StandardCharsets
import java.text.Normalizer

/** Decodes the ANSEL character set as used by GEDCOM 5.x files. */
private[utils] object AnselDecoder {

  private val spacingCharacters: Map[Int, Char] = Map(
    0xa1 -> 'Ł',
    0xa2 -> 'Ø',
    0xa3 -> 'Đ',
    0xa4 -> 'Þ',
    0xa5 -> 'Æ',
    0xa6 -> 'Œ',
    0xa7 -> 'ʹ',
    0xa8 -> '·',
    0xa9 -> '♭',
    0xaa -> '®',
    0xab -> '±',
    0xac -> 'Ơ',
    0xad -> 'Ư',
    0xae -> 'ʼ',
    0xb0 -> 'ʻ',
    0xb1 -> 'ł',
    0xb2 -> 'ø',
    0xb3 -> 'đ',
    0xb4 -> 'þ',
    0xb5 -> 'æ',
    0xb6 -> 'œ',
    0xb7 -> 'ʺ',
    0xb8 -> 'ı',
    0xb9 -> '£',
    0xba -> 'ð',
    0xbc -> 'ơ',
    0xbd -> 'ư',
    0xbe -> '□',
    0xbf -> '■',
    0xc0 -> '°',
    0xc1 -> 'ℓ',
    0xc2 -> '℗',
    0xc3 -> '©',
    0xc4 -> '♯',
    0xc5 -> '¿',
    0xc6 -> '¡',
    0xc7 -> 'ß',
    0xcd -> 'e',
    0xce -> 'o',
    0xcf -> 'ß'
  )

  // ANSEL diacritics precede the character they modify. Unicode combines
  // them after the base character, so retain them until that character arrives.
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
    0xeb -> "\uFE20",
    0xec -> "\uFE21",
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
    0xfa -> "\uFE22",
    0xfb -> "\uFE23",
    0xfc -> "\u0338", // GEDCOM slash-through extension
    0xfe -> "\u0313"  // comma above
  )

  def decode(bytes: Array[Byte]): String = {
    val result            = new StringBuilder
    val pendingDiacritics = new StringBuilder

    bytes.foreach { value =>
      val code = value & 0xff
      diacritics.get(code) match {
        case Some(mark) =>
          val _ = pendingDiacritics.append(mark)
        case None =>
          val character =
            if (code < 0x80) code.toChar
            else spacingCharacters.getOrElse(code, '\uFFFD')
          val _ = result.append(character)
          val _ = result.append(pendingDiacritics.toString)
          pendingDiacritics.clear()
      }
    }

    // Preserve a trailing unattached mark rather than silently dropping it.
    val _ = result.append(pendingDiacritics.toString)
    Normalizer.normalize(result.toString, Normalizer.Form.NFC)
  }

  def decode(line: String): String =
    decode(line.getBytes(StandardCharsets.ISO_8859_1))
}
