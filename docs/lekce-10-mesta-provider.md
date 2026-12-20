# Cvičení 10.2 – vlastní MestaProvider a čtení přes ContentResolver

Patří sem i kroky 4–6 praktického průchodu (provider, čtení z téže aplikace, prohlídka zvenčí přes adb).

## Co jsem udělal

- **`data/MestaKontrakt`**: authority `cz.utb.meteodenik.provider`, cesta `mesta`, `URI_MESTA`, sloupce
  `_id, nazev, sirka, delka, teplota` a MIME typy `vnd.android.cursor.dir/…` a `vnd.android.cursor.item/…`.
- **`data/MestaProvider`**:
  - `UriMatcher` má dvě pravidla, `mesta` a `mesta/#`. Na neznámou adresu `query()` vyhodí
    `IllegalArgumentException("Neznámé URI: … (kód -1)")`, ne prázdný kurzor.
  - `query()` staví `MatrixCursor` přesně ze sloupců v projekci a ve stejném pořadí. Při `null` použije
    výchozí `_id, nazev, teplota`. Selekci odmítá, protože text od klienta do SQL nepouštím.
    Nastavuje `setNotificationUri`.
  - `insert()` jde jen na seznam, s povinnými `nazev`, `sirka` a `delka`. Vrací `ContentUris.withAppendedId`
    a volá `notifyChange`. `delete()` jde jen na `mesta/<id>` a také volá `notifyChange`.
  - `update()` vyhodí `UnsupportedOperationException`. Důvod je v komentáři: přejmenování by rozbilo vazbu
    na souřadnice a teplota se z měření jen odvozuje.
  - DAO si provider bere přes Hilt `@EntryPoint` a `EntryPointAccessors.fromApplication`, a to líně
    (`by lazy`). V komentáři je, proč ne v `onCreate()`: běží před `Application.onCreate()` a zdržuje start.
- **`MestoDao`**: čtyři blokující metody jen pro provider (`mestaProProvider`, `mestoProProvider(id)`,
  `vlozMestoBlokujici`, `smazMestoBlokujici`). V komentáři je, proč nejsou `suspend`: rozhraní provideru
  je synchronní.
  Proti zadání mám navíc dotaz na jedno město s `WHERE m.id = :id`, aby se nemusel filtrovat celý seznam.
  Řádek je `data/local/MestoProProvider`.
- **`data/MestaProviderKlient`**:
  - `precti(uri): List<MestoZProvideru>` (id, název, teplota) běží na `Dispatchers.IO`, kurzor zavírá přes
    `use { }` a sloupce hledá přes `getColumnIndexOrThrow`.
  - `typ(uri)` volá `contentResolver.getType`.
- **`ui/provider/ProviderTestViewModel`** (`@HiltViewModel`) dostává jen klienta, žádný Context ani
  ContentResolver. Výjimku z neznámé cesty zachytí (zrušení korutiny pouští dál) a pošle ji do stavu `Chyba`.
  Do Logcatu píše typ seznamu i `…/mesta/3`.
- **`ui/provider/ProviderTestSekce`**:
  - Tři tlačítka „Všechna města“, „Město č. 2“ a „Neznámá cesta“ a pod nimi výsledek.
  - Řádky jsou `id: název (teplota °C)`, u města bez měření `id: název (bez měření)`. Texty jsou v cs i en.
  - Sekce je na detailu města pod obrázkem. Seznam měst je už teď plný tlačítek z lekce 09.
- **Manifest**: provider má `exported="false"` a nad ním je jako komentář hláška z `adb shell content query`.
- Kontrolní logy: `Log.d("Provider", "onCreate")` v provideru a `Log.d("Provider", "activity onCreate")`
  v `MainActivity`.

## Ověření (Pixel 8, API 36)

Logcat po startu (`tag:Provider`). Provider je opravdu dřív než aktivita:

```
16:50:44.549 D Provider: onCreate
16:50:45.073 D Provider: activity onCreate
```

Tlačítka:

```
Typ content://cz.utb.meteodenik.provider/mesta: vnd.android.cursor.dir/vnd.cz.utb.meteodenik.mesto
Typ content://cz.utb.meteodenik.provider/mesta/3: vnd.android.cursor.item/vnd.cz.utb.meteodenik.mesto
Přes resolver: [MestoZProvideru(id=2, nazev=Brno, teplota=11.7), MestoZProvideru(id=5, nazev=Olomouc, …), MestoZProvideru(id=4, nazev=Zlín, …)]
Typ content://cz.utb.meteodenik.provider/mesta/2: vnd.android.cursor.item/…
Přes resolver: [MestoZProvideru(id=2, nazev=Brno, teplota=11.7)]
Typ content://cz.utb.meteodenik.provider/pocasi: null
java.lang.IllegalArgumentException: Neznámé URI: content://cz.utb.meteodenik.provider/pocasi (kód -1)
```

Ve výpisu jsou tatáž města jako v aplikaci. Rozdíl dir/item ukazuje, že `UriMatcher` rozlišuje seznam od položky.

Zvenčí (`adb shell` běží pod UID 2000, tedy jako cizí aplikace):

```
> adb shell content query --uri content://cz.utb.meteodenik.provider/mesta --projection _id:nazev
java.lang.SecurityException: Permission Denial: opening provider cz.utb.meteodenik.data.MestaProvider from (null) (pid=4270, uid=2000) that is not exported from UID 10217
> adb shell content query --uri content://settings/secure --projection name:value
Row: 0 name=lock_screen_show_notifications, value=1 …
> adb shell content gettype --uri content://cz.utb.meteodenik.provider/mesta
java.lang.SecurityException: Permission Denial: opening provider cz.utb.meteodenik.data.MestaProvider … that is not exported …
> adb shell ls /data/data/cz.utb.meteodenik/files/export/
ls: /data/data/cz.utb.meteodenik/files/export/: Permission denied
> adb shell run-as cz.utb.meteodenik ls files/export/
meteodenik.csv
```

`dumpsys package cz.utb.meteodenik` teď ukazuje tři authority: `cz.utb.meteodenik.provider`,
`cz.utb.meteodenik.fileprovider` a `cz.utb.meteodenik.androidx-startup`.

Co jsem neověřil: `insert`/`delete` zvenčí vyzkoušet nejde, protože provider není exportovaný.
Z aplikace je nic nevolá (zadání chce jen tři čtecí tlačítka). Žádné město bez měření jsem na emulátoru
neměl, takže variantu „(bez měření)“ jsem neviděl.

| Všechna města | Město č. 2 | Neznámá cesta |
|---|---|---|
| ![](lekce-10-provider-vsechna.png) | ![](lekce-10-provider-mesto-2.png) | ![](lekce-10-provider-neznama.png) |
