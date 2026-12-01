package cz.utb.meteodenik.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// DTO = zápis cizí smlouvy: jména a typy přesně podle odpovědi Open-Meteo.
// Pole, která nepotřebuji (generationtime_ms…), vynechávám – přeskočí je ignoreUnknownKeys.
@Serializable
data class PredpovedDto(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val elevation: Double,
    @SerialName("current_units") val jednotky: JednotkyDto,
    val current: AktualneDto
)

@Serializable
data class JednotkyDto(
    @SerialName("temperature_2m") val teplota: String,
    @SerialName("wind_speed_10m") val vitr: String
)

@Serializable
data class AktualneDto(
    val time: String,                                           // text, na datum ho převede až mapper
    val interval: Int,
    @SerialName("temperature_2m") val teplotaC: Double,
    @SerialName("relative_humidity_2m") val vlhkostProcent: Int,
    @SerialName("weather_code") val kodPocasi: Int,             // číselník WMO
    @SerialName("wind_speed_10m") val rychlostVetruKmH: Double
)
