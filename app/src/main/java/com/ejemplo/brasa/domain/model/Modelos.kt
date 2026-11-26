package com.ejemplo.brasa.domain.model

import java.util.Locale

/** Modelos de dominio: los usa la UI y no dependen de Room. */
data class Plato(
    val id: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val precio: Double = 0.0,
    val emoji: String = "🍗",
    val etiqueta: String? = null,
    val porciones: String? = null,
)

data class ItemCarrito(
    val id: Int = 0,
    val plato: Plato,
    val cantidad: Int,
    val detalle: String,
    val precioUnitario: Double,
) {
    val importe: Double get() = precioUnitario * cantidad
}

data class Pedido(
    val id: Int = 0,
    val codigo: String,
    val total: Double,
    val propina: Double,
    val metodoPago: String,
    val cantidadProductos: Int,
    val fecha: Long = System.currentTimeMillis(),
)

data class Opcion(val nombre: String, val detalle: String, val extra: Double = 0.0)

data class GrupoOpciones(
    val titulo: String,
    val subtitulo: String,
    val obligatorio: Boolean,
    val maximo: Int,
    val opciones: List<Opcion>,
)

data class MetodoPago(val id: String, val titulo: String, val detalle: String, val sello: String)

enum class EstadoPaso { COMPLETADO, ACTUAL, PENDIENTE }

data class PasoPedido(val titulo: String, val detalle: String, val hora: String, val estado: EstadoPaso)

fun soles(valor: Double): String = "S/ " + String.format(Locale.US, "%.2f", valor)
