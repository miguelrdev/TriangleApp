package com.example.triangleapp
import android.content.Intent

import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalFocusManager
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
                    NumberEntry(
                        modifier = Modifier.padding(innerPadding),
                        onExit = {
                            val homeIntent = Intent(Intent.ACTION_MAIN)
                            homeIntent.addCategory(Intent.CATEGORY_HOME)
                            homeIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            startActivity(homeIntent)
                            finishAndRemoveTask()

                        })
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

fun classifyTriangle(sides: SideLengths): String {
    val (a, b, c) = sides

    if (a + b <= c || a + c <= b || b + c <= a) {
        return "invalid input (input does not form a triangle)"
    }

    val firstMatchesSecond = a.compareTo(b) == 0
    val firstMatchesThird = a.compareTo(c) == 0
    val secondMatchesThird = b.compareTo(c) == 0

    if (firstMatchesSecond && firstMatchesThird) {
        return "equilateral"
    }
    if (firstMatchesSecond || firstMatchesThird || secondMatchesThird) {
        return "isosceles"
    }
    return "scalene"
}

@Composable
fun NumberEntry(
    modifier: Modifier = Modifier,
    onExit: () -> Unit
) {
    var first by rememberSaveable { mutableStateOf("") }
    var second by rememberSaveable { mutableStateOf("") }
    var third by rememberSaveable { mutableStateOf("") }
    var showErrors by rememberSaveable { mutableStateOf(false) }
    var result by rememberSaveable { mutableStateOf<String?>(null) }

    fun validNumber(text: String): BigDecimal? {
        val number = text.trim().toBigDecimalOrNull() ?: return null
        return number.takeIf { it >= BigDecimal.ONE && it <= BigDecimal(100) }
    }

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val formModifier = if (isLandscape) modifier.fillMaxWidth() else modifier
    val formAlignment = if (isLandscape) Alignment.CenterHorizontally else Alignment.Start
    val focusManager = LocalFocusManager.current

    Column(
        modifier = formModifier.padding(16.dp),
        horizontalAlignment = formAlignment
    ) {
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

        Spacer(Modifier.height(if (isLandscape) 8.dp else 16.dp))

        val submitAndResult: @Composable () -> Unit = {
            Button(onClick = {
                showErrors = true
                val a = validNumber(first)
                val b = validNumber(second)
                val c = validNumber(third)
                val inputs = "[$first, $second, $third]"

                result = when {
                    listOf(first, second, third).any { it.isBlank() } ->
                        "$inputs = invalid input (need more input)"

                    a != null && b != null && c != null -> {
                        if (isLandscape) focusManager.clearFocus()
                        "$inputs = ${classifyTriangle(SideLengths(a, b, c))}"
                    }

                    else -> null
                }
            }) {
                Text("Submit")
            }
            Button(onClick = onExit) {
                Text("Exit")
            }
            result?.let { Text(it) }
        }

        if (isLandscape) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                submitAndResult()
            }
        } else {
            submitAndResult()
        }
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