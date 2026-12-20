package cz.utb.meteodenik.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.util.Log
import cz.utb.meteodenik.data.local.MestoDao
import cz.utb.meteodenik.data.local.MestoEntity
import cz.utb.meteodenik.data.local.MestoProProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Cvičení 10.2: vlastní ContentProvider nad Roomem, exported="false".
 * Není to datová vrstva aplikace – ta čte přes MeteoRepository. Provider je ukázka „jak by data šla ven“.
 */
class MestaProvider : ContentProvider() {

    private companion object {
        const val KOD_SEZNAM = 1
        const val KOD_JEDEN = 2
        val VYCHOZI_SLOUPCE = arrayOf(
            MestaKontrakt.SLOUPEC_ID, MestaKontrakt.SLOUPEC_NAZEV, MestaKontrakt.SLOUPEC_TEPLOTA
        )
    }

    /** Hilt do ContentProvideru vkládat neumí (není mezi @AndroidEntryPoint třídami) – provider si o DAO řekne sám. */
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface MestaProviderVstup {
        fun mestoDao(): MestoDao
    }

    // DAO beru líně až při prvním dotazu, ne v onCreate(): onCreate() běží při startu procesu ještě před
    // Application.onCreate() (Hilt by tam ještě nemusel mít graf hotový) a každá práce v něm zpomaluje start
    // celé aplikace. DAO je z téže singleton databáze jako v MeteoRepositoryImpl, takže Room změnu
    // zapsanou přes provider pozná a seznam v UI se obnoví sám.
    private val dao: MestoDao by lazy {
        val aplikace = requireNotNull(context).applicationContext
        EntryPointAccessors.fromApplication(aplikace, MestaProviderVstup::class.java).mestoDao()
    }

    private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(MestaKontrakt.AUTHORITY, MestaKontrakt.CESTA_MESTA, KOD_SEZNAM)
        addURI(MestaKontrakt.AUTHORITY, "${MestaKontrakt.CESTA_MESTA}/#", KOD_JEDEN)   // # = číslo
    }

    override fun onCreate(): Boolean {
        Log.d("Provider", "onCreate")     // v Logcatu je před „activity onCreate“ – velmi brzká inicializace
        return true
    }

    /** Systém ji smí zavolat i za klienta bez práva čtení – proto nevrací nic citlivého a nesahá na databázi. */
    override fun getType(uri: Uri): String? = when (matcher.match(uri)) {
        KOD_SEZNAM -> MestaKontrakt.TYP_SEZNAM
        KOD_JEDEN -> MestaKontrakt.TYP_JEDEN
        else -> null
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        // Selekci nepodporuju: zřetězený text od klienta do SQL nikdy nepustím (SQL injekce).
        // Řazení je vždy podle názvu, sortOrder klienta proto neřeším.
        if (selection != null) throw UnsupportedOperationException("MestaProvider nepodporuje selekci")
        val sloupce = projection ?: VYCHOZI_SLOUPCE       // MatrixCursor(null) by spadl
        val data: List<MestoProProvider> = when (val kod = matcher.match(uri)) {
            KOD_SEZNAM -> dao.mestaProProvider()
            KOD_JEDEN -> dao.mestoProProvider(ContentUris.parseId(uri).toInt())   // parseId, ne lastPathSegment do SQL
            else -> throw IllegalArgumentException("Neznámé URI: $uri (kód $kod)")
        }
        // Kurzor přesně ve sloupcích, které klient chtěl – ve stejném pořadí jako v projekci.
        val cursor = MatrixCursor(sloupce, data.size)
        data.forEach { m ->
            val radek = cursor.newRow()
            sloupce.forEach { jmeno ->
                radek.add(
                    when (jmeno) {
                        MestaKontrakt.SLOUPEC_ID -> m.id.toLong()
                        MestaKontrakt.SLOUPEC_NAZEV -> m.nazev
                        MestaKontrakt.SLOUPEC_SIRKA -> m.sirka
                        MestaKontrakt.SLOUPEC_DELKA -> m.delka
                        MestaKontrakt.SLOUPEC_TEPLOTA -> m.teplota       // null = neměřeno
                        else -> throw IllegalArgumentException("Neznámý sloupec: $jmeno")
                    }
                )
            }
        }
        // Kurzor se přihlásí k odběru změn adresy (insert/delete níže je ohlásí přes notifyChange).
        context?.contentResolver?.let { cursor.setNotificationUri(it, uri) }
        return cursor
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        require(matcher.match(uri) == KOD_SEZNAM) { "Vkládat lze jen do ${MestaKontrakt.URI_MESTA}" }
        val hodnoty = values ?: throw IllegalArgumentException("Chybí hodnoty")
        val nazev = hodnoty.getAsString(MestaKontrakt.SLOUPEC_NAZEV)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_NAZEV}")
        val sirka = hodnoty.getAsDouble(MestaKontrakt.SLOUPEC_SIRKA)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_SIRKA}")
        val delka = hodnoty.getAsDouble(MestaKontrakt.SLOUPEC_DELKA)
            ?: throw IllegalArgumentException("Chybí sloupec ${MestaKontrakt.SLOUPEC_DELKA}")
        val noveId = dao.vlozMestoBlokujici(MestoEntity(nazev = nazev, sirka = sirka, delka = delka))
        if (noveId == -1L) return null               // město s tímto názvem už v databázi je
        context?.contentResolver?.notifyChange(MestaKontrakt.URI_MESTA, null)
        return ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, noveId)
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        require(matcher.match(uri) == KOD_JEDEN) { "Mazat lze jen jedno město: mesta/<id>" }
        val smazano = dao.smazMestoBlokujici(ContentUris.parseId(uri).toInt())
        if (smazano > 0) context?.contentResolver?.notifyChange(MestaKontrakt.URI_MESTA, null)
        return smazano
    }

    // update() poctivě nepodporuju: přejmenování města by rozbilo vazbu na souřadnice (ty se hledají
    // podle názvu přes geokódování) a sloupec teplota je odvozený z měření, ne uložený u města.
    // Výjimka je lepší než tiše vrátit 0 – klient hned ví, že operace neexistuje.
    override fun update(
        uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?
    ): Int = throw UnsupportedOperationException("MestaProvider je jen pro čtení, vkládání a mazání")
}
