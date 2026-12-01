# Lekce 11 – cvičení 11.1: skutečná data z Open-Meteo

Emulátor Pixel_8_API_36, 1. 12. 2026 ráno, debug build.

## curl (nejdřív API, pak kód)

```
curl.exe -s "https://api.open-meteo.com/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto"
```

Vrátilo JSON s objektem `current`, Zlín `"temperature_2m":-3.9`, `"weather_code":2`. V aplikaci o pár minut později −3,7 °C (Open-Meteo měří po 15 minutách, takže se to o desetiny liší).

## Co aplikace ukazuje

| Seznam | Detail (Zlín) |
|---|---|
| ![seznam](lekce-11-seznam.png) | ![detail](lekce-11-detail.png) |

- U každého města teplota s jedním desetinným místem a slovní popis z `strings.xml` (`StavPocasi.popis()` je `when` bez `else`).
- Detail má navíc vlhkost, vítr a čas měření. Čas se formátuje podle jazyka aplikace (`FormatStyle.SHORT`), ne natvrdo.
- Desetinná čárka v češtině / tečka v angličtině jde sama z `%1$.1f` ve `strings.xml`.

## Požadavky (výpis z HttpLoggingInterceptoru, Logcat filtr `OkHttp`)

| Město | URL (zkráceno) | Kód | Doba | Velikost těla |
|---|---|---|---|---|
| Zlín | `/v1/forecast?latitude=49.2265&longitude=17.6683&current=temperature_2m%2C…&timezone=auto` | 200 | 789 ms | 482 B |
| Brno | `…latitude=49.1951&longitude=16.6068…` | 200 | 41 ms | 482 B |
| Ostrava | `…latitude=49.8209&longitude=18.2625…` | 200 | 30 ms | 482 B |

URL je stejná jako v curl, jen čárky jsou zakódované jako `%2C`. První požadavek je delší, protože se navazuje TLS spojení, další dva ho už znovu používají (jeden sdílený `OkHttpClient`).

Po kliknutí na město se **žádný čtvrtý požadavek neposlal** – `DetailViewModel` se ptá stejného `Repozitare.meteo` a to vrátí záznam z cache (10 minut). Tlačítko Obnovit cache obchází (`vynutitObnovu = true`) a pošle zase tři požadavky.

> Snímek z Network Inspectoru (App Inspection) je potřeba udělat ručně v Android Studiu – hodnoty v něm odpovídají tabulce výše.

## Proč tři vrstvy

`PredpovedDto` (jak to posílá server) → `MeteoZaznam` (moje: výčet `StavPocasi` místo čísla, `LocalDateTime` místo textu, `jePodNulou`) → `MestaUiState`. `MestaViewModel` nezná Retrofit ani DTO, jen rozhraní `MeteoRepository`.
