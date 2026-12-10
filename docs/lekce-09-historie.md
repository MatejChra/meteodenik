# Cvičení 9.1 – blokující načtení na main-safe korutinu

- **`data/HistorieZdroj`** dostal výchozí kód ze zadání a pak jsem ho opravil. `tydenniHistorie()` je teď `suspend`
  a celé tělo běží ve `withContext(ioDispatcher)`. `Thread.sleep(2000)` zůstal, protože zastupuje blokující
  knihovnu, kterou nemůžu přepsat. Dispatcher přichází z konstruktoru (`@Named("io")`).
- **`di/DispatcherModul`** poskytuje `@Named("io") CoroutineDispatcher = Dispatchers.IO`, stejným trikem jako dva
  Retrofity v `SitModul`.
- **`ui/mesta/HistorieUiState`** (`nacitaSe`, `hodnoty`, `chyba`) a **`HistorieViewModel`** (`@HiltViewModel`).
  `nactiHistorii()` chytá nejdřív `CancellationException` a posílá ji dál, teprve potom `Exception` jako chybový
  stav. `nacitaSe = false` se nastaví v obou cestách. `MestaViewModel` jsem nechal být, aby test z lekce 12
  zůstal beze změny.
- **`ui/mesta/HistorieSekce`**: tlačítko „Načti historii“ (během načítání zašedlé) a vedle něj kolečko.
  Pod ním je sedm hodnot v jednotce z DataStore, nebo „Chyba: …“. Sekce je v `SeznamMestObrazovka`
  nad `SeznamMestObsah`. Texty jsou v cs i en.

## Důkaz, že UI neztuhne (emulátor Medium Phone, API 36)

(b) Logcat, filtr `tag:Historie`:

```
ViewModel před voláním zdroje: main
withContext začátek: DefaultDispatcher-worker-2
withContext konec: DefaultDispatcher-worker-2 (Zlín)
Po try/catch: main
```

ViewModel běží na `main`, blokující sleep na vlákně z poolu IO a po návratu je korutina zase na `main`.

(a) Čtyři města se vejdou na obrazovku, takže se seznam nemá kam scrollovat. Místo toho jsem během dvou
sekund načítání přepnul °C/°F a táhl po seznamu. Jednotky se přepnuly okamžitě, ještě během točení kolečka,
a v Logcatu nebyl žádný řádek „Skipped … frames“. Pro srovnání: se `Thread.sleep(2000)` na hlavním vlákně
(krok 3 průchodu) jich bylo 121.

Další ověření:
- Zhruba v každém čtvrtém pokusu se místo hodnot ukáže „Chyba: Historie není k dispozici“. Kolečko zmizí
  a tlačítko je zase aktivní.
- Při otočení displeje během načítání načítání doběhlo a hodnoty zůstaly. ViewModel přežil, `onCleared`
  se nevypsal.

Text chyby („Historie není k dispozici“) jde přímo z `error()` v simulovaném zdroji, proto je i v anglické
verzi česky. Překládá se jen předpona „Chyba:“ / „Error:“.

| Načítání (mezitím přepnuto na °F) | Hodnoty | Chyba |
|---|---|---|
| ![](lekce-09-historie-nacitani.png) | ![](lekce-09-historie-hodnoty.png) | ![](lekce-09-historie-chyba.png) |
