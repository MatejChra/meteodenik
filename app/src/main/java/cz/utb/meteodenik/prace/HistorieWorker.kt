package cz.utb.meteodenik.prace

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import cz.utb.meteodenik.data.HistorieZdroj
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/** Cvičení 9.2: periodicky „stáhne“ týdenní historii města. HistorieZdroj z 9.1 dodá Hilt. */
@HiltWorker
class HistorieWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted parametry: WorkerParameters,
    private val zdroj: HistorieZdroj
) : CoroutineWorker(appContext, parametry) {

    override suspend fun doWork(): Result {
        val mesto = inputData.getString(KLIC_MESTO) ?: return Result.failure()
        return try {
            val hodnoty = zdroj.tydenniHistorie(mesto)           // main-safe, blokuje jen vlákno IO
            Log.i(TAG, "Historie pro $mesto: ${hodnoty.size} dní (pokus ${runAttemptCount + 1})")
            Result.success(workDataOf(KLIC_POCET_DNI to hodnoty.size))
        } catch (e: CancellationException) {
            throw e                                              // zrušení (cancel, ztráta podmínky) dál
        } catch (e: Exception) {
            Log.w(TAG, "Historie selhala: ${e.message} (pokus ${runAttemptCount + 1})")
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        const val TAG = "HistorieWorker"
        const val KLIC_MESTO = "mesto"
        const val KLIC_POCET_DNI = "pocetDni"
    }
}
