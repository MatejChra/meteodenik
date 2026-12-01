package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.Repozitare
import cz.utb.meteodenik.data.VysledekSite
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,
    val nacitaSe: Boolean = false,
    val chyba: DuvodSelhani? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val argumenty: Detail = savedStateHandle.toRoute()

    // Stejná instance jako v MestaViewModel -> stejná cache, detail žádný nový požadavek nepošle.
    private val repository: MeteoRepository = Repozitare.meteo

    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))   // město jako v lekci 08
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()

    init {
        nactiPocasi()
    }

    /** vynutit = true u tlačítka Zkusit znovu – gesto uživatele obejde cache. */
    fun nactiPocasi(vynutit: Boolean = false) {
        val mesto = _uiState.value.mesto ?: return      // neznámé město -> není se na co ptát
        viewModelScope.launch {
            _uiState.update { it.copy(nacitaSe = true, chyba = null) }
            try {
                when (val vysledek = repository.aktualniPocasi(mesto, vynutit)) {
                    is VysledekSite.Uspech -> _uiState.update { it.copy(pocasi = vysledek.data) }
                    is VysledekSite.Selhani -> _uiState.update { it.copy(chyba = vysledek.duvod) }
                }
            } finally {
                _uiState.update { it.copy(nacitaSe = false) }
            }
        }
    }
}
