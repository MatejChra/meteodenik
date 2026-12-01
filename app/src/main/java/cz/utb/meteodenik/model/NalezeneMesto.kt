package cz.utb.meteodenik.model

/** Město nalezené geokódováním – z něj se dá přidat Mesto i se souřadnicemi. */
data class NalezeneMesto(
    val nazev: String,
    val kraj: String?,
    val stat: String?,
    val sirka: Double,
    val delka: Double
)
