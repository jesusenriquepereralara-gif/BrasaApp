package com.ejemplo.brasa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ejemplo.brasa.domain.model.soles
import com.ejemplo.brasa.ui.theme.Borde
import com.ejemplo.brasa.ui.theme.Brasa
import com.ejemplo.brasa.ui.theme.BrasaClaro
import com.ejemplo.brasa.ui.theme.Carbon
import com.ejemplo.brasa.ui.theme.TextoSuave

/**
 * Imagen del plato. Por ahora es un degradado cálido con un emoji para que el proyecto
 * compile sin recursos. Para usar tus fotos reemplaza el contenido por:
 *
 *   Image(
 *       painter = painterResource(R.drawable.pollo_entero),
 *       contentDescription = null,
 *       contentScale = ContentScale.Crop,
 *       modifier = modifier.clip(forma)
 *   )
 *
 * o, si vienen de internet, AsyncImage(model = url, ...) de la librería Coil.
 */
@Composable
fun ImagenPlato(
    emoji: String,
    modifier: Modifier = Modifier,
    forma: Shape = RoundedCornerShape(12.dp),
    tamanoEmoji: TextUnit = 36.sp,
) {
    Box(
        modifier = modifier
            .clip(forma)
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFFF0B46A), Color(0xFFA9481A), Color(0xFF3B1A0C)),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(emoji, fontSize = tamanoEmoji)
    }
}

@Composable
fun Avatar(inicial: String = "M", tamano: Dp = 34.dp) {
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(BrasaClaro)
            .border(1.5.dp, Brasa, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(inicial, color = Brasa, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun BarraSuperior(titulo: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = Carbon)
        }
        Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Avatar()
        Spacer(Modifier.width(8.dp))
    }
}

@Composable
fun Etiqueta(
    texto: String,
    fondo: Color,
    contenido: Color,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
) {
    Row(
        modifier
            .clip(RoundedCornerShape(50))
            .background(fondo)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, tint = contenido, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
        }
        Text(texto, style = MaterialTheme.typography.labelSmall, color = contenido)
    }
}

/** Tarjeta blanca con borde suave: el contenedor base de casi todas las secciones. */
@Composable
fun Tarjeta(modifier: Modifier = Modifier, contenido: @Composable ColumnScope.() -> Unit) {
    val forma = RoundedCornerShape(16.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(forma)
            .background(Color.White)
            .border(1.dp, Borde, forma)
            .padding(16.dp),
        content = contenido,
    )
}

@Composable
fun BotonRedondo(
    icono: ImageVector,
    descripcion: String,
    onClick: () -> Unit,
    relleno: Boolean = true,
    tamano: Dp = 28.dp,
    habilitado: Boolean = true,
) {
    Box(
        Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(if (relleno) Brasa else Color.White)
            .border(1.dp, if (relleno) Brasa else Borde, CircleShape)
            .clickable(enabled = habilitado, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            icono, contentDescription = descripcion,
            tint = when {
                !habilitado -> Borde
                relleno -> Color.White
                else -> Carbon
            },
            modifier = Modifier.size(tamano * 0.55f),
        )
    }
}

@Composable
fun SelectorCantidad(
    cantidad: Int,
    onCambio: (Int) -> Unit,
    minimo: Int = 1,
    tamano: Dp = 28.dp,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        BotonRedondo(
            Icons.Filled.Remove, "Quitar uno", { onCambio(cantidad - 1) },
            relleno = false, tamano = tamano, habilitado = cantidad > minimo,
        )
        Text(
            cantidad.toString(), style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.widthIn(min = 16.dp),
        )
        BotonRedondo(Icons.Filled.Add, "Agregar uno", { onCambio(cantidad + 1) }, tamano = tamano)
    }
}

@Composable
fun FilaMonto(
    concepto: String,
    monto: Double,
    color: Color = TextoSuave,
    negrita: Boolean = false,
    negativo: Boolean = false,
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(
            concepto,
            style = if (negrita) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (negrita) Carbon else color,
            modifier = Modifier.weight(1f),
        )
        Text(
            (if (negativo) "− " else "") + soles(monto),
            style = if (negrita) MaterialTheme.typography.titleLarge else MaterialTheme.typography.bodyMedium,
            color = if (negrita) Brasa else color,
            fontWeight = if (negrita) FontWeight.ExtraBold else FontWeight.Medium,
        )
    }
}

@Composable
fun TituloSeccion(titulo: String, modifier: Modifier = Modifier, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(titulo, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (accion != null) {
            Text(
                accion, style = MaterialTheme.typography.labelSmall, color = Brasa,
                modifier = Modifier.clickable(onClick = onAccion).padding(4.dp),
            )
        }
    }
}
