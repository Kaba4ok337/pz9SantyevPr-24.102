package ru.practice.pz9

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MaterialTheme(colorScheme = calculatorColors) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    CalculatorScreen()
                }
            }
        }
    }
}

private val calculatorColors = darkColorScheme(
    surface = Color(0xFF131918),
    onSurface = Color(0xFFE6EEEB),
    surfaceVariant = Color(0xFF252F2D),
    onSurfaceVariant = Color(0xFFB7CCC5),
    secondaryContainer = Color(0xFF304841),
    onSecondaryContainer = Color(0xFFD1F0E6),
    primary = Color(0xFF9CF3D5),
    onPrimary = Color(0xFF08382C),
    error = Color(0xFFFFB4AB),
)

private val keyRows = listOf(
    listOf("AC", "±", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("0", ".", "⌫", "="),
)

private val keyDescriptions = mapOf(
    "AC" to "Очистить", "±" to "Сменить знак", "%" to "Проценты",
    "÷" to "Разделить", "×" to "Умножить", "−" to "Вычесть", "+" to "Сложить",
    "." to "Десятичная точка", "⌫" to "Удалить последний символ", "=" to "Равно",
)

private val calculatorSaver = listSaver<Calculator, Any>(
    save = { listOf(it.display, it.left, it.operation, it.replaceInput, it.divisionByZero) },
    restore = { Calculator(it[0] as String, it[1] as String, it[2] as String, it[3] as Boolean, it[4] as Boolean) },
)

@Composable
private fun CalculatorScreen() {
    var calculator by rememberSaveable(stateSaver = calculatorSaver) { mutableStateOf(Calculator()) }
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val keyHeight = (maxHeight * 0.118f).coerceIn(48.dp, 82.dp)
        Column(
            modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CalculatorDisplay(calculator)
            keyRows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { key ->
                        CalculatorButton(
                            key = key,
                            selected = key == calculator.operation,
                            modifier = Modifier.weight(1f).height(keyHeight),
                            onClick = { calculator = calculator.press(key) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalculatorDisplay(calculator: Calculator) {
    val result = if (calculator.divisionByZero) "Деление на ноль" else calculator.display
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.End,
        ) {
            val expression = if (calculator.operation.isEmpty()) "" else "${calculator.left} ${calculator.operation}"
            Box(contentAlignment = Alignment.CenterEnd, modifier = Modifier.height(26.dp)) {
                Text(expression, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 17.sp)
            }
            Text(
                text = result,
                modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                textAlign = TextAlign.End,
                fontSize = when {
                    calculator.divisionByZero -> 25.sp
                    result.length > 15 -> 21.sp
                    result.length > 10 -> 29.sp
                    else -> 48.sp
                },
                color = if (calculator.divisionByZero) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun CalculatorButton(key: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val buttonColors = when {
        key == "=" || selected -> ButtonDefaults.buttonColors(colors.primary, colors.onPrimary)
        key in keyDescriptions && key != "." -> ButtonDefaults.buttonColors(
            colors.secondaryContainer, colors.onSecondaryContainer,
        )
        else -> ButtonDefaults.buttonColors(colors.surfaceVariant, colors.onSurface)
    }
    Button(
        onClick = onClick,
        modifier = modifier.semantics { keyDescriptions[key]?.let { contentDescription = it } },
        shape = RoundedCornerShape(22.dp),
        colors = buttonColors,
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(key, fontSize = if (key == "AC") 21.sp else 28.sp, fontWeight = FontWeight.Medium)
    }
}
