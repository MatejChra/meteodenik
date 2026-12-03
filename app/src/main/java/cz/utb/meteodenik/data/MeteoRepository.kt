package cz.utb.meteodenik.data

import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import kotlinx.coroutines.flow.Flow

/** ViewModel zná jen tohle rozhraní – o Roomu, Retrofitu ani tvaru odpovědi serveru neví. */
interface MeteoRepository {
    /** ČTENÍ: živý pohled do databáze. Nikdy nevolá síť. */
    fun sledujMesta(): Flow<List<MestoSPocasim>>

    /** OBNOVA: síť -> zápis do databáze. null = úspěch, jinak důvod selhání. Data nevrací. */
    suspend fun obnovPocasi(vynutit: Boolean = false): DuvodSelhani?

    /** true = přidáno, false = takové město už v databázi je. */
    suspend fun pridejMesto(nalezene: NalezeneMesto): Boolean
    suspend fun smazMesto(mesto: Mesto)
    suspend fun najdiMesta(dotaz: String): VysledekSite<List<NalezeneMesto>>
}
