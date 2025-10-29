package com.example.bdproducto

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repository = BdR(this) // ← usa tu nuevo nombre

        setContent {
            ProductApp(repository)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductApp(repository: BdR) {
    var nombre by remember { mutableStateOf("") }
    var precio by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var productos by remember { mutableStateOf(repository.obtenerProductos()) }

    var mostrarDialogo by remember { mutableStateOf(false) }
    var ultimoProducto by remember { mutableStateOf<Product?>(null) }

    Column(Modifier.padding(16.dp)) {
        Text("Registro de Productos", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))

        OutlinedTextField(value = nombre, onValueChange = { nombre = it }, label = { Text("Nombre") })
        OutlinedTextField(value = precio, onValueChange = { precio = it }, label = { Text("Precio") })
        OutlinedTextField(value = descripcion, onValueChange = { descripcion = it }, label = { Text("Descripción") })

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                if (nombre.isNotBlank() && precio.isNotBlank()) {
                    val nuevoProducto = Product(nombre = nombre, precio = precio.toDouble(), descripcion = descripcion)
                    repository.insertarProducto(nuevoProducto)
                    ultimoProducto = nuevoProducto
                    mostrarDialogo = true
                    productos = repository.obtenerProductos()
                    nombre = ""
                    precio = ""
                    descripcion = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Guardar producto")
        }

        Spacer(Modifier.height(16.dp))
        Text("Lista de Productos:")

        productos.take(5).forEach { p ->
            Text("• ${p.nombre} - \$${p.precio} - ${p.descripcion}")
        }

        if (mostrarDialogo && ultimoProducto != null) {
            AlertDialog(
                onDismissRequest = { mostrarDialogo = false },
                confirmButton = {
                    TextButton(onClick = { mostrarDialogo = false }) {
                        Text("OK")
                    }
                },
                title = { Text("Producto registrado") },
                text = {
                    Text(
                        "Nombre: ${ultimoProducto!!.nombre}\n" +
                                "Precio: \$${ultimoProducto!!.precio}\n" +
                                "Descripción: ${ultimoProducto!!.descripcion}"
                    )
                }
            )
        }
    }
}