package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.nastaveni.JednotkaTeploty
import cz.utb.meteodenik.data.nastaveni.Nastaveni
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MeteoZaznam
import cz.utb.meteodenik.navigace.Detail
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DetailUiState(
    val mesto: Mesto? = null,
    val pocasi: MeteoZaznam? = null,     // null = měření zatím není
    val jednotka: JednotkaTeploty = JednotkaTeploty.CELSIUS
)

@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,  // Hilt dodá sám, jako dřív viewModel()
    repository: MeteoRepository,         // místo MestaZdroj a Repozitare
    nastaveni: Nastaveni                 // jednotka jako na seznamu
) : ViewModel() {

    private val argumenty: Detail = savedStateHandle.toRoute()

    // Stejný vzor jako MestaViewModel: čteme z Roomu, síť sem nepatří.
    val uiState: StateFlow<DetailUiState> = combine(
        repository.sledujMesta(),
        nastaveni.jednotka
    ) { seznam, jednotka ->
        val radek = seznam.firstOrNull { it.mesto.id == argumenty.mestoId }
        DetailUiState(mesto = radek?.mesto, pocasi = radek?.pocasi, jednotka = jednotka)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetailUiState())
}
