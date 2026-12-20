package cz.utb.meteodenik

import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class CsvExportTest {

    private fun zaznam(teplota: Double) =
        MeteoZaznam(LocalDateTime.of(2026, 12, 20, 12, 0), teplota, 80, 10.0, StavPocasi.DEST)

    @Test
    fun hlavicka_bom_a_radky() {
        val csv = CsvExport.csvObsah(
            listOf(
                MestoSPocasim(Mesto(1, "Zlín", 49.2, 17.7), zaznam(3.6)),
                MestoSPocasim(Mesto(2, "Brno", 49.2, 16.6), null)          // neměřené město
            )
        )
        assertTrue(csv.startsWith("\uFEFF"))
        val radky = csv.removePrefix("\uFEFF").lines().filter { it.isNotEmpty() }
        assertEquals(listOf("id;mesto;teplota", "1;\"Zlín\";3,6", "2;\"Brno\";"), radky)
    }

    @Test
    fun uvozovka_strednik_a_carka_v_nazvu_se_escapuji() {
        val csv = CsvExport.csvObsah(listOf(MestoSPocasim(Mesto(7, "Město \"X\"; a, b", 0.0, 0.0), zaznam(-1.5))))
        assertTrue(csv.contains("7;\"Město \"\"X\"\"; a, b\";-1,5\n"))
    }
}
