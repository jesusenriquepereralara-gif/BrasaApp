package com.ejemplo.brasa.data.repository

import com.ejemplo.brasa.data.database.dao.PedidoDao
import com.ejemplo.brasa.data.mapper.toDomain
import com.ejemplo.brasa.data.mapper.toEntity
import com.ejemplo.brasa.domain.model.Pedido
import com.ejemplo.brasa.domain.repository.PedidoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PedidoRepositoryImp @Inject constructor(
    private val pedidoDao: PedidoDao,
) : PedidoRepository {

    override fun obtenerUltimoPedido(): Flow<Pedido?> =
        pedidoDao.obtenerUltimoPedido().map { it?.toDomain() }

    override fun obtenerPedidos(): Flow<List<Pedido>> =
        pedidoDao.obtenerPedidos().map { lista -> lista.map { it.toDomain() } }

    override suspend fun registrarPedido(pedido: Pedido): Long =
        pedidoDao.insertarPedido(pedido.toEntity())
}
