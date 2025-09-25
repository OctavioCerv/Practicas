package com.example.practicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.practicas.ui.theme.PracticasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticasTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun Greeting(modifier: Modifier = Modifier) {
    var valorA by remember { mutableStateOf("") }
    var valorB by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        OutlinedTextField(
            value = valorA,
            onValueChange = { valorA = it },
            label = { Text("Valor A") }
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = valorB,
            onValueChange = { valorB = it },
            label = { Text("Valor B") }
        )

        Spacer(Modifier.height(20.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(onClick = {
                val a = valorA.toIntOrNull() ?: 0
                val b = valorB.toIntOrNull() ?: 0
                val c = a + b
                resultado = c.toString()
            }) {
                Text("Enviar")
            }

            Button(onClick = {
                valorA = ""
                valorB = ""
                resultado = ""
            }) {
                Text("Borrar")
            }
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = resultado,
            onValueChange = { },
            label = { Text("Resultado") },
            readOnly = true
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    PracticasTheme {
        Greeting()
    }
}
