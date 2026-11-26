package com.ejemplo.brasa.data.di

import com.ejemplo.brasa.data.repository.CarritoRepositoryImp
import com.ejemplo.brasa.data.repository.PedidoRepositoryImp
import com.ejemplo.brasa.data.repository.PlatoRepositoryImp
import com.ejemplo.brasa.domain.repository.CarritoRepository
import com.ejemplo.brasa.domain.repository.PedidoRepository
import com.ejemplo.brasa.domain.repository.PlatoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPlatoRepository(repository: PlatoRepositoryImp): PlatoRepository

    @Binds
    @Singleton
    abstract fun bindCarritoRepository(repository: CarritoRepositoryImp): CarritoRepository

    @Binds
    @Singleton
    abstract fun bindPedidoRepository(repository: PedidoRepositoryImp): PedidoRepository
}
