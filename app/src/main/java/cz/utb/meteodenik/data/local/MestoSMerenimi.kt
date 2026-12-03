package cz.utb.meteodenik.data.local

import androidx.room.Embedded
import androidx.room.Relation

/** NENÍ @Entity – jen tvar výsledku dotazu. */
data class MestoSMerenimi(
    @Embedded val mesto: MestoEntity,                              // sloupce města sem
    @Relation(parentColumn = "id", entityColumn = "mesto_id")
    val mereni: List<ZaznamEntity>                                 // + řádky z druhé tabulky
)
