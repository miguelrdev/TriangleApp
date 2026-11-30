package com.example.triangleapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.math.BigDecimal
import com.example.triangleapp.ui.theme.TriangleAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TriangleAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NumberEntry(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

// SideLengths is created after all inputs pass validNumber.
data class SideLengths(
    val first: BigDecimal,
    val second: BigDecimal,
    val third: BigDecimal
)

@Composable
fun NumberEntry(modifier: Modifier = Modifier) {
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    var third by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var result by rememberSaveable { mutableStateOf<String?>(null) }

    fun validNumber(text: String): BigDecimal? {
        val number = text.trim().toBigDecimalOrNull() ?: return null
        return number.takeIf { it >= BigDecimal.ONE && it <= BigDecimal(100) }
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text("Enter three numbers between 1 and 100")

        NumberField("First number", first, showErrors && validNumber(first) == null) {
            first = it
            result = null
        }
        NumberField("Second number", second, showErrors && validNumber(second) == null) {
            second = it
            result = null
        }
        NumberField("Third number", third, showErrors && validNumber(third) == null) {
            third = it
            result = null
        }

        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            showErrors = true
            val a = validNumber(first)
            val b = validNumber(second)
            val c = validNumber(third)

            result = if (a != null && b != null && c != null) {
                // Pass sides to the triangle classifier and display its result.
                val sides = SideLengths(a, b, c)
                listOf(sides.first, sides.second, sides.third)
                    .joinToString(prefix = "[", postfix = "]")
            } else {
                null
            }
        }) {
            Text("Submit")
        }

        result?.let { Text(it) }
    }
}

@Composable
fun NumberField(
    label: String,
    value: String,
    isError: Boolean,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        isError = isError,
        supportingText = {
            if (isError) Text("Enter a number from 1 to 100.")
        }
    )
}