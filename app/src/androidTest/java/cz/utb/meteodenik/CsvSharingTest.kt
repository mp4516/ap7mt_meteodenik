package cz.utb.meteodenik

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import cz.utb.meteodenik.model.*
import cz.utb.meteodenik.share.CsvExport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Assert.*
import org.junit.Test

class CsvSharingTest {
    @Test fun soubor_je_citelny_pres_FileProvider_a_ma_pouze_pravo_ke_cteni() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val uri = CsvExport.create(context, listOf(City(Place(1, "Zlín", "Česko", 49.2, 17.6))))
        val csv = withContext(Dispatchers.IO) { context.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) } }
        assertTrue(csv.startsWith("\uFEFFid;mesto;teplota\r\n"))
        assertTrue(csv.contains("Zlín, Česko"))
        val intent = CsvExport.shareIntent(uri)
        assertEquals("text/csv", intent.type)
        assertTrue(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        assertEquals(0, intent.flags and Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
        assertEquals(uri, intent.clipData!!.getItemAt(0).uri)
    }
}
