package it.androcalcio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.StoricoValori
import it.androcalcio.ui.theme.AC

/** Andamento di abilità (arancio) e potenziale stimato dal tuo staff (blu, tratteggiato) nel tempo. */
@Composable
fun GraficoStorico(punti: List<StoricoValori.Punto>, modifier: Modifier = Modifier) {
    if (punti.size < 2) {
        Text("Servono almeno due rilevazioni: il grafico si riempie col passare dei giorni.", fontSize = 12.sp, color = AC.PaperText)
        return
    }
    val valori = punti.flatMap { listOfNotNull(it.overall, it.potenzialeStimato) }
    val minV = (valori.min() - 2).coerceAtLeast(0); val maxV = (valori.max() + 2).coerceAtMost(99).coerceAtLeast(minV + 4)
    val g0 = punti.first().giorno; val g1 = punti.last().giorno.coerceAtLeast(g0 + 1)
    val arancio = Color(0xFFE0A800); val blu = Color(0xFF2B57C9)
    Column(modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(110.dp)) {
            fun x(g: Long) = size.width * (g - g0).toFloat() / (g1 - g0).toFloat()
            fun y(v: Int) = size.height * (1f - (v - minV).toFloat() / (maxV - minV).toFloat())
            drawLine(Color(0x33000000), Offset(0f, size.height), Offset(size.width, size.height), 2f)
            drawLine(Color(0x33000000), Offset(0f, 0f), Offset(0f, size.height), 2f)
            // Scalini: il valore resta fino al cambiamento successivo
            fun linea(v: (StoricoValori.Punto) -> Int?, colore: Color, tratteggio: Boolean) {
                val pts = punti.mapNotNull { p -> v(p)?.let { p.giorno to it } }
                for (i in pts.indices) {
                    val (g, val1) = pts[i]
                    val gFine = if (i + 1 < pts.size) pts[i + 1].first else g
                    drawLine(colore, Offset(x(g), y(val1)), Offset(x(gFine), y(val1)), 4f,
                        pathEffect = if (tratteggio) androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 8f)) else null)
                    if (i + 1 < pts.size) drawLine(colore, Offset(x(gFine), y(val1)), Offset(x(gFine), y(pts[i + 1].second)), 4f)
                }
            }
            linea({ it.potenzialeStimato }, blu, true)
            linea({ it.overall }, arancio, false)
        }
        Row(Modifier.fillMaxWidth()) {
            Text(java.time.LocalDate.ofEpochDay(g0).toString(), Modifier.weight(1f), fontSize = 10.sp, color = AC.PaperDim)
            Text("${minV}–${maxV}", fontSize = 10.sp, color = AC.PaperDim)
            Text(java.time.LocalDate.ofEpochDay(g1).toString(), Modifier.weight(1f), fontSize = 10.sp, color = AC.PaperDim,
                textAlign = androidx.compose.ui.text.style.TextAlign.End)
        }
        Text("■ abilità   ┅ potenziale stimato" + if (punti.none { it.potenzialeStimato != null }) " (nessuna stima dello staff)" else "",
            fontSize = 10.sp, color = AC.PaperText)
    }
}
