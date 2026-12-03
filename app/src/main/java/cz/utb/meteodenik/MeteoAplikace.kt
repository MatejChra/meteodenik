package cz.utb.meteodenik

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

// Kořen grafu závislostí. Musí být zapsaná v manifestu (android:name=".MeteoAplikace").
@HiltAndroidApp
class MeteoAplikace : Application()
