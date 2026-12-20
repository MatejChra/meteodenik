package cz.utb.meteodenik.data

import android.net.Uri
import androidx.core.net.toUri

/** Cvičení 10.2: veřejný kontrakt MestaProvideru. Tohle by dostali cizí vývojáři, aby nepsali adresy ručně. */
object MestaKontrakt {
    const val AUTHORITY = "cz.utb.meteodenik.provider"
    const val CESTA_MESTA = "mesta"

    val URI_MESTA: Uri = "content://$AUTHORITY/$CESTA_MESTA".toUri()

    const val SLOUPEC_ID = "_id"          // konvence: primární klíč se jmenuje _id
    const val SLOUPEC_NAZEV = "nazev"
    const val SLOUPEC_SIRKA = "sirka"
    const val SLOUPEC_DELKA = "delka"
    const val SLOUPEC_TEPLOTA = "teplota" // jen pro čtení: poslední měření, null = neměřeno

    const val TYP_SEZNAM = "vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto"
    const val TYP_JEDEN = "vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto"
}
