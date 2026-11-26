package com.ejemplo.brasa.data

import com.ejemplo.brasa.domain.model.EstadoPaso
import com.ejemplo.brasa.domain.model.GrupoOpciones
import com.ejemplo.brasa.domain.model.MetodoPago
import com.ejemplo.brasa.domain.model.Opcion
import com.ejemplo.brasa.domain.model.PasoPedido
import com.ejemplo.brasa.domain.model.Plato

/**
 * Datos fijos de la app. Los platos se copian a la base de datos la primera vez
 * que se abre la app (ver PlatoRepositoryImp.precargarSiVacio).
 */
object DatosDemo {
    val platosIniciales = listOf(
        Plato(
            nombre = "1 Pollo Entero a la Brasa",
            descripcion = "Nuestro clásico marinado por 24 horas en especias secretas, cocinado a fuego lento " +
                "sobre carbón de leña seleccionada. Piel crocante y carne jugosa.",
            precio = 68.90, emoji = "🍗", etiqueta = "Más Vendido", porciones = "Brasa 4 pers",
        ),
        Plato(
            nombre = "Medio Pollo Clásico",
            descripcion = "Pecho y pierna jugosos marinados 24 h, con papas nativas y ensalada fresca.",
            precio = 38.50, emoji = "🍗", porciones = "1-2 pers",
        ),
        Plato(
            nombre = "Combo Brasa Dúo",
            descripcion = "Medio pollo + porción de tequeños + jarra de chicha 1 L + 2 salsas a elección.",
            precio = 49.00, emoji = "🥘", etiqueta = "Popular",
        ),
        Plato(
            nombre = "Alitas BBQ Andina",
            descripcion = "8 alitas crocantes bañadas en salsa BBQ de ají panca y miel de chancaca.",
            precio = 29.90, emoji = "🍖", porciones = "8 piezas",
        ),
        Plato(nombre = "Porción Tequeños Brasa (6 uds)", descripcion = "Con guacamole fresco y toque de leña.", precio = 22.50, emoji = "🧀"),
        Plato(nombre = "Jarra Chicha Morada 1L", descripcion = "Hervida con piña, manzana y canela.", precio = 16.00, emoji = "🍷"),
    )

    val categorias = listOf("Todo", "Pollos a la Brasa", "Combos y Promos", "Bebidas")

    val gruposPollo = listOf(
        GrupoOpciones(
            "Elige tus Papas", "Obligatorio • Selecciona 1", obligatorio = true, maximo = 1,
            opciones = listOf(
                Opcion("Papas Nativas Fritas Onduladas", "Crocantes y doradas al punto"),
                Opcion("Papas Rústicas al Romero", "Con piel, sal de mar y hierbas", 6.00),
                Opcion("Yuca Frita Crocante", "Tierna por dentro, crocante por fuera", 3.50),
            ),
        ),
        GrupoOpciones(
            "Elige tu Ensalada", "Obligatorio • Selecciona 1", obligatorio = true, maximo = 1,
            opciones = listOf(
                Opcion("Ensalada Clásica Fresca", "Lechuga, tomate, pepino y vinagreta de la casa"),
                Opcion("Ensalada Cocida Warm", "Zanahoria, betarraga, vainita y choclo"),
            ),
        ),
        GrupoOpciones(
            "Salsas Artesanales", "Hasta 3 incluidas en tu combo", obligatorio = false, maximo = 3,
            opciones = listOf(
                Opcion("Ají Pollero Picante Especial", "Receta secreta con huacatay"),
                Opcion("Mayonesa Ahumada Casera", "Con toque a carbón"),
                Opcion("Crema Huancaína Parrillera", "Queso fresco andino y ají amarillo"),
                Opcion("Salsa Tártara Criolla", "Con cebolla china y pepinillo", 2.00),
            ),
        ),
    )

    val metodosPago = listOf(
        MetodoPago("tarjeta", "Tarjeta Débito/Crédito", "Visa terminada en ••••4235", "VISA"),
        MetodoPago("yape", "Yape / Plin", "Billetera móvil al instante", "QR / Cel"),
        MetodoPago("efectivo", "Efectivo al recibir", "Paga contra entrega exacto", "CASH"),
    )

    const val COSTO_ENVIO = 5.50
    const val CUPON = "BRASA15"
    const val DESCUENTO_CUPON = 15.00

    val pasos = listOf(
        PasoPedido("Pedido recibido y confirmado", "La cocina aceptó tu orden al instante.", "19:42", EstadoPaso.COMPLETADO),
        PasoPedido("Al carbón y empacado", "Pollo dorado al punto en leña de algarrobo.", "19:55", EstadoPaso.COMPLETADO),
        PasoPedido("En camino a tu destino", "Carlos lleva tu pedido en mochila térmica sellada.", "20:04", EstadoPaso.ACTUAL),
        PasoPedido("Entregado en puerta", "¡Buen provecho! Disfruta del sabor.", "Est. 20:18", EstadoPaso.PENDIENTE),
    )

    /** Datos solo para las @Preview (no pasan por la base de datos). */
    val platosPreview = platosIniciales.mapIndexed { i, p -> p.copy(id = i + 1) }
}
