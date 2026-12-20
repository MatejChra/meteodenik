package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.prace.Planovac
import cz.utb.meteodenik.ui.PolohaKarta

// Stavová obrazovka: jako jediná zná ViewModel. Obsah je v SeznamMestObsah.kt.
@OptIn(ExperimentalMaterial3Api::class)   // TopAppBar je v Material 3 stále experimentální
@Composable
fun SeznamMestObrazovka(
    onMestoKliknuto: (Int) -> Unit,
    viewModel: MestaViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current   // WorkManager se plánuje odsud, Context do ViewModelu nedávám

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.mesta_titulek)) },
                actions = {
                    // Cvičení 10.1: export seznamu do CSV a sdílení přes FileProvider
                    TlacitkoExportCsv(mesta = stav.mesta)
                    // Volba jednotky jde do DataStore – seznam se přepočítá hned a přežije restart.
                    TextButton(onClick = viewModel::prepniJednotku) {
                        Text(stringResource(R.string.prepnout_jednotky))
                    }
                    // Gesto uživatele = vynucená obnova (cache v paměti už není, data jdou rovnou do Roomu).
                    TextButton(onClick = { viewModel.obnov(vynutit = true) }) {
                        Text(stringResource(R.string.akce_obnovit))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            // Lekce 09: úlohy na pozadí přes WorkManager (AktualizaceWorker s Hiltem)
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick = { Planovac.naplanujDenniAktualizaci(context) }) {
                    Text(stringResource(R.string.prace_naplanovat))
                }
                Button(onClick = { Planovac.aktualizujHned(context) }) {
                    Text(stringResource(R.string.prace_aktualizovat_hned))
                }
            }
            // Cvičení 9.1: historie z blokujícího zdroje, načtená main-safe
            HistorieSekce(
                jednotka = stav.jednotka,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
            SeznamMestObsah(
                stav = stav,
                onZkusitZnovu = { viewModel.obnov(vynutit = true) },
                onMestoKliknuto = onMestoKliknuto,     // o navigaci rozhodne NavHost, id nese cesta Detail(mestoId)
                onSmazatMesto = viewModel::smazMesto,
                onNoveMestoZmena = viewModel::zmenNoveMesto,
                onPridatMesto = viewModel::pridejMesto,
                polohaKarta = { PolohaKarta(onPolohaPovolena = {}) }
            )
        }
    }
}
