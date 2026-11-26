package com.ejemplo.brasa.data.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/**
 * Tabla "carrito": cada fila es un plato agregado a la canasta con las opciones elegidas.
 * Si se borra un plato del menú, se borran también sus filas del carrito (CASCADE).
 */
@Entity(
    tableName = "carrito",
    foreignKeys = [
        ForeignKey(
            entity = PlatoEntity::class,
            parentColumns = ["id"],
            childColumns = ["platoId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("platoId")],
)
data class CarritoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val platoId: Int,
    val cantidad: Int,
    val detalle: String = "",
    val precioUnitario: Double,
) {
    init {
        require(cantidad > 0) { "La cantidad debe ser mayor a cero" }
    }
}

/** Resultado de consulta: una fila del carrito junto con su plato. */
data class CarritoConPlato(
    @Embedded val item: CarritoEntity,
    @Relation(parentColumn = "platoId", entityColumn = "id")
    val plato: PlatoEntity,
)
