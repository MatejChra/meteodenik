package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.StavPocasi
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme
import java.time.LocalDateTime

// Bezstavový obsah: dostane stav a lambdy, o ViewModelu ani o síti neví.
// Pořadí: data se ukazují vždy, nad nimi tenký indikátor a případně chyba – načtená data se při chybě neschovají.
@Composable
fun SeznamMestObsah(
    stav: MestaUiState,
    onZkusitZnovu: () -> Unit,
    onMestoKliknuto: (Int) -> Unit,
    onSmazatMesto: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onNoveMestoZmena: (String) -> Unit = {},
    onPridatMesto: () -> Unit = {},
    polohaKarta: @Composable () -> Unit = {}   // stavová karta z lekce 06 – v náhledu prázdná
) {
    Column(modifier = modifier.fillMaxSize()) {
        if (stav.nacitaSe) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        } else {
            Spacer(modifier = Modifier.height(4.dp))   // ať obsah při načítání neposkakuje
        }
        val duvod = stav.chyba
        if (duvod != null) {
            ChybovyRadek(
                duvod = duvod,
                onZkusitZnovu = onZkusitZnovu,
                modifier = Modifier.padding(16.dp)
            )
        }
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            polohaKarta()
            PridatMestoFormular(
                text = stav.noveMesto,
                pridavaSe = stav.pridavaSe,
                hlaseni = stav.hlaseniPridani,
                onTextZmena = onNoveMestoZmena,
                onPridat = onPridatMesto
            )
            // Dokud Room neodpověděl (seznam prázdný a načítá se), neukazuju „0 měst“ ani prázdný text.
            val cekamNaDatabazi = stav.nacitaSe && stav.mesta.isEmpty()
            if (!cekamNaDatabazi) Text(
                text = pluralStringResource(R.plurals.mesta_pocet, stav.mesta.size, stav.mesta.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (stav.mesta.isEmpty()) {
                if (!cekamNaDatabazi) Text(
                    text = stringResource(R.string.mesta_prazdno),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 32.dp)
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(stav.mesta, key = { it.mesto.id }) { radek ->
                        MestoKarta(
                            radek = radek,
                            jednotka = stav.jednotka,
                            onSmazat = { onSmazatMesto(radek.mesto.id) },   // id doplní až seznam
                            modifier = Modifier.clickable { onMestoKliknuto(radek.mesto.id) }
                        )
                    }
                }
            }
        }
    }
}

/** Pole + tlačítko. Hláška pod polem říká, proč se město nepřidalo. */
@Composable
private fun PridatMestoFormular(
    text: String,
    pridavaSe: Boolean,
    hlaseni: HlaseniPridani?,
    onTextZmena: (String) -> Unit,
    onPridat: () -> Unit
) {
    Column(modifier = Modifier.padding(top = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text,
                onValueChange = onTextZmena,
                label = { Text(stringResource(R.string.mesto_pole_label)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onPridat() }),
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Button(onClick = onPridat, enabled = text.isNotBlank() && !pridavaSe) {
                Text(stringResource(R.string.mesto_pridat))
            }
        }
        if (hlaseni != null) {
            Text(
                text = when (hlaseni) {
                    is HlaseniPridani.Nenalezeno -> stringResource(R.string.mesto_nenalezeno, hlaseni.dotaz)
                    is HlaseniPridani.UzExistuje -> stringResource(R.string.mesto_uz_existuje, hlaseni.nazev)
                    is HlaseniPridani.ChybaSite -> stringResource(hlaseni.duvod.textProUzivatele())
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// Názvy měst jsou data, ne texty rozhraní – proto smějí být v kódu. Jen pro náhledy.
internal val ukazkovaMesta = listOf(
    MestoSPocasim(
        mesto = Mesto(id = 1, nazev = "Zlín", sirka = 49.2265, delka = 17.6683),
        pocasi = MeteoZaznam(
            cas = LocalDateTime.of(2026, 12, 1, 8, 30),
            teplotaC = -3.9,
            vlhkostProcent = 78,
            rychlostVetruKmH = 6.2,
            stav = StavPocasi.POLOJASNO
        )
    ),
    MestoSPocasim(
        mesto = Mesto(id = 2, nazev = "Brno", sirka = 49.1951, delka = 16.6068),
        pocasi = MeteoZaznam(
            cas = LocalDateTime.of(2026, 12, 1, 8, 30),
            teplotaC = 1.2,
            vlhkostProcent = 85,
            rychlostVetruKmH = 12.0,
            stav = StavPocasi.MLHA
        )
    ),
    MestoSPocasim(
        mesto = Mesto(id = 3, nazev = "Uherské Hradiště", sirka = 49.0698, delka = 17.4597),
        pocasi = null
    )
)

@Preview(name = "Seznam — data", showBackground = true)
@Preview(name = "Seznam — tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SeznamMestObsahPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Seznam — načítání", showBackground = true)
@Composable
private fun SeznamMestObsahNacitaniPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta.map { it.copy(pocasi = null) }, nacitaSe = true),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Seznam — chyba, data zůstala", showBackground = true)
@Composable
private fun SeznamMestObsahChybaPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = ukazkovaMesta, chyba = DuvodSelhani.BEZ_PRIPOJENI),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Seznam — město už existuje", showBackground = true)
@Composable
private fun SeznamMestObsahDuplikatPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(
                mesta = ukazkovaMesta,
                noveMesto = "Zlín",
                hlaseniPridani = HlaseniPridani.UzExistuje("Zlín")
            ),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazatMesto = {}
        )
    }
}

@Preview(name = "Seznam — prázdný", showBackground = true)
@Composable
private fun SeznamMestObsahPrazdnyPreview() {
    MeteoDenikTheme {
        SeznamMestObsah(
            stav = MestaUiState(mesta = emptyList()),
            onZkusitZnovu = {},
            onMestoKliknuto = {},
            onSmazatMesto = {}
        )
    }
}
