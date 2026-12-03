package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MeteoRepository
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

    /** Stav, který nepatří do databáze: probíhá obnova? je chyba? */
    private data class StavAkce(
        val nacitaSe: Boolean = false,
        val chyba: DuvodSelhani? = null
    )

    private val stavAkce = MutableStateFlow(StavAkce())

    // Tři zdroje -> jeden stav obrazovky. Data jdou do UI jen z databáze.
    val uiState: StateFlow<MestaUiState> = combine(
        repository.sledujMesta(),   // z Roomu
        nastaveni.jednotka,         // z DataStore
        stavAkce                    // z paměti
    ) { mesta, jednotka, akce ->
        MestaUiState(mesta = mesta, jednotka = jednotka, nacitaSe = akce.nacitaSe, chyba = akce.chyba)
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
