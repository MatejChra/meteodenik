# Lekce 12 – Room, DataStore, Hilt, offline-first

## Co se změnilo

- **Room** (`data/local/`): tabulky `mesta` a `zaznamy` (cizí klíč s CASCADE), `MestoDao` vrací `Flow`,
  zápisy jsou `suspend`. Schéma se exportuje do `app/schemas/…/1.json` a je v gitu.
- **DataStore** (`data/nastaveni/`): jednotka °C/°F a poslední otevřené město. Rozhraní `Nastaveni`,
  aby šlo v testu podstrčit fake.
- **Hilt** (`di/`, `MeteoAplikace`): databáze, Retrofit a Repository se tvoří na jednom místě.
  `poskytniDatabazi` se v Logcatu (tag `Databaze`) objeví jen jednou za běh procesu.
- **Offline-first**: UI čte jen z Roomu (`sledujMesta()`), síť (`obnovPocasi()`) jen zapisuje
  do databáze a vrací důvod selhání. Když síť nejde, zůstanou poslední uložená data a nahoře se ukáže
  chybový řádek se „Zkusit znovu“.
- Detail čte stejný Flow z Roomu, takže už nemá vlastní načítání ani chybu.
- Teplota se v DB drží vždy v °C, přepočet na °F dělá UI (`Teplota.kt`).
- Smazané: `MestaZdroj` a ruční `Sit.kt`, nahradily je Room a `SitModul`.
- Zatím je tu dočasně „seed“ Zlína, když je DB prázdná – přidávání měst přijde ve cvičení 12.1.

## První test

`MestaViewModelTest` – s `FakeMeteoRepository`, který vrátí `BEZ_PRIPOJENI`, ověří, že se chyba
dostane do `uiState` a `nacitaSe` je `false`. Spuštění: `./gradlew testDebugUnitTest`.

## Ověření na emulátoru (Pixel 8, API 36)

| Seznam z Roomu | °F i po force-stop | Detail | Start bez sítě |
|---|---|---|---|
| ![](lekce-12-seznam-room.png) | ![](lekce-12-fahrenheit-po-restartu.png) | ![](lekce-12-detail.png) | ![](lekce-12-offline-start.png) |

Při studeném startu se na chvilku ukazoval text „Zatím tu není žádné město“, než Room odpověděl – ten teď
při načítání skrývám.
