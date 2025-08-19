package sam.util

import java.time.{LocalDate, LocalTime, LocalDateTime}
import java.time.format.DateTimeFormatter
import scala.util.{Try, Success, Failure}

object DateUtil:
  val dateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
  val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")
  val dateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

  extension (date: LocalDate)
    def asString: String = date.format(dateFormatter)

  extension (time: LocalTime)
    def asString: String = time.format(timeFormatter)

  extension (dateTime: LocalDateTime)
    def asString: String = dateTime.format(dateTimeFormatter)

  extension (dateStr: String)
    def parseLocalDate: LocalDate =
      Try(LocalDate.parse(dateStr, dateFormatter))
        .getOrElse(LocalDate.parse(dateStr))

    def parseLocalTime: LocalTime =
      Try(LocalTime.parse(dateStr, timeFormatter))
        .getOrElse(LocalTime.parse(dateStr))

    def parseLocalDateTime: LocalDateTime =
      Try(LocalDateTime.parse(dateStr, dateTimeFormatter))
        .getOrElse(LocalDateTime.parse(dateStr))