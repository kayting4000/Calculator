package com.example.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculatorApp()
        }
    }
}

@Composable
fun CalculatorApp() {
    var display by remember { mutableStateOf("0") }
    var currentInput by remember { mutableStateOf("") }
    var operator by remember { mutableStateOf("") }
    var firstNumber by remember { mutableStateOf(0.0) }

    val numberColor = Color(0xFF61063B) // dark red
    val operatorColor = Color(0xFF03045E) // dark blue
    val functionColor = Color(0xFF1A1A1A) // dark gray

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1a1a1a))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.BottomEnd
        ) {
            Text(
                text = display,
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(16.dp)
            )
        }

        // Buttons
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CalculatorRow(listOf("7","8","9","÷"), displayState = display, currentInputState = currentInput, firstNumberState = firstNumber, operatorState = operator, numberColor = numberColor, operatorColor = operatorColor) { currentInput = it.first; display = it.second; firstNumber = it.third; operator = it.fourth }
            CalculatorRow(listOf("4","5","6","×"), displayState = display, currentInputState = currentInput, firstNumberState = firstNumber, operatorState = operator, numberColor = numberColor, operatorColor = operatorColor) { currentInput = it.first; display = it.second; firstNumber = it.third; operator = it.fourth }
            CalculatorRow(listOf("1","2","3","−"), displayState = display, currentInputState = currentInput, firstNumberState = firstNumber, operatorState = operator, numberColor = numberColor, operatorColor = operatorColor) { currentInput = it.first; display = it.second; firstNumber = it.third; operator = it.fourth }
            CalculatorRow(listOf("0","C","=","+"), displayState = display, currentInputState = currentInput, firstNumberState = firstNumber, operatorState = operator, numberColor = numberColor, operatorColor = operatorColor, functionColor = functionColor) { currentInput = it.first; display = it.second; firstNumber = it.third; operator = it.fourth }
        }
    }
}

@Composable
fun CalculatorRow(
    buttons: List<String>,
    displayState: String,
    currentInputState: String,
    firstNumberState: Double,
    operatorState: String,
    numberColor: Color,
    operatorColor: Color,
    functionColor: Color = Color.DarkGray,
    onButtonClick: (Quad<String, String, Double, String>) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        buttons.forEach { label ->
            Button(
                onClick = {
                    var currentInput = currentInputState
                    var display = displayState
                    var operator = operatorState
                    var firstNumber = firstNumberState

                    when(label) {
                        "C" -> {
                            currentInput = ""
                            operator = ""
                            firstNumber = 0.0
                            display = "0"
                        }
                        "=" -> {
                            if (currentInput.isNotEmpty() && operator.isNotEmpty()) {
                                val secondNumber = currentInput.toDouble()
                                val result = when (operator) {
                                    "+" -> firstNumber + secondNumber
                                    "-" -> firstNumber - secondNumber
                                    "×" -> firstNumber * secondNumber
                                    "÷" -> if (secondNumber != 0.0) firstNumber / secondNumber else 0.0
                                    else -> 0.0
                                }
                                display = result.toString()
                                currentInput = result.toString()
                                operator = ""
                            }
                        }
                        "+","−","×","÷" -> {
                            if (currentInput.isNotEmpty()) {
                                firstNumber = currentInput.toDouble()
                                currentInput = ""
                                operator = when(label) {
                                    "+" -> "+"
                                    "−" -> "-"
                                    "×" -> "*"
                                    "÷" -> "/"
                                    else -> ""
                                }
                            }
                        }
                        else -> {
                            currentInput += label
                            display = currentInput
                        }
                    }
                    onButtonClick(Quad(currentInput, display, firstNumber, operator))
                },
                modifier = Modifier
                    .weight(1f)
                    .height(80.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = when(label) {
                        "+","−","×","÷" -> operatorColor
                        "C","=" -> functionColor
                        else -> numberColor
                    },
                    contentColor = Color.White
                )
            ) {
                Text(text = label, fontSize = 28.sp)
            }
        }
    }
}

// Helper data class to return multiple values
data class Quad<A,B,C,D>(val first:A, val second:B, val third:C, val fourth:D)
