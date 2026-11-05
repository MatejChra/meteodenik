# Lekce 06 – oprávnění k poloze (PolohaKarta)

Karta je na seznamu měst (`ui/PolohaKarta.kt`), hlídá `ACCESS_COARSE_LOCATION`.

| Stav | Kdy nastane | Co karta ukazuje | Screenshot |
|---|---|---|---|
| `NEZNAMY` | první spuštění, ještě jsme se neptali | tlačítko „Zjistit moji polohu“ → systémový dialog | `lekce-06-opravneni-neznamy.png` |
| `ODMITNUTO` | jednou odmítnuto, `shouldShowRequestPermissionRationale` = true | před druhým dotazem nejdřív vysvětlení (proč a co z toho mám) + „Pokračovat“ | `lekce-06-opravneni-odmitnuto.png` |
| `ODMITNUTO_NATRVALO` | odmítnuto podruhé, rationale = false, systém se už nezeptá | text, že appka jede i bez polohy, a tlačítko „Otevřít nastavení“ (jen tady) | `lekce-06-opravneni-natrvalo.png` |
| `UDELENO` | povoleno (v dialogu nebo v Nastavení) | `getLastKnownLocation(NETWORK_PROVIDER)`, při `null` text „Telefon zatím nezná…“ | `lekce-06-opravneni-udeleno.png` |

Po návratu z Nastavení se stav znovu zkontroluje v `ON_RESUME` (uživatel tam mohl oprávnění zapnout i vypnout). Před každým čtením polohy se oprávnění kontroluje znovu a čtení je v `try/catch(SecurityException)`.

## Proč COARSE a ne FINE

MeteoDeník potřebuje jen vědět, ve kterém městě jsem – počasí se v rámci pár kilometrů nemění. Přibližná poloha (cca 1–3 km) na to stačí, uživatel nám dává méně citlivý údaj, takže spíš povolí, a nepotřebujeme GPS (proto `uses-feature ... gps required="false"`, appka jde nainstalovat i na zařízení bez GPS). FINE by byla zbytečně přesná a od Androidu 12 si stejně může uživatel vybrat jen přibližnou.

Pozn.: na emulátoru `adb emu geo fix` nastaví jen GPS provider, NETWORK provider zůstal `null` (to ukázalo ošetření nulové polohy). Pro screenshot UDELENO jsem network polohu nastavil přes `cmd location providers set-test-provider-location network`; souřadnice jsou kvůli COARSE lehce posunuté.
