package com.ejemplo.brasa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.repository.CarritoRepository
import com.ejemplo.brasa.domain.repository.PlatoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetallePlatoViewModel @Inject constructor(
    private val platoRepository: PlatoRepository,
    private val carritoRepository: CarritoRepository,
) : ViewModel() {

    private val platoId = MutableStateFlow(0)

    /** Cada vez que cambia el id se vuelve a consultar el plato en Room. */
    val plato: StateFlow<Plato?> = platoId
        .flatMapLatest { id -> platoRepository.obtenerPlato(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun cargar(id: Int) {
        platoId.value = id
    }

    fun agregarAlCarrito(
        plato: Plato,
        cantidad: Int,
        detalle: String,
        precioUnitario: Double,
        alTerminar: () -> Unit,
    ) {
        if (cantidad <= 0) return
        viewModelScope.launch {
            carritoRepository.agregar(plato, cantidad, detalle, precioUnitario)
            alTerminar()
        }
    }
}
