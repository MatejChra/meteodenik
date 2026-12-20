package cz.utb.meteodenik.ui

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.ObrazekCteni

/**
 * Lekce 10, krok 3: obrázek pro město přes SAF (systémový výběr souborů).
 * Žádné oprávnění – uživatel sám ukáže na jeden soubor a aplikace dostane jen adresu s grantem.
 */
@Composable
fun VyberObrazkuProMesto(
    ulozenaAdresa: String?,                       // to, co jsme si zapamatovali dřív (DataStore)
    onVybrano: (Uri) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val vyber = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()    // vstup je pole MIME typů, výstup adresa nebo null
    ) { uri: Uri? ->
        if (uri != null) {
            // Bez tohoto řádku platí grant jen do restartu zařízení – pak SecurityException.
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            onVybrano(uri)
        }
    }
    Column(modifier = modifier) {
        Button(onClick = { vyber.launch(arrayOf("image/*")) }) {
            Text(stringResource(R.string.vyber_obrazek))
        }
        if (ulozenaAdresa != null) {
            NahledObrazku(uri = ulozenaAdresa.toUri(), modifier = Modifier.padding(top = 8.dp))
        }
    }
}

/** Dekódování obrázku je práce UI – do ViewModelu jde jen adresa jako text. */
@Composable
fun NahledObrazku(uri: Uri, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bitmapa by remember(uri) { mutableStateOf<Bitmap?>(null) }
    var chyba by remember(uri) { mutableStateOf(false) }
    LaunchedEffect(uri) {
        try {
            bitmapa = ObrazekCteni.nactiBitmapu(context, uri)
            chyba = bitmapa == null
        } catch (e: SecurityException) {
            // Typicky po restartu, když chybí takePersistableUriPermission()
            Log.e("Obrazek", "Obrázek nejde přečíst: $uri", e)
            chyba = true
        }
    }
    val obrazek = bitmapa
    when {
        obrazek != null -> Image(
            bitmap = obrazek.asImageBitmap(),
            contentDescription = stringResource(R.string.obrazek_mesta),
            contentScale = ContentScale.Fit,
            modifier = modifier.fillMaxWidth().heightIn(max = 240.dp)
        )
        chyba -> Text(
            text = stringResource(R.string.obrazek_chyba),
            color = MaterialTheme.colorScheme.error,
            modifier = modifier
        )
    }
}
