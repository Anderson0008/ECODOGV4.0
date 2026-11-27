package com.universidadsanmateo.ecodog.navigation

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.universidadsanmateo.ecodog.pagos.Pasarelas
import com.universidadsanmateo.ecodog.ui.screens.CarritoScreen
import com.universidadsanmateo.ecodog.ui.screens.CatalogoScreen
import com.universidadsanmateo.ecodog.ui.screens.DetalleScreen
import com.universidadsanmateo.ecodog.ui.screens.DonacionScreen
import com.universidadsanmateo.ecodog.ui.screens.HistorialScreen
import com.universidadsanmateo.ecodog.ui.screens.InfoScreen
import com.universidadsanmateo.ecodog.ui.screens.InicioScreen
import com.universidadsanmateo.ecodog.ui.screens.LoginScreen
import com.universidadsanmateo.ecodog.ui.screens.MapaScreen
import com.universidadsanmateo.ecodog.ui.screens.PagosScreen
import com.universidadsanmateo.ecodog.ui.screens.PasarelaScreen
import com.universidadsanmateo.ecodog.ui.screens.RegistroScreen
import com.universidadsanmateo.ecodog.ui.screens.SplashScreen
import com.universidadsanmateo.ecodog.viewmodel.EcodogViewModel
import kotlinx.coroutines.launch

private data class Pestana(val ruta: String, val titulo: String, val icono: ImageVector)

private val pestanas = listOf(
    Pestana(Rutas.INICIO, "Inicio", Icons.Default.Home),
    Pestana(Rutas.CATALOGO, "Catálogo", Icons.AutoMirrored.Filled.List),
    Pestana(Rutas.CARRITO, "Carrito", Icons.Default.ShoppingCart),
    Pestana(Rutas.DONAR, "Donar", Icons.Default.Favorite),
    Pestana(Rutas.INFO, "Info", Icons.Default.Info)
)

/** Cambia de pestaña sin apilar pantallas repetidas y conserva su estado. */
private fun NavHostController.irAPestana(ruta: String) {
    if (ruta == Rutas.INICIO) {
        popBackStack(Rutas.INICIO, inclusive = false)
        return
    }
    navigate(ruta) {
        popUpTo(Rutas.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Reemplaza la pantalla actual y borra el historial. */
private fun NavHostController.reiniciarEn(ruta: String) {
    navigate(ruta) {
        popUpTo(graph.id) { inclusive = true }
    }
}

@Composable
fun EcodogApp(vm: EcodogViewModel = viewModel()) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val mostrarMensaje: (String) -> Unit = { mensaje ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(mensaje)
        }
    }

    // Observer: los cambios de estado llegan aquí y se muestran en pantalla
    LaunchedEffect(Unit) { vm.avisos.collect { mostrarMensaje(it) } }

    // Desde Android 13 las notificaciones necesitan permiso
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(rutaActual) {
        if (rutaActual == Rutas.INICIO && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (rutaActual != null && rutaActual !in listOf(Rutas.SPLASH, Rutas.LOGIN, Rutas.REGISTRO, Rutas.PASARELA)) {
                NavigationBar {
                    pestanas.forEach { p ->
                        NavigationBarItem(
                            selected = rutaActual == p.ruta,
                            onClick = { nav.irAPestana(p.ruta) },
                            label = { Text(p.titulo) },
                            icon = {
                                BadgedBox(badge = {
                                    if (p.ruta == Rutas.CARRITO && vm.cantidadCarrito > 0) {
                                        Badge { Text("${vm.cantidadCarrito}") }
                                    }
                                }) {
                                    Icon(p.icono, contentDescription = p.titulo)
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { relleno ->
        NavHost(
            navController = nav,
            startDestination = Rutas.SPLASH,
            modifier = Modifier.fillMaxSize().padding(relleno).consumeWindowInsets(relleno)
        ) {
            composable(Rutas.SPLASH) {
                SplashScreen(onTerminar = {
                    nav.reiniciarEn(if (vm.sesionIniciada) Rutas.INICIO else Rutas.LOGIN)
                })
            }
            composable(Rutas.LOGIN) {
                LoginScreen(
                    onIngresar = vm::ingresar,
                    onSesionIniciada = { nav.reiniciarEn(Rutas.INICIO) },
                    onCrearCuenta = { nav.navigate(Rutas.REGISTRO) }
                )
            }
            composable(Rutas.REGISTRO) {
                RegistroScreen(
                    onRegistrar = vm::registrar,
                    onCreada = {
                        mostrarMensaje("Cuenta creada. Ya puedes ingresar.")
                        nav.popBackStack()
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.INICIO) {
                InicioScreen(
                    onVerCatalogo = { nav.irAPestana(Rutas.CATALOGO) },
                    onDonar = { nav.irAPestana(Rutas.DONAR) },
                    onVerHistorial = { nav.navigate(Rutas.HISTORIAL) }
                )
            }
            composable(Rutas.CATALOGO) {
                CatalogoScreen(
                    onVerDetalle = { id -> nav.navigate(Rutas.detalle(id)) },
                    onAgregar = { producto ->
                        vm.agregar(producto)
                        mostrarMensaje("${producto.nombre} agregado al carrito")
                    }
                )
            }
            composable(
                route = Rutas.DETALLE,
                arguments = listOf(navArgument(Rutas.ARG_PRODUCTO) { type = NavType.IntType })
            ) { destino ->
                DetalleScreen(
                    productoId = destino.arguments?.getInt(Rutas.ARG_PRODUCTO) ?: 0,
                    onAgregar = { producto, cantidad ->
                        repeat(cantidad) { vm.agregar(producto) }
                        mostrarMensaje("$cantidad x ${producto.nombre} en el carrito")
                        nav.popBackStack()
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.CARRITO) {
                CarritoScreen(
                    lineas = vm.carrito,
                    total = vm.totalCarrito,
                    onSumar = vm::agregar,
                    onQuitar = vm::quitar,
                    onVaciar = {
                        vm.vaciarCarrito()
                        mostrarMensaje("Carrito vaciado")
                    },
                    onPagar = { nav.navigate(Rutas.PAGOS) }
                )
            }
            composable(Rutas.PAGOS) {
                PagosScreen(
                    total = vm.totalCarrito,
                    onElegir = { metodo ->
                        vm.reiniciarPago()
                        nav.navigate(Rutas.pasarela(metodo))
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(
                route = Rutas.PASARELA,
                arguments = listOf(navArgument(Rutas.ARG_METODO) { type = NavType.IntType })
            ) { destino ->
                val metodo = destino.arguments?.getInt(Rutas.ARG_METODO) ?: 0
                PasarelaScreen(
                    pasarela = Pasarelas.todas[metodo],
                    total = vm.totalCarrito,
                    estado = vm.estadoPago,
                    onPagar = { datos -> vm.pagar(Pasarelas.todas[metodo], datos) },
                    onVerPedido = {
                        nav.popBackStack(Rutas.INICIO, inclusive = false)
                        nav.navigate(Rutas.HISTORIAL)
                    },
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.DONAR) {
                DonacionScreen(
                    nombreInicial = vm.usuario?.nombre.orEmpty(),
                    telefonoInicial = vm.usuario?.telefono.orEmpty(),
                    onEnviar = { donacion ->
                        vm.registrarDonacion(donacion) {
                            mostrarMensaje("Donación registrada. ¡Gracias!")
                            nav.navigate(Rutas.HISTORIAL)
                        }
                    }
                )
            }
            composable(Rutas.HISTORIAL) {
                val pedidos by vm.pedidos.collectAsStateWithLifecycle()
                val donaciones by vm.donaciones.collectAsStateWithLifecycle()
                HistorialScreen(
                    pedidos = pedidos,
                    donaciones = donaciones,
                    onVolver = { nav.popBackStack() }
                )
            }
            composable(Rutas.INFO) {
                InfoScreen(
                    correo = vm.usuario?.correo.orEmpty(),
                    onCerrarSesion = {
                        vm.cerrarSesion()
                        nav.reiniciarEn(Rutas.LOGIN)
                    },
                    onMensaje = mostrarMensaje,
                    onVerMapa = { nav.navigate(Rutas.MAPA) }
                )
            }
            composable(Rutas.MAPA) {
                MapaScreen()
            }
        }
    }
}
