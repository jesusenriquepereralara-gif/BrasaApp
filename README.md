# BrasaApp – Jetpack Compose + Room + Hilt

App de pollería a la brasa con 4 pantallas y persistencia en SQLite usando Room,
siguiendo la estructura del tutorial "Conexión con SQLite usando la biblioteca Room".

## Estructura

```
com.ejemplo.brasa
├── data
│   ├── database
│   │   ├── AppDatabase.kt          @Database con 3 tablas
│   │   ├── dao                     PlatoDao, CarritoDao, PedidoDao
│   │   └── entity                  PlatoEntity, CarritoEntity (+ CarritoConPlato), PedidoEntity
│   ├── di                          DataBaseModule, RepositoryModule (Hilt)
│   ├── mapper                      Mappers.kt (Entity <-> modelo de dominio)
│   ├── repository                  PlatoRepositoryImp, CarritoRepositoryImp, PedidoRepositoryImp
│   └── DatosDemo.kt                menú inicial y opciones fijas
├── domain
│   ├── model                       Plato, ItemCarrito, Pedido, ...
│   └── repository                  interfaces PlatoRepository, CarritoRepository, PedidoRepository
├── ui
│   ├── components / theme
│   ├── screens                     Inicio, DetallePlato, Carrito, Seguimiento
│   └── viewmodel                   un @HiltViewModel por pantalla
├── BrasaApp.kt                     @HiltAndroidApp
└── MainActivity.kt                 @AndroidEntryPoint + navegación
```

## Tablas

| Tabla | Para qué | Operaciones |
| --- | --- | --- |
| plato | Menú. Se llena sola la primera vez que abres la app. | insertar, actualizar, eliminar, consultar |
| carrito | Platos agregados con sus opciones (FK a plato, borrado en cascada). | agregar, cambiar cantidad, eliminar, vaciar |
| pedido | Pedidos confirmados. | insertar, último pedido, historial |

## Flujo

1. Inicio lee la tabla `plato`. El botón "+" agrega el plato al carrito con preparación estándar.
2. Al tocar un plato se abre el detalle; "Agregar al pedido" guarda una fila en `carrito`
   con las papas, ensalada, salsas y notas elegidas.
3. En el carrito, cambiar la cantidad actualiza la fila; bajarla a 0 la elimina.
4. "Confirmar y Pagar" guarda el pedido en `pedido` y vacía el carrito.
5. Seguimiento muestra el último pedido guardado.

Los datos se conservan aunque cierres la app. Para empezar de cero:
Ajustes del teléfono → Apps → Brasa → Almacenamiento → Borrar datos.

## Versiones

Son las del tutorial: Room 2.8.5, Hilt 2.59.2, KSP 2.3.4, Kotlin 2.2.10.
Hilt 2.59 exige **AGP 9 y Gradle 9.1**, por eso el proyecto usa AGP 9.0.0
(que ya trae Kotlin integrado, sin el plugin `org.jetbrains.kotlin.android`).

## Ver la base de datos
Android Studio → View → Tool Windows → App Inspection → Database Inspector.
