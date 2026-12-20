package cz.utb.meteodenik.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Čtení obrázku z cizí aplikace přes ContentResolver. Žádná cesta k souboru, jen proud bajtů z adresy content://.
 * Bez trvalého grantu skončí openInputStream po restartu SecurityException (výjimku nechávám projít k volajícímu).
 */
object ObrazekCteni {

    suspend fun nactiBitmapu(context: Context, uri: Uri, maxStrana: Int = 1024): Bitmap? =
        withContext(Dispatchers.IO) {
            val resolver = context.contentResolver
            // 1. průchod: jen rozměry, ať do paměti nenačtu fotku 4000 × 3000 celou
            val rozmery = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, rozmery) }
            var zmenseni = 1
            while (rozmery.outWidth / (zmenseni * 2) >= maxStrana || rozmery.outHeight / (zmenseni * 2) >= maxStrana) {
                zmenseni *= 2
            }
            // 2. průchod: samotný obrázek, zmenšený
            val volby = BitmapFactory.Options().apply { inSampleSize = zmenseni }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, volby) }
        }
}
