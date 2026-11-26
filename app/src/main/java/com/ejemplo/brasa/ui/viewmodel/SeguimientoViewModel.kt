package com.ejemplo.brasa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ejemplo.brasa.domain.model.Pedido
import com.ejemplo.brasa.domain.repository.PedidoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SeguimientoViewModel @Inject constructor(
    pedidoRepository: PedidoRepository,
) : ViewModel() {

    val ultimoPedido: StateFlow<Pedido?> = pedidoRepository.obtenerUltimoPedido()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
