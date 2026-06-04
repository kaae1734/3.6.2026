package ni.edu.uam.inventarioacademico.data

import androidx.room.Embedded
import androidx.room.Relation

data class EquipoConPrestamo(
    @Embedded val prestamo: Prestamo,
    @Relation(
        parentColumn = "equipoId",
        entityColumn = "id"
    )
    val equipo: Equipo
)
