package com.example.pizzeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModelProvider
import com.example.pizzeriaapp.ui.pantallas.PizzeriaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** La actividad solo inicializa ViewModel y tema; la UI vive en ui/pantallas. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val vm = ViewModelProvider(this)[PizzeriaViewModel::class.java]
        setContent {
            PizzeriaAppTheme {
                PizzeriaPrincipal(vm)
            }
        }
    }
}
