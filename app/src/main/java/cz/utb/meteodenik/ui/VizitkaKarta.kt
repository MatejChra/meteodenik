package cz.utb.meteodenik.ui

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// "Matěj Chrastina" -> "MC"
private fun inicialy(jmeno: String): String =
    jmeno.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.take(1).uppercase() }

@Composable
fun VizitkaKarta(
    jmeno: String,
    obor: String,
    email: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val popisAvatara = stringResource(R.string.vizitka_avatar_popis, jmeno)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)                       // nejdřív ořez, pak barva
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    // TalkBack přečte jméno, ne „M C“
                    .semantics { contentDescription = popisAvatara },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = inicialy(jmeno),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // weight(1f) – sloupec dostane jen zbytek řádku, dlouhý text se zalomí / zkrátí
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = jmeno,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = obor,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = stringResource(R.string.vizitka_email_popis, email),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun VizitkaKartaUkazka() {
    MeteoDenikTheme {
        VizitkaKarta(
            jmeno = "Matěj Chrastina",
            obor = "Informační technologie, 2. ročník",
            email = "m_chrastina@utb.cz",
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(name = "Vizitka — světlá", showBackground = true)
@Composable
private fun VizitkaKartaPreview() = VizitkaKartaUkazka()

@Preview(name = "Vizitka — tmavá", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VizitkaKartaTmavaPreview() = VizitkaKartaUkazka()

@Preview(name = "Vizitka — písmo 1.5×", showBackground = true, fontScale = 1.5f)
@Composable
private fun VizitkaKartaVelkePismoPreview() = VizitkaKartaUkazka()
