package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.datos.ResumenPizzeria
import com.example.pizzeriaapp.utilidades.formatoCLP

@Composable
private fun ContenedorSeccion(contenido: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        content = contenido
    )
}

@Composable
fun InicioPantalla(
    resumen: ResumenPizzeria?,
    mensaje: String,
    cargando: Boolean,
    onActualizar: () -> Unit
) {
    ContenedorSeccion {
        Text("Bienvenidos a la mejor pizzería de la ciudad", style = MaterialTheme.typography.headlineSmall)
        Text("Panel de control", style = MaterialTheme.typography.titleLarge)
        resumen?.let { PanelResumen(it) }
        Button(onClick = onActualizar, enabled = !cargando) { Text("Generar resumen") }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        Text("Usa el menú ☰ para acceder a Clientes, Productos y Pedidos.")
    }
}

@Composable
private fun PanelResumen(datos: ResumenPizzeria) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Resumen actualizado", style = MaterialTheme.typography.titleLarge)
            Text("Total de clientes: ${datos.totalClientes}")
            Text("Total de pedidos: ${datos.totalPedidos}")
            Text("Último cliente: ${datos.ultimoCliente}")
        }
    }
}

@Composable
fun ClientesPantalla(cargando: Boolean, mensaje: String, onRegistrar: (String, String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    ContenedorSeccion {
        Text("Gestión de clientes", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre del cliente") },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        OutlinedTextField(
            value = telefono,
            onValueChange = { telefono = it },
            label = { Text("Teléfono (9 dígitos)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Button(onClick = { onRegistrar(nombre, telefono) }, enabled = !cargando) {
            Text("Registrar cliente")
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun ProductosPantalla() {
    ContenedorSeccion {
        Text("Productos disponibles", style = MaterialTheme.typography.headlineSmall)
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Pizza Pepperoni", style = MaterialTheme.typography.titleLarge)
                Text("Precio unitario: ${formatoCLP(12000.0)}")
                Text("Ingredientes: masa, queso y pepperoni")
            }
        }
        Text("Para registrar un pedido, selecciona Pedidos en el menú.")
    }
}

@Composable
fun PedidosPantalla(
    resumen: ResumenPizzeria?,
    cargando: Boolean,
    mensaje: String,
    onRegistrar: (String) -> Unit
) {
    var cantidad by rememberSaveable { mutableStateOf("1") }
    ContenedorSeccion {
        Text("Gestión de pedidos", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(
            value = cantidad,
            onValueChange = { cantidad = it },
            label = { Text("Cantidad de pizzas (1 a 100)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Button(onClick = { onRegistrar(cantidad) }, enabled = !cargando) {
            Text("Registrar pedido")
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
        HorizontalDivider()
        Text("Últimos pedidos", style = MaterialTheme.typography.titleMedium)
        resumen?.pedidosRecientes?.forEach { pedido ->
            OutlinedCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    "Pedido #${pedido.id} · ${pedido.cantidad} pizza(s) · ${formatoCLP(pedido.calcularTotal())}",
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}
