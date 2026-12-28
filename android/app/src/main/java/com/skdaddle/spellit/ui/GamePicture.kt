package com.skdaddle.spellit.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min
import kotlin.math.roundToInt

private const val AREA_WIDTH = 146f

private val Quiet = Color(0xFF8793A8)

/**
 * A small drawing of what you do in a game, shown on its home screen tile.
 *
 * The iOS app draws the same pictures from the same coordinates in
 * `GamePicture.swift`, so change both together. The drawings use a 130 x 76
 * area, and the widest ones run up to 8 units past each side of it.
 */
@Composable
fun GamePicture(game: Game, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer(cacheSize = 32)
    Canvas(
        modifier
            .widthIn(max = AREA_WIDTH.dp)
            .fillMaxWidth()
            .height(76.dp),
    ) {
        val unit = min(density, size.width / AREA_WIDTH)
        withTransform({
            translate(size.width / 2, size.height / 2)
            scale(unit, unit, Offset.Zero)
            translate(-65f, -38f)
        }) {
            PicturePen(this, measurer).draw(game)
        }
    }
}

private class PicturePen(private val scope: DrawScope, private val measurer: TextMeasurer) {

    fun draw(game: Game) = when (game) {
        Game.DAILY_BEE -> bee()
        Game.WORD_SCRAMBLE -> scramble()
        Game.MISSING_LETTERS -> missingLetters()
        Game.LISTEN_AND_SPELL -> speaker()
        Game.SPOT_THE_WORD -> spotTheWord()
        Game.FLASH_SPELL -> flash()
        Game.FIX_THE_SENTENCE -> sentence()
        Game.ENDING_MACHINE -> ending()
        Game.MINI_CROSSWORD -> crossword()
        Game.WORD_SEARCH -> wordSearch()
        Game.MEMORY_MATCH -> memoryCards()
        Game.BALLOON_POP -> balloons()
    }

    // Pictures

    private fun bee() {
        line(dash = floatArrayOf(0.1f, 6f)) {
            moveTo(8f, 58f)
            cubicTo(18f, 68f, 28f, 52f, 38f, 58f)
        }
        turned(-18f, 62f, 21f) { ellipse(62f, 21f, 11f, 15f, Color.White) }
        turned(18f, 80f, 21f) { ellipse(80f, 21f, 11f, 15f, Color.White) }
        ellipse(70f, 47f, 29f, 20f, Palette.Sun)
        line(width = 7f, cap = StrokeCap.Butt) {
            moveTo(59f, 29f)
            lineTo(59f, 65f)
            moveTo(72f, 27.5f)
            lineTo(72f, 66.5f)
        }
        scope.drawCircle(Palette.Ink, radius = 2.5f, center = Offset(87f, 43f))
        line {
            // Smile, antenna, stinger.
            moveTo(85f, 52f)
            cubicTo(88f, 54f, 90f, 53f, 92f, 51f)
            moveTo(92f, 31f)
            cubicTo(94f, 25f, 98f, 23f, 102f, 23f)
            moveTo(41f, 47f)
            lineTo(34f, 47f)
        }
    }

    private fun scramble() {
        turned(-9f, 22f, 40f) { tile("t", 22f, 40f, 36f) }
        turned(5f, 65f, 32f) { tile("a", 65f, 32f, 36f, Color(0xFFF6B9AE)) }
        turned(-3f, 108f, 39f) { tile("c", 108f, 39f, 36f) }
    }

    private fun missingLetters() {
        tile("c", 24f, 36.5f, 36f)
        scope.drawRoundRect(
            Quiet,
            topLeft = Offset(48.25f, 19.75f),
            size = Size(33.5f, 33.5f),
            cornerRadius = CornerRadius(9f),
            style = Stroke(2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 4f))),
        )
        tile("t", 106f, 36.5f, 36f)
    }

    private fun speaker() {
        val horn = Path().apply {
            moveTo(34f, 28f)
            lineTo(34f, 48f)
            lineTo(47f, 48f)
            lineTo(64f, 62f)
            lineTo(64f, 14f)
            lineTo(47f, 28f)
            close()
        }
        outlined(horn, Color.White)
        for (radius in listOf(14f, 27f, 39f)) {
            line(color = Color(0xFF3F74B0), width = 3.5f) {
                arcTo(Rect(Offset(65f, 38f), radius), -44.5f, 89f, forceMoveTo = true)
            }
        }
    }

    private fun spotTheWord() {
        box(22f, 3f, 86f, 19f, 7f, line = Quiet, lineWidth = 2f)
        text("frend", 65f, 12.5f, 13, alpha = 0.75f)
        box(22f, 55f, 86f, 19f, 7f, line = Quiet, lineWidth = 2f)
        text("freind", 65f, 64.5f, 13, alpha = 0.75f)
        box(14f, 27f, 102f, 23f, 8f)
        text("friend", 58f, 38.5f, 16)
        line(color = Color(0xFF24855A), width = 3.5f) {
            moveTo(92f, 38f)
            lineTo(96f, 42f)
            lineTo(104f, 34f)
        }
    }

    private fun flash() {
        listOf("s" to 1f, "t" to 0.7f, "a" to 0.4f, "r" to 0.16f).forEachIndexed { index, (letter, alpha) ->
            // One layer per tile, so the shadow doesn't show through its face.
            val canvas = scope.drawContext.canvas
            canvas.saveLayer(Rect(-10f, 0f, 140f, 76f), Paint().apply { this.alpha = alpha })
            tile(letter, 9.5f + index * 37f, 36.5f, 32f)
            canvas.restore()
        }
    }

    private fun sentence() {
        text("I", 20f, 36.5f, 19)
        text("liek", 50f, 36.5f, 19)
        text("pie", 89f, 36.5f, 19)
        line(color = Color(0xFFC4432F), width = 3f) {
            moveTo(32f, 53f)
            listOf(-5f, 5f, -5f, 5f).forEachIndexed { index, bend ->
                val x = 32f + index * 9f
                cubicTo(x + 3f, 53f + bend, x + 6f, 53f + bend, x + 9f, 53f)
            }
        }
    }

    private fun ending() {
        block("jump", 30f, 64f, Color.White)
        text("+", 74f, 36.5f, 20)
        block("ing", 109f, 46f, Palette.Sun)
    }

    private fun crossword() {
        val cells = listOf(
            Triple("b", 21f, 27f), Triple("e", 65f, 27f), Triple("", 87f, 27f),
            Triple("h", 43f, 5f), Triple("n", 43f, 49f), Triple("e", 43f, 27f),
        )
        for ((letter, x, y) in cells) {
            val shared = x == 43f && y == 27f
            box(x, y, 22f, 22f, 3f, fill = if (shared) Color(0xFFA9DDC1) else Color.White)
            text(letter, x + 11f, y + 11f, 15)
        }
    }

    private fun wordSearch() {
        box(19f, 28f, 58f, 21f, 10.5f, fill = Color(0xFFD3B9E8))
        listOf("mosru", "catbe", "pligu").forEachIndexed { row, letters ->
            letters.forEachIndexed { column, letter ->
                val found = row == 1 && column < 3
                text(
                    letter.toString(), 30f + column * 18f, 16f + row * 22.5f, 15,
                    alpha = if (found) 1f else 0.62f,
                )
            }
        }
    }

    private fun memoryCards() {
        turned(-6f, 44f, 36f) {
            box(26f, 9f, 37f, 54f, 7f, fill = Palette.Sky)
            text("?", 44.5f, 36f, 24, color = Color.White)
        }
        turned(6f, 88f, 38f) {
            box(68f, 11f, 40f, 54f, 7f)
            text("cat", 88f, 38f, 16)
        }
    }

    private fun balloons() {
        balloon(32f, 8f, Palette.Coral)
        balloon(66f, 4f, Palette.Sun)
        // The third one just popped.
        line {
            moveTo(100f, 44f)
            lineTo(100f, 64f)
            moveTo(100f, 17f)
            lineTo(100f, 10f)
            moveTo(90f, 21f)
            lineTo(85f, 16f)
            moveTo(110f, 21f)
            lineTo(115f, 16f)
            moveTo(88f, 32f)
            lineTo(81f, 32f)
            moveTo(112f, 32f)
            lineTo(119f, 32f)
        }
    }

    // Parts

    private fun balloon(x: Float, y: Float, fill: Color) {
        line {
            moveTo(x, y + 36f)
            lineTo(x, y + 56f)
        }
        val skin = Path().apply {
            moveTo(x, y)
            cubicTo(x + 9f, y, x + 15f, y + 7f, x + 15f, y + 16f)
            cubicTo(x + 15f, y + 26f, x + 7f, y + 36f, x, y + 36f)
            cubicTo(x - 7f, y + 36f, x - 15f, y + 26f, x - 15f, y + 16f)
            cubicTo(x - 15f, y + 7f, x - 9f, y, x, y)
            close()
        }
        outlined(skin, fill)
        line(color = Color.White) {
            moveTo(x - 7f, y + 15f)
            cubicTo(x - 7f, y + 11f, x - 5f, y + 9f, x - 2f, y + 8f)
        }
    }

    /** A letter tile with the app's hard shadow, centered on a point. */
    private fun tile(letter: String, x: Float, y: Float, side: Float, fill: Color = Color.White) {
        raisedBox(x - side / 2, y - side / 2, side, side, fill)
        text(letter, x, y, (side * 0.53f).roundToInt())
    }

    /** A wide tile that holds part of a word. */
    private fun block(word: String, x: Float, width: Float, fill: Color) {
        raisedBox(x - width / 2, 19.5f, width, 34f, fill)
        text(word, x, 36.5f, 18)
    }

    private fun raisedBox(x: Float, y: Float, width: Float, height: Float, fill: Color) {
        scope.drawRoundRect(Palette.Ink, Offset(x, y + 3f), Size(width, height), CornerRadius(9f))
        box(x + 1.25f, y + 1.25f, width - 2.5f, height - 2.5f, 8f, fill)
    }

    private fun box(
        x: Float,
        y: Float,
        width: Float,
        height: Float,
        radius: Float,
        fill: Color = Color.White,
        line: Color = Palette.Ink,
        lineWidth: Float = 2.5f,
    ) {
        val corner = CornerRadius(radius)
        scope.drawRoundRect(fill, Offset(x, y), Size(width, height), corner)
        scope.drawRoundRect(line, Offset(x, y), Size(width, height), corner, Stroke(lineWidth))
    }

    private fun ellipse(x: Float, y: Float, rx: Float, ry: Float, fill: Color) {
        val topLeft = Offset(x - rx, y - ry)
        scope.drawOval(fill, topLeft, Size(rx * 2, ry * 2))
        scope.drawOval(Palette.Ink, topLeft, Size(rx * 2, ry * 2), style = Stroke(2.5f))
    }

    private fun outlined(path: Path, fill: Color) {
        scope.drawPath(path, fill)
        scope.drawPath(path, Palette.Ink, style = Stroke(2.5f, join = StrokeJoin.Round))
    }

    private fun line(
        color: Color = Palette.Ink,
        width: Float = 2.5f,
        cap: StrokeCap = StrokeCap.Round,
        dash: FloatArray? = null,
        build: Path.() -> Unit,
    ) {
        val effect = dash?.let { PathEffect.dashPathEffect(it) }
        scope.drawPath(
            Path().apply(build),
            color,
            style = Stroke(width, cap = cap, join = StrokeJoin.Round, pathEffect = effect),
        )
    }

    private fun text(
        string: String,
        x: Float,
        y: Float,
        size: Int,
        color: Color = Palette.Ink,
        alpha: Float = 1f,
    ) {
        if (string.isEmpty()) return
        // One unit per sp: the canvas is already scaled, and a picture should
        // not grow with the system font size.
        val layout = measurer.measure(
            string,
            TextStyle(fontSize = size.sp, fontWeight = FontWeight.Bold),
            softWrap = false,
            maxLines = 1,
            layoutDirection = LayoutDirection.Ltr,
            density = Density(1f, 1f),
        )
        scope.drawText(
            layout,
            color = color,
            topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f),
            alpha = alpha,
        )
    }

    /** Draws with everything turned clockwise around a point. */
    private fun turned(degrees: Float, x: Float, y: Float, draw: () -> Unit) {
        scope.rotate(degrees, Offset(x, y)) { draw() }
    }
}
