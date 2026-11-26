package com.ejemplo.brasa.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.ejemplo.brasa.data.database.dao.CarritoDao
import com.ejemplo.brasa.data.database.dao.PedidoDao
import com.ejemplo.brasa.data.database.dao.PlatoDao
import com.ejemplo.brasa.data.database.entity.CarritoEntity
import com.ejemplo.brasa.data.database.entity.PedidoEntity
import com.ejemplo.brasa.data.database.entity.PlatoEntity

@Database(
    entities = [PlatoEntity::class, CarritoEntity::class, PedidoEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun platoDao(): PlatoDao
    abstract fun carritoDao(): CarritoDao
    abstract fun pedidoDao(): PedidoDao
}
