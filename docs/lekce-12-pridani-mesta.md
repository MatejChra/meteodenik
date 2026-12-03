# Cvičení 12.1 – Room s Flow a Hilt (přidání města)

Room, DAO s `Flow`, `@Singleton` databáze z Hiltu a `@HiltViewModel` už jsou z „Udělejte teď“.
V tomhle cvičení jsem doplnil to, co chybělo:

- **Formulář na seznamu** – pole „Název města“ + „Přidat“ (i klávesou Hotovo).
  `MestaViewModel.pridejMesto()` město geokóduje (`najdiMesta`), vezme první výsledek
  a uloží ho do Roomu (`repository.pridejMesto`). Do seznamu nic ručně nepřidávám –
  nový řádek přijde sám z databázového Flow. Po úspěchu se pole vyčistí a spustí se obnova,
  aby nové město hned mělo počasí.
- **Hlášky pod polem** (cs i en): město nenalezeno, město už v seznamu je
  (unikátní index na `nazev` + `OnConflictStrategy.IGNORE` vrátí `-1`), chyba sítě.
- **Pryč s testovacími daty** – dočasný „seed“ Zlína z Repository je smazaný. Zdrojem je
  jen databáze. (`ukazkovaMesta` zůstávají jen pro `@Preview`.)

## Ověření

- Smazal jsem Zlín, přidal „Brno“ → karta se objevila bez „Obnovit“.
- Znovu „Brno“ → „Brno už v seznamu máte“. Nesmysl „Xqzwvk“ → „Město jsme nenašli“.
- Force-stop a nové spuštění → Brno i Zlín jsou pořád v seznamu.
- Obsah `meteo.db` (vytažený přes `run-as`): v `mesta` jsou Brno a Zlín, v `zaznamy` jejich měření.
- `poskytniDatabazi` v Logcatu: přesně jednou na každý proces.

| Přidáno | Už existuje | Nenalezeno | Po restartu |
|---|---|---|---|
| ![](lekce-12-pridano-brno.png) | ![](lekce-12-mesto-uz-existuje.png) | ![](lekce-12-mesto-nenalezeno.png) | ![](lekce-12-po-restartu.png) |

(Na prvním snímku je vlevo panel stylusu z Gboardu v emulátoru, s aplikací nesouvisí.)

## Database Inspector

Aplikaci jsem spustil z Android Studia a otevřel App Inspection → Database Inspector → `meteo.db`.
V tabulce `mesta` jsou města přidaná přes formulář, v `zaznamy` měření ze sítě.

![Tabulka mesta](lekce-12-database-inspector.png)

![Tabulka zaznamy](lekce-12-database-inspector-zaznamy.png)
