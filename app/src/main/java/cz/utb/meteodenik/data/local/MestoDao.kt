package cz.utb.meteodenik.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MestoDao {

    /** ČTENÍ = Flow. Room sám vydá novou hodnotu po každé změně tabulek. */
    @Transaction
    @Query("SELECT * FROM mesta ORDER BY nazev")
    fun sledujMestaSMerenimi(): Flow<List<MestoSMerenimi>>

    /** Jednorázové čtení (obnova v Repository) = suspend. */
    @Query("SELECT * FROM mesta ORDER BY nazev")
    suspend fun nactiMesta(): List<MestoEntity>

    /** ZÁPIS = suspend. IGNORE: duplicitní název tiše nic neudělá, vrátí -1. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun vlozMesto(mesto: MestoEntity): Long

    /** Upsert = vlož, nebo přepiš, pokud řádek s tímto klíčem už existuje. */
    @Upsert
    suspend fun ulozZaznam(zaznam: ZaznamEntity)

    @Delete
    suspend fun smazMesto(mesto: MestoEntity)

    // ── Lekce 10: jen pro MestaProvider ─────────────────────────────────────────────
    // Metody NEJSOU suspend: rozhraní ContentProvideru je synchronní (query() musí kurzor vrátit hned)
    // a korutinu v něm nemám kde spustit. Room je dovolí, jen hlídá, aby se nevolaly z hlavního vlákna.
    // Mimo provider je nepoužívám – aplikace čte přes Flow a suspend metody výše.

    @Query(
        """
        SELECT m.id AS id, m.nazev AS nazev, m.zem_sirka AS sirka, m.zem_delka AS delka,
               (SELECT z.teplota_c FROM zaznamy z
                 WHERE z.mesto_id = m.id
                 ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota
        FROM mesta m
        ORDER BY m.nazev
        """
    )
    fun mestaProProvider(): List<MestoProProvider>

    @Query(
        """
        SELECT m.id AS id, m.nazev AS nazev, m.zem_sirka AS sirka, m.zem_delka AS delka,
               (SELECT z.teplota_c FROM zaznamy z
                 WHERE z.mesto_id = m.id
                 ORDER BY z.zmereno_v DESC LIMIT 1) AS teplota
        FROM mesta m
        WHERE m.id = :id
        """
    )
    fun mestoProProvider(id: Int): List<MestoProProvider>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun vlozMestoBlokujici(mesto: MestoEntity): Long      // -1 = město s tímto názvem už je

    @Query("DELETE FROM mesta WHERE id = :id")
    fun smazMestoBlokujici(id: Int): Int                  // počet smazaných řádků
}
