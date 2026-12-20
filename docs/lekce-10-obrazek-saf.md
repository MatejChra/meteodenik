# Lekce 10, krok 3 – obrázek města přes SAF s trvalým oprávněním

- **`ui/VyberObrazku.kt`**:
  - `VyberObrazkuProMesto` spouští `ActivityResultContracts.OpenDocument()` s `image/*`. Hned po výběru volá
    `takePersistableUriPermission(uri, FLAG_GRANT_READ_URI_PERMISSION)`. Žádné oprávnění v manifestu není,
    uživatel sám ukáže na jeden soubor.
  - `NahledObrazku` načte bitmapu v `LaunchedEffect(uri)`. Když čtení skončí `SecurityException`, zaloguje ji
    (tag `Obrazek`) a místo obrázku ukáže „Obrázek se nepodařilo načíst“.
- **`data/ObrazekCteni.nactiBitmapu`** čte přes `contentResolver.openInputStream(uri)` ve `withContext(Dispatchers.IO)`.
  Nejdřív zjistí jen rozměry a velkou fotku zmenší přes `inSampleSize`.
- **`data/nastaveni/ObrazkyMest`** je vlastní malý DataStore `obrazky_mest` s klíčem `obrazek_<id>` a adresou
  jako textem. Rozhraní `Nastaveni` ani `MestaViewModel` jsem neměnil, takže `MestaViewModelTest` zůstal stejný.
- **`ui/detail/ObrazekMestaViewModel`** (`@HiltViewModel`) drží jen adresu, Context nezná.
- Výběr je na **detailu města**, kde znám `mestoId`. Do `DetailObsah` jsem ho dal jako slot `obrazekSekce`,
  aby náhledy fungovaly bez Hiltu. Detail se teď dá posouvat (`verticalScroll`).
- Texty `vyber_obrazek`, `obrazek_mesta` (popis pro čtečku) a `obrazek_chyba` jsou v cs i en.

## Ověření (Pixel 8, API 36)

Do emulátoru jsem nahrál `zlin.jpg` do `/sdcard/Download` a na detailu Zlína ho vybral. Pak jsem zařízení
restartoval přes `adb reboot`.

1. **S `takePersistableUriPermission`**: náhled je po restartu pořád vidět.
   `dumpsys activity permissions` ukazuje u aplikace `persisted=0x1`.
2. **Bez něj**: v dočasné, necommitnuté verzi jsem místo toho grant uvolnil (`releasePersistableUriPermission`),
   aby nezůstal z bodu 1, a obrázek vybral znovu. Do restartu se zobrazoval, po restartu přišlo:

   ```
   E Obrazek: java.lang.SecurityException: Permission Denial: opening provider
   com.android.providers.media.MediaDocumentsProvider from ProcessRecord{… cz.utb.meteodenik/u0a217} …
   requires that you obtain access using ACTION_OPEN_DOCUMENT or related APIs
   ```

| Systémový výběr | Vybráno | Po restartu s grantem | Po restartu bez grantu |
|---|---|---|---|
| ![](lekce-10-saf-vyber.png) | ![](lekce-10-obrazek-vybrany.png) | ![](lekce-10-obrazek-po-restartu.png) | ![](lekce-10-obrazek-bez-grantu.png) |
