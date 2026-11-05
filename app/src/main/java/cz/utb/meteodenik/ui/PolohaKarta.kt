package cz.utb.meteodenik.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import cz.utb.meteodenik.R
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

private const val OPRAVNENI_POLOHA = Manifest.permission.ACCESS_COARSE_LOCATION

enum class StavOpravneni { NEZNAMY, ODMITNUTO, ODMITNUTO_NATRVALO, UDELENO }

data class Souradnice(val sirka: Double, val delka: Double)

private fun maOpravneni(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, OPRAVNENI_POLOHA) == PackageManager.PERMISSION_GRANTED

// Poslední známá přibližná poloha, nebo null (bez oprávnění, emulátor bez fixu, telefon v metru).
private fun nactiPolohu(context: Context): Souradnice? {
    if (!maOpravneni(context)) return null          // kontrola před každým čtením
    val locationManager = context.getSystemService(LocationManager::class.java) ?: return null
    return try {
        locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?.let { Souradnice(it.latitude, it.longitude) }
    } catch (e: SecurityException) {
        null                                          // oprávnění mezitím odebráno
    }
}

@Composable
fun PolohaKarta(onPolohaPovolena: () -> Unit) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var stav by remember {
        mutableStateOf(if (maOpravneni(context)) StavOpravneni.UDELENO else StavOpravneni.NEZNAMY)
    }
    var zobrazitVysvetleni by remember { mutableStateOf(false) }
    var obnoveni by remember { mutableIntStateOf(0) }

    val spoustec = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { povoleno ->
        stav = when {
            povoleno -> StavOpravneni.UDELENO
            activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
                -> StavOpravneni.ODMITNUTO
            else -> StavOpravneni.ODMITNUTO_NATRVALO
        }
        if (povoleno) onPolohaPovolena()
    }

    // Návrat z Nastavení: uživatel tam mohl oprávnění mezitím povolit nebo odebrat.
    val aktualniOnPolohaPovolena by rememberUpdatedState(onPolohaPovolena)
    val lifecycle = (activity as? LifecycleOwner)?.lifecycle
    DisposableEffect(lifecycle) {
        val pozorovatel = LifecycleEventObserver { _, udalost ->
            if (udalost == Lifecycle.Event.ON_RESUME) {
                val povoleno = maOpravneni(context)
                if (povoleno && stav != StavOpravneni.UDELENO) {
                    stav = StavOpravneni.UDELENO
                    aktualniOnPolohaPovolena()
                } else if (!povoleno && stav == StavOpravneni.UDELENO) {
                    stav = StavOpravneni.NEZNAMY
                }
                obnoveni++                            // znovu načíst polohu
            }
        }
        lifecycle?.addObserver(pozorovatel)
        onDispose { lifecycle?.removeObserver(pozorovatel) }
    }

    val poloha = remember(stav, obnoveni) {
        if (stav == StavOpravneni.UDELENO) nactiPolohu(context) else null
    }

    PolohaKartaObsah(
        stav = stav,
        zobrazitVysvetleni = zobrazitVysvetleni,
        poloha = poloha,
        onZjistit = {
            val potrebaVysvetlit = activity != null && ActivityCompat
                .shouldShowRequestPermissionRationale(activity, OPRAVNENI_POLOHA)
            if (potrebaVysvetlit) zobrazitVysvetleni = true
            else spoustec.launch(OPRAVNENI_POLOHA)
        },
        onPokracovat = {
            zobrazitVysvetleni = false
            spoustec.launch(OPRAVNENI_POLOHA)
        },
        onOtevritNastaveni = {
            context.startActivity(
                Intent(
                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        }
    )
}

@Composable
fun PolohaKartaObsah(
    stav: StavOpravneni,
    zobrazitVysvetleni: Boolean,
    poloha: Souradnice?,
    onZjistit: () -> Unit,
    onPokracovat: () -> Unit,
    onOtevritNastaveni: () -> Unit,
) {
    Column(modifier = Modifier.padding(16.dp)) {
        when (stav) {
            StavOpravneni.UDELENO -> {
                Text(stringResource(R.string.poloha_povolena))
                Text(
                    text = if (poloha == null) {
                        stringResource(R.string.poloha_neznama)
                    } else {
                        stringResource(R.string.poloha_souradnice, poloha.sirka, poloha.delka)
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            StavOpravneni.ODMITNUTO_NATRVALO -> {
                Text(
                    text = stringResource(R.string.poloha_bez_opravneni),
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                Button(onClick = onOtevritNastaveni) {
                    Text(stringResource(R.string.otevrit_nastaveni))
                }
            }

            StavOpravneni.NEZNAMY, StavOpravneni.ODMITNUTO -> if (zobrazitVysvetleni) {
                Text(stringResource(R.string.poloha_vysvetleni))
                Spacer(Modifier.height(8.dp))
                Button(onClick = onPokracovat) { Text(stringResource(R.string.poloha_pokracovat)) }
            } else {
                Button(onClick = onZjistit) { Text(stringResource(R.string.poloha_zjistit)) }
            }
        }
    }
}

@Preview(name = "Světlý", showBackground = true)
@Preview(name = "Tmavý", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PolohaKartaPreview() {
    MeteoDenikTheme {
        Surface {
            Column {
                PolohaKartaObsah(StavOpravneni.NEZNAMY, false, null, {}, {}, {})
                PolohaKartaObsah(StavOpravneni.ODMITNUTO, true, null, {}, {}, {})
                PolohaKartaObsah(StavOpravneni.ODMITNUTO_NATRVALO, false, null, {}, {}, {})
                PolohaKartaObsah(StavOpravneni.UDELENO, false, Souradnice(49.2265, 17.6683), {}, {}, {})
                PolohaKartaObsah(StavOpravneni.UDELENO, false, null, {}, {}, {})
            }
        }
    }
}
