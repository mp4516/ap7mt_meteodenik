package cz.utb.meteodenik.share

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.City
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Locale

object CsvExport {
    private fun cell(value: String): String {
        val text = if (value.trimStart().firstOrNull() in listOf('=', '+', '-', '@')) "'$value" else value
        return "\"${text.replace("\"", "\"\"")}\""
    }

    fun content(cities: List<City>): String = buildString {
        append("\uFEFFid;mesto;teplota\r\n")
        for (city in cities) {
            val label = listOf(city.place.name, city.place.area).filter(String::isNotBlank).joinToString(", ")
            append(city.place.id).append(';').append(cell(label)).append(';')
            append(city.weather?.let { String.format(Locale.ROOT, "%.1f", it.temperature) } ?: "")
            append("\r\n")
        }
    }

}
