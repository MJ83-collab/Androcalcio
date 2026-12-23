package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Pallone a sfera: 12 pentagoni neri sui vertici di un icosaedro (come un pallone vero) che ruotano nello spazio
 * mentre la palla rotola. Con la neve il pallone è arancione con i pentagoni neri, ben visibile sul bianco.
 * [ax] e [ay] sono gli angoli di rotazione in radianti (di solito proporzionali alla strada percorsa dalla palla).
 */
object Pallone {
    private val FI = ((1.0 + sqrt(5.0)) / 2.0)
    private val VERTICI: List<Triple<Double, Double, Double>> = run {
        val l = sqrt(1.0 + FI * FI)
        val g = mutableListOf<Triple<Double, Double, Double>>()
        for (a in listOf(-1.0, 1.0)) for (b in listOf(-FI, FI)) {
            g += Triple(0.0, a / l, b / l); g += Triple(a / l, b / l, 0.0); g += Triple(b / l, 0.0, a / l)
        }
        g
    }

    /** Colore del cuoio: arancione con la neve, bianco altrimenti. */
    fun colore(neve: Boolean): Color = if (neve) Color(0xFFFF7A1A) else Color.White

    fun DrawScope.disegna(c: Offset, r: Float, ax: Float, ay: Float, neve: Boolean = false, nero: Color = Color(0xFF111111)) {
        val cuoio = colore(neve)
        drawCircle(cuoio, r, c)
        val ca = cos(ax.toDouble()); val sa = sin(ax.toDouble()); val cb = cos(ay.toDouble()); val sb = sin(ay.toDouble())
        VERTICI.forEach { (x0, y0, z0) ->
            // rotazione attorno a y (ay) e poi attorno a x (ax)
            val x1 = x0 * cb + z0 * sb; val z1 = -x0 * sb + z0 * cb
            val y2 = y0 * ca - z1 * sa; val z2 = y0 * sa + z1 * ca
            if (z2 > 0.12) {
                val px = c.x + (x1 * r).toFloat(); val py = c.y + (y2 * r).toFloat()
                val s = (0.38 * (0.35 + 0.65 * z2)).toFloat() * r   // più piccolo ai bordi (prospettiva sulla sfera)
                val ang = kotlin.math.atan2(y2, x1)
                val p = Path()
                for (k in 0 until 5) {
                    val t = ang + k * 2 * PI / 5
                    // ai bordi della sfera il pentagono si schiaccia
                    val ox = (cos(t) * s).toFloat(); val oy = (sin(t) * s * (0.4 + 0.6 * z2)).toFloat()
                    if (k == 0) p.moveTo(px + ox, py + oy) else p.lineTo(px + ox, py + oy)
                }
                p.close()
                drawPath(p, nero)
            }
        }
        // luce: riflesso in alto a sinistra e ombra in basso a destra, per dare volume
        drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.55f), Color.Transparent), Offset(c.x - r * 0.35f, c.y - r * 0.4f), r * 0.7f), r, c)
        drawCircle(Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.35f)), Offset(c.x - r * 0.2f, c.y - r * 0.25f), r * 1.15f), r, c)
        drawCircle(nero, r, c, style = Stroke(width = (r * 0.12f).coerceAtLeast(1.2f)))
    }
}
