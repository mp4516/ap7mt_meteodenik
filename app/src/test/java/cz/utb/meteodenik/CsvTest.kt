package cz.utb.meteodenik

import cz.utb.meteodenik.model.*
import cz.utb.meteodenik.share.CsvExport
import org.junit.Assert.*
import org.junit.Test

class CsvTest {
    @Test fun `export ma UTF8 BOM hlavicku a prazdnou chybejici teplotu`() {
        val cities = listOf(
            City(Place(1, "Zlín", "Česko", 49.2, 17.6), Weather(2.8, 88, 2.4, 2, "2026-12-16T20:15")),
            City(Place(2, "Brno", "Česko", 49.2, 16.6)))
        val csv = CsvExport.content(cities)
        assertEquals("\uFEFFid;mesto;teplota\r\n1;\"Zlín, Česko\";2.8\r\n2;\"Brno, Česko\";\r\n", csv)
        assertArrayEquals(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()), csv.toByteArray(Charsets.UTF_8).take(3).toByteArray())
    }

    @Test fun `csv odlisuje stejne nazvy a escapuje uvozovky`() {
        val csv = CsvExport.content(listOf(
            City(Place(1, "Springfield", "Illinois", 1.0, 1.0)),
            City(Place(2, "Springfield", "Massachusetts", 2.0, 2.0)),
            City(Place(3, "A;\"B\"", "", 3.0, 3.0))))
        assertTrue(csv.contains("1;\"Springfield, Illinois\";"))
        assertTrue(csv.contains("2;\"Springfield, Massachusetts\";"))
        assertTrue(csv.contains("3;\"A;\"\"B\"\"\";"))
    }

    @Test fun `textova bunka se nespusti jako vzorec`() {
        val csv = CsvExport.content(listOf(City(Place(1, "=1+1", "", 1.0, 1.0))))
        assertTrue(csv.contains("\"'=1+1\""))
    }
}
