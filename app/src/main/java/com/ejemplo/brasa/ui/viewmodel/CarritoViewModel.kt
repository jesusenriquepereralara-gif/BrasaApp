package com.ejemplo.brasa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.brasa.domain.model.ItemCarrito
import com.ejemplo.brasa.domain.model.Pedido
import com.ejemplo.brasa.domain.repository.CarritoRepository
import com.ejemplo.brasa.domain.repository.PedidoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class CarritoViewModel @Inject constructor(
    private val carritoRepository: CarritoRepository,
    private val pedidoRepository: PedidoRepository,
) : ViewModel() {

    val items: StateFlow<List<ItemCarrito>> = carritoRepository.obtenerCarrito()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** Con 0 unidades el plato se elimina del carrito. */
    fun cambiarCantidad(item: ItemCarrito, cantidad: Int) {
        viewModelScope.launch { carritoRepository.cambiarCantidad(item, cantidad) }
    }

    fun eliminar(item: ItemCarrito) {
        viewModelScope.launch { carritoRepository.eliminar(item) }
    }

    /** Guarda el pedido en la tabla "pedido" y vacía el carrito. */
    fun confirmarPedido(total: Double, propina: Double, metodoPago: String, alTerminar: () -> Unit) {
        val actuales = items.value
        if (actuales.isEmpty()) return
        viewModelScope.launch {
            pedidoRepository.registrarPedido(
                Pedido(
                    codigo = "BF-" + Random.nextInt(1000, 9999),
                    total = total,
                    propina = propina,
                    metodoPago = metodoPago,
                    cantidadProductos = actuales.sumOf { it.cantidad },
                ),
            )
            carritoRepository.vaciar()
            alTerminar()
        }
    }
}
