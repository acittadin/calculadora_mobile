package com.example.calculadora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calculadora.ui.theme.CalculadoraTheme
import java.text.DecimalFormat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalculadoraTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculadoraScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun CalculadoraScreen(modifier: Modifier = Modifier) {
    // Estados para a lógica da calculadora
    var displayValue by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var isNextNumber by remember { mutableStateOf(false) }

    val decimalFormat = DecimalFormat("#.######")

    fun calculate() {
        val secondOperand = displayValue.replace(",", ".").toDoubleOrNull() ?: 0.0
        val first = firstOperand ?: 0.0
        val result = when (operator) {
            "+" -> first + secondOperand
            "-" -> first - secondOperand
            "x" -> first * secondOperand
            "/" -> if (secondOperand != 0.0) first / secondOperand else Double.NaN
            "%" -> first * (secondOperand / 100)
            else -> secondOperand
        }
        displayValue = if (result.isNaN()) "Erro" else decimalFormat.format(result).replace(".", ",")
        firstOperand = null
        operator = null
        isNextNumber = true
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Visor
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(horizontalAlignment = Alignment.End) {
                // Texto auxiliar para mostrar a operação em curso
                Text(
                    text = if (firstOperand != null) "${decimalFormat.format(firstOperand)} $operator" else "",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.End
                )
                Text(
                    text = displayValue,
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 2
                )
            }
        }

        // Grade de Botões
        val buttons = listOf(
            listOf("C", "( )", "%", "/"),
            listOf("7", "8", "9", "x"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ",", "⌫", "=")
        )

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { label ->
                    CalcButton(
                        label = label,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            when {
                                label == "C" -> {
                                    displayValue = "0"
                                    firstOperand = null
                                    operator = null
                                    isNextNumber = false
                                }
                                label == "⌫" -> {
                                    if (displayValue.length > 1) displayValue = displayValue.dropLast(1)
                                    else displayValue = "0"
                                }
                                label == "=" -> {
                                    calculate()
                                }
                                label in listOf("+", "-", "x", "/", "%") -> {
                                    firstOperand = displayValue.replace(",", ".").toDoubleOrNull()
                                    operator = label
                                    isNextNumber = true
                                }
                                label == "," -> {
                                    if (!displayValue.contains(",")) {
                                        displayValue += ","
                                    }
                                }
                                label.all { it.isDigit() } -> {
                                    if (displayValue == "0" || isNextNumber) {
                                        displayValue = label
                                        isNextNumber = false
                                    } else {
                                        displayValue += label
                                    }
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun CalcButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val containerColor = when {
        label == "=" -> MaterialTheme.colorScheme.primary
        label in listOf("/", "x", "-", "+", "%") -> MaterialTheme.colorScheme.primaryContainer
        label in listOf("C", "( )") -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when {
        label == "=" -> MaterialTheme.colorScheme.onPrimary
        label in listOf("/", "x", "-", "+", "%") -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Button(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Text(
            text = label,
            fontSize = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CalculadoraPreview() {
    CalculadoraTheme {
        CalculadoraScreen()
    }
}
