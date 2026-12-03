package cz.utb.meteodenik.ui.mesta

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.ui.popis
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

@Composable
fun MestoKarta(
    radek: MestoSPocasim,
    jednotka: JednotkaTeploty,         // z DataStore – přepočet °C/°F dělá UI
    onSmazat: () -> Unit,              // karta neví, jak se maže – jen to ohlásí
    modifier: Modifier = Modifier
) {
    val mesto = radek.mesto
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)                 // clip před background, jinak čtverec
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .semantics { contentDescription = mesto.nazev },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = mesto.nazev.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = mesto.nazev,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // „-3,7 °C · polojasno“ – teplota v jednotce z nastavení, popis stavu ze strings.xml.
                val pocasi = radek.pocasi
                Text(
                    text = if (pocasi != null) {
                        stringResource(
                            R.string.mesto_pocasi,
                            teplotaText(pocasi.teplotaC, jednotka),
                            stringResource(pocasi.stav.popis())
                        )
                    } else {
                        stringResource(R.string.mesto_teplota_neznama)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // cíl dotyku aspoň 48 × 48 dp (pojistka navíc k výchozí velikosti TextButtonu)
            val popisSmazat = stringResource(R.string.mesto_smazat_popis, mesto.nazev)
            TextButton(
                onClick = onSmazat,
                modifier = Modifier
                    .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                    .semantics { contentDescription = popisSmazat }
            ) {
                Text(text = stringResource(R.string.mesto_smazat))
            }
        }
    }
}

@Preview(name = "Karta — světlá", showBackground = true)
@Preview(name = "Karta — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MestoKartaPreview() {
    MeteoDenikTheme {
        Column(modifier = Modifier.padding(16.dp)) {
            MestoKarta(radek = ukazkovaMesta[0], jednotka = JednotkaTeploty.CELSIUS, onSmazat = {})
            Spacer(modifier = Modifier.height(8.dp))
            MestoKarta(radek = ukazkovaMesta[1], jednotka = JednotkaTeploty.FAHRENHEIT, onSmazat = {})
        }
    }
}
