package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import it.androcalcio.engine.DisegniIdee

private class FormaPronta(val f: DisegniIdee.Forma, val path: Path?)

private val pronte = HashMap<String, List<FormaPronta>>()
private fun segno(nome: String): List<FormaPronta> = pronte.getOrPut(nome) {
    DisegniIdee.forme(nome).map { f -> FormaPronta(f, if (f.tipo in "plt") runCatching { PathParser().parsePathString(f.tracciato).toPath() }.getOrNull() else null) }
}

private val Bordo = Color(0xFF14162B)
private val TrattoBordo = Stroke(2.6f, join = StrokeJoin.Round)
private val Grossa = Stroke(5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val GrossaSotto = Stroke(9.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
private val Sottile = Stroke(2.4f, cap = StrokeCap.Round, join = StrokeJoin.Round)

/** Un segno nel quadro 64 x 64. [spento] = in grigio, per le idee ancora chiuse. */
private fun DrawScope.disegna(nome: String, spento: Boolean) {
    fun tinta(c: Color): Color = if (!spento) c else (0.30f * c.red + 0.59f * c.green + 0.11f * c.blue).let { g -> Color(0.35f + g * 0.45f, 0.36f + g * 0.45f, 0.42f + g * 0.45f) }
    val bordo = tinta(Bordo)
    for (q in segno(nome)) {
        val f = q.f; val c = tinta(Color(f.colore)); val a = if (f.velo) 0.45f else 1f; val m = f.misure
        when (f.tipo) {
            'c' -> { drawCircle(c, m[2], Offset(m[0], m[1]), a); if (f.bordo) drawCircle(bordo, m[2], Offset(m[0], m[1]), style = TrattoBordo) }
            'o' -> { val o = Offset(m[0] - m[2], m[1] - m[3]); val s = Size(m[2] * 2, m[3] * 2); drawOval(c, o, s, a); if (f.bordo) drawOval(bordo, o, s, style = TrattoBordo) }
            'r' -> { val o = Offset(m[0], m[1]); val s = Size(m[2], m[3]); val r = CornerRadius(m[4]); drawRoundRect(c, o, s, r, alpha = a); if (f.bordo) drawRoundRect(bordo, o, s, r, style = TrattoBordo) }
            'p' -> q.path?.let { drawPath(it, c, a); if (f.bordo) drawPath(it, bordo, style = TrattoBordo) }
            'l' -> q.path?.let { if (f.bordo) drawPath(it, bordo, style = GrossaSotto); drawPath(it, c, style = Grossa) }
            else -> q.path?.let { drawPath(it, c, style = Sottile) }
        }
    }
}

/** Il disegno di un'idea dello staff dentro un tondo chiaro (27/12). */
@Composable
fun DisegnoIdea(id: String, lato: Dp, modifier: Modifier = Modifier, spento: Boolean = false, anello: Color? = null) {
    val segni = remember(id) { DisegniIdee.di(id) }
    Canvas(modifier.size(lato)) {
        val r = size.minDimension / 2f; val spesso = r * 0.09f
        drawCircle(if (spento) Color(0xFF59607F) else Color(0xFFEEF2FF), r - spesso / 2f)
        drawCircle(anello ?: if (spento) Color(0xFF3A4060) else Color(0xFF9FB2E8), r - spesso / 2f, style = Stroke(spesso))
        val (grande, piccolo) = segni ?: return@Canvas
        val k = size.minDimension / 80f                                        // il quadro 64 x 64 sta al centro di un tondo da 80
        withTransform({ translate(9f * k, 8f * k); scale(0.80f * k, 0.80f * k, Offset.Zero) }) { disegna(grande, spento) }
        withTransform({ translate(38f * k, 38f * k); scale(0.53f * k, 0.53f * k, Offset.Zero) }) { disegna(piccolo, spento) }
    }
}
