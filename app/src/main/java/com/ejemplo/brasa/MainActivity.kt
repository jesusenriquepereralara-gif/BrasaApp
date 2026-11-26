package com.ejemplo.brasa

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ejemplo.brasa.ui.screens.CarritoScreen
import com.ejemplo.brasa.ui.screens.DetallePlatoScreen
import com.ejemplo.brasa.ui.screens.InicioScreen
import com.ejemplo.brasa.ui.screens.SeguimientoScreen
import com.ejemplo.brasa.ui.theme.BrasaTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BrasaTheme { AppBrasa() } }
    }
}

enum class Pantalla { INICIO, DETALLE, CARRITO, SEGUIMIENTO }

/** Navegación entre las 4 pantallas: Inicio → Detalle → Carrito → Seguimiento. */
@Composable
fun AppBrasa() {
    var pantalla by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var platoSeleccionado by rememberSaveable { mutableIntStateOf(0) }

    BackHandler(enabled = pantalla != Pantalla.INICIO) { pantalla = Pantalla.INICIO }

    when (pantalla) {
        Pantalla.INICIO -> InicioScreen(
            onAbrirPlato = { plato ->
                platoSeleccionado = plato.id
                pantalla = Pantalla.DETALLE
            },
            onVerCanasta = { pantalla = Pantalla.CARRITO },
        )
        Pantalla.DETALLE -> DetallePlatoScreen(
            platoId = platoSeleccionado,
            onBack = { pantalla = Pantalla.INICIO },
            onAgregado = { pantalla = Pantalla.CARRITO },
        )
        Pantalla.CARRITO -> CarritoScreen(
            onBack = { pantalla = Pantalla.INICIO },
            onPedidoConfirmado = { pantalla = Pantalla.SEGUIMIENTO },
        )
        Pantalla.SEGUIMIENTO -> SeguimientoScreen(
            onBack = { pantalla = Pantalla.INICIO },
        )
    }
}
