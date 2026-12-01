package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.time.format.DateTimeParseException
import kotlin.coroutines.cancellation.CancellationException

private const val TAG = "Sit"

/**
 * Jediné místo v aplikaci, kde se chytají síťové výjimky.
 * Pořadí je závazné: CancellationException první (a poslat dál), IOException poslední.
 */
internal suspend fun <T> bezpecneVolani(blok: suspend () -> T): VysledekSite<T> =
    try {
        VysledekSite.Uspech(blok())
    } catch (e: CancellationException) {
        throw e                                  // zrušení korutiny NIKDY nespolknout
    } catch (e: UnknownHostException) {
        selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
    } catch (e: ConnectException) {
        // Adresu znám z DNS cache, ale spojení nejde navázat – v praxi hned po vypnutí sítě (viz 11.2).
        selhani(DuvodSelhani.BEZ_PRIPOJENI, e)
    } catch (e: SocketTimeoutException) {
        selhani(DuvodSelhani.SERVER_NEODPOVIDA, e)
    } catch (e: HttpException) {
        selhani(
            when {
                e.code() == 429 -> DuvodSelhani.PRILIS_MNOHO_DOTAZU
                e.code() in 400..499 -> DuvodSelhani.CHYBA_POZADAVKU
                else -> DuvodSelhani.CHYBA_SERVERU
            },
            e
        )
    } catch (e: SerializationException) {
        selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)
    } catch (e: DateTimeParseException) {
        selhani(DuvodSelhani.NEPLATNA_ODPOVED, e)
    } catch (e: IOException) {
        selhani(DuvodSelhani.JINA_CHYBA_SITE, e)
    }

// Technický důvod jde do Logcatu (pro mě, filtr tag:Sit), uživatel uvidí jen text ze strings.xml.
private fun selhani(duvod: DuvodSelhani, e: Exception): VysledekSite.Selhani {
    Log.w(TAG, "$duvod <- ${e::class.java.simpleName}: ${e.message}")
    return VysledekSite.Selhani(duvod)
}
