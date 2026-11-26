package com.ejemplo.brasa.domain.repository

import com.ejemplo.brasa.domain.model.ItemCarrito
import com.ejemplo.brasa.domain.model.Pedido
import com.ejemplo.brasa.domain.model.Plato
import kotlinx.coroutines.flow.Flow

interface PlatoRepository {
    fun obtenerPlatos(): Flow<List<Plato>>
    fun obtenerPlato(id: Int): Flow<Plato?>
    suspend fun insertarPlato(plato: Plato)
    suspend fun actualizarPlato(plato: Plato)
    suspend fun deletePlato(plato: Plato)
    suspend fun precargarSiVacio()
}

interface CarritoRepository {
    fun obtenerCarrito(): Flow<List<ItemCarrito>>
    suspend fun agregar(plato: Plato, cantidad: Int, detalle: String, precioUnitario: Double)
    suspend fun cambiarCantidad(item: ItemCarrito, cantidad: Int)
    suspend fun eliminar(item: ItemCarrito)
    suspend fun vaciar()
}

interface PedidoRepository {
    fun obtenerUltimoPedido(): Flow<Pedido?>
    fun obtenerPedidos(): Flow<List<Pedido>>
    suspend fun registrarPedido(pedido: Pedido): Long
}
