# Lekce 11 – cvičení 11.2: tři stavy a různé chyby

Emulátor Pixel_8_API_36, debug build, čeština. Každou dočasnou změnu jsem po snímku vrátil zpátky, odevzdaná verze je ta funkční.

## Tři stavy

- **Načítání** – tenký `LinearProgressIndicator` nad seznamem (`nacitaSe = true`). Na emulátoru s rychlou sítí bliká jen na zlomek sekundy, takže je doložený náhledem *Seznam — načítání* v `SeznamMestObsah.kt`. `nacitaSe = false` je ve `finally`, takže kolečko nezůstane viset ani při chybě nebo zrušení.
- **Úspěch** – teploty a žádná hláška (`lekce-11-seznam.png` z 11.1).
- **Chyba** – text ze `strings.xml` + tlačítko **Zkusit znovu**. Už načtená data se při chybě neschovají (ViewModel nechá původní řádek, když volání selže).

Totéž platí pro detail města: při chybě je tam stejný řádek `ChybovyRadek` s tlačítkem.

## Vyvolané chyby

| Jak jsem ji vyvolal | Logcat (tag `Sit`) | Hláška | Snímek |
|---|---|---|---|
| `svc wifi disable` + `svc data disable`, pak Obnovit | `BEZ_PRIPOJENI <- ConnectException: Failed to connect to api.open-meteo.com/157.90.83.168:443` a pak 2× `UnknownHostException` | Nejste připojeni k internetu… | `lekce-11-chyba-offline.png` |
| `readTimeout(1, TimeUnit.MILLISECONDS)` v `Sit.kt` | `SERVER_NEODPOVIDA <- SocketTimeoutException: Read timed out` | Server neodpovídá… | `lekce-11-chyba-timeout.png` |
| `@GET("v1/neexistuje")` v `MeteoApi.kt` | `CHYBA_POZADAVKU <- HttpException: HTTP 404 Not Found` | Data se nepovedlo načíst… | `lekce-11-chyba-404.png` |
| `@SerialName("temp")` místo `temperature_2m` v DTO | `NEPLATNA_ODPOVED <- MissingFieldException: Field 'temp' is required … at path: $.current` | Server poslal neočekávanou odpověď… | `lekce-11-chyba-json.png` |
| `URL_PREDPOVED = "https://api.open-meteo.invalid/"` | `BEZ_PRIPOJENI <- UnknownHostException: Unable to resolve host "api.open-meteo.invalid"` | Nejste připojeni k internetu… | `lekce-11-chyba-invalid.png` |

Po zapnutí sítě a klepnutí na **Zkusit znovu** přišly tři odpovědi `200` a teploty se načetly (`lekce-11-zkusit-znovu.png`).

| Offline (data zůstala) | Timeout | 404 |
|---|---|---|
| ![offline](lekce-11-chyba-offline.png) | ![timeout](lekce-11-chyba-timeout.png) | ![404](lekce-11-chyba-404.png) |

| Špatný JSON | Špatná doména | Po Zkusit znovu |
|---|---|---|
| ![json](lekce-11-chyba-json.png) | ![invalid](lekce-11-chyba-invalid.png) | ![znovu](lekce-11-zkusit-znovu.png) |

## Co mě překvapilo

1. **Hned po vypnutí sítě nepřišla `UnknownHostException`, ale `ConnectException`.** Adresu `api.open-meteo.com` měl telefon ještě v DNS cache, takže první požadavek se pokusil rovnou připojit a selhal až při navazování spojení. S kódem ze zadání to propadlo až do `catch (e: IOException)` a uživatel viděl obecné „Spojení se nepovedlo dokončit.“ místo „Nejste připojeni“. Přidal jsem proto `catch (e: ConnectException)` → `BEZ_PRIPOJENI` (před `IOException`, je to její potomek).
2. **Špatná doména a offline mají stejnou hlášku – a lišit se nemají.** V obou případech se nepovede překlad jména (DNS), aplikace z výjimky nepozná, jestli je chyba v adrese, nebo v síti. Pro uživatele je „zkontrolujte připojení“ nejpravděpodobnější rada; překlep v URL je chyba programátora a tu najdu v Logcatu. Proto ale hláška „nejste připojeni“ není důkaz, že uživatel offline opravdu je.
3. Pořadí `catch`: `CancellationException` první (a `throw e`), `IOException` poslední. Když jsem si to v hlavě prohodil, chytla by `IOException` i timeout a DNS a všechno by mělo jednu hlášku – kompilátor by nic neřekl.
4. Do Logcatu loguju jen jméno výjimky a zprávu (pro mě), uživatel nikdy nevidí `e.message`.
