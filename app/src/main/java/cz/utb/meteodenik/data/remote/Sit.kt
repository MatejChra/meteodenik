package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Dočasné místo, kde se síťová vrstva sestavuje. V lekci 12 ho nahradí Hilt. */
object Sit {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"          // musí končit lomítkem
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    private val json = Json {
        ignoreUnknownKeys = true      // neznámá pole ze serveru převod neshodí
        coerceInputValues = true      // null do pole s výchozí hodnotou -> výchozí hodnota
    }

    // Jeden sdílený klient pro obě API – drží spojení a vlákna.
    private val klient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {      // celé odpovědi v Logcatu jen v debug buildu
                addInterceptor(
                    HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    }
                )
            }
        }
        .build()

    private fun retrofit(zakladniUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(zakladniUrl)
        .client(klient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))  // malé j!
        .build()

    val meteoApi: MeteoApi by lazy { retrofit(URL_PREDPOVED).create(MeteoApi::class.java) }
    val geoApi: GeoApi by lazy { retrofit(URL_GEOKODOVANI).create(GeoApi::class.java) }
}
