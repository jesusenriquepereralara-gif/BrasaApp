package com.ejemplo.brasa.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.brasa.data.DatosDemo
import com.ejemplo.brasa.domain.model.EstadoPaso
import com.ejemplo.brasa.domain.model.PasoPedido
import com.ejemplo.brasa.domain.model.soles
import com.ejemplo.brasa.ui.components.BarraSuperior
import com.ejemplo.brasa.ui.components.Etiqueta
import com.ejemplo.brasa.ui.components.ImagenPlato
import com.ejemplo.brasa.ui.components.Tarjeta
import com.ejemplo.brasa.ui.theme.Borde
import com.ejemplo.brasa.ui.theme.Brasa
import com.ejemplo.brasa.ui.theme.BrasaClaro
import com.ejemplo.brasa.ui.theme.BrasaTheme
import com.ejemplo.brasa.ui.theme.Carbon
import com.ejemplo.brasa.ui.theme.Crema
import com.ejemplo.brasa.ui.theme.Dorado
import com.ejemplo.brasa.ui.theme.TextoSuave
import com.ejemplo.brasa.ui.theme.Verde
import com.ejemplo.brasa.ui.theme.VerdeClaro
import com.ejemplo.brasa.ui.viewmodel.SeguimientoViewModel

/** Pantalla conectada a Room: muestra el último pedido guardado en la tabla "pedido". */
@Composable
fun SeguimientoScreen(
    onBack: () -> Unit,
    viewModel: SeguimientoViewModel = hiltViewModel(),
) {
    val pedido by viewModel.ultimoPedido.collectAsStateWithLifecycle()
    val actual = pedido
    if (actual == null) {
        Box(Modifier.fillMaxSize().background(Crema), contentAlignment = Alignment.Center) {
            Text("Aún no tienes pedidos", style = MaterialTheme.typography.titleMedium, color = TextoSuave)
        }
    } else {
        SeguimientoContenido(
            onBack = onBack,
            codigo = actual.codigo,
            total = actual.total,
            cantidadProductos = actual.cantidadProductos,
            metodoPago = actual.metodoPago,
        )
    }
}

@Composable
fun SeguimientoContenido(
    onBack: () -> Unit,
    codigo: String,
    total: Double,
    cantidadProductos: Int,
    metodoPago: String,
    pasos: List<PasoPedido> = DatosDemo.pasos,
) {
    Scaffold(
        containerColor = Crema,
        topBar = { BarraSuperior("Seguimiento En Vivo", onBack) },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // ---------- Encabezado del pedido ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Etiqueta("EN CAMINO", BrasaClaro, Brasa, icono = Icons.Filled.TwoWheeler)
                        Spacer(Modifier.height(6.dp))
                        Text("Pedido #$codigo", style = MaterialTheme.typography.titleLarge)
                        Text("Hora estimada: 20:15 – 20:20", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Tiempo estimado", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                        Text("18 – 24 min", style = MaterialTheme.typography.titleLarge, color = Brasa)
                        Spacer(Modifier.height(4.dp))
                        Etiqueta("Recién salido del fuego", VerdeClaro, Verde, icono = Icons.Filled.LocalFireDepartment)
                    }
                }
                Spacer(Modifier.height(12.dp))
                MapaRuta(Modifier.fillMaxWidth().height(190.dp))
            }

            // ---------- Repartidor ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        ImagenPlato("🧑🏽", Modifier.size(72.dp), forma = CircleShape, tamanoEmoji = 40.sp)
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Verde)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(12.dp)) }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Carlos", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(6.dp))
                            Etiqueta("Moto", Color(0xFFF3EEEA), Carbon)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = Dorado, modifier = Modifier.size(14.dp))
                            Text(" 4.9 • 1,240 entregas", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                        }
                        Text("Honda Wave • ABC-123", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                    }
                    BotonContacto(Icons.Filled.Call, "Llamar a Carlos", relleno = false)
                    Spacer(Modifier.width(8.dp))
                    BotonContacto(Icons.AutoMirrored.Filled.Chat, "Escribir a Carlos", relleno = true)
                }
            }

            // ---------- Línea de tiempo ----------
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Estado del pedido", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text("Actualizado hace 1 min", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                }
                Spacer(Modifier.height(12.dp))
                pasos.forEachIndexed { i, paso ->
                    PasoLineaTiempo(paso, esUltimo = i == pasos.lastIndex)
                }
            }

            // ---------- Resumen ----------
            Tarjeta(Modifier.clickable { }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(BrasaClaro),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Receipt, null, tint = Brasa, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("$cantidadProductos productos • ${soles(total)}", style = MaterialTheme.typography.titleSmall)
                        Text("Pago con $metodoPago", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                    }
                    Icon(Icons.Filled.KeyboardArrowDown, "Ver detalle", tint = TextoSuave)
                }
            }

            Row(
                Modifier.fillMaxWidth().clickable { }.padding(8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Filled.SupportAgent, null, tint = Brasa, modifier = Modifier.size(18.dp))
                Text("  ¿Problemas con tu pedido? ", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                Text("Contactar a soporte", style = MaterialTheme.typography.bodySmall, color = Brasa, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/**
 * Mapa dibujado con Canvas para que funcione sin claves de API.
 * En producción puedes reemplazarlo por GoogleMap { } de maps-compose.
 */
@Composable
private fun MapaRuta(modifier: Modifier) {
    val pulso = rememberInfiniteTransition(label = "pulso-moto")
    val radio by pulso.animateFloat(
        initialValue = 16f, targetValue = 30f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "radio",
    )
    Box(modifier.clip(RoundedCornerShape(16.dp)).background(Color(0xFFEEF2EF))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val calle = Color(0xFFDCE3DE)
            // Mar al pie del mapa (Costa Verde)
            drawRect(Color(0xFFCFE3F1), topLeft = Offset(0f, h * 0.84f), size = Size(w, h * 0.16f))
            // Cuadrícula de calles
            for (i in 1..5) drawLine(calle, Offset(0f, h * i / 6f), Offset(w, h * i / 6f - h * 0.08f), strokeWidth = 7f)
            for (i in 1..5) drawLine(calle, Offset(w * i / 6f, 0f), Offset(w * i / 6f + w * 0.06f, h * 0.84f), strokeWidth = 7f)
            // Parque
            drawRoundRect(Color(0xFFD5EBD6), topLeft = Offset(w * 0.38f, h * 0.12f), size = Size(w * 0.14f, h * 0.18f))

            val inicio = Offset(w * 0.14f, h * 0.70f)
            val moto = Offset(w * 0.56f, h * 0.40f)
            val destino = Offset(w * 0.86f, h * 0.22f)

            // Tramo recorrido (sólido) y tramo pendiente (punteado)
            val recorrido = Path().apply {
                moveTo(inicio.x, inicio.y)
                cubicTo(w * 0.30f, h * 0.62f, w * 0.40f, h * 0.36f, moto.x, moto.y)
            }
            val pendiente = Path().apply {
                moveTo(moto.x, moto.y)
                cubicTo(w * 0.68f, h * 0.44f, w * 0.76f, h * 0.24f, destino.x, destino.y)
            }
            drawPath(recorrido, Brasa, style = Stroke(width = 9f, cap = StrokeCap.Round))
            drawPath(
                pendiente, Brasa.copy(alpha = 0.6f),
                style = Stroke(width = 9f, cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f))),
            )
            drawCircle(Carbon, 12f, inicio)
            drawCircle(Color.White, 5f, inicio)
            drawCircle(Brasa, 16f, destino)
            drawCircle(Color.White, 7f, destino)
            drawCircle(Brasa.copy(alpha = 0.2f), radio, moto)
            drawCircle(Color.White, 15f, moto)
            drawCircle(Brasa, 11f, moto)
        }
        Etiqueta("Brasa Central", Color.White, Carbon, modifier = Modifier.align(Alignment.BottomStart).padding(10.dp))
        Etiqueta("Tu Entrega", Brasa, Color.White, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp))
        Etiqueta(
            "Carlos está a 1.4 km", Carbon, Color.White, icono = Icons.Filled.TwoWheeler,
            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
        )
    }
}

@Composable
private fun BotonContacto(icono: ImageVector, descripcion: String, relleno: Boolean) {
    Box(
        Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(if (relleno) Brasa else BrasaClaro)
            .clickable { },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icono, descripcion, tint = if (relleno) Color.White else Brasa, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun PasoLineaTiempo(paso: PasoPedido, esUltimo: Boolean) {
    val pulso = rememberInfiniteTransition(label = "pulso-paso")
    val escala by pulso.animateFloat(
        initialValue = 1f, targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "escala",
    )
    val actual = paso.estado == EstadoPaso.ACTUAL
    val completado = paso.estado == EstadoPaso.COMPLETADO

    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // Columna del indicador con la línea vertical
        Column(Modifier.width(28.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(22.dp)
                    .scale(if (actual) escala else 1f)
                    .clip(CircleShape)
                    .background(
                        when {
                            completado -> Verde
                            actual -> Brasa
                            else -> Color.White
                        },
                    )
                    .border(2.dp, if (paso.estado == EstadoPaso.PENDIENTE) Borde else Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    completado -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                    actual -> Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White))
                }
            }
            if (!esUltimo) {
                Box(
                    Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(if (completado) Verde else Borde),
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(
            Modifier
                .weight(1f)
                .padding(bottom = if (esUltimo) 0.dp else 16.dp)
                .then(
                    if (actual) Modifier.clip(RoundedCornerShape(10.dp)).background(BrasaClaro).padding(8.dp)
                    else Modifier,
                ),
        ) {
            Row {
                Text(
                    paso.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = when {
                        actual -> Brasa
                        completado -> Carbon
                        else -> TextoSuave
                    },
                    modifier = Modifier.weight(1f),
                )
                Text(paso.hora, style = MaterialTheme.typography.bodySmall, color = TextoSuave)
            }
            Text(paso.detalle, style = MaterialTheme.typography.bodySmall, color = TextoSuave)
        }
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun PreviewSeguimiento() {
    BrasaTheme { SeguimientoContenido({}, "BF-8492", 102.90, 3, "Tarjeta Débito/Crédito (Visa terminada en ••••4235)") }
}
