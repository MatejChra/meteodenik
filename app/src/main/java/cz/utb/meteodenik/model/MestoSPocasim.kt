package cz.utb.meteodenik.model

/** Přesunuto z ui/mesta: datová vrstva ho musí umět vyrobit, aniž by znala balíček ui. */
data class MestoSPocasim(
    val mesto: Mesto,
    val pocasi: MeteoZaznam? = null      // null = pro toto město zatím není měření
)
