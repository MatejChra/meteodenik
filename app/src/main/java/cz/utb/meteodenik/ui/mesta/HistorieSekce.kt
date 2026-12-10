package cz.utb.meteodenik.ui.mesta

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.work.WorkInfo
import androidx.work.WorkManager
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.prace.Planovac

/** Cvičení 9.1: tlačítko + tři stavy historie. Během načítání se seznam měst dál scrolluje. */
@Composable
fun HistorieSekce(
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier,
    viewModel: HistorieViewModel = hiltViewModel()
) {
    val stav by viewModel.stav.collectAsStateWithLifecycle()
    // Cvičení 9.2: stav úlohy čtu přímo z WorkManageru – Context do ViewModelu nedávám.
    val context = LocalContext.current
    val ulohy by remember(context) {
        WorkManager.getInstance(context).getWorkInfosForUniqueWorkFlow(Planovac.JMENO_HISTORIE)
    }.collectAsStateWithLifecycle(initialValue = emptyList<WorkInfo>())

    Column(modifier = modifier) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(onClick = { viewModel.nactiHistorii() }, enabled = !stav.nacitaSe) {
                Text(stringResource(R.string.historie_nacti))
            }
            OutlinedButton(onClick = { Planovac.naplanujHistorii(context) }) {
                Text(stringResource(R.string.historie_naplanovat))
            }
            if (stav.nacitaSe) CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
        Text(
            text = stringResource(
                R.string.historie_stav_ulohy,
                ulohy.firstOrNull()?.state?.name ?: stringResource(R.string.historie_stav_zadny)
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        val chyba = stav.chyba
        when {
            stav.nacitaSe -> Unit                                  // indikátor je vedle tlačítka
            chyba != null -> Text(
                text = stringResource(R.string.historie_chyba, chyba),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 4.dp)
            )
            stav.hodnoty.isNotEmpty() -> {
                val texty = stav.hodnoty.map { teplotaText(it, jednotka) }
                Text(
                    text = stringResource(R.string.historie_hodnoty, texty.joinToString(" · ")),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}
