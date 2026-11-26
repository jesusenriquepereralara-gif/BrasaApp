package com.ejemplo.brasa.data.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ejemplo.brasa.data.database.entity.PlatoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlatoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPlato(plato: PlatoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarPlatos(platos: List<PlatoEntity>)

    @Update
    suspend fun actualizarPlato(plato: PlatoEntity)

    @Delete
    suspend fun eliminarPlato(plato: PlatoEntity)

    @Query("SELECT * FROM plato WHERE id = :id")
    fun getItem(id: Int): Flow<PlatoEntity?>

    @Query("SELECT * FROM plato ORDER BY id ASC")
    fun obtenerPlatos(): Flow<List<PlatoEntity>>

    @Query("SELECT COUNT(*) FROM plato")
    suspend fun contarPlatos(): Int
}
