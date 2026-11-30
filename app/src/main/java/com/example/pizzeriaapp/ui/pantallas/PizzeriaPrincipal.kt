package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.PizzeriaViewModel

/** Pantalla principal de Semana 6: menú desplegable, navegación y progreso. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaPrincipal(vm: PizzeriaViewModel = viewModel()) {
    val resumen by vm.resumen.observeAsState()
    val mensaje by vm.mensaje.observeAsState("")
    val cargando by vm.cargando.observeAsState(false)
    val operacion by vm.operacion.observeAsState("")

    var seccion by rememberSaveable { mutableStateOf("Inicio") }
    var menuAbierto by remember { mutableStateOf(false) }

    // El progreso se muestra realmente durante la consulta inicial y al actualizar.
    LaunchedEffect(Unit) { vm.cargarResumen() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PizzeriaApp · Semana 6") },
                navigationIcon = {
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            OpcionMenu("Inicio", Icons.Filled.Home) { seccion = it; menuAbierto = false }
                            OpcionMenu("Clientes", Icons.Filled.Person) { seccion = it; menuAbierto = false }
                            OpcionMenu("Productos", Icons.Filled.List) { seccion = it; menuAbierto = false }
                            OpcionMenu("Pedidos", Icons.Filled.ShoppingCart) { seccion = it; menuAbierto = false }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { vm.cargarResumen() }, enabled = !cargando) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar resumen")
                    }
                }
            )
        }
    ) { relleno ->
        Box(modifier = Modifier.fillMaxSize().padding(relleno)) {
            // AnimatedVisibility usa ambas transiciones cuando cambia la sección.
            AnimatedVisibility(
                visible = seccion == "Inicio",
                enter = fadeIn(tween(durationMillis = 500)),
                exit = fadeOut(tween(durationMillis = 350))
            ) {
                InicioPantalla(resumen, mensaje, cargando, onActualizar = vm::cargarResumen)
            }
            AnimatedVisibility(
                visible = seccion == "Clientes",
                enter = fadeIn(tween(500)),
                exit = fadeOut(tween(350))
            ) {
                ClientesPantalla(cargando = cargando, mensaje = mensaje, onRegistrar = vm::registrarCliente)
            }
            AnimatedVisibility(
                visible = seccion == "Productos",
                enter = fadeIn(tween(500)),
                exit = fadeOut(tween(350))
            ) {
                ProductosPantalla()
            }
            AnimatedVisibility(
                visible = seccion == "Pedidos",
                enter = fadeIn(tween(500)),
                exit = fadeOut(tween(350))
            ) {
                PedidosPantalla(
                    resumen = resumen,
                    cargando = cargando,
                    mensaje = mensaje,
                    onRegistrar = vm::registrarPedido
                )
            }
            if (cargando) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                        Text(operacion.ifBlank { "Cargando datos..." })
                    }
                }
            }
        }
    }
}

@Composable
private fun OpcionMenu(etiqueta: String, icono: ImageVector, onElegir: (String) -> Unit) {
    DropdownMenuItem(
        text = { Text(etiqueta) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        onClick = { onElegir(etiqueta) }
    )
}
