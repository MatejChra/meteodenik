package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MestaViewModel @Inject constructor(
    private val repository: MeteoRepository,   // Hilt podá implementaci (RepositoryModul)
    private val nastaveni: Nastaveni
) : ViewModel() {

    /** Stav, který nepatří do databáze: probíhá obnova? je chyba? co je napsané ve formuláři? */
    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null,
        val noveMesto: String = "",
        val pridavaSe: Boolean = false,
        val hlaseniPridani: HlaseniPridani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    // Tři zdroje -> jeden stav obrazovky. Data jdou do UI jen z databáze.
    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),   // z Roomu
        nastaveni.jednotka,         // z DataStore
        stavAkce                    // z paměti
    ) { mesta, jednotka, akce ->
        MestaUiState(
            mesta = mesta,
            jednotka = jednotka,
            nacitaSe = akce.nacitaSe,
            chyba = akce.chyba,
            noveMesto = akce.noveMesto,
            pridavaSe = akce.pridavaSe,
            hlaseniPridani = akce.hlaseniPridani
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),   // přežije otočení, na pozadí se zastaví
        initialValue = MestaUiState(nacitaSe = true)
    )

    init { obnov() }

    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            stavAkce.update { it.copy(nacitaSe = true, chyba = null) }
            val chyba = repository.obnovPocasi(vynutit)    // obnova nevrací data, jen důvod selhání
            stavAkce.update { it.copy(nacitaSe = false, chyba = chyba) }
        }
    }

    fun zmenNoveMesto(text: String) {
        stavAkce.update { it.copy(noveMesto = text, hlaseniPridani = null) }
    }

    // Cvičení 12.1: geokódování -> první výsledek -> zápis do Roomu. Do seznamu nic nepřidávám ručně,
    // nový řádek přijde sám z databázového Flow.
    fun pridejMesto() {
        val dotaz = stavAkce.value.noveMesto.trim()
        if (dotaz.isEmpty() || stavAkce.value.pridavaSe) return
        viewModelScope.launch {
            stavAkce.update { it.copy(pridavaSe = true, hlaseniPridani = null) }
            val hlaseni: HlaseniPridani? = when (val v = repository.najdiMesta(dotaz)) {
                is VysledekSite.Selhani -> HlaseniPridani.ChybaSite(v.duvod)
                is VysledekSite.Uspech -> {
                    val nalezene = v.data.firstOrNull()
                    when {
                        nalezene == null -> HlaseniPridani.Nenalezeno(dotaz)
                        !repository.pridejMesto(nalezene) -> HlaseniPridani.UzExistuje(nalezene.nazev)
                        else -> null
                    }
                }
            }
            stavAkce.update {
                it.copy(
                    pridavaSe = false,
                    hlaseniPridani = hlaseni,
                    noveMesto = if (hlaseni == null) "" else it.noveMesto   // po úspěchu pole vyčistím
                )
            }
            if (hlaseni == null) obnov()   // nové město ještě nemá počasí
        }
    }

    fun prepniJednotku() {
        viewModelScope.launch {
            val nova = if (uiState.value.jednotka == JednotkaTeploty.CELSIUS)
                JednotkaTeploty.FAHRENHEIT else JednotkaTeploty.CELSIUS
            nastaveni.nastavJednotku(nova)
        }
    }

    // Mazání ze cvičení 7.2 – teď přímo v databázi, seznam se překreslí sám přes Flow.
    fun smazMesto(id: Int) {
        val mesto = uiState.value.mesta.firstOrNull { it.mesto.id == id }?.mesto ?: return
        viewModelScope.launch { repository.smazMesto(mesto) }
    }

    // Měřák ze cvičení 8.1: při otočení se nevypíše, při opuštění obrazovky ano.
    override fun onCleared() {
        Log.d("Stav", "onCleared")
    }
}
