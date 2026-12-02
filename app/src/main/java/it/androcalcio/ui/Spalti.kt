package it.androcalcio.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Pubblico
import it.androcalcio.engine.Pubblico.Coreo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

/**
 * Il pubblico visibile sopra il campo (2D e 3D): una fascia di spalti con i tifosi che saltellano, la curva di casa e il
 * settore ospiti, posti vuoti in base all'atmosfera, e coreografie varie (ola, bandieroni, mosaico, fumogeni, striscioni,
 * torce, palloni, salti, sciarpate). Le reazioni agli eventi (gol, fischi) durano pochi secondi.
 */
@Composable
fun Spalti(
    casa: Color, casa2: Color, ospiti: Color, ospiti2: Color,
    densita: Float, umore: Int, coreo: Coreo?, reazione: Pubblico.Reazione?, striscione: String
) {
    val t by rememberInfiniteTransition().animateFloat(0f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart))
    val misura = rememberTextMeasurer()
    Box(Modifier.fillMaxWidth().height(86.dp).border(3.dp, INK)) {
        Canvas(Modifier.fillMaxWidth().height(86.dp)) {
            val w = size.width; val h = size.height
            drawRect(Color(0xFF14172E), Offset.Zero, Size(w, h))
            val colonne = 56; val righe = 5
            val cw = w / colonne; val ch = h / (righe + 1)
            val ospitiDa = colonne - 8                       // gli ultimi 8 posti: settore ospiti (uno di corridoio)
            val tt = (t * 2 * PI).toFloat()
            val festaCasa = reazione == Pubblico.Reazione.FESTA
            val festaOspiti = reazione == Pubblico.Reazione.FESTA_OSPITI
            val ammutoliti = festaOspiti || reazione == Pubblico.Reazione.OOOH
            val baseAmp = ch * (0.10f + 0.16f * umore / 100f)

            for (r in 0 until righe) for (c in 0 until colonne) {
                if (c == ospitiDa - 1) continue
                val seme = (r * 131 + c * 31) % 97
                val sede = c >= ospitiDa
                // Posti vuoti: più atmosfera = meno buchi. Il settore ospiti è sempre un po' più pieno.
                if ((seme / 97f) > (if (sede) 0.55f + 0.4f * densita else densita)) {
                    drawRect(Color(0xFF232849), Offset(c * cw + cw * 0.15f, (r + 1) * ch), Size(cw * 0.7f, ch * 0.6f))
                    continue
                }
                var amp = baseAmp
                var sollevato = 0f
                val giu = if (!sede && ammutoliti) 0.35f else 1f
                when {
                    !sede && festaCasa -> amp = ch * 0.55f
                    sede && festaOspiti -> amp = ch * 0.55f
                    sede && festaCasa -> amp *= 0.3f
                    reazione == Pubblico.Reazione.FISCHI -> amp = baseAmp * 1.6f
                }
                var bob = abs(sin(tt * (if (amp > ch * 0.4f) 2f else 1f) + seme * 0.7f)) * amp * giu
                var colore = if (sede) (if (seme % 3 == 0) ospiti2 else ospiti) else when (seme % 4) { 0, 1 -> casa; 2 -> casa2; else -> Color.White }

                when (coreo) {
                    Coreo.SALTI -> bob = abs(sin(tt * 2f)) * ch * 0.7f
                    Coreo.ONDA -> {
                        val x0 = t * (colonne + 10) - 5
                        sollevato = max(0f, 1f - abs(c - x0) / 4f)
                        bob += sollevato * ch * 0.8f
                    }
                    Coreo.MOSAICO -> if (!sede) colore = if ((c / 3 + r) % 2 == 0) casa else casa2
                    else -> {}
                }
                val cx = c * cw + cw / 2
                val cy = (r + 1) * ch + ch * 0.5f - bob
                // Braccia alzate quando saltano o nell'onda
                if (bob > ch * 0.3f || sollevato > 0.3f)
                    drawLine(colore, Offset(cx, cy), Offset(cx + cw * 0.3f * sin(tt + seme), cy - ch * 0.45f), cw * 0.18f)
                drawCircle(colore.copy(alpha = if (sollevato > 0.3f) 1f else 0.85f), cw * 0.34f, Offset(cx, cy))
                // Torce dei telefoni: puntini luminosi sparsi
                if (coreo == Coreo.TORCE && seme % 3 == 0 && !sede) {
                    val lum = 0.55f + 0.45f * sin(tt * 3f + seme)
                    drawCircle(Color(0xFFFFF3B0).copy(alpha = 0.25f * lum), cw * 1.1f, Offset(cx, cy - ch * 0.2f))
                    drawCircle(Color(0xFFFFF8D6).copy(alpha = lum), cw * 0.2f, Offset(cx, cy - ch * 0.2f))
                }
                // Bandieroni
                if ((coreo == Coreo.BANDIERE) && seme % 4 == 0 && r <= 2) {
                    val asta = ch * 1.5f
                    drawLine(Color(0xFFDDDDDD), Offset(cx, cy), Offset(cx, cy - asta), cw * 0.12f)
                    val onda = sin(tt * 2f + c) * cw * 0.4f
                    drawRect(if (c % 2 == 0) casa else casa2, Offset(cx, cy - asta), Size(cw * 2.2f + onda, ch * 0.55f))
                }
            }

            when (coreo) {
                Coreo.FUMOGENI -> for (k in 0..3) {
                    val x = w * (0.12f + 0.22f * k)
                    val colori = listOf(casa, Color(0xFFFF5A36), casa2, Color(0xFFFFFFFF))
                    for (j in 0..5) {
                        val salita = ((t + j / 6f) % 1f)
                        drawCircle(colori[k].copy(alpha = 0.40f * (1f - salita)), ch * (0.8f + salita * 1.8f),
                            Offset(x + sin(tt + j + k) * cw * 1.5f, h * 0.9f - salita * h * 0.85f))
                    }
                }
                Coreo.PALLONI -> for (k in 0..6) {
                    val x = w * (0.08f + 0.135f * k)
                    val y = h * 0.4f + sin(tt + k * 1.3f) * h * 0.18f
                    drawCircle(if (k % 2 == 0) casa else Color.White, ch * 0.75f, Offset(x, y))
                    drawCircle(INK, ch * 0.75f, Offset(x, y), style = Stroke(width = 2f))
                }
                Coreo.SCIARPE -> for (k in 0..2) {
                    var x = 0f
                    val y0 = h * (0.25f + 0.25f * k)
                    while (x < w) {
                        val a = Offset(x, y0 + sin(tt + x / cw * 0.5f + k) * ch * 0.35f)
                        val b = Offset(x + cw * 2, y0 + sin(tt + (x + cw * 2) / cw * 0.5f + k) * ch * 0.35f)
                        drawLine(if (((x / (cw * 2)).toInt() + k) % 2 == 0) casa else casa2, a, b, ch * 0.28f)
                        x += cw * 2
                    }
                }
                Coreo.STRISCIONE -> {
                    val bw = w * 0.74f; val bh = h * 0.30f
                    val x0 = (w - bw) / 2; val y0 = h * 0.10f + sin(tt) * 2f
                    drawRect(Color.White, Offset(x0, y0), Size(bw, bh))
                    drawRect(INK, Offset(x0, y0), Size(bw, bh), style = Stroke(width = 3f))
                    val stile = TextStyle(color = INK, fontSize = 11.sp, fontWeight = FontWeight.Black)
                    val m = misura.measure(striscione, stile)
                    drawText(m, topLeft = Offset(x0 + (bw - m.size.width) / 2, y0 + (bh - m.size.height) / 2))
                }
                else -> {}
            }
            // Coriandoli sul gol di casa
            if (festaCasa || festaOspiti) for (k in 0 until 40) {
                val cadu = ((t * 1.5f + k * 0.173f) % 1f)
                drawRect(listOf(casa, casa2, Color.White, Color(0xFFFFE23D))[k % 4],
                    Offset((k * 47f) % w, cadu * h), Size(cw * 0.35f, cw * 0.2f))
            }
        }
        // Cosa sta facendo il pubblico (ultima riga): grido o nome della coreografia
        val scritta = reazione?.grido ?: coreo?.nome
        if (scritta != null) Box(Modifier.align(Alignment.BottomCenter)) {
            Titolo(scritta, if (reazione != null) Color(0xFFFFE23D) else Color.White, -3f, dimensione = 18)
        }
    }
}

private val INK = Color(0xFF111111)
