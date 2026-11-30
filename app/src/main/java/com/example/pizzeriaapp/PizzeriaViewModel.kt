package com.example.pizzeriaapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pizzeriaapp.datos.PizzeriaRepositorio
import com.example.pizzeriaapp.datos.ResumenPizzeria
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Mantiene separadas las operaciones de negocio y el estado observable de UI. */
class PizzeriaViewModel : ViewModel() {
    private val repositorio = PizzeriaRepositorio()

    private val _resumen = MutableLiveData(repositorio.resumen())
    val resumen: LiveData<ResumenPizzeria> = _resumen

    private val _mensaje = MutableLiveData("")
    val mensaje: LiveData<String> = _mensaje

    private val _cargando = MutableLiveData(false)
    val cargando: LiveData<Boolean> = _cargando

    private val _operacion = MutableLiveData("")
    val operacion: LiveData<String> = _operacion

    fun cargarResumen() {
        if (_cargando.value == true) return
        viewModelScope.launch {
            _cargando.value = true
            _operacion.value = "Generando resumen..."
            try {
                // Demora visible de demostración; el cálculo se realiza fuera del hilo de UI.
                delay(1000)
                _resumen.value = withContext(Dispatchers.Default) { repositorio.resumen() }
                _mensaje.value = "Resumen actualizado correctamente."
            } catch (e: Exception) {
                _mensaje.value = e.message ?: "Error al cargar el resumen."
            } finally {
                _cargando.value = false
                _operacion.value = ""
            }
        }
    }

    fun registrarCliente(nombre: String, telefono: String) {
        if (_cargando.value == true) return
        viewModelScope.launch {
            _cargando.value = true
            _operacion.value = "Registrando cliente..."
            try {
                delay(450)
                runCatching { repositorio.registrarCliente(nombre, telefono) }
                    .onSuccess { _mensaje.value = "Cliente registrado correctamente." }
                    .onFailure { _mensaje.value = it.message ?: "No se pudo registrar el cliente." }
                _resumen.value = repositorio.resumen()
            } finally {
                _cargando.value = false
                _operacion.value = ""
            }
        }
    }

    fun registrarPedido(cantidadTexto: String) {
        if (_cargando.value == true) return
        viewModelScope.launch {
            _cargando.value = true
            _operacion.value = "Procesando pedido..."
            try {
                delay(450)
                runCatching {
                    val cantidad = cantidadTexto.toIntOrNull()
                        ?: throw IllegalArgumentException("Ingresa una cantidad válida.")
                    repositorio.registrarPedido(cantidad)
                }.onSuccess { _mensaje.value = "Pedido registrado correctamente." }
                    .onFailure { _mensaje.value = it.message ?: "No se pudo registrar el pedido." }
                _resumen.value = repositorio.resumen()
            } finally {
                _cargando.value = false
                _operacion.value = ""
            }
        }
    }
}
