package com.ejemplo.brasa.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla "pedido": historial de pedidos confirmados. */
@Entity(tableName = "pedido")
data class PedidoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigo: String,
    val total: Double,
    val propina: Double,
    val metodoPago: String,
    val cantidadProductos: Int,
    val fecha: Long,
)
