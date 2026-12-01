package cz.utb.meteodenik.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R

// Cvičení 7.6 – opravená verze. Popis chyb A–D je v docs/lekce-07-debug.md.
// Vlastní malá třída: Mesto má od lekce 11 souřadnice, které tohle cvičení nepotřebuje.
private data class PolozkaMesta(val id: Int, val nazev: String)

@Composable
fun RozbityMestaSeznam(modifier: Modifier = Modifier) {

    // A: sledovaný stav místo obyčejné proměnné
    var novyNazev by rememberSaveable { mutableStateOf("") }
    // C: položky mají vlastní id, aby šel použít key (dva stejné názvy nespadnou)
    var mesta by remember {
        mutableStateOf(
            listOf("Zlín", "Brno", "Ostrava", "Olomouc")
                .mapIndexed { i, nazev -> PolozkaMesta(id = i + 1, nazev = nazev) }
        )
    }

    Column(modifier = modifier.padding(16.dp)) {

        OutlinedTextField(
            value = novyNazev,
            onValueChange = { novyNazev = it },
            label = { Text(stringResource(R.string.mesto_pole_label)) },        // D
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            if (novyNazev.isNotBlank()) {
                mesta = mesta + PolozkaMesta(
                    id = (mesta.maxOfOrNull { it.id } ?: 0) + 1,
                    nazev = novyNazev.trim()
                )
                novyNazev = ""
            }
        }) {
            Text(stringResource(R.string.mesto_pridat))                         // D
        }

        Text(
            text = pluralStringResource(R.plurals.mesta_pocet, mesta.size, mesta.size),  // D
            style = MaterialTheme.typography.labelLarge,
            // B: vnější mezera -> plocha -> vnitřní odsazení (modifikátory se čtou shora dolů)
            modifier = Modifier
                .padding(vertical = 8.dp)
                .background(
                    MaterialTheme.colorScheme.secondaryContainer,
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 12.dp, vertical = 4.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(mesta, key = { mesto -> mesto.id }) { mesto ->                 // C
                var rozbaleno by remember { mutableStateOf(false) }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { rozbaleno = !rozbaleno }
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = mesto.nazev, modifier = Modifier.weight(1f))
                            TextButton(onClick = { mesta = mesta.filterNot { it.id == mesto.id } }) {
                                Text(stringResource(R.string.mesto_smazat))              // D
                            }
                        }
                        if (rozbaleno) {
                            Text(
                                text = stringResource(R.string.mesto_poznamka_teplota),  // D
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}
