# ECODOG

App Android en Kotlin y Jetpack Compose.

## Problema y alcance
- **Problema:** materiales reciclables que se desechan y perros sin un refugio adecuado.
- **Público:** personas que quieren donar material o pedir una casa para perro.
- **Alcance de este corte:** cuenta local, catálogo, carrito, pedido, donación de material e historial.
- **Fuera de alcance:** cobros reales y servidor (los datos quedan en el celular).

## Pantallas
| Pantalla | Función |
|---|---|
| Splash | Presentación; decide si va al login o al inicio |
| Login | Ingreso con validación |
| Registro | Crea la cuenta en Room |
| Inicio | Accesos principales |
| Catálogo | Lista filtrable por categoría |
| Detalle | Recibe `productoId` y permite elegir cantidad |
| Carrito | Sumar, quitar y vaciar |
| Pagos | Elección del método |
| Pasarela | Pago ficticio: aprobado o rechazado |
| Donar | Formulario de donación |
| Historial | Pedidos y donaciones guardados |
| Info | Contacto y cierre de sesión |

## Arquitectura
- `data/`: catálogo, `Repositorio` y `data/local` (Room: usuarios, pedidos y donaciones). Sesión y carrito en SharedPreferences.
- `pagos/`: patrón Adapter.
- `observer/`: patrón Observer.
- `viewmodel/`: `EcodogViewModel`, estado compartido.
- `navigation/`: rutas y `NavHost`.
- `ui/theme`, `ui/components`, `ui/screens`: tema, componentes reutilizables y pantallas.

Los datos bajan a las pantallas como parámetros y los eventos suben como funciones.
Los formularios usan `rememberSaveable` para no perder datos al rotar.

## Patrones de software
**Adapter** (`pagos/`): `PasarelaPago` es la interfaz que usa la app. `EcoCardSdk`, `BancoDemoApi` y `BilleteraDogClient` son librerías ficticias con interfaces distintas; cada adaptador las traduce.

**Observer** (`observer/`): `SujetoEstado` avisa a los `ObservadorEstado` suscritos: `NotificacionObserver` (notificación de Android) y `EcodogViewModel` (mensaje en pantalla). `SeguimientoSimulado` cambia los estados cada 8 segundos porque no hay servidor; solo funciona mientras la app esté viva.

## Cómo ejecutar
Abrir la carpeta en Android Studio, instalar el SDK que solicite, sincronizar Gradle y ejecutar en un emulador (Android 11 o superior).

## Pendientes
- Enlaces y datos de contacto definitivos.
- Precios reales de las casas.
- Pruebas en dispositivo y capturas.
