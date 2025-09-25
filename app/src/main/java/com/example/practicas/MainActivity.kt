package com.example.practicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.KeyboardType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AppScaffold()
            }
        }
    }
}

@Composable
private fun AppScaffold() {
    val gradientBg = Brush.verticalGradient(
        colors = listOf(Color(0xFF111827), Color(0xFF0B253C)) // gris carbón → azul petróleo
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(brush = gradientBg)
            .padding(16.dp)
    ) {
        CalculadoraISR()
    }
}

@Composable
fun CalculadoraISR() {
    var sueldo by remember { mutableStateOf("") }
    var isr by remember { mutableStateOf("") }
    var neto by remember { mutableStateOf("") }

    val ctx = LocalContext.current
    val imagenId = remember {
        ctx.resources.getIdentifier("imagen_sat", "drawable", ctx.packageName)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .wrapContentHeight(),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        // Fondo de la tarjeta en azul oscuro
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0D1B2A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            if (imagenId != 0) {
                Image(painter = painterResource(id = imagenId), contentDescription = null)
            }

            Text(
                text = "Calculadora ISR (16%)",
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF90E0EF) // cian brillante
            )

            OutlinedTextField(
                value = sueldo,
                onValueChange = { sueldo = it },
                label = { Text("Sueldo", color = Color(0xFFCAF0F8)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF90E0EF),
                    unfocusedBorderColor = Color(0xFF0077B6),
                    cursorColor = Color(0xFF90E0EF),
                    focusedLabelColor = Color(0xFF90E0EF),
                    unfocusedLabelColor = Color(0xFFCAF0F8),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            Button(
                onClick = {
                    val s = sueldo.replace(",", ".").toDoubleOrNull()
                    if (s != null) {
                        val calcIsr = s * 0.16
                        val calcNeto = s - calcIsr
                        isr = "%.2f".format(calcIsr)
                        neto = "%.2f".format(calcNeto)
                    } else {
                        isr = "Error"
                        neto = "Error"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF00B4D8), // botón turquesa
                    contentColor = Color.Black
                )
            ) {
                Text("Calcular", fontWeight = FontWeight.Bold)
            }

            OutlinedTextField(
                value = isr,
                onValueChange = { /* read-only */ },
                label = { Text("ISR", color = Color(0xFFCAF0F8)) },
                readOnly = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF90E0EF),
                    unfocusedBorderColor = Color(0xFF0077B6),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )

            OutlinedTextField(
                value = neto,
                onValueChange = { /* read-only */ },
                label = { Text("Sueldo Neto", color = Color(0xFFCAF0F8)) },
                readOnly = true,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF90E0EF),
                    unfocusedBorderColor = Color(0xFF0077B6),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
        }
    }
}
