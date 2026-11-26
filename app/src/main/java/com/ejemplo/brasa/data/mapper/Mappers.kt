package com.ejemplo.brasa.data.mapper

import com.ejemplo.brasa.data.database.entity.CarritoConPlato
import com.ejemplo.brasa.data.database.entity.PedidoEntity
import com.ejemplo.brasa.data.database.entity.PlatoEntity
import com.ejemplo.brasa.domain.model.ItemCarrito
import com.ejemplo.brasa.domain.model.Pedido
import com.ejemplo.brasa.domain.model.Plato

fun PlatoEntity.toDomain(): Plato = Plato(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    precio = precio,
    emoji = emoji,
    etiqueta = etiqueta,
    porciones = porciones,
)

fun Plato.toEntity(): PlatoEntity = PlatoEntity(
    id = id,
    nombre = nombre,
    descripcion = descripcion,
    precio = precio,
    emoji = emoji,
    etiqueta = etiqueta,
    porciones = porciones,
)

fun CarritoConPlato.toDomain(): ItemCarrito = ItemCarrito(
    id = item.id,
    plato = plato.toDomain(),
    cantidad = item.cantidad,
    detalle = item.detalle,
    precioUnitario = item.precioUnitario,
)

fun PedidoEntity.toDomain(): Pedido = Pedido(
    id = id,
    codigo = codigo,
    total = total,
    propina = propina,
    metodoPago = metodoPago,
    cantidadProductos = cantidadProductos,
    fecha = fecha,
)

fun Pedido.toEntity(): PedidoEntity = PedidoEntity(
    id = id,
    codigo = codigo,
    total = total,
    propina = propina,
    metodoPago = metodoPago,
    cantidadProductos = cantidadProductos,
    fecha = fecha,
)
