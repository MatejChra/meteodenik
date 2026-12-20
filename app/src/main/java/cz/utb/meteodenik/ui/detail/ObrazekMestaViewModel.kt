package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.nastaveni.ObrazkyMest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Drží jen adresu obrázku jako text – Context ani ContentResolver ViewModel nedostává. */
@HiltViewModel
class ObrazekMestaViewModel @Inject constructor(
    private val obrazky: ObrazkyMest
) : ViewModel() {
    fun adresa(mestoId: Int): Flow<String?> = obrazky.adresa(mestoId)

    fun uloz(mestoId: Int, adresa: String) {
        viewModelScope.launch { obrazky.uloz(mestoId, adresa) }
    }
}
