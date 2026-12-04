package org.jetbrains.kotlinconf

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.Button
import androidx.compose.material.Checkbox
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import readInput
import java.io.File
import kotlin.time.Duration.Companion.milliseconds

class State {
    val instructions = mutableStateListOf<Char>()
    var instructionHighlightIndex by mutableIntStateOf(-1)

    val barcodeChunks = mutableStateListOf<String>()
    var barcodeHighlight by mutableStateOf(-1 to -1)
    var barcodeChunkOffset by mutableIntStateOf(0)

    var statusText by mutableStateOf("")
    var statusText2 by mutableStateOf("")

    var arrowIndex by mutableIntStateOf(-1)
    var arrowText by mutableStateOf("")
}


suspend fun validInstructionsExistFor(chunks: List<String>, state: State): Boolean {
//    val instructions = CharArray(chunks[0].length) { '?' }
    state.instructions.clear()
    repeat(chunks[0].length) {
        state.instructions.add('?')
    }
    state.barcodeChunks.clear()
    state.barcodeChunks.addAll(chunks)

    chunks.forEachIndexed { cindex, chunk ->
        state.barcodeHighlight = -1 to -1
        state.instructionHighlightIndex = -1

        state.barcodeChunkOffset = cindex
        state.arrowIndex = -1

        chunk.forEachIndexed { index, ch ->
            when {/* We can ignore this */
                ch == '?' -> {
                    // Point at current barcode char
                    state.instructionHighlightIndex = -1
                    state.barcodeHighlight = cindex to index
                    state.arrowText = "✅"
                    state.arrowIndex = index
                }

                /* Matches current plan */
                state.instructions[index] == ch -> {
                    // Point at current barcode char AND instruction
                    state.instructionHighlightIndex = index
                    state.barcodeHighlight = cindex to index
                    state.arrowText = "✅"
                    state.arrowIndex = index
                }

                /* We need to set this char */
                state.instructions[index] == '?' -> {
                    state.instructions[index] = ch

                    // Point at current barcode char AND instruction
                    state.instructionHighlightIndex = index
                    state.barcodeHighlight = cindex to index
                    state.arrowText = "⬆️"
                    state.arrowIndex = index
                }

                /* We have a clash, doesn't work */
                else -> {
                    // Point at current barcode char AND instruction
                    state.instructionHighlightIndex = index
                    state.barcodeHighlight = cindex to index
                    state.arrowText = "❌"
                    state.arrowIndex = index

                    delayOrWait(2)

                    return false
                }
            }
            delayOrWait(1)
        }
    }

    state.barcodeHighlight = -1 to -1
    state.instructionHighlightIndex = -1
    state.statusText2 =
        "Successfully covered with ${chunks[0].length} instruction${if (chunks[0].length == 1) "" else "s"}"
    delayOrWait(2)

    return true
}

val BASE_DELAY = 1000.milliseconds

suspend fun delayOrWait(x: Int) {
    val manualInput = delayChannel.receive()

    if (manualInput) return

    delay(BASE_DELAY * x)
}

suspend fun instructionCountFor(barcode: String, state: State): Int {
    for (i in 1..barcode.length) {
        state.statusText2 = "Trying to cover it with $i instruction${if (i == 1) "" else "s"}"
        if (validInstructionsExistFor(barcode.chunked(i), state)) return i
    }
    error("This should never happen")
}

@Composable
fun BarcodeChunked(chunks: List<String>, highlightIndex: Pair<Int, Int>, modifier: Modifier = Modifier) {
    val (highChunkIndex, highIndex) = highlightIndex

    Row(horizontalArrangement = Arrangement.spacedBy(20.dp), modifier = modifier) {
        chunks.forEachIndexed { index, chunk ->
            Barcode(chunk, if (index == highChunkIndex) highIndex else -1)
        }
    }
}

@Composable
fun Barcode(barcode: String, highlightIndex: Int, modifier: Modifier = Modifier) {
    Row(modifier.border(1.dp, Color.Black)) {
        barcode.forEachIndexed { index, char ->
            BarSquare(char, index == highlightIndex)
        }
    }
}

@Composable
fun BarSquare(char: Char, highlight: Boolean) {
    val color = when (char) {
        '?' -> Color.LightGray
        'r' -> Color.Red
        'o' -> Color(0xFFFF8F00)
        'y' -> Color.Yellow
        'g' -> Color.Green
        'b' -> Color(0xFF004FFF)
        'v' -> Color.Magenta // ???
        else -> error("invalid color $char")
    }

    Box(
        Modifier.height(100.dp).width(50.dp).then(
            if (highlight) Modifier.padding(5.dp)
            else Modifier
        ).background(color), contentAlignment = Alignment.Center
    ) {
        BasicText(char.toString(), style = TextStyle.Default.copy(fontSize = 20.sp))
    }
}

val XOFFSET = 100.dp

@Composable
fun App() {
    val state = remember { State() }

    SidePulseEffect(state)

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start,
    ) {
        BasicText(
            state.statusText,
            style = TextStyle.Default.copy(fontSize = 24.sp),
            modifier = Modifier.align(CenterHorizontally)
        )
        Spacer(Modifier.height(10.dp))
        BasicText(
            state.statusText2,
            style = TextStyle.Default.copy(fontSize = 20.sp),
            modifier = Modifier.align(CenterHorizontally)
        )
        Spacer(Modifier.height(20.dp))

        Barcode(
            state.instructions.joinToString(separator = ""),
            state.instructionHighlightIndex,
            modifier = Modifier.offset(x = XOFFSET)
        )
        Spacer(Modifier.height(16.dp))

        Box(
            modifier = Modifier.offset(x = (state.arrowIndex * 50.dp)).offset(x = XOFFSET).size(50.dp),
            contentAlignment = Alignment.Center
        ) {
            if (state.arrowIndex >= 0) BasicText(state.arrowText)
        }

        Spacer(Modifier.height(16.dp))

        val targetOffset by animateDpAsState(
            if (state.barcodeChunks.isNotEmpty()) -state.barcodeChunkOffset * (state.barcodeChunks[0].length * 50.dp + 20.dp)
            else 0.dp,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
        )

        BarcodeChunked(
            state.barcodeChunks, state.barcodeHighlight, modifier = Modifier.offset(x = XOFFSET).offset {
                IntOffset(targetOffset.toPx().toInt(), 0)
            })

        LaunchedEffect(Unit) {
            val input = readInput("Day04")
            var i = 0
            // TODO remove the drop
            input.drop(2).sumOf {
                state.statusText = "Evaluating \"$it\" ($i/${input.size})"
                instructionCountFor(it, state)
                i++
            }
        }

        Spacer(Modifier.height(80.dp))
        var autoAdvance by remember { mutableStateOf(true) }
        Row(Modifier.align(CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(autoAdvance, onCheckedChange = { autoAdvance = it })
            BasicText("Auto advance")

            Spacer(Modifier.width(36.dp))
            val scope = rememberCoroutineScope()
            Button(onClick = {
                scope.launch { delayChannel.send(true) }
            }, enabled = !autoAdvance) {
                Text("Next")
            }
        }


        LaunchedEffect(autoAdvance) {
            while (autoAdvance) {
                delayChannel.send(false)
            }
        }
    }
}

val sidepulse = File("/Volumes/SidePulse/LEDS.LED")

@Composable
fun SidePulseEffect(state: State) {
    if (!sidepulse.exists()) return
    LaunchedEffect(state.instructions.toList()) {
        sidepulse.outputStream().use {
            val colors = buildString {
                (0..7).forEach { i ->
                    append("$i:")
                    val color = when (state.instructions.getOrNull(i)) {
                        '?' -> "#101010"
                        'r' -> "#FF0000"
                        'o' -> "#FF8F00"
                        'y' -> "#FFFF00"
                        'g' -> "#00FF00"
                        'b' -> "#004FFF"
                        'v' -> "#FF00FF"
                        null -> "#000000"
                        else -> error("invalid color")
                    }
                    append(color)
                    append(' ')
                }
            }
            it.write(colors.toByteArray())
            it.flush()
        }
    }
}

val delayChannel = Channel<Boolean>()

fun main() {
    application {
        Window(
            onCloseRequest = ::exitApplication,
            alwaysOnTop = true,
            title = "Advent of Code in Kotlin, Day 4",
            state = rememberWindowState(width = 600.dp, height = 800.dp),
        ) {
            App()
        }
    }
}
