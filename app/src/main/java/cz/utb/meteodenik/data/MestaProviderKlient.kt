package cz.utb.meteodenik.data

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/** Jeden řádek přečtený z MestaProvideru (jméno počítá s bonusem 10.4). */
data class MestoZProvideru(val id: Long, val nazev: String, val teplota: Double?)

/**
 * Cvičení 10.2: druhá strana rozhraní – čtení přes ContentResolver.
 * Potřebuje Context, proto je v datové vrstvě a ViewModel dostane jen tuhle třídu.
 */
@Singleton
class MestaProviderKlient @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /**
     * Blokující dotaz → vždy na Dispatchers.IO. Dotaz z vlastního procesu jde přímo na vlákno volajícího,
     * na main by Room vyhodil „Cannot access database on the main thread“.
     * Neznámá adresa vyhodí IllegalArgumentException z provideru – zachytává ji ViewModel.
     */
    suspend fun precti(uri: Uri): List<MestoZProvideru> = withContext(Dispatchers.IO) {
        val vysledek = mutableListOf<MestoZProvideru>()
        context.contentResolver.query(
            uri,
            arrayOf(MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV, MestaKontrakt.SLOUPEC_TEPLOTA),
            null, null,
            "${MestaKontrakt.SLOUPEC_NAZEV} ASC"
        )?.use { c ->                                          // use { } zavře kurzor i při výjimce
            val idxId = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_ID)
            val idxNazev = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_NAZEV)
            val idxTeplota = c.getColumnIndexOrThrow(MestaKontrakt.SLOUPEC_TEPLOTA)
            while (c.moveToNext()) {                           // kurzor začíná PŘED prvním řádkem
                vysledek += MestoZProvideru(
                    id = c.getLong(idxId),
                    nazev = c.getString(idxNazev),
                    teplota = if (c.isNull(idxTeplota)) null else c.getDouble(idxTeplota)
                )
            }
        }
        vysledek
    }

    /** MIME typ adresy; getType() nesahá na databázi, je rychlá. */
    fun typ(uri: Uri): String? = context.contentResolver.getType(uri)
}
