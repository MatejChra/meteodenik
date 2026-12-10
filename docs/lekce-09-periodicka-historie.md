# Cvičení 9.2 – periodická aktualizace přes CoroutineWorker

- **`prace/HistorieWorker`** (`@HiltWorker`, `@AssistedInject`) dostává od Hiltu `HistorieZdroj` z 9.1. Vstupem
  je název města v `inputData` (`mesto`), výstupem počet dní v `Data` (`pocetDni`). Když zdroj vyhodí výjimku,
  vrátí worker `Result.retry()`, dokud je `runAttemptCount < 3`, potom `Result.failure()`. `CancellationException`
  posílá dál.
- **`Planovac.naplanujHistorii()`** zakládá unikátní periodickou úlohu `historie-aktualizace`: 15 minut,
  `ExistingPeriodicWorkPolicy.UPDATE`, `NetworkType.CONNECTED` + `setRequiresBatteryNotLow(true)`,
  značka `meteo` a exponenciální backoff od 30 s.
- **UI** (`HistorieSekce`): tlačítko „Naplánovat historii“ plánuje přes `LocalContext.current`. Pod ním je text
  „Stav úlohy: …“ z `WorkManager.getWorkInfosForUniqueWorkFlow("historie-aktualizace")`
  a `collectAsStateWithLifecycle(initialValue = emptyList())`. Context do ViewModelu nedávám.

## Ověření (emulátor Medium Phone, API 36)

1. Po klepnutí se stav změnil z „nenaplánováno“ na **RUNNING**. Periodická úloha bez počátečního
   zpoždění běží hned, za dvě sekundy (sleep ve zdroji) skončila a stav se vrátil na **ENQUEUED**.
   V Logcatu: `HistorieWorker: Historie pro Zlín: 7 dní (pokus 1)` a `Worker result SUCCESS … tags={ …HistorieWorker,meteo }`.
2. V `dumpsys jobscheduler` má úloha `Requires: … batteryNotLow=true`, síť (`INTERNET&VALIDATED`),
   `Backoff: policy=1 initial=+30s` (exponenciální) a jedinou nesplněnou podmínku `TIMING_DELAY`, což je
   15minutový interval.
3. Vynucené spuštění podle kroku 6 (`cmd jobscheduler run -f -n androidx.work.systemjobscheduler
   cz.utb.meteodenik <číslo>`) systém provedl, ale WorkManager ho v aktuálním intervalu odložil:
   `Delaying execution for …HistorieWorker because it is being executed before schedule`.
4. Počkal jsem tedy na konec intervalu. Úloha se rozběhla sama přesně po 15 minutách:
   ```
   16:34:37  Starting work for cz.utb.meteodenik.prace.HistorieWorker
   16:34:39  HistorieWorker: Historie pro Zlín: 7 dní (pokus 1)
   16:49:39  Starting work for cz.utb.meteodenik.prace.HistorieWorker
   16:49:41  HistorieWorker: Historie pro Zlín: 7 dní (pokus 1)
   ```
   WorkManager po každém běhu přeplánuje job s novým číslem, takže pro další `run -f` je potřeba
   znovu najít číslo v `dumpsys jobscheduler`.
5. Po zabití procesu na pozadí (`am kill`) a novém spuštění ukazuje UI pořád **ENQUEUED**, protože úloha
   je uložená ve WorkManageru, ne v paměti.

| Hned po naplánování | Po doběhnutí |
|---|---|
| ![](lekce-09-stav-ulohy-running.png) | ![](lekce-09-stav-ulohy-enqueued.png) |

## Background Task Inspector (Pixel 8 API 36)

V App Inspection › Background Task Inspector jsou oba workery ve stavu **Enqueued**. Task Details
pro `HistorieWorker` ukazuje značku `"meteo"`, v Execution › Constraints „Network must be connected“
a „Requires battery not low“ a Frequency: Periodic. Podřízené řádky `SystemJobService` jsou záznamy
systémového plánovače, do kterého WorkManager úlohu předává.

![Task Details HistorieWorker](lekce-09-background-task-inspector.png)

![Seznam workerů](lekce-09-background-task-inspector-seznam.png)
