package cz.utb.meteodenik.ui.mesta

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import cz.utb.meteodenik.R
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty

/** Text teploty v jednotce z nastavení. V databázi jsou vždy °C, přepočet patří do UI. */
@Composable
fun teplotaText(stupneC: Double, jednotka: JednotkaTeploty): String {
    val hodnota = when (jednotka) {
        JednotkaTeploty.CELSIUS -> stupneC
        JednotkaTeploty.FAHRENHEIT -> stupneC * 9.0 / 5.0 + 32.0
    }
    val symbol = stringResource(
        when (jednotka) {
            JednotkaTeploty.CELSIUS -> R.string.jednotka_celsius
            JednotkaTeploty.FAHRENHEIT -> R.string.jednotka_fahrenheit
        }
    )
    return stringResource(R.string.teplota_s_jednotkou, hodnota, symbol)
}

@Composable
fun Teplota(
    stupneC: Double,
    jednotka: JednotkaTeploty,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    color: Color = Color.Unspecified
) {
    Text(text = teplotaText(stupneC, jednotka), modifier = modifier, style = style, color = color)
}
