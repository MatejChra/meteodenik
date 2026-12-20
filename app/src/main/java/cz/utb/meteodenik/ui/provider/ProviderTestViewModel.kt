package cz.utb.meteodenik.ui.provider

import android.content.ContentUris
import android.net.Uri
import android.util.Log
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cz.utb.meteodenik.data.MestaKontrakt
import cz.utb.meteodenik.data.MestaProviderKlient
import cz.utb.meteodenik.data.MestoZProvideru
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Výsledek posledního dotazu na provider. Texty skládá UI ze strings.xml, ViewModel Context nezná. */
sealed interface ProviderVysledek {
    data object Zadny : ProviderVysledek
    data class Radky(val mesta: List<MestoZProvideru>) : ProviderVysledek
    data class Chyba(val text: String) : ProviderVysledek
}

/** Cvičení 10.2: tři tlačítka nad MestaProviderem. ContentResolver ani Context sem nejde – jen klient z data. */
@HiltViewModel
class ProviderTestViewModel @Inject constructor(
    private val klient: MestaProviderKlient
) : ViewModel() {

    private val _vysledek = MutableStateFlow<ProviderVysledek>(ProviderVysledek.Zadny)
    val vysledek: StateFlow<ProviderVysledek> = _vysledek.asStateFlow()

    fun vsechnaMesta() = otestuj(MestaKontrakt.URI_MESTA)

    fun mestoCislo2() = otestuj(ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 2L))

    fun neznamaCesta() = otestuj("content://${MestaKontrakt.AUTHORITY}/pocasi".toUri())

    private fun otestuj(uri: Uri) {
        viewModelScope.launch {
            Log.d("Provider", "Typ $uri: ${klient.typ(uri)}")
            // Kontrola dir/item na seznamu a na …/mesta/3 (rozdíl ukazuje, že UriMatcher rozlišuje tvary)
            Log.d("Provider", "Typ ${MestaKontrakt.URI_MESTA}: ${klient.typ(MestaKontrakt.URI_MESTA)}")
            val tri = ContentUris.withAppendedId(MestaKontrakt.URI_MESTA, 3L)
            Log.d("Provider", "Typ $tri: ${klient.typ(tri)}")
            _vysledek.value = try {
                val mesta = klient.precti(uri)
                Log.d("Provider", "Přes resolver: $mesta")
                ProviderVysledek.Radky(mesta)
            } catch (e: CancellationException) {
                throw e                                    // zrušení korutiny nepolykám
            } catch (e: Exception) {
                Log.w("Provider", "Dotaz na $uri selhal", e)
                ProviderVysledek.Chyba(e.message ?: e.toString())
            }
        }
    }
}
