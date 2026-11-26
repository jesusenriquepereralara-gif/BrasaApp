package com.ejemplo.brasa.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ejemplo.brasa.data.DatosDemo
import com.ejemplo.brasa.domain.model.Plato
import com.ejemplo.brasa.domain.model.soles
import com.ejemplo.brasa.ui.components.Avatar
import com.ejemplo.brasa.ui.components.BotonRedondo
import com.ejemplo.brasa.ui.components.Etiqueta
import com.ejemplo.brasa.ui.components.ImagenPlato
import com.ejemplo.brasa.ui.components.TituloSeccion
import com.ejemplo.brasa.ui.theme.Borde
import com.ejemplo.brasa.ui.theme.Brasa
import com.ejemplo.brasa.ui.theme.BrasaClaro
import com.ejemplo.brasa.ui.theme.BrasaOscuro
import com.ejemplo.brasa.ui.theme.BrasaTheme
import com.ejemplo.brasa.ui.theme.Carbon
import com.ejemplo.brasa.ui.theme.Crema
import com.ejemplo.brasa.ui.theme.Dorado
import com.ejemplo.brasa.ui.theme.TextoSuave
import com.ejemplo.brasa.ui.viewmodel.InicioViewModel

/** Pantalla conectada a Room: lee el menú y el resumen de la canasta del ViewModel. */
@Composable
fun InicioScreen(
    onAbrirPlato: (Plato) -> Unit,
    onVerCanasta: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel(),
) {
    val platos by viewModel.platos.collectAsStateWithLifecycle()
    val canasta by viewModel.canasta.collectAsStateWithLifecycle()
    InicioContenido(
        platos = platos,
        productosEnCanasta = canasta.productos,
        totalCanasta = canasta.total,
        onAbrirPlato = onAbrirPlato,
        onAgregarRapido = viewModel::agregarRapido,
        onVerCanasta = onVerCanasta,
    )
}

@Composable
fun InicioContenido(
    platos: List<Plato>,
    productosEnCanasta: Int,
    totalCanasta: Double,
    onAbrirPlato: (Plato) -> Unit,
    onAgregarRapido: (Plato) -> Unit,
    onVerCanasta: () -> Unit,
) {
    // El plato con etiqueta "Más Vendido" va en la tarjeta grande; el resto, en la lista.
    val destacado = platos.firstOrNull { it.etiqueta == "Más Vendido" } ?: platos.firstOrNull()
    val resto = platos.filter { it.id != destacado?.id }

    var modoEntrega by remember { mutableIntStateOf(0) } // 0 = Delivery, 1 = Para llevar
    var categoria by remember { mutableStateOf(DatosDemo.categorias.first()) }
    var pestana by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Crema,
        bottomBar = {
            Column {
                if (productosEnCanasta > 0) {
                    BarraCanasta(productosEnCanasta, totalCanasta, onVerCanasta)
                }
                BarraNavegacion(pestana, productosEnCanasta) { pestana = it }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp),
        ) {
            Encabezado()
            FilaEntrega(modoEntrega) { modoEntrega = it }
            Spacer(Modifier.height(16.dp))
            BannerPromo(onPedir = { destacado?.let(onAbrirPlato) })
            Spacer(Modifier.height(16.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(DatosDemo.categorias) { c ->
                    ChipCategoria(c, c == categoria) { categoria = c }
                }
            }
            Spacer(Modifier.height(20.dp))
            Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column {
                    TituloSeccion("Los Favoritos de la Leña", accion = "Ver todo")
                    Text(
                        "Carbón de algarrobo, piel crocante y jugo supremo",
                        style = MaterialTheme.typography.bodySmall, color = TextoSuave,
                    )
                }
                if (destacado == null) {
                    Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Brasa)
                    }
                } else {
                    TarjetaDestacada(destacado) { onAbrirPlato(destacado) }
                }
                resto.forEach { plato ->
                    FilaPlato(plato, onClick = { onAbrirPlato(plato) }, onAgregar = { onAgregarRapido(plato) })
                }
                TarjetaTradicion()
            }
        }
    }
}

@Composable
private fun Encabezado() {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(CircleShape).background(BrasaClaro),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.LocationOn, null, tint = Brasa, modifier = Modifier.size(20.dp)) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("ENTREGAR EN", style = MaterialTheme.typography.labelSmall, color = Brasa)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Av. Principal 450, Miraflores", style = MaterialTheme.typography.titleSmall)
                Icon(Icons.Filled.KeyboardArrowDown, "Cambiar dirección", tint = Carbon, modifier = Modifier.size(18.dp))
            }
        }
        Avatar()
    }
}

@Composable
private fun FilaEntrega(seleccion: Int, onCambio: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White)
                .border(1.dp, Borde, RoundedCornerShape(50))
                .padding(3.dp),
        ) {
            listOf("Delivery", "Para llevar").forEachIndexed { i, texto ->
                Text(
                    texto,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (i == seleccion) Color.White else TextoSuave,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (i == seleccion) Brasa else Color.Transparent)
                        .clickable { onCambio(i) }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                )
            }
        }
        Etiqueta("25-35 min", BrasaClaro, Brasa, icono = Icons.Filled.Schedule)
        Spacer(Modifier.weight(1f))
        Icon(Icons.Filled.Star, null, tint = Dorado, modifier = Modifier.size(16.dp))
        Text(" 4.9", style = MaterialTheme.typography.titleSmall)
        Text(" (1.2k)", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
    }
}

@Composable
private fun BannerPromo(onPedir: () -> Unit) {
    Box(
        Modifier
            .padding(horizontal = 16.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Brasa, BrasaOscuro)))
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Etiqueta("25% OFF", Dorado, Carbon, icono = Icons.Filled.LocalFireDepartment)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Combo Familiar Brasero", color = Color.White,
                    fontSize = 26.sp, lineHeight = 28.sp, fontWeight = FontWeight.ExtraBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "1 pollo + papas + ensalada familiar + gaseosa 1.5 L",
                    color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall,
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(
                            soles(99.90), color = Color.White.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodySmall,
                            textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough,
                        )
                        Text(soles(74.90), color = Color.White, style = MaterialTheme.typography.titleLarge)
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = onPedir,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Brasa),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    ) { Text("Pedir ahora", style = MaterialTheme.typography.labelSmall) }
                }
            }
            Spacer(Modifier.width(8.dp))
            ImagenPlato("🍗", Modifier.size(110.dp), forma = CircleShape, tamanoEmoji = 56.sp)
        }
    }
}

@Composable
private fun ChipCategoria(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Text(
        texto,
        style = MaterialTheme.typography.labelSmall,
        color = if (seleccionado) Color.White else Carbon,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (seleccionado) Carbon else Color.White)
            .border(1.dp, if (seleccionado) Carbon else Borde, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}

@Composable
private fun TarjetaDestacada(plato: Plato, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(180.dp)) {
            ImagenPlato(plato.emoji, Modifier.fillMaxSize(), forma = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), tamanoEmoji = 80.sp)
            Etiqueta(
                "#1 Más Pedido", Dorado, Carbon, icono = Icons.Filled.EmojiEvents,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            )
            plato.porciones?.let {
                Etiqueta(it, Color.White, Carbon, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp))
            }
        }
        Column(Modifier.padding(14.dp)) {
            Text(plato.nombre, style = MaterialTheme.typography.titleMedium)
            Text(
                "Incluye papas fritas familiares, ensalada y dúo de cremas.",
                style = MaterialTheme.typography.bodySmall, color = TextoSuave,
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Por solo ", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                Text(soles(plato.precio), style = MaterialTheme.typography.titleLarge, color = Brasa, modifier = Modifier.weight(1f))
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = Brasa),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                    Text(" Agregar", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

@Composable
private fun FilaPlato(plato: Plato, onClick: () -> Unit, onAgregar: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White)
            .border(1.dp, Borde, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            ImagenPlato(plato.emoji, Modifier.size(84.dp))
            plato.etiqueta?.let {
                Etiqueta(it, Dorado, Carbon, modifier = Modifier.align(Alignment.TopStart).padding(4.dp))
            }
            plato.porciones?.let {
                Etiqueta(it, Color.White, Carbon, modifier = Modifier.align(Alignment.BottomStart).padding(4.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(plato.nombre, style = MaterialTheme.typography.titleSmall)
            Text(plato.descripcion, style = MaterialTheme.typography.bodySmall, color = TextoSuave, maxLines = 2)
            Spacer(Modifier.height(6.dp))
            Text(soles(plato.precio), style = MaterialTheme.typography.titleMedium, color = Brasa)
        }
        BotonRedondo(Icons.Filled.Add, "Agregar ${plato.nombre}", onAgregar, tamano = 32.dp)
    }
}

@Composable
private fun TarjetaTradicion() {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(BrasaClaro)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(Brasa),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.LocalFireDepartment, null, tint = Color.White) }
        Spacer(Modifier.width(12.dp))
        Column {
            Text("TRADICIÓN A LA LEÑA", style = MaterialTheme.typography.labelSmall, color = Brasa)
            Text(
                "Horneado lento con 100% carbón natural y leña seleccionada de algarrobo. Sabor auténtico sin conservantes.",
                style = MaterialTheme.typography.bodySmall, color = Carbon,
            )
        }
    }
}

@Composable
private fun BarraCanasta(cantidad: Int, total: Double, onVer: () -> Unit) {
    Row(
        Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .background(Carbon)
            .clickable(onClick = onVer)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(32.dp).clip(CircleShape).background(Brasa),
            contentAlignment = Alignment.Center,
        ) { Text("$cantidad", color = Color.White, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text("$cantidad productos en canasta", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.bodySmall)
            Text(soles(total), color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
        Row(
            Modifier.clip(RoundedCornerShape(50)).background(Brasa).padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Ver canasta ", color = Color.White, style = MaterialTheme.typography.labelSmall)
            Icon(Icons.Filled.ShoppingCart, null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun BarraNavegacion(seleccion: Int, pedidos: Int, onCambio: (Int) -> Unit) {
    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = Brasa, selectedTextColor = Brasa, indicatorColor = BrasaClaro,
        unselectedIconColor = TextoSuave, unselectedTextColor = TextoSuave,
    )
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(seleccion == 0, { onCambio(0) }, { Icon(Icons.Filled.Restaurant, null) }, label = { Text("Menú") }, colors = colores)
        NavigationBarItem(seleccion == 1, { onCambio(1) }, { Icon(Icons.Filled.Search, null) }, label = { Text("Buscar") }, colors = colores)
        NavigationBarItem(
            seleccion == 2, { onCambio(2) },
            {
                BadgedBox(badge = { if (pedidos > 0) Badge(containerColor = Brasa) { Text("$pedidos") } }) {
                    Icon(Icons.Filled.Receipt, null)
                }
            },
            label = { Text("Pedidos") }, colors = colores,
        )
        NavigationBarItem(seleccion == 3, { onCambio(3) }, { Icon(Icons.Filled.Person, null) }, label = { Text("Perfil") }, colors = colores)
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun PreviewInicio() {
    BrasaTheme {
        InicioContenido(DatosDemo.platosPreview, 2, 107.40, onAbrirPlato = {}, onAgregarRapido = {}, onVerCanasta = {})
    }
}
