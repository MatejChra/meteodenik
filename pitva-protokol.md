# Pitva – dekompilační protokol (cvičení 4.1)

Soubor: `app/src/main/java/cz/utb/meteodenik/cv04/pitva/Pitva.kt`.
Podpisy jsem vzal z `javap -p` nad třídami, které vygeneroval `:app:assembleDebug`. U suspend funkce jsem se díval i do `javap -c`.

## Tabulka

| # | Co jsem napsal (Kotlin) | Generovaný člen – přesný podpis (JVM) | Kolik řádků bych psal v Javě ručně |
|---|---|---|---|
| 1 | `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final class Zapis`. Konstruktory `Zapis(String, double, String)` a `Zapis(String, double, String, int, DefaultConstructorMarker)`, gettery `getMesto()`, `getTeplota()`, `getPoznamka()`, `component1()`–`component3()`, `copy(String, double, String)`, `public static Zapis copy$default(Zapis, String, double, String, int, Object)`, `toString()`, `hashCode()`, `equals(Object)` | cca 60 (pole, 2 konstruktory, 3 gettery, equals, hashCode, toString, copy) |
| 2 | `object Prevody { const val ABSOLUTNI_NULA = -273.15; fun naFahrenheita(...) }` | `public final class Prevody` s `public static final Prevody INSTANCE`, `public static final double ABSOLUTNI_NULA`, `private Prevody()`, `public final double naFahrenheita(double)` | cca 10 (singleton s privátním konstruktorem a statickou instancí) |
| 3 | `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public static final double zaokrouhlenoNaDesetiny(double)` ve třídě `PitvaKt` | cca 5 (statická metoda v utility třídě) |
| 4 | `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(java.util.List<Zapis>, kotlin.jvm.functions.Function1<? super Zapis, java.lang.Double>)` | cca 12 (cyklus se sčítáním + vlastní funkční rozhraní nebo `java.util.function.ToDoubleFunction`) |
| 5 | `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final java.lang.Object nactiPoZdrzeni(java.util.List<Zapis>, kotlin.coroutines.Continuation<? super java.util.List<Zapis>>)` a k tomu vnitřní třída `PitvaKt$nactiPoZdrzeni$1 extends ContinuationImpl` s poli `label`, `result`, `L$0` a metodou `invokeSuspend(Object)` | cca 40+ (stavový automat a třída pro continuation ručně, to by nikdo psát nechtěl) |

## Odpovědi na otázky

**1. Kolik metod má dekompilovaná třída Zapis a které nemají ve zdroji oporu?**
Bez konstruktorů a statického inicializátoru má `Zapis` 12 metod: 3 gettery, `component1()`, `component2()`, `component3()`, `copy`, `copy$default`, `toString`, `hashCode` a `equals`. Gettery se dají ještě odvodit z `val` v konstruktoru. Pro zbylých osm (`componentN`, `copy`, `copy$default`, `equals`, `hashCode`, `toString`) ale ve zdroji není ani náznak, všechno je to práce slovíčka `data`. Kompilátor navíc přidal statické pole `$stable`, to je od Compose kompilátoru.

**2. Proč má Zapis konstruktor navíc s `int` a `DefaultConstructorMarker`?**
Je to kvůli výchozí hodnotě `poznamka: String = ""`. Java výchozí hodnoty parametrů nezná, takže kompilátor vyrobí syntetický konstruktor. V `int` dostane bitovou masku, které parametry volající vynechal, a za ně dosadí výchozí hodnotu. `DefaultConstructorMarker` je jen pomocný typ, aby se tenhle konstruktor nepletl s normálním. Stejný trik je vidět i u `copy$default`, kde je maska `int` a na konci `Object`.

**3. Jaký je první parametr zaokrouhlenoNaDesetiny a je funkce polymorfní?**
Podpis je `public static final double zaokrouhlenoNaDesetiny(double)`, takže první (a jediný) parametr je samotný příjemce, tedy to `Double`, na kterém funkci „volám“. Extension funkce do třídy `Double` nic nepřidává, je to obyčejná statická metoda ve třídě `PitvaKt`. Statická metoda se vybírá už při překladu podle deklarovaného typu, ne podle skutečného objektu za běhu. Polymorfní tedy není a podtřída by ji nemohla přepsat.

**4. Jaký typ má druhý parametr prumer a co to říká o funkcích jako hodnotách?**
Druhý parametr je `kotlin.jvm.functions.Function1<? super Zapis, java.lang.Double>`. JVM neumí funkci předat přímo jako hodnotu, takže lambda je objekt implementující rozhraní `Function1` s jedinou metodou `invoke`. V bajtkódu `prumer` je to vidět na volání `invokeinterface Function1.invoke:(Ljava/lang/Object;)Ljava/lang/Object;` a hned potom `Number.doubleValue()`. Výsledek se tedy navíc boxuje do `Double` a zase rozbaluje.

**5. Co se stalo s návratovým typem nactiPoZdrzeni a proč je tam switch?**
Místo `List<Zapis>` vrací funkce `java.lang.Object` a má navíc parametr `Continuation`. Když se `delay` uspí, funkce vrátí značku `COROUTINE_SUSPENDED` (v bajtkódu `getCOROUTINE_SUSPENDED` a porovnání `if_acmpne`). Jinak vrátí skutečný seznam, proto musí být typ obecný `Object`. `tableswitch` nad polem `label` (větve 0 a 1) je stavový automat. Při prvním průchodu (label 0) se seznam uloží do `L$0`, nastaví se label 1 a zavolá se `delay`. Po probuzení se skočí rovnou na větev 1, která si seznam vezme zpátky z `L$0` a vrátí ho.
