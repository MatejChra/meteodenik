package cz.utb.meteodenik.ui.mesta

/** Tři stavy historie: načítá se / hodnoty / chyba. S MestaUiState nesouvisí, proto zvlášť. */
data class HistorieUiState(
    val nacitaSe: Boolean = false,
    val hodnoty: List<Double> = emptyList(),
    val chyba: String? = null
)
