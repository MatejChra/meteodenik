# MeteoDeník

MeteoDeník je Android aplikace v Kotlinu a Jetpack Compose pro sledování počasí ve vybraných městech.

## Funkce

- seznam měst s aktuální teplotou a počasím z Open-Meteo, detail města
- přidání města podle názvu (geokódování) a jeho odebrání
- offline režim: data se ukládají do lokální databáze a obnovují se po připojení k síti
- přepínání jednotek °C / °F, volba se ukládá i po restartu aplikace
- zjištění přibližné polohy zařízení (s žádostí o oprávnění)
- automatická aktualizace počasí na pozadí
- export seznamu měst do CSV a jeho sdílení do jiné aplikace
- přiřazení obrázku k městu ze souborů zařízení
- lokalizace do češtiny a angličtiny

## Použité technologie

Compose, Navigation, ViewModel + StateFlow, Retrofit, Room, DataStore, Hilt, WorkManager, FileProvider
a vlastní ContentProvider.

Minimální verze Android 8.0 (API 26), cílové API 36. Projekt se otevře v Android Studiu a spustí přes Run,
API klíč není potřeba.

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

Každá lekce je ve vlastní větvi `lekce-NN-…`, sloučené do `main`. Poznámky a snímky z cvičení jsou ve složce
[`docs/`](docs/).

Autor: Matěj Chrastina
