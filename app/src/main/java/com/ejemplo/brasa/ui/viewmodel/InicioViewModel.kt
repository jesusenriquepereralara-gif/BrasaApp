package com.ejemplo.brasa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.repository.CarritoRepository
import com.ejemplo.brasa.domain.repository.PlatoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Resumen que muestra la barra flotante "N productos en canasta". */
data class ResumenCanasta(val productos: Int = 0, val total: Double = 0.0)

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val platoRepository: PlatoRepository,
    private val carritoRepository: CarritoRepository,
) : ViewModel() {

    val platos: StateFlow<List<Plato>> = platoRepository.obtenerPlatos()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    val canasta: StateFlow<ResumenCanasta> = carritoRepository.obtenerCarrito()
        .map { items -> ResumenCanasta(items.sumOf { it.cantidad }, items.sumOf { it.importe }) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResumenCanasta())

    init {
        viewModelScope.launch { platoRepository.precargarSiVacio() }
    }

    /** Botón "+" de la lista: agrega el plato con su preparación estándar. */
    fun agregarRapido(plato: Plato) {
        viewModelScope.launch {
            carritoRepository.agregar(plato, 1, "Preparación estándar", plato.precio)
        }
    }
}
