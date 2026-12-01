package cz.utb.meteodenik.ui.mesta

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.DuvodSelhani

/** Jediné místo, kde se z důvodu selhání stává text pro uživatele. when bez else – nic nezapomenu. */
@StringRes
fun DuvodSelhani.textProUzivatele(): Int = when (this) {
    DuvodSelhani.BEZ_PRIPOJENI -> R.string.chyba_bez_pripojeni
    DuvodSelhani.SERVER_NEODPOVIDA -> R.string.chyba_server_neodpovida
    DuvodSelhani.PRILIS_MNOHO_DOTAZU -> R.string.chyba_prilis_mnoho_dotazu
    DuvodSelhani.CHYBA_POZADAVKU -> R.string.chyba_pozadavku
    DuvodSelhani.CHYBA_SERVERU -> R.string.chyba_serveru
    DuvodSelhani.NEPLATNA_ODPOVED -> R.string.chyba_neplatna_odpoved
    DuvodSelhani.JINA_CHYBA_SITE -> R.string.chyba_jina_site
}

/** Hláška bez tlačítka je jen oznámení bezmoci – proto vždy i Zkusit znovu (seznam i detail). */
@Composable
fun ChybovyRadek(
    duvod: DuvodSelhani,
    onZkusitZnovu: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(duvod.textProUzivatele()),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Button(onClick = onZkusitZnovu) {
            Text(stringResource(R.string.akce_zkusit_znovu))
        }
    }
}
