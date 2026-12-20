package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.Teplota
import cz.utb.meteodenik.ui.VyberObrazkuProMesto
import cz.utb.meteodenik.ui.popis
import cz.utb.meteodenik.ui.provider.ProviderTestSekce
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stavová obrazovka: zná ViewModel. Navigaci nezná – Zpět jen ohlásí lambdou, navController sem nepatří.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = hiltViewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZpet = onZpet,
        obrazekSekce = { mestoId -> ObrazekMestaSekce(mestoId) },
        providerSekce = { ProviderTestSekce(modifier = Modifier.padding(top = 24.dp)) }
    )
}

/** Lekce 10: obrázek města přes SAF, adresa v DataStore přes vlastní ViewModel (MestaViewModel neměním). */
@Composable
private fun ObrazekMestaSekce(
    mestoId: Int,
    obrazekVm: ObrazekMestaViewModel = hiltViewModel()
) {
    val adresa by remember(mestoId) { obrazekVm.adresa(mestoId) }
        .collectAsStateWithLifecycle(initialValue = null)
    VyberObrazkuProMesto(
        ulozenaAdresa = adresa,
        onVybrano = { uri -> obrazekVm.uloz(mestoId, uri.toString()) },
        modifier = Modifier.padding(top = 16.dp)
    )
}

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    obrazekSekce: @Composable (mestoId: Int) -> Unit = {},  // sloty: náhledy se bez Hiltu obejdou
    providerSekce: @Composable () -> Unit = {}                // cvičení 10.2
) {
    val mesto = stav.mesto

    Scaffold(modifier = modifier) { insety ->
        // Detail čte jen poslední měření z databáze – síť (a tedy načítání a chyby) řeší seznam.
        Column(modifier = Modifier.padding(insety).verticalScroll(rememberScrollState())) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Město s daným id nemusí existovat (např. bylo mezitím smazáno).
                Text(
                    text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                if (mesto != null) {
                    PocasiBlok(pocasi = stav.pocasi, jednotka = stav.jednotka)
                    obrazekSekce(mesto.id)
                }
                providerSekce()
                Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                    Text(stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Composable
private fun PocasiBlok(pocasi: MeteoZaznam?, jednotka: JednotkaTeploty) {
    if (pocasi == null) {
        Text(
            text = stringResource(R.string.mesto_teplota_neznama),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        return
    }
    Teplota(
        stupneC = pocasi.teplotaC,
        jednotka = jednotka,
        style = MaterialTheme.typography.displaySmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
    Text(
        text = stringResource(pocasi.stav.popis()),
        style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = stringResource(R.string.detail_vlhkost, pocasi.vlhkostProcent),
        style = MaterialTheme.typography.bodyLarge,
        modifier = Modifier.padding(top = 16.dp)
    )
    Text(
        text = stringResource(R.string.detail_vitr, pocasi.rychlostVetruKmH),
        style = MaterialTheme.typography.bodyLarge
    )
    // Čas podle jazyka aplikace (cs „1. 12. 26 8:30“, en „12/1/26, 8:30 AM“), ne natvrdo zapsaný vzor.
    val jazyk = LocalConfiguration.current.locales[0]
    val formatCasu = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT).withLocale(jazyk)
    Text(
        text = stringResource(R.string.detail_cas_mereni, pocasi.cas.format(formatCasu)),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

private val ukazkovePocasi = MeteoZaznam(
    cas = LocalDateTime.of(2026, 12, 1, 8, 30),
    teplotaC = -3.6,
    vlhkostProcent = 85,
    rychlostVetruKmH = 12.4,
    stav = StavPocasi.MLHA
)

@Preview(name = "Detail — světlý", showBackground = true)
@Preview(name = "Detail — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetailObsahPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
                pocasi = ukazkovePocasi
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — °F", showBackground = true)
@Composable
private fun DetailObsahFahrenheitPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
                pocasi = ukazkovePocasi,
                jednotka = JednotkaTeploty.FAHRENHEIT
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — město neexistuje", showBackground = true)
@Composable
private fun DetailObsahNeznamePreview() {
    MeteoDenikTheme {
        DetailObsah(stav = DetailUiState(mesto = null), onZpet = {})
    }
}
