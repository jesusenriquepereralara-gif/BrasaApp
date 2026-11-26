package com.ejemplo.brasa.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.ejemplo.brasa.data.database.entity.CarritoConPlato
import com.ejemplo.brasa.data.database.entity.CarritoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CarritoDao {
    @Insert
    suspend fun insertarItem(item: CarritoEntity)

    @Update
    suspend fun actualizarItem(item: CarritoEntity)

    @Delete
    suspend fun eliminarItem(item: CarritoEntity)

    @Query("DELETE FROM carrito")
    suspend fun vaciarCarrito()

    /** Si el mismo plato con las mismas opciones ya está, se suma la cantidad en vez de duplicar la fila. */
    @Query("SELECT * FROM carrito WHERE platoId = :platoId AND detalle = :detalle LIMIT 1")
    suspend fun buscarIgual(platoId: Int, detalle: String): CarritoEntity?

    @Transaction
    @Query("SELECT * FROM carrito ORDER BY id ASC")
    fun obtenerCarrito(): Flow<List<CarritoConPlato>>
}
