package com.ejemplo.brasa.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ejemplo.brasa.data.database.entity.PedidoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {
    @Insert
    suspend fun insertarPedido(pedido: PedidoEntity): Long

    @Query("SELECT * FROM pedido ORDER BY fecha DESC LIMIT 1")
    fun obtenerUltimoPedido(): Flow<PedidoEntity?>

    @Query("SELECT * FROM pedido ORDER BY fecha DESC")
    fun obtenerPedidos(): Flow<List<PedidoEntity>>
}
