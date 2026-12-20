package cz.utb.meteodenik.ui.provider

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.MestoZProvideru

/** Cvičení 10.2: tři tlačítka a pod nimi výsledek čtení z MestaProvideru přes ContentResolver. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderTestSekce(
    modifier: Modifier = Modifier,
    viewModel: ProviderTestViewModel = hiltViewModel()
) {
    val vysledek by viewModel.vysledek.collectAsStateWithLifecycle()
    Column(modifier = modifier) {
        Text(stringResource(R.string.provider_titulek), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = viewModel::vsechnaMesta) { Text(stringResource(R.string.provider_vsechna)) }
            OutlinedButton(onClick = viewModel::mestoCislo2) { Text(stringResource(R.string.provider_mesto_2)) }
            OutlinedButton(onClick = viewModel::neznamaCesta) { Text(stringResource(R.string.provider_neznama)) }
        }
        val text = when (val v = vysledek) {
            ProviderVysledek.Zadny -> ""
            is ProviderVysledek.Radky ->
                if (v.mesta.isEmpty()) stringResource(R.string.provider_prazdne)
                else v.mesta.map { radek(it) }.joinToString("\n")
            is ProviderVysledek.Chyba -> v.text
        }
        Text(
            text = text,
            color = if (vysledek is ProviderVysledek.Chyba) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}

@Composable
private fun radek(m: MestoZProvideru): String =
    if (m.teplota == null) stringResource(R.string.provider_radek_bez_mereni, m.id, m.nazev)
    else stringResource(R.string.provider_radek, m.id, m.nazev, m.teplota)
