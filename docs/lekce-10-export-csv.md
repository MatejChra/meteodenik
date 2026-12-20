# Cvičení 10.1 – export deníku do CSV a sdílení

## Krok 1 průchodu: záměrná chyba

Nejdřív jsem soubor poslal jako `Uri.fromFile(soubor)` v `EXTRA_STREAM`. Tuhle verzi jsem necommitoval.
Po klepnutí aplikace hned spadla:

```
FATAL EXCEPTION: main
android.os.FileUriExposedException: file:///data/user/0/cz.utb.meteodenik/files/export/meteodenik.csv
exposed beyond app through ClipData.Item.getUri()
```

Adresa `file://` je jen cesta a nenese žádné oprávnění. Od API 24 ji systém z aplikace vůbec nepustí.

## Co jsem udělal

- **Manifest**: přidal jsem `androidx.core.content.FileProvider` s `authorities="${applicationId}.fileprovider"`,
  `exported="false"`, `grantUriPermissions="true"` a `<meta-data>` na `@xml/file_paths`. Je vedle bloku
  `InitializationProvider` z lekce 09, ne v něm.
- **`res/xml/file_paths.xml`**: obsahuje jen `<files-path name="export" path="export/" />`. Ven tedy jde jen podsložka
  `files/export/`, nic jiného z privátní složky.
- **`data/CsvExport`**:
  - `vytvorCsv(context, mesta): Uri` zapíše `files/export/meteodenik.csv` přes `use { }` a vrátí
    `FileProvider.getUriForFile(...)`.
  - Samotný text dělá `csvObsah(mesta)`: UTF-8 s BOM, středník jako oddělovač, název v uvozovkách
    (vnitřní uvozovka se zdvojí), teplota s desetinnou čárkou a u neměřeného města prázdná buňka.
  - `sdilejIntent(uri, predmet)` vrací `ACTION_SEND`, `text/csv`, `EXTRA_STREAM` a `FLAG_GRANT_READ_URI_PERMISSION`.
- **`ui/mesta/TlacitkoExportCsv`**: `IconButton` s ikonou `ic_sdilet` v `actions` horní lišty. Soubor se zapisuje
  ve `withContext(Dispatchers.IO)`, share sheet se otevírá přes `Intent.createChooser` na hlavním vlákně.
  Když zápis selže, ukáže se Toast „Export se nepodařil“.
- Texty (`export_csv_popis` pro čtečku, `export_chooser`, `export_predmet`, `export_selhal`) jsou v cs i en.
- **`CsvExportTest`**: unit test na hlavičku, BOM, prázdnou buňku a escapování uvozovky, středníku a čárky.

## Ověření (Pixel 8, API 36, obraz s Google Play)

- Po klepnutí na ikonu se otevře share sheet „Sharing 1 file – meteodenik.csv“ a aplikace nespadne.
- Obsah souboru jsem vytáhl z emulátoru přes `adb exec-out run-as cz.utb.meteodenik cat files/export/meteodenik.csv`:

  ```
  id;mesto;teplota
  2;"Brno";12,0
  5;"Olomouc";10,9
  4;"Zlín";11,9
  ```

  Na začátku jsou bajty `EF BB BF` (BOM) a „Zlín“ je v UTF-8 správně.
- Bez grantu se k souboru nikdo nedostane. `adb shell content read --uri content://cz.utb.meteodenik.fileprovider/export/meteodenik.csv`
  skončí `SecurityException: Permission Denial: opening provider androidx.core.content.FileProvider … that is not exported`.
- V nabídce na emulátoru je jen Quick Share, Drive a Gmail. Aplikace Files `text/csv` přes `ACTION_SEND`
  nepřijímá a na emulátoru není přihlášený Google účet, takže Gmail i Drive skončí na úvodní obrazovce.
  Uložení do `/sdcard/Download` přes cílovou aplikaci jsem proto na emulátoru udělat nemohl.

![Share sheet](lekce-10-share-sheet.png)
