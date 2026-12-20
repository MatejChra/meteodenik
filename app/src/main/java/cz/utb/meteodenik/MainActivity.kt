package cz.utb.meteodenik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cz.utb.meteodenik.navigace.MeteoDenikNavHost
import dagger.hilt.android.AndroidEntryPoint
import cz.utb.meteodenik.ui.theme.MeteoDenikTheme

// Hilt smí do aktivity vkládat – bez toho nefunguje hiltViewModel().
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Provider", "activity onCreate")   // lekce 10: řádek MestaProvider.onCreate je v Logcatu před tímto
        enableEdgeToEdge()
        setContent {
            MeteoDenikTheme {
                MeteoDenikNavHost()
            }
        }
    }
}
