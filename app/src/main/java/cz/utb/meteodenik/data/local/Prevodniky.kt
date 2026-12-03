package cz.utb.meteodenik.data.local

import androidx.room.TypeConverter
import java.time.LocalDateTime

class Prevodniky {
    /** SQLite neumí datum – ukládám ISO-8601 text "2026-08-31T14:05", řadí se stejně jako čas. */
    @TypeConverter fun casNaText(cas: LocalDateTime?): String? = cas?.toString()
    @TypeConverter fun textNaCas(text: String?): LocalDateTime? = text?.let(LocalDateTime::parse)
}
