package cz.utb.meteodenik.data

import android.util.Log
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named
import kotlin.random.Random

/**
 * Cvičení 9.1: simulace blokující knihovny třetí strany (Thread.sleep schválně zůstává).
 * Main-safe: přepnutí na IO si řeší sama, takže ji smí volat kdokoli i z hlavního vlákna.
 */
class HistorieZdroj @Inject constructor(
    @Named("io") private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun tydenniHistorie(nazevMesta: String): List<Double> = withContext(ioDispatcher) {
        Log.d(TAG, "withContext začátek: ${Thread.currentThread().name}")
        Thread.sleep(2000)                                    // blokuje vlákno z poolu IO, ne main
        if (Random.nextInt(4) == 0) error("Historie není k dispozici")
        val hodnoty = List(7) { Random.nextDouble(-5.0, 28.0) }
        Log.d(TAG, "withContext konec: ${Thread.currentThread().name} ($nazevMesta)")
        hodnoty
    }

    companion object {
        const val TAG = "Historie"
    }
}
