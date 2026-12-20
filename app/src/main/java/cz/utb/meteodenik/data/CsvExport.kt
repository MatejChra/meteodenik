package cz.utb.meteodenik.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import cz.utb.meteodenik.model.MestoSPocasim
import java.io.File

/**
 * Cvičení 10.1: export deníku do CSV a sdílení přes FileProvider.
 * Soubor leží v privátní složce files/export/ a ven jde jen jako content:// s dočasným grantem,
 * nikdy jako file:// (to by od API 24 spadlo na FileUriExposedException).
 */
object CsvExport {
    private const val JMENO_SOUBORU = "meteodenik.csv"
    private const val PODSLOZKA = "export"
    private const val ODDELOVAC = ';'
    private const val BOM = "\uFEFF"           // bez BOM otevře český Excel soubor jako Windows-1250

    /** Zapíše CSV do files/export/ a vrátí content:// adresu. Volat z Dispatchers.IO. */
    fun vytvorCsv(context: Context, mesta: List<MestoSPocasim>): Uri {
        val slozka = File(context.filesDir, PODSLOZKA).apply { mkdirs() }
        val soubor = File(slozka, JMENO_SOUBORU)
        // use { } writer zavře a vyprázdní – jinak by příloha mohla dorazit s nulou bajtů
        soubor.bufferedWriter(Charsets.UTF_8).use { it.write(csvObsah(mesta)) }
        // Authority skládám z packageName, napevno ji nepíšu (sedí s ${applicationId} v manifestu).
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", soubor)
    }

    /** Čistý text CSV (bez Androidu), aby šel otestovat obyčejným unit testem. */
    fun csvObsah(mesta: List<MestoSPocasim>): String = buildString {
        append(BOM)
        append("id${ODDELOVAC}mesto${ODDELOVAC}teplota\n")
        mesta.forEach { (mesto, pocasi) ->
            // neměřené město = prázdná buňka; desetinná čárka, protože ji čeká český Excel
            val teplota = pocasi?.teplotaC?.toString()?.replace('.', ',') ?: ""
            append("${mesto.id}$ODDELOVAC${csv(mesto.nazev)}$ODDELOVAC$teplota\n")
        }
    }

    /** Escapování: hodnota do uvozovek, uvozovka uvnitř se zdvojí. Středník ani čárka pak nevadí. */
    private fun csv(hodnota: String): String = "\"" + hodnota.replace("\"", "\"\"") + "\""

    /** ACTION_SEND s příznakem pro čtení – příznak píšu vždy, u ACTION_VIEW by ho systém nedoplnil. */
    fun sdilejIntent(uri: Uri, predmet: String): Intent =
        Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, predmet)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
}
