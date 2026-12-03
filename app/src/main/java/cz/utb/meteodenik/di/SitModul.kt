package cz.utb.meteodenik.di

import cz.utb.meteodenik.BuildConfig
import cz.utb.meteodenik.data.remote.GeoApi
import cz.utb.meteodenik.data.remote.MeteoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

/** Totéž co object Sit z lekce 11, jen jako recepty pro Hilt. */
@Module
@InstallIn(SingletonComponent::class)
object SitModul {

    private const val URL_PREDPOVED = "https://api.open-meteo.com/"          // musí končit lomítkem
    private const val URL_GEOKODOVANI = "https://geocoding-api.open-meteo.com/"

    @Provides
    @Singleton
    fun poskytniJson(): Json = Json {
        ignoreUnknownKeys = true      // neznámá pole ze serveru převod neshodí
        coerceInputValues = true
    }

    // Jeden sdílený klient pro obě API – drží spojení a vlákna.
    @Provides
    @Singleton
    fun poskytniKlienta(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {      // celé odpovědi v Logcatu jen v debug buildu
                addInterceptor(HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                })
            }
        }
        .build()

    /** Dvě instance stejného typu Retrofit -> rozlišit jménem @Named. */
    @Provides
    @Singleton
    @Named("predpoved")
    fun poskytniRetrofitPredpoved(klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_PREDPOVED)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    @Named("geokodovani")
    fun poskytniRetrofitGeo(klient: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(URL_GEOKODOVANI)
            .client(klient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @Provides
    @Singleton
    fun poskytniMeteoApi(@Named("predpoved") retrofit: Retrofit): MeteoApi =
        retrofit.create(MeteoApi::class.java)

    @Provides
    @Singleton
    fun poskytniGeoApi(@Named("geokodovani") retrofit: Retrofit): GeoApi =
        retrofit.create(GeoApi::class.java)
}
