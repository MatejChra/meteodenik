package cz.utb.meteodenik.ui.mesta

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.CsvExport
import cz.utb.meteodenik.model.MestoSPocasim
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Ikona v horní liště: zapíše CSV mimo hlavní vlákno a otevře share sheet. Pracuje s Context, proto je v UI. */
@Composable
fun TlacitkoExportCsv(mesta: List<MestoSPocasim>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Texty přes stringResource, ne context.getString – ten by po změně jazyka zůstal starý (lint).
    val predmet = stringResource(R.string.export_predmet)
    val titulekNabidky = stringResource(R.string.export_chooser)
    IconButton(onClick = {
        scope.launch {
            val uri = withContext(Dispatchers.IO) {          // zápis souboru na IO, ne na main
                runCatching { CsvExport.vytvorCsv(context, mesta) }
            }.getOrNull()
            if (uri == null) {
                Toast.makeText(context, R.string.export_selhal, Toast.LENGTH_SHORT).show()
            } else {
                val odeslat = CsvExport.sdilejIntent(uri, predmet)
                context.startActivity(
                    Intent.createChooser(odeslat, titulekNabidky)
                )
            }
        }
    }) {
        Icon(
            painter = painterResource(R.drawable.ic_sdilet),
            contentDescription = stringResource(R.string.export_csv_popis)
        )
    }
}
