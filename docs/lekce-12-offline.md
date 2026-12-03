# Cvičení 12.2 – Repository na offline-first

Rozdělení Repository dělá už „Udělejte teď“: `sledujMesta(): Flow` čte jen z Roomu,
`obnovPocasi(): DuvodSelhani?` stáhne data, zapíše je do Roomu (jen ve větvi `Uspech`) a vrátí
jen případný důvod selhání. Cache v paměti z lekce 11 je pryč. `MestaViewModel` spojuje
databázový Flow, jednotku z DataStore a stav akce přes `combine` a `stateIn(WhileSubscribed(5_000))`.

V tomhle cvičení jsem doplnil jen drobnost: při studeném startu se na chvilku ukázalo
„0 měst“, než Room odpověděl (`initialValue`). Dokud se načítá a seznam je prázdný,
počet ani prázdný text neukazuju. Opravil jsem i komentář o cache u tlačítka Obnovit.

## Scénář ze zadání (emulátor Pixel 8, API 36)

1. Aplikace načte data ze sítě (Brno, Zlín).
2. Zapnu letadlový režim.
3. Aplikaci zastavím (force-stop) a spustím znovu.
4. Seznam s posledními hodnotami je vidět + hláška „Nejste připojeni k internetu“ a „Zkusit znovu“. ✔

Pak ještě jednou: síť zapnout → Obnovit → Zlín z −3,8 °C na −3,7 °C (měření 18:00) →
letadlový režim → restart → nová hodnota je pořád tam. V `meteo.db` mají všechna města
poslední záznam z 18:00. ✔

Navíc: rotace (rozepsaný text i chyba zůstanou, `onCleared` se nevypíše) a process death
(`am kill` na pozadí → nový proces, data z Roomu hned zpátky). ✔

| Online | Letadlový režim po restartu | Po aktualizaci a restartu offline |
|---|---|---|
| ![](lekce-12-offline-1-online.png) | ![](lekce-12-offline-2-letadlovy-rezim.png) | ![](lekce-12-offline-3-po-aktualizaci.png) |

| Rotace | Po process death |
|---|---|
| ![](lekce-12-rotace.png) | ![](lekce-12-process-death.png) |

Poznámka: `@Upsert` s automatickým id ukládá při každé obnově nový řádek měření, i když je
čas stejný. Karta bere vždy nejnovější, takže to nevadí – je to vlastně historie.
