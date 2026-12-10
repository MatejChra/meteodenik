# Lekce 09 – StrictMode, Hilt Worker, WorkManager

## Co se změnilo

- **Závislosti:** `work-runtime-ktx` 2.11.2, `hilt-work` a `hilt-compiler` (androidx.hilt 1.4.0, přes `ksp`)
  a pro instrumentační testy `work-testing`.
- **`MeteoAplikace`:** v debug buildu je zapnutý StrictMode (disk + síť, `penaltyLog()` a `penaltyDeathOnNetwork()`).
  Aplikace implementuje `Configuration.Provider` s `HiltWorkerFactory`.
- **Manifest:** výchozí `WorkManagerInitializer` je odebraný (`tools:node="remove"`), jinak by se továrna
  od Hiltu nepoužila.
- **`prace/AktualizaceWorker`:** `@HiltWorker`, Hilt mu dodá `MeteoRepository` a worker volá stejnou
  `obnovPocasi()` jako tlačítko Obnovit. 4xx a nečitelná odpověď vedou rovnou na `failure`, ostatní
  chyby na `retry()` (nejvýš 3×).
- **`prace/Planovac`:** periodická unikátní úloha `denni-aktualizace` (na zkoušku po 15 min, jen se sítí
  a nevybitou baterií, exponenciální backoff od 30 s, `UPDATE`) a jednorázová „Aktualizovat hned“.
- **Seznam měst:** nad formulářem jsou tlačítka „Naplánovat aktualizaci“ a „Aktualizovat hned“.
  Plánuje se z composable přes `LocalContext`, Context do ViewModelu nedávám. Texty jsou ve strings (cs i en).

## Ověření (emulátor Medium Phone, API 36)

1. **ANR:** dočasné tlačítko s `Thread.sleep(3000)` aplikaci na 3 s zamrazí (Choreographer:
   „Skipped 190 frames“), ale žádné ANR nepřišlo. Se `Thread.sleep(12000)` a klepnutím během blokace se
   v Logcatu objevilo `ANR in cz.utb.meteodenik` s důvodem `Input dispatching timed out … Waited 5005ms
   for MotionEvent`. Tlačítko jsem pak smazal.
2. **Kdo přepíná vlákno:** výpisy `Vlakna` ukázaly `obnov() před: main`, `obnovPocasi(): main` i
   `obnov() po: main`, a seznam se přesto při načítání dal scrollovat, protože suspend volání Retrofitu
   a Roomu korutinu jen pozastaví. S `Thread.sleep(2000)` v `obnovPocasi()` UI zamrzlo
   („Skipped 121 frames“), s `withContext(Dispatchers.IO) { … }` ne. StrictMode z mého kódu nehlásí nic.
3. **Worker:** po „Aktualizovat hned“ se do sekundy objevilo `Počasí obnoveno (pokus 1)` a seznam se
   obnovil sám přes Flow z Roomu. `obnovPocasi()` ve workeru běží na `DefaultDispatcher-worker-1`.
   Periodická úloha proběhla poprvé hned po naplánování, žádné `Could not instantiate`.
4. **jobscheduler:** `dumpsys jobscheduler` ukazuje úlohu s `Requires: … batteryNotLow=true`, sítí
   a jedinou nesplněnou podmínkou `TIMING_DELAY`. Na API 36 má WorkManager úlohy ve jmenném prostoru,
   takže příkaz ze zadání hlásí „Could not find job“. Funguje až
   `adb shell cmd jobscheduler run -f -n androidx.work.systemjobscheduler cz.utb.meteodenik 1`.
   WorkManager pak běh přeskočil s hláškou „Delaying execution … because it is being executed before
   schedule“, přesně jak píše zadání.
5. **Doze:** letadlový režim → „Aktualizovat hned“ → Home → `battery unplug` + `deviceidle force-idle`
   → síť zpět. Úloha zůstala čekat, i když síť byla. Po `deviceidle unforce` doběhla do sekundy.
   Nakonec jsem dal `battery reset`.
6. **Diagnostika:** broadcast `REQUEST_DIAGNOSTICS` vypsal dvě dokončené jednorázové úlohy (SUCCEEDED)
   a periodickou `denni-aktualizace` ve stavu ENQUEUED.

Dočasné výpisy `Vlakna` a pokusné `Thread.sleep` jsem po ověření smazal.
