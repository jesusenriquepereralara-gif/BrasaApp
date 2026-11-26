package com.ejemplo.brasa.data.repository

import com.ejemplo.brasa.data.DatosDemo
import com.ejemplo.brasa.data.database.dao.PlatoDao
import com.ejemplo.brasa.data.mapper.toDomain
import com.ejemplo.brasa.data.mapper.toEntity
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.repository.PlatoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlatoRepositoryImp @Inject constructor(
    private val platoDao: PlatoDao,
) : PlatoRepository {

    override fun obtenerPlatos(): Flow<List<Plato>> =
        platoDao.obtenerPlatos().map { lista -> lista.map { it.toDomain() } }

    override fun obtenerPlato(id: Int): Flow<Plato?> =
        platoDao.getItem(id).map { it?.toDomain() }

    override suspend fun insertarPlato(plato: Plato) = platoDao.insertarPlato(plato.toEntity())

    override suspend fun actualizarPlato(plato: Plato) = platoDao.actualizarPlato(plato.toEntity())

    override suspend fun deletePlato(plato: Plato) = platoDao.eliminarPlato(plato.toEntity())

    /** La primera vez que se abre la app la tabla está vacía: se carga el menú inicial. */
    override suspend fun precargarSiVacio() {
        if (platoDao.contarPlatos() == 0) {
            platoDao.insertarPlatos(DatosDemo.platosIniciales.map { it.toEntity() })
        }
    }
}
