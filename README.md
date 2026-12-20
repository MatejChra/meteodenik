# MeteoDeník

Android aplikace v Kotlinu a Jetpack Compose, kterou jsem dělal v předmětu Mobilní technologie (UTB FAI).
Sleduje počasí ve městech, která si uživatel přidá.

## Co aplikace umí

- seznam měst s aktuální teplotou a počasím z Open-Meteo, detail města
- přidání města podle názvu (geokódování) a smazání
- funguje i offline: data se ukládají do databáze a obnoví se, až je síť
- přepínání °C / °F, volba se pamatuje i po restartu
- zjištění přibližné polohy (s žádostí o oprávnění)
- automatická aktualizace počasí na pozadí
- export seznamu do CSV a jeho sdílení do jiné aplikace
- obrázek k městu vybraný ze souborů telefonu
- čeština a angličtina

## Použité technologie

Compose, Navigation, ViewModel + StateFlow, Retrofit, Room, DataStore, Hilt, WorkManager, FileProvider
a vlastní ContentProvider.

Min. Android 8.0 (API 26), cílové API 36. Spuštění: otevřít v Android Studiu a dát Run, žádný API klíč není potřeba.

## Lekce

- 03–04: základ projektu, Kotlin (protokol v [`pitva-protokol.md`](pitva-protokol.md))
- 05: životní cyklus aktivity
- 06: manifest, texty v cs/en, oprávnění k poloze
- 07: UI v Compose
- 08: stav, ViewModel a navigace
- 09: práce na pozadí (korutiny, WorkManager)
- 10: sdílení dat (FileProvider, výběr souboru, ContentProvider)
- 11: síť a REST API (Retrofit, Open-Meteo)
- 12: Room, DataStore, Hilt, offline režim

Každá lekce má svou větev `lekce-NN-…` sloučenou do `main`. Poznámky a snímky z cvičení jsou ve složce
[`docs/`](docs/).

Autor: Matěj Chrastina
