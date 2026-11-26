package com.ejemplo.brasa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.brasa.data.DatosDemo
import com.ejemplo.brasa.domain.model.ItemCarrito
import com.ejemplo.brasa.domain.model.MetodoPago
import com.ejemplo.brasa.domain.model.soles
import com.ejemplo.brasa.ui.components.BarraSuperior
import com.ejemplo.brasa.ui.components.Etiqueta
import com.ejemplo.brasa.ui.components.FilaMonto
import com.ejemplo.brasa.ui.components.ImagenPlato
import com.ejemplo.brasa.ui.components.SelectorCantidad
import com.ejemplo.brasa.ui.components.Tarjeta
import com.ejemplo.brasa.ui.components.TituloSeccion
import com.ejemplo.brasa.ui.theme.Borde
import com.ejemplo.brasa.ui.theme.Brasa
import com.ejemplo.brasa.ui.theme.BrasaClaro
import com.ejemplo.brasa.ui.theme.BrasaTheme
import com.ejemplo.brasa.ui.theme.Carbon
import com.ejemplo.brasa.ui.theme.Crema
import com.ejemplo.brasa.ui.theme.TextoSuave
import com.ejemplo.brasa.ui.theme.Verde
import com.ejemplo.brasa.ui.theme.VerdeClaro
import com.ejemplo.brasa.ui.viewmodel.CarritoViewModel

/** Pantalla conectada a Room: lee la tabla "carrito" y guarda el pedido en la tabla "pedido". */
@Composable
fun CarritoScreen(
    onBack: () -> Unit,
    onPedidoConfirmado: () -> Unit,
    viewModel: CarritoViewModel = hiltViewModel(),
) {
    val items by viewModel.items.collectAsStateWithLifecycle()
    CarritoContenido(
        items = items,
        onBack = onBack,
        onCambiarCantidad = viewModel::cambiarCantidad,
        onConfirmar = { total, propina, metodo ->
            viewModel.confirmarPedido(total, propina, metodo, onPedidoConfirmado)
        },
    )
}

@Composable
fun CarritoContenido(
    items: List<ItemCarrito>,
    onBack: () -> Unit,
    onCambiarCantidad: (ItemCarrito, Int) -> Unit,
    onConfirmar: (total: Double, propina: Double, metodoPago: String) -> Unit,
) {
    var codigoCupon by remember { mutableStateOf(DatosDemo.CUPON) }
    var cuponAplicado by remember { mutableStateOf(true) }
    var errorCupon by remember { mutableStateOf<String?>(null) }
    var propina by remember { mutableDoubleStateOf(5.0) }
    var metodo by remember { mutableStateOf(DatosDemo.metodosPago.first().id) }

    val subtotal = items.sumOf { it.importe }
    val descuento = if (cuponAplicado) DatosDemo.DESCUENTO_CUPON else 0.0
    val total = (subtotal - descuento + DatosDemo.COSTO_ENVIO + propina).coerceAtLeast(0.0)
    val nombreMetodo = DatosDemo.metodosPago.first { it.id == metodo }.let { "${it.titulo} (${it.detalle})" }

    Scaffold(
        containerColor = Crema,
        topBar = { BarraSuperior("Detalle del Pedido", onBack) },
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Column(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, null, tint = Verde, modifier = Modifier.size(12.dp))
                        Text(" Transacción encriptada de 256 bits", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { onConfirmar(total, propina, nombreMetodo) },
                        enabled = items.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Brasa),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                    ) {
                        Text("Confirmar y Pagar", modifier = Modifier.weight(1f))
                        Text(soles(total), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---------- Estado + dirección ----------
            Row(verticalAlignment = Alignment.CenterVertically) {
                Etiqueta("PEDIDO EN CURSO", BrasaClaro, Brasa, icono = Icons.Filled.Whatshot)
                Spacer(Modifier.weight(1f))
                Text(
                    "${items.sumOf { it.cantidad }} platos seleccionados",
                    style = MaterialTheme.typography.bodySmall, color = TextoSuave,
                )
            }
            Tarjeta {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(Icons.Filled.LocationOn, null, tint = Brasa)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("DIRECCIÓN DE ENTREGA • 30-40 min", style = MaterialTheme.typography.labelSmall, color = Brasa)
                        Text("Av. Principal 450, Dpto 402, Miraflores", style = MaterialTheme.typography.titleSmall)
                    }
                    Text(
                        "Cambiar", style = MaterialTheme.typography.labelSmall, color = Brasa,
                        modifier = Modifier.clickable { }.padding(4.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Crema).padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Info, null, tint = TextoSuave, modifier = Modifier.size(14.dp))
                    Text("  Instrucción: ", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                    Text("Dejar en recepción", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }

            // ---------- Platos ----------
            TituloSeccion("Resumen del Fuego", accion = "Revisar todos")
            if (items.isEmpty()) {
                Tarjeta {
                    Text("Tu canasta está vacía", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Vuelve al menú y agrega un plato para continuar.",
                        style = MaterialTheme.typography.bodySmall, color = TextoSuave,
                    )
                }
            }
            items.forEach { item ->
                Tarjeta {
                    Row {
                        ImagenPlato(item.plato.emoji, Modifier.size(72.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.plato.nombre, style = MaterialTheme.typography.titleSmall)
                            Text(item.detalle, style = MaterialTheme.typography.bodySmall, color = TextoSuave, maxLines = 2)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    soles(item.importe),
                                    style = MaterialTheme.typography.titleMedium, color = Brasa,
                                    modifier = Modifier.weight(1f),
                                )
                                // Con 0 unidades el plato se elimina de la canasta
                                SelectorCantidad(item.cantidad, { nueva ->
                                    onCambiarCantidad(item, nueva)
                                }, minimo = 0, tamano = 26.dp)
                            }
                        }
                    }
                }
            }

            // ---------- Cupón ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocalOffer, null, tint = Brasa, modifier = Modifier.size(18.dp))
                    Text("  Cupón de Descuento", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (cuponAplicado) Etiqueta("Válido hoy", VerdeClaro, Verde, icono = Icons.Filled.Verified)
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = codigoCupon,
                        onValueChange = { codigoCupon = it.uppercase(); errorCupon = null },
                        singleLine = true,
                        isError = errorCupon != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Brasa, unfocusedBorderColor = Borde),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = {
                            cuponAplicado = codigoCupon.trim() == DatosDemo.CUPON
                            errorCupon = if (cuponAplicado) null else "El cupón no existe o ya venció."
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Brasa),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    ) { Text("APLICAR", style = MaterialTheme.typography.labelSmall) }
                }
                errorCupon?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (cuponAplicado) {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(VerdeClaro).padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(16.dp))
                        Text(
                            "  ${DatosDemo.CUPON} aplicado", color = Verde,
                            style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f),
                        )
                        Text("− ${soles(DatosDemo.DESCUENTO_CUPON)}", color = Verde, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            // ---------- Propina ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.VolunteerActivism, null, tint = Brasa, modifier = Modifier.size(18.dp))
                    Text("  Propina para el Repartidor", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("100% para él", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                }
                Text(
                    "Tu valor viaja con nosotros: más rápido para que tu pollo llegue humeante y crocante.",
                    style = MaterialTheme.typography.bodySmall, color = TextoSuave,
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(2.0, 5.0, 8.0).forEach { monto ->
                        OpcionPropina(soles(monto), propina == monto, Modifier.weight(1f)) { propina = monto }
                    }
                    OpcionPropina("Sin propina", propina == 0.0, Modifier.weight(1f)) { propina = 0.0 }
                }
            }

            // ---------- Método de pago ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Método de Pago", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Etiqueta("Pago seguro", VerdeClaro, Verde, icono = Icons.Filled.Lock)
                }
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DatosDemo.metodosPago.forEach { m ->
                        FilaMetodoPago(m, iconoPago(m.id), metodo == m.id) { metodo = m.id }
                    }
                }
            }

            // ---------- Detalle de cobro ----------
            Tarjeta {
                Text("Detalle de Cobro", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                FilaMonto("Subtotal platos", subtotal)
                if (cuponAplicado) FilaMonto("Descuento cupón (${DatosDemo.CUPON})", descuento, color = Verde, negativo = true)
                FilaMonto("Costo de envío express", DatosDemo.COSTO_ENVIO)
                FilaMonto("Propina repartidor", propina)
                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = Borde)
                FilaMonto("Total a Pagar", total, negrita = true)
                Text("Incluye IGV y emisión electrónica", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
            }
        }
    }
}

private fun iconoPago(id: String): ImageVector = when (id) {
    "tarjeta" -> Icons.Filled.CreditCard
    "yape" -> Icons.Filled.PhoneAndroid
    else -> Icons.Filled.Payments
}

@Composable
private fun OpcionPropina(texto: String, seleccionada: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Text(
        texto,
        style = MaterialTheme.typography.labelSmall,
        color = if (seleccionada) Color.White else Carbon,
        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = modifier
            .clip(forma)
            .background(if (seleccionada) Brasa else Color.White)
            .border(1.dp, if (seleccionada) Brasa else Borde, forma)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
    )
}

@Composable
private fun FilaMetodoPago(metodo: MetodoPago, icono: ImageVector, seleccionado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (seleccionado) BrasaClaro else Color.White)
            .border(1.dp, if (seleccionado) Brasa else Borde, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = seleccionado, onClick = onClick,
            colors = RadioButtonDefaults.colors(selectedColor = Brasa, unselectedColor = Borde),
        )
        Icon(icono, null, tint = if (seleccionado) Brasa else TextoSuave)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(metodo.titulo, style = MaterialTheme.typography.titleSmall)
            Text(metodo.detalle, style = MaterialTheme.typography.bodySmall, color = TextoSuave)
        }
        Etiqueta(metodo.sello, Color(0xFFF3EEEA), Carbon)
    }
}

@Preview(showBackground = true, heightDp = 1700)
@Composable
private fun PreviewCarrito() {
    BrasaTheme {
        val p = DatosDemo.platosPreview
        CarritoContenido(
            items = listOf(
                ItemCarrito(1, p[0], 1, "Papas nativas, ensalada clásica, ají pollero", p[0].precio),
                ItemCarrito(2, p[4], 1, "Preparación estándar", p[4].precio),
                ItemCarrito(3, p[5], 1, "Preparación estándar", p[5].precio),
            ),
            onBack = {}, onCambiarCantidad = { _, _ -> }, onConfirmar = { _, _, _ -> },
        )
    }
}
