package com.example.practicas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.practicas.ui.theme.PracticasTheme
import kotlin.math.roundToLong
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PracticasTheme {
                // Fondo negro estilo iPhone
                Box(Modifier.fillMaxSize().background(Color.Black)) {
                    Calculator(modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

private val DarkBg = Color(0x000A0A0A)
private val NumKey = Color(0xFF333333)     // Números (gris oscuro)
private val FuncKey = Color(0xFFA5A5A5)    // Funciones (gris claro)
private val OperKey = Color(0xFFFF9F0A)    // Operadores (naranja)

@Composable
fun Calculator(modifier: Modifier = Modifier) {
    var display by remember { mutableStateOf("0") }
    var expression by remember { mutableStateOf("") }
    var op1 by remember { mutableStateOf<Double?>(null) }
    var operador by remember { mutableStateOf<Char?>(null) }
    var limpiarSiguiente by remember { mutableStateOf(false) }
    var mostrandoResultado by remember { mutableStateOf(false) }
    var operadorActivo by remember { mutableStateOf<Char?>(null) }

    fun formatear(x: Double): String {
        if (x.isNaN()) return "Error"
        val ent = x.roundToLong().toDouble()
        return if (x == ent) ent.toLong().toString() else x.toString()
    }

    fun operar(a: Double, b: Double, op: Char): Double = when (op) {
        '+' -> a + b
        '-' -> a - b
        '×' -> a * b
        '÷' -> if (b == 0.0) Double.NaN else a / b
        else -> b
    }

    fun appendDigit(d: String) {
        if (mostrandoResultado) {
            display = if (d == ".") "0." else d
            expression = ""
            op1 = null; operador = null
            mostrandoResultado = false
            limpiarSiguiente = false
            operadorActivo = null
            return
        }
        if (limpiarSiguiente || display == "0") {
            display = if (d == ".") "0." else d
            limpiarSiguiente = false
        } else {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun setOperator(op: Char) {
        val actual = display.toDoubleOrNull() ?: return
        if (op1 == null) {
            op1 = actual
        } else if (operador != null && !limpiarSiguiente) {
            op1 = operar(op1!!, actual, operador!!)
            display = formatear(op1!!)
        }
        operador = op
        operadorActivo = op
        expression = "${formatear(op1!!)} $op"
        limpiarSiguiente = true
        mostrandoResultado = false
    }

    fun clearAll() {
        display = "0"
        expression = ""
        op1 = null
        operador = null
        limpiarSiguiente = false
        mostrandoResultado = false
        operadorActivo = null
    }

    fun toggleSign() {
        val v = display.toDoubleOrNull() ?: return
        display = formatear(-v)
    }

    fun percent() {
        val v = display.toDoubleOrNull() ?: return
        display = formatear(v / 100.0)
        mostrandoResultado = false
    }

    fun igual() {
        val actual = display.toDoubleOrNull() ?: return
        if (op1 != null && operador != null) {
            val res = operar(op1!!, actual, operador!!)
            expression = "${formatear(op1!!)} $operador ${formatear(actual)} ="
            display = formatear(res)
            op1 = null
            operador = null
            mostrandoResultado = true
            limpiarSiguiente = true
            operadorActivo = null
        }
    }

    Column(
        modifier = modifier
            .background(DarkBg)
            .padding(horizontal = 12.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        // Pantalla
        Text(
            text = expression,
            fontSize = 20.sp,
            color = Color.White.copy(alpha = 0.6f),
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            maxLines = 1
        )
        Text(
            text = display,
            fontSize = 64.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            maxLines = 1
        )

        Spacer(Modifier.height(12.dp))

        // Fila 1: AC, ±, %, ÷
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcKey("AC", FuncKey, contentColor = Color.Black) { clearAll() }
            CalcKey("±", FuncKey, contentColor = Color.Black) { toggleSign() }
            CalcKey("%", FuncKey, contentColor = Color.Black) { percent() }
            CalcKeyOp("÷", isActive = operadorActivo == '÷') { setOperator('÷') }
        }
        Spacer(Modifier.height(12.dp))
        // Fila 2: 7 8 9 ×
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcKey("7", NumKey) { appendDigit("7") }
            CalcKey("8", NumKey) { appendDigit("8") }
            CalcKey("9", NumKey) { appendDigit("9") }
            CalcKeyOp("×", isActive = operadorActivo == '×') { setOperator('×') }
        }
        Spacer(Modifier.height(12.dp))
        // Fila 3: 4 5 6 −
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcKey("4", NumKey) { appendDigit("4") }
            CalcKey("5", NumKey) { appendDigit("5") }
            CalcKey("6", NumKey) { appendDigit("6") }
            CalcKeyOp("−", isActive = operadorActivo == '-') { setOperator('-') }
        }
        Spacer(Modifier.height(12.dp))
        // Fila 4: 1 2 3 +
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcKey("1", NumKey) { appendDigit("1") }
            CalcKey("2", NumKey) { appendDigit("2") }
            CalcKey("3", NumKey) { appendDigit("3") }
            CalcKeyOp("+", isActive = operadorActivo == '+') { setOperator('+') }
        }
        Spacer(Modifier.height(12.dp))
        // Fila 5: 0 (doble), ., =
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CalcKeyZero("0", NumKey) { appendDigit("0") }
            CalcKey(".", NumKey) { appendDigit(".") }
            CalcKeyOp("=", isActive = false) { igual() }
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Botón circular estándar */
@Composable
private fun RowScope.CalcKey(
    label: String,
    bg: Color,
    contentColor: Color = Color.White,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = contentColor),
        shape = CircleShape,
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f) // circular
            .clip(CircleShape),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(label, fontSize = 24.sp, fontWeight = FontWeight.Medium)
    }
}

/** Botón operador (naranja). Resalta cuando está activo (inverso blanco/naranja). */
@Composable
private fun RowScope.CalcKeyOp(label: String, isActive: Boolean, onClick: () -> Unit) {
    val bg = if (isActive) Color.White else OperKey
    val fg = if (isActive) OperKey else Color.White
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        shape = CircleShape,
        modifier = Modifier
            .weight(1f)
            .aspectRatio(1f)
            .clip(CircleShape),
        contentPadding = PaddingValues(0.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Text(label, fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
    }
}

/** Botón “0” doble ancho con forma de píldora */
@Composable
private fun RowScope.CalcKeyZero(label: String, bg: Color, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = Color.White),
        shape = RoundedCornerShape(48.dp),
        modifier = Modifier
            .weight(2f)              // doble ancho
            .height(IntrinsicSize.Min)
            .aspectRatio(2f, matchHeightConstraintsFirst = true),
        contentPadding = PaddingValues(horizontal = 24.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
    ) {
        Row(
            Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, fontSize = 24.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0x000000)
@Composable
fun CalculatorPreview() {
    PracticasTheme {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            Calculator()
        }
    }
}
