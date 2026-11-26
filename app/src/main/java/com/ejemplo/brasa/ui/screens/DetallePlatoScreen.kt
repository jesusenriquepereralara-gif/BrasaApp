package com.ejemplo.brasa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.brasa.data.DatosDemo
import com.ejemplo.brasa.domain.model.GrupoOpciones
import com.ejemplo.brasa.domain.model.Opcion
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.model.soles
import com.ejemplo.brasa.ui.components.Avatar
import com.ejemplo.brasa.ui.components.Etiqueta
import com.ejemplo.brasa.ui.components.ImagenPlato
import com.ejemplo.brasa.ui.components.SelectorCantidad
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
import com.ejemplo.brasa.ui.viewmodel.DetallePlatoViewModel

/** Pantalla conectada a Room: obtiene el plato del ViewModel y guarda en el carrito. */
@Composable
fun DetallePlatoScreen(
    platoId: Int,
    onBack: () -> Unit,
    onAgregado: () -> Unit,
    viewModel: DetallePlatoViewModel = hiltViewModel(),
) {
    LaunchedEffect(platoId) { viewModel.cargar(platoId) }
    val plato by viewModel.plato.collectAsStateWithLifecycle()
    val actual = plato

    if (actual == null || actual.id != platoId) {
        Box(Modifier.fillMaxSize().background(Crema), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Brasa)
        }
    } else {
        key(actual.id) {
            DetallePlatoContenido(
                plato = actual,
                onBack = onBack,
                onAgregar = { cantidad, detalle, precioUnitario ->
                    viewModel.agregarAlCarrito(actual, cantidad, detalle, precioUnitario, onAgregado)
                },
            )
        }
    }
}

/** Interfaz sin estado de base de datos (se puede ver en @Preview). */
@Composable
fun DetallePlatoContenido(
    plato: Plato,
    onBack: () -> Unit,
    onAgregar: (cantidad: Int, detalle: String, precioUnitario: Double) -> Unit,
    grupos: List<GrupoOpciones> = DatosDemo.gruposPollo,
) {
    // Para cada grupo guardamos los índices de las opciones elegidas.
    val selecciones = remember {
        mutableStateMapOf<String, Set<Int>>().apply {
            grupos.forEach { put(it.titulo, if (it.obligatorio) setOf(0) else (0 until minOf(3, it.maximo, it.opciones.size)).toSet()) }
        }
    }
    var cantidad by remember { mutableIntStateOf(1) }
    var notas by remember { mutableStateOf("") }
    var favorito by remember { mutableStateOf(false) }

    val extras = grupos.sumOf { g -> (selecciones[g.titulo] ?: emptySet()).sumOf { g.opciones[it].extra } }
    val total = (plato.precio + extras) * cantidad

    fun alternar(grupo: GrupoOpciones, indice: Int) {
        val actual = selecciones[grupo.titulo] ?: emptySet()
        selecciones[grupo.titulo] = when {
            grupo.maximo == 1 -> setOf(indice)
            indice in actual -> actual - indice
            actual.size < grupo.maximo -> actual + indice
            else -> actual // ya llegó al máximo permitido
        }
    }

    /** Texto que se guarda en la columna "detalle" del carrito. */
    fun armarDetalle(): String {
        val elegidas = grupos.flatMap { g ->
            (selecciones[g.titulo] ?: emptySet()).sorted().map { g.opciones[it].nombre }
        }
        val nota = notas.trim().takeIf { it.isNotEmpty() }?.let { "Nota: $it" }
        return (elegidas + listOfNotNull(nota)).joinToString(", ")
    }

    Scaffold(
        containerColor = Crema,
        bottomBar = {
            Surface(color = Color.White, shadowElevation = 12.dp) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SelectorCantidad(cantidad, { cantidad = it }, tamano = 32.dp)
                    Spacer(Modifier.width(16.dp))
                    Button(
                        onClick = { onAgregar(cantidad, armarDetalle(), plato.precio + extras) },
                        colors = ButtonDefaults.buttonColors(containerColor = Brasa),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f).height(52.dp),
                    ) {
                        Text("Agregar al pedido", modifier = Modifier.weight(1f))
                        Text(soles(total), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState()),
        ) {
            // ---------- Imagen principal ----------
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                ImagenPlato(plato.emoji, Modifier.fillMaxSize(), forma = RectangleShape, tamanoEmoji = 110.sp)
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.9f)),
                    ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Volver", tint = Carbon) }
                    Text(
                        "Detalle del Plato", color = Color.White,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 12.dp).weight(1f),
                    )
                    Avatar()
                }
                Row(
                    Modifier.align(Alignment.BottomStart).padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Etiqueta(plato.etiqueta ?: "Recomendado", Dorado, Carbon, icono = Icons.Filled.Whatshot)
                    Etiqueta("20-25 min", Color.White, Carbon, icono = Icons.Filled.Schedule)
                }
                IconButton(
                    onClick = { favorito = !favorito },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White),
                ) {
                    Icon(
                        if (favorito) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = "Favorito", tint = Brasa,
                    )
                }
            }

            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                // ---------- Nombre, precio y descripción ----------
                Column {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(plato.nombre, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                        Text(soles(plato.precio), style = MaterialTheme.typography.titleLarge, color = Brasa)
                    }
                    Spacer(Modifier.height(4.dp))
                    Etiqueta("Receta Familiar Artesanal", VerdeClaro, Verde, icono = Icons.Filled.Verified)
                    Spacer(Modifier.height(10.dp))
                    Text(plato.descripcion, style = MaterialTheme.typography.bodyMedium, color = TextoSuave)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Etiqueta("100% Carbón de Leña", BrasaClaro, Brasa, icono = Icons.Filled.LocalFireDepartment)
                        Etiqueta("Aves de Granja Local", BrasaClaro, Brasa, icono = Icons.Filled.Eco)
                    }
                }

                // ---------- Grupos de opciones ----------
                grupos.forEach { grupo ->
                    GrupoDeOpciones(
                        grupo = grupo,
                        seleccionadas = selecciones[grupo.titulo] ?: emptySet(),
                        onElegir = { alternar(grupo, it) },
                    )
                }

                // ---------- Notas para la cocina ----------
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Edit, null, tint = Brasa, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Notas para la cocina", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        "¿Alguna indicación para preparar tu pedido?",
                        style = MaterialTheme.typography.bodySmall, color = TextoSuave,
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notas,
                        onValueChange = { if (it.length <= 140) notas = it },
                        placeholder = { Text("Ej: Papas bien crocantes, ají aparte, sin ensalada…") },
                        minLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Brasa,
                            unfocusedBorderColor = Borde,
                            unfocusedContainerColor = Crema,
                            focusedContainerColor = Color.White,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun GrupoDeOpciones(grupo: GrupoOpciones, seleccionadas: Set<Int>, onElegir: (Int) -> Unit) {
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(grupo.titulo, style = MaterialTheme.typography.titleLarge)
                Text(grupo.subtitulo, style = MaterialTheme.typography.bodySmall, color = TextoSuave)
            }
            if (grupo.obligatorio) {
                Etiqueta("Requerido", BrasaClaro, Brasa)
            } else {
                Etiqueta("Opcional", Color(0xFFF3EEEA), TextoSuave)
            }
        }
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            grupo.opciones.forEachIndexed { i, opcion ->
                FilaOpcion(opcion, i in seleccionadas, multiple = grupo.maximo > 1) { onElegir(i) }
            }
        }
    }
}

@Composable
private fun FilaOpcion(opcion: Opcion, seleccionada: Boolean, multiple: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(12.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(forma)
            .background(if (seleccionada) BrasaClaro else Color.White)
            .border(1.dp, if (seleccionada) Brasa else Borde, forma)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (multiple) {
            Checkbox(
                checked = seleccionada, onCheckedChange = { onClick() },
                colors = CheckboxDefaults.colors(checkedColor = Brasa, uncheckedColor = Borde),
                modifier = Modifier.size(24.dp),
            )
        } else {
            RadioButton(
                selected = seleccionada, onClick = onClick,
                colors = RadioButtonDefaults.colors(selectedColor = Brasa, unselectedColor = Borde),
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(opcion.nombre, style = MaterialTheme.typography.titleSmall)
            Text(opcion.detalle, style = MaterialTheme.typography.bodySmall, color = TextoSuave)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            if (opcion.extra == 0.0) "Incluido" else "+ ${soles(opcion.extra)}",
            style = MaterialTheme.typography.labelSmall,
            color = if (opcion.extra == 0.0) Verde else Brasa,
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun PreviewDetalle() {
    BrasaTheme { DetallePlatoContenido(DatosDemo.platosPreview.first(), onBack = {}, onAgregar = { _, _, _ -> }) }
}
