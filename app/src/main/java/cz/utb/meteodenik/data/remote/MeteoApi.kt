package cz.utb.meteodenik.data.remote

import cz.utb.meteodenik.data.remote.dto.GeoOdpovedDto
import cz.utb.meteodenik.data.remote.dto.PredpovedDto
import retrofit2.http.GET
import retrofit2.http.Query

/** Popis té části Open-Meteo API, kterou MeteoDeník používá. Implementaci napíše Retrofit. */
interface MeteoApi {

    @GET("v1/forecast")                          // cesta bez lomítka na začátku
    suspend fun aktualniPocasi(
        @Query("latitude") sirka: Double,        // -> ?latitude=49.2265
        @Query("longitude") delka: Double,
        @Query("current") promenne: String = VYCHOZI_PROMENNE,
        @Query("timezone") casovaZona: String = "auto"   // čas měření podle místa, ne v UTC
    ): PredpovedDto

    companion object {
        const val VYCHOZI_PROMENNE =
            "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m"
    }
}

/** Geokódování běží na JINÉM hostiteli, proto samostatné rozhraní. */
interface GeoApi {

    @GET("v1/search")
    suspend fun najdiMesta(
        @Query("name") nazev: String,
        @Query("count") pocet: Int = 5,
        @Query("language") jazyk: String = "cs",
        @Query("format") format: String = "json"
    ): GeoOdpovedDto
}
