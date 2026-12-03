package cz.utb.meteodenik.ui.mesta

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.model.MestoSPocasim

// MestoSPocasim se přesunulo do model. vybraneMestoId zmizelo – otevřené město nese navigační cesta Detail(mestoId).
data class MestaUiState(
    val mesta: List<MestoSPocasim> = emptyList(),
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS,   // z DataStore
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)
