package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaZdroj
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Zapisovat smí jen ViewModel; ven jde typ StateFlow (explicitně), takže UI do něj zapsat nemůže.
    private val _uiState = MutableStateFlow(MestaUiState())
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    private val vybraneMestoId: StateFlow<Int?> =
        savedStateHandle.getStateFlow<Int?>(KLIC_VYBRANE_MESTO, null)

    init {
        // Každá změna seznamu nebo výběru = nová instance MestaUiState.
        combine(MestaZdroj.mesta, vybraneMestoId) { seznam, vybraneId ->
            MestaUiState(mesta = seznam, vybraneMestoId = vybraneId)
        }.onEach { novyStav -> _uiState.value = novyStav }
            .launchIn(viewModelScope)
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
    }

    // Prázdný nebo mezerový vstup se ignoruje. Vrací false, když město se stejným
    // názvem už v seznamu je – UI pak ukáže chybu (7.2).
    fun pridejMesto(nazev: String): Boolean {
        if (nazev.isBlank()) return true
        if (MestaZdroj.existuje(nazev)) return false
        MestaZdroj.pridej(nazev.trim())
        return true
    }

    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (vybraneMestoId.value == id) savedStateHandle[KLIC_VYBRANE_MESTO] = null
    }

    // Měřák ze cvičení 8.1: při otočení se nevypíše, při opuštění obrazovky ano.
    override fun onCleared() {
        Log.d("Stav", "onCleared")
    }
}
