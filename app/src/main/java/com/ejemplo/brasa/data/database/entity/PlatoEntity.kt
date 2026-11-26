package com.ejemplo.brasa.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla "plato": el menú de la pollería. */
@Entity(tableName = "plato")
data class PlatoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val emoji: String = "🍗",
    val etiqueta: String? = null,
    val porciones: String? = null,
) {
    init {
        require(nombre.length <= 40) { "El nombre no puede tener más de 40 caracteres" }
        require(precio >= 0) { "El precio no puede ser negativo" }
    }
}
