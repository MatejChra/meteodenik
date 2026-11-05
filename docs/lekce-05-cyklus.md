# Lekce 05 – tabulka životního cyklu

Měřeno na emulátoru Pixel_8_API_36 (Android 16, API 36), Logcat filtrovaný na `tag:Cyklus`, před každým scénářem vyčištěný. Plné řádky z Logcatu jsou pod tabulkou.

| Scénář | Můj předpoklad | Skutečnost z Logcatu | Proč se to liší |
|---|---|---|---|
| 1. Start aplikace z ikony | onCreate -> onStart -> onResume, savedInstanceState = null | onCreate (savedInstanceState = null) -> onStart -> onResume | Neliší se. Vzniká nová instance v novém procesu, takže není co obnovovat a Bundle je null. |
| 2. Rotace displeje | onPause -> onStop -> onDestroy -> onCreate -> onStart -> onResume, v novém onCreate savedInstanceState = null (myslel jsem, že se stav ztratí) | onPause -> onStop -> onDestroy (isFinishing = false) -> onCreate (savedInstanceState = Bundle[{android:viewHierarchyState=…, androidx.lifecycle.BundlableSavedStateRegistry.key=…, …}]) -> onStart -> onResume | Rotace je změna konfigurace a nové rozvržení vyžaduje novou instanci, proto se stará zničí. Aktivitu ale zničil systém, ne uživatel, takže isFinishing = false. Systém před zničením uložil stav přes onSaveInstanceState a předá ho nové instanci, proto savedInstanceState není null. |
| 3. Stisk Home | onPause -> onStop | onPause -> onStop | Neliší se. Aktivita přestane být vidět, ale zůstává v paměti i se svým stavem, onDestroy nepřijde. |
| 4. Návrat do aplikace | onRestart -> onStart -> onResume | onRestart -> onStart -> onResume | Neliší se. Instance po Home pořád existuje (byla jen zastavená), takže se nevolá onCreate, ale onRestart. |
| 5. Stisk Zpět na MainActivity | onPause -> onStop, bez onDestroy (od Androidu 12 se kořenová aktivita jen přesune na pozadí) | onPause -> onStop -> onDestroy (isFinishing = true), proces dál běžel (stejné PID) | Zpět jsem tady naměřil jako ukončení aktivity (finish): isFinishing = true znamená, že konec chtěl uživatel, ne systém. Proces přitom zůstal naživu, skončila jen aktivita. Čekal jsem chování z výkladu (přesun na pozadí bez onDestroy), ale na mém emulátoru (Android 16, targetSdk 36) se neprojevilo, ani když jsem aplikaci spustil launcher intentem. Zeptám se na to na cvičení. |
| 6. adb shell am kill na pozadí + návrat | Home: onPause -> onStop, při kill onDestroy, pak po návratu onCreate se savedInstanceState = null | Home: onPause -> onStop. Při am kill nic, žádný onDestroy ani isFinishing. Po návratu nový proces (PID 13920 -> 14080): onCreate (savedInstanceState = Bundle[{android:viewHierarchyState=…, …}]) -> onStart -> onResume | am kill ukončí celý proces na pozadí naráz, takže nejde zavolat žádný callback a onDestroy nepřijde. Uložený stav ale nežil v procesu: systém si Bundle z onSaveInstanceState (volaného při onStop) drží u sebe a po návratu ho předá nové instanci v novém procesu. Proto savedInstanceState není null, i když aplikace mezitím neexistovala. |

## Výpis z Logcatu

Výpisy jsou bez data, času a PID na začátku řádku.

**1. Start z ikony**
```
D Cyklus  : MainActivity  onCreate   (savedInstanceState = null)
D Cyklus  : MainActivity  onStart
D Cyklus  : MainActivity  onResume
```

**2. Rotace (na šířku)**
```
D Cyklus  : MainActivity  onPause
D Cyklus  : MainActivity  onStop
D Cyklus  : MainActivity  onDestroy  (isFinishing = false)
D Cyklus  : MainActivity  onCreate   (savedInstanceState = Bundle[{android:viewHierarchyState=Bundle[{android:views={16908290=android.view.AbsSavedState$1@938d818}}], androidx.lifecycle.BundlableSavedStateRegistry.key=Bundle[{androidx.lifecycle.internal.SavedStateHandlesProvider=Bundle[{}], SaveableStateRegistry:-1=Bundle[{}]}], android:lastAutofillId=1073741824, android:fragments=android.app.FragmentManagerState@99b8271}])
D Cyklus  : MainActivity  onStart
D Cyklus  : MainActivity  onResume
```

**3. Home**
```
D Cyklus  : MainActivity  onPause
D Cyklus  : MainActivity  onStop
```

**4. Návrat do aplikace**
```
D Cyklus  : MainActivity  onRestart
D Cyklus  : MainActivity  onStart
D Cyklus  : MainActivity  onResume
```

**5. Zpět na MainActivity**
```
D Cyklus  : MainActivity  onPause
D Cyklus  : MainActivity  onStop
D Cyklus  : MainActivity  onDestroy  (isFinishing = true)
```

**6. Home, `adb shell am kill cz.utb.meteodenik`, návrat**
```
D Cyklus  : MainActivity  onPause
D Cyklus  : MainActivity  onStop
(am kill – v Logcatu nic, proces zmizel)
D Cyklus  : MainActivity  onCreate   (savedInstanceState = Bundle[{android:viewHierarchyState=Bundle[mParcelledData.dataSize=128], androidx.lifecycle.BundlableSavedStateRegistry.key=Bundle[{androidx.lifecycle.internal.SavedStateHandlesProvider=Bundle[EMPTY_PARCEL], SaveableStateRegistry:-1=Bundle[EMPTY_PARCEL]}], android:lastAutofillId=1073741824, android:fragments=android.app.FragmentManagerState@9694286}])
D Cyklus  : MainActivity  onStart
D Cyklus  : MainActivity  onResume
```
