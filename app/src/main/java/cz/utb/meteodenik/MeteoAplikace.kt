package cz.utb.meteodenik

import android.app.Application
import android.os.StrictMode
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

// Kořen grafu závislostí. Musí být zapsaná v manifestu (android:name=".MeteoAplikace").
// Lekce 09: WorkManager si nastavení vezme odsud (Configuration.Provider), aby workery
// vyráběla továrna od Hiltu a AktualizaceWorker dostal MeteoRepository.
@HiltAndroidApp
class MeteoAplikace : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()                       // tady Hilt vloží workerFactory
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(
                StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .penaltyDeathOnNetwork()   // síť na hlavním vlákně dál shodí aplikaci
                    .build()
            )
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()
}
