package cz.utb.meteodenik.ui.mesta

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val KLIC_VYBRANE_MESTO = "vybraneMestoId"   // z lekce 08

class MestaViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Dočasně přes singleton. V lekci 12 sem Hilt vloží repository konstruktorem.
    private val repository: MeteoRepository = Repozitare.meteo

    // Zapisovat smí jen ViewModel; ven jde typ StateFlow, takže UI do něj zapsat nemůže.
    private val _uiState = MutableStateFlow(
        MestaUiState(
            mesta = vychoziMesta(),
            vybraneMestoId = savedStateHandle.get<Int>(KLIC_VYBRANE_MESTO)
        )
    )
    val uiState: StateFlow<MestaUiState> = _uiState.asStateFlow()

    init {
        obnov()     // jen jednou – při otočení se ViewModel nevytváří znovu, takže ani nestahuje
    }

    fun vyberMesto(id: Int) {
        savedStateHandle[KLIC_VYBRANE_MESTO] = id
        _uiState.update { it.copy(vybraneMestoId = id) }
    }

    // Mazání ze cvičení 7.2 zůstává; počasí ostatních měst se tím nemění.
    fun smazMesto(id: Int) {
        MestaZdroj.smaz(id)
        if (_uiState.value.vybraneMestoId == id) savedStateHandle[KLIC_VYBRANE_MESTO] = null
        _uiState.update { stav ->
            stav.copy(
                mesta = stav.mesta.filterNot { radek -> radek.mesto.id == id },
                vybraneMestoId = stav.vybraneMestoId.takeIf { it != id }
            )
        }
    }

    /** vynutit = true jen při gestu uživatele (Obnovit, Zkusit znovu) – obejde cache Repository. */
    fun obnov(vynutit: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                var prvniChyba: DuvodSelhani? = null
                val doplnena = _uiState.value.mesta.map { radek ->
                    when (val vysledek = repository.aktualniPocasi(radek.mesto, vynutit)) {
                        is VysledekSite.Uspech -> radek.copy(pocasi = vysledek.data)
                        is VysledekSite.Selhani -> {
                            if (prvniChyba == null) prvniChyba = vysledek.duvod
                            radek       // ponecháme, co už bylo načtené
                        }
                    }
                }
                _uiState.update { it.copy(mesta = doplnena, chyba = prvniChyba) }
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }   // i při zrušení
            }
        }
    }

    // Města z MestaZdroj, počasí zatím nemáme – doplní ho obnov().
    private fun vychoziMesta(): List<MestoSPocasim> =
        MestaZdroj.mesta.value.map { mesto -> MestoSPocasim(mesto) }

    // Měřák ze cvičení 8.1: při otočení se nevypíše, při opuštění obrazovky ano.
    override fun onCleared() {
        Log.d("Stav", "onCleared")
    }
}
