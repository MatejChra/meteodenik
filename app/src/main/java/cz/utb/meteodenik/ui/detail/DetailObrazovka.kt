package cz.utb.meteodenik.ui.detail

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.mesta.ChybovyRadek
import cz.utb.meteodenik.ui.popis
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

// Stavová obrazovka: zná ViewModel. Navigaci nezná – Zpět jen ohlásí lambdou, navController sem nepatří.
@Composable
fun DetailObrazovka(
    onZpet: () -> Unit,
    viewModel: DetailViewModel = viewModel()
) {
    val stav by viewModel.uiState.collectAsStateWithLifecycle()
    DetailObsah(
        stav = stav,
        onZpet = onZpet,
        onZkusitZnovu = { viewModel.nactiPocasi(vynutit = true) }
    )
}

@Composable
private fun DetailObsah(
    stav: DetailUiState,
    onZpet: () -> Unit,
    modifier: Modifier = Modifier,
    onZkusitZnovu: () -> Unit = {}
) {
    val mesto = stav.mesto

    Scaffold(modifier = modifier) { insety ->
        Column(modifier = Modifier.padding(insety)) {
            if (stav.nacitaSe) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
            Column(modifier = Modifier.padding(16.dp)) {
                // Město s daným id nemusí existovat (např. bylo mezitím smazáno).
                Text(
                    text = mesto?.nazev ?: stringResource(R.string.mesto_nezname),
                    style = MaterialTheme.typography.headlineMedium
                )
                if (mesto != null) {
                    val duvod = stav.chyba
                    if (duvod != null) {
                        ChybovyRadek(
                            duvod = duvod,
                            onZkusitZnovu = onZkusitZnovu,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                    PocasiBlok(pocasi = stav.pocasi)
                }
                Button(onClick = onZpet, modifier = Modifier.padding(top = 24.dp)) {
                    Text(stringResource(R.string.zpet))
                }
            }
        }
    }
}

@Composable
private fun PocasiBlok(pocasi: MeteoZaznam?) {
    if (pocasi == null) {
        Text(
            text = stringResource(R.string.mesto_teplota_neznama),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp)
        )
        return
    }
    Text(
        text = stringResource(R.string.teplota_format, pocasi.teplotaC),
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

@Preview(name = "Detail — načítání", showBackground = true)
@Composable
private fun DetailObsahNacitaniPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
                nacitaSe = true
            ),
            onZpet = {}
        )
    }
}

@Preview(name = "Detail — chyba", showBackground = true)
@Composable
private fun DetailObsahChybaPreview() {
    MeteoDenikTheme {
        DetailObsah(
            stav = DetailUiState(
                mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
                chyba = DuvodSelhani.SERVER_NEODPOVIDA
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
