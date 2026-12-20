package cz.utb.meteodenik.data.local

/** Řádek pro MestaProvider: město a jeho poslední naměřená teplota (null = zatím neměřeno). */
data class MestoProProvider(
    val id: Int,
    val nazev: String,
    val sirka: Double,
    val delka: Double,
    val teplota: Double?
)
