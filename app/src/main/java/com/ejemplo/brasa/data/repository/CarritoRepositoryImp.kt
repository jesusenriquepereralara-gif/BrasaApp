package com.ejemplo.brasa.data.repository

import com.ejemplo.brasa.data.database.dao.CarritoDao
import com.ejemplo.brasa.data.database.entity.CarritoEntity
import com.ejemplo.brasa.data.mapper.toDomain
import com.ejemplo.brasa.domain.model.ItemCarrito
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.repository.CarritoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CarritoRepositoryImp @Inject constructor(
    private val carritoDao: CarritoDao,
) : CarritoRepository {

    override fun obtenerCarrito(): Flow<List<ItemCarrito>> =
        carritoDao.obtenerCarrito().map { lista -> lista.map { it.toDomain() } }

    override suspend fun agregar(plato: Plato, cantidad: Int, detalle: String, precioUnitario: Double) {
        val existente = carritoDao.buscarIgual(plato.id, detalle)
        if (existente != null) {
            carritoDao.actualizarItem(existente.copy(cantidad = existente.cantidad + cantidad))
        } else {
            carritoDao.insertarItem(
                CarritoEntity(platoId = plato.id, cantidad = cantidad, detalle = detalle, precioUnitario = precioUnitario),
            )
        }
    }

    override suspend fun cambiarCantidad(item: ItemCarrito, cantidad: Int) {
        val entidad = item.aEntidad()
        if (cantidad <= 0) carritoDao.eliminarItem(entidad)
        else carritoDao.actualizarItem(entidad.copy(cantidad = cantidad))
    }

    override suspend fun eliminar(item: ItemCarrito) = carritoDao.eliminarItem(item.aEntidad())

    override suspend fun vaciar() = carritoDao.vaciarCarrito()

    private fun ItemCarrito.aEntidad() = CarritoEntity(
        id = id, platoId = plato.id, cantidad = cantidad, detalle = detalle, precioUnitario = precioUnitario,
    )
}
