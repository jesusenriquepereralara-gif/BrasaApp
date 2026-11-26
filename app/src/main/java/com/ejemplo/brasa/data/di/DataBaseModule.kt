package com.ejemplo.brasa.data.di

import android.content.Context
import androidx.room.Room
import com.ejemplo.brasa.data.database.AppDatabase
import com.ejemplo.brasa.data.database.dao.CarritoDao
import com.ejemplo.brasa.data.database.dao.PedidoDao
import com.ejemplo.brasa.data.database.dao.PlatoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {

    @Singleton
    @Provides
    fun getInstance(@ApplicationContext context: Context): AppDatabase {
        return synchronized(this) {
            Room.databaseBuilder(
                context,
                AppDatabase::class.java,
                "brasa.db",
            )
                .fallbackToDestructiveMigration(dropAllTables = true)
                .build()
        }
    }

    @Provides
    fun providePlatoDao(database: AppDatabase): PlatoDao = database.platoDao()

    @Provides
    fun provideCarritoDao(database: AppDatabase): CarritoDao = database.carritoDao()

    @Provides
    fun providePedidoDao(database: AppDatabase): PedidoDao = database.pedidoDao()
}
