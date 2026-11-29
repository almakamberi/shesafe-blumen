package com.blumen.app

import android.content.Intent
import android.content.Context
import androidx.compose.ui.res.stringResource
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * The disguise: an ordinary, fully working calculator. Typing the cancel PIN and then "="
 * opens b.lumen. Deliberately plain and system-like; it borrows nothing from b.lumen's look,
 * so nothing about it hints at what's behind it. Its colours are its own on purpose
 * (a disguise must not follow the brand tokens).
 */
class CalculatorActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(Language.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Calculator(onUnlock = { input ->
                if (input.all(Char::isDigit) && input.length == 4 && Prefs.checkPin(this, input)) {
                    startActivity(Intent(this, MainActivity::class.java))
                    finish()
                    true
                } else {
                    false
                }
            })
        }
    }
}

private val Bg = Color(0xFF101010)
private val Key = Color(0xFF2A2A2A)
private val Op = Color(0xFF3D3D3D)
private val Fg = Color(0xFFF2F2F2)

@Composable
private fun Calculator(onUnlock: (String) -> Boolean) {
    val errorText = stringResource(R.string.calculator_error)
    var input by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }

    fun press(k: String) {
        when (k) {
            "C" -> { input = ""; result = "" }
            "⌫" -> input = input.dropLast(1)
            "=" -> {
                if (onUnlock(input)) { input = ""; result = ""; return }
                result = evaluate(input) ?: errorText
            }
            else -> {
                if (result.isNotEmpty() && result != errorText && k[0] in OPS) { input = result }
                else if (result.isNotEmpty()) { input = "" }
                result = ""
                if (k[0] in OPS && (input.isEmpty() || input.last() in OPS)) return
                input += k
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Bg).safeDrawingPadding().padding(16.dp),
        verticalArrangement = Arrangement.Bottom,
    ) {
        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomEnd) {
            Column(horizontalAlignment = Alignment.End) {
                Text(input.ifEmpty { "0" }, style = TextStyle(color = Fg, fontSize = 40.sp, textAlign = TextAlign.End), maxLines = 2)
                Text(
                    result,
                    style = TextStyle(color = Fg.copy(alpha = 0.7f), fontSize = 28.sp, textAlign = TextAlign.End),
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        }
        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "−"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "="),
        )
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { k ->
                    val isOp = k in listOf("÷", "×", "−", "+", "=", "%", "C", "⌫")
                    Button(
                        onClick = { press(k) },
                        modifier = Modifier.weight(1f).aspectRatio(1f),
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(containerColor = if (isOp) Op else Key, contentColor = Fg),
                    ) {
                        Text(
                            k,
                            style = TextStyle(fontSize = 26.sp, fontWeight = FontWeight.Normal),
                        )
                    }
                }
            }
        }
    }
}

private const val OPS = "+−×÷%"

/** Left-to-right with ×÷% before +−. Returns null on malformed input or division by zero. */
private fun evaluate(expr: String): String? {
    if (expr.isEmpty()) return "0"
    val tokens = mutableListOf<String>()
    var num = StringBuilder()
    for (c in expr) {
        if (c in OPS) {
            if (num.isEmpty()) return null
            tokens += num.toString(); tokens += c.toString(); num = StringBuilder()
        } else num.append(c)
    }
    if (num.isEmpty()) return null
    tokens += num.toString()

    return try {
        val mc = MathContext(16, RoundingMode.HALF_UP)
        val terms = mutableListOf(BigDecimal(tokens[0]))
        val ops = mutableListOf<String>()
        var i = 1
        while (i < tokens.size) {
            val op = tokens[i]; val v = BigDecimal(tokens[i + 1])
            when (op) {
                "×" -> terms[terms.lastIndex] = terms.last().multiply(v, mc)
                "÷" -> { if (v.signum() == 0) return null; terms[terms.lastIndex] = terms.last().divide(v, mc) }
                "%" -> { if (v.signum() == 0) return null; terms[terms.lastIndex] = terms.last().remainder(v, mc) }
                else -> { ops += op; terms += v }
            }
            i += 2
        }
        var acc = terms[0]
        ops.forEachIndexed { j, op -> acc = if (op == "+") acc.add(terms[j + 1], mc) else acc.subtract(terms[j + 1], mc) }
        acc.stripTrailingZeros().toPlainString()
    } catch (e: NumberFormatException) {
        null
    }
}
