package cz.utb.meteodenik.ui

import cz.utb.meteodenik.R
import cz.utb.meteodenik.model.LoadError
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

fun conditionText(code: Int): Int = when (code) {
    0 -> R.string.clear
    1, 2 -> R.string.partly_cloudy
    3 -> R.string.overcast
    45, 48 -> R.string.fog
    51, 53, 55, 56, 57 -> R.string.drizzle
    61, 63, 65, 66, 67, 80, 81, 82 -> R.string.rain
    71, 73, 75, 77, 85, 86 -> R.string.snow
    95, 96, 99 -> R.string.storm
    else -> R.string.unknown_weather
}

fun LoadError.text(): Int = when (this) {
    LoadError.OFFLINE -> R.string.error_offline
    LoadError.TIMEOUT -> R.string.error_timeout
    LoadError.SERVICE -> R.string.error_service
    LoadError.INVALID_DATA -> R.string.error_data
    LoadError.STORAGE -> R.string.error_storage
}

fun displayTime(value: String): String = LocalDateTime.parse(value)
    .format(DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT))
fun displayDate(value: String): String = LocalDate.parse(value)
    .format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM))
