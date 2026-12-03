package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

// MestoSPocasim se přesunulo do model. vybraneMestoId zmizelo – otevřené město nese navigační cesta Detail(mestoId).
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS,   // z DataStore
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null,
    // Formulář přidání (cvičení 12.1) – město se uloží do Roomu, seznam se doplní sám přes Flow.
    val noveMesto: String = "",
    val pridavaSe: Boolean = false,
    val hlaseniPridani: HlaseniPridani? = null
)

/** Proč se město nepřidalo. Text z toho dělá až UI (strings.xml). */
sealed interface HlaseniPridani {
    data class Nenalezeno(val dotaz: String) : HlaseniPridani
    data class UzExistuje(val nazev: String) : HlaseniPridani
    data class ChybaSite(val duvod: DuvodSelhani) : HlaseniPridani
}
