package models.gedcom

import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.util.Locale

final case class GedcomChanBlock(date: Option[String], time: Option[String]) {
  private val dateParser: DateTimeFormatter =
    new DateTimeFormatterBuilder()
      .parseCaseInsensitive() // accepts "SEP" as well as "Sep"
      .appendPattern("d MMM uuuu")
      .toFormatter(Locale.US)

  private val timeParser: DateTimeFormatter =
    DateTimeFormatter.ofPattern("H:mm[:ss[.SSS][.SS][.S]]")

  def toInstant: Option[Instant] = {
    date.map { dateStr =>
      val localDate = LocalDate.parse(dateStr, dateParser)
      val localTime = time.fold(LocalTime.MIDNIGHT)(timeStr => LocalTime.parse(timeStr, timeParser))
      localDate.atTime(localTime).toInstant(ZoneOffset.UTC)
    }
  }
}
