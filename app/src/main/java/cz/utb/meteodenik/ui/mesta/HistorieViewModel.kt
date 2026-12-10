package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Samostatný ViewModel: MestaViewModel(fake, FakeNastaveni()) z testu lekce 12 by třetí parametr rozbil.
@HiltViewModel
class HistorieViewModel @Inject constructor(
    private val zdroj: HistorieZdroj
) : ViewModel() {

    private val _stav = MutableStateFlow(HistorieUiState())
    val stav: StateFlow<HistorieUiState> = _stav.asStateFlow()

    fun nactiHistorii(nazevMesta: String = "Zlín") {
        if (_stav.value.nacitaSe) return                         // dvojklik nespustí druhé načítání
        viewModelScope.launch {
            _stav.update { it.copy(nacitaSe = true, chyba = null) }
            Log.d(HistorieZdroj.TAG, "ViewModel před voláním zdroje: ${Thread.currentThread().name}")
            try {
                val hodnoty = zdroj.tydenniHistorie(nazevMesta)  // main-safe, žádné withContext tady
                _stav.update { it.copy(nacitaSe = false, hodnoty = hodnoty) }
            } catch (e: CancellationException) {
                Log.d(HistorieZdroj.TAG, "Načítání zrušeno (ViewModel zanikl)")
                throw e                                          // 1) zrušení NIKDY nespolknout
            } catch (e: Exception) {
                // 2) až tady chybový stav; nacitaSe = false i v této cestě
                _stav.update { it.copy(nacitaSe = false, hodnoty = emptyList(), chyba = e.message) }
            }
            Log.d(HistorieZdroj.TAG, "Po try/catch: ${Thread.currentThread().name}")
        }
    }
}
