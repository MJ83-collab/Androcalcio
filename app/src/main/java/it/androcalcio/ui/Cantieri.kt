package it.androcalcio.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import it.androcalcio.engine.Miglioria
import kotlin.math.cos
import kotlin.math.sin

/**
 * Cantieri visibili (lavori 8, 9 e 11 di Marco, 09/12): strisce gialle e nere sul perimetro, mezzi al lavoro
 * (ruspa, camion, gru) e un lotto per ogni miglioria che non ha un posto suo nel disegno.
 * Disegni visti dall'alto, usati da MigliorieScreen.
 */
object Cantieri {
    val GIALLO = Color(0xFFFFC107)
    val NERO = Color(0xFF1A1A1A)
    val TERRA = Color(0xFF8D6E63)

    /** Fascia a strisce gialle e nere diagonali dentro [r]. */
    fun DrawScope.strisce(r: Rect, passo: Float) {
        clipRect(r.left, r.top, r.right, r.bottom) {
            drawRect(GIALLO, r.topLeft, r.size)
            var x = r.left - r.height
            while (x < r.right + r.height) {
                val p = Path().apply {
                    moveTo(x, r.bottom); lineTo(x + passo, r.bottom)
                    lineTo(x + passo + r.height, r.top); lineTo(x + r.height, r.top); close()
                }
                drawPath(p, NERO)
                x += passo * 2
            }
        }
    }

    /** Ruspa vista dall'alto: cingoli, corpo giallo, braccio che scava avanti e indietro. */
    fun DrawScope.ruspa(c: Offset, m: Float, t: Float, angolo: Float = 0f) {
        rotate(angolo, c) {
            drawRect(NERO, Offset(c.x - m * 0.5f, c.y - m * 0.42f), Size(m, m * 0.18f))
            drawRect(NERO, Offset(c.x - m * 0.5f, c.y + m * 0.24f), Size(m, m * 0.18f))
            val giro = 25f * sin(t * 1.6f)
            rotate(giro, c) {
                drawRoundRect(GIALLO, Offset(c.x - m * 0.32f, c.y - m * 0.3f), Size(m * 0.62f, m * 0.6f), CornerRadius(m * 0.08f))
                drawRect(Color(0xFF90CAF9), Offset(c.x - m * 0.05f, c.y - m * 0.26f), Size(m * 0.2f, m * 0.2f))
                val lungo = m * (0.65f + 0.2f * sin(t * 3.2f))
                drawLine(Color(0xFFF9A825), Offset(c.x + m * 0.25f, c.y), Offset(c.x + m * 0.25f + lungo, c.y), m * 0.12f)
                drawRect(Color(0xFF616161), Offset(c.x + m * 0.2f + lungo, c.y - m * 0.14f), Size(m * 0.16f, m * 0.28f))
            }
        }
    }

    /** Camion visto dall'alto che fa la spola da sinistra a destra (cabina gialla, cassone grigio con terra). */
    fun DrawScope.camion(da: Offset, a: Offset, m: Float, t: Float) {
        val f = (t * 0.18f) % 2f
        val k = if (f < 1f) f else 2f - f            // avanti e indietro
        val pos = Offset(da.x + (a.x - da.x) * k, da.y + (a.y - da.y) * k)
        val verso = if (f < 1f) 1f else -1f
        val ang = Math.toDegrees(kotlin.math.atan2((a.y - da.y).toDouble(), (a.x - da.x).toDouble())).toFloat() + if (verso < 0) 180f else 0f
        rotate(ang, pos) {
            drawRect(Color(0xFF757575), Offset(pos.x - m * 0.55f, pos.y - m * 0.22f), Size(m * 0.7f, m * 0.44f))
            if (verso > 0) drawRect(TERRA, Offset(pos.x - m * 0.5f, pos.y - m * 0.17f), Size(m * 0.6f, m * 0.34f))
            drawRect(GIALLO, Offset(pos.x + m * 0.17f, pos.y - m * 0.22f), Size(m * 0.3f, m * 0.44f))
            drawRect(Color(0xFF90CAF9), Offset(pos.x + m * 0.36f, pos.y - m * 0.17f), Size(m * 0.08f, m * 0.34f))
        }
    }

    /** Gru a torre vista dall'alto: il braccio gira lento e il gancio corre lungo il braccio. */
    fun DrawScope.gru(c: Offset, braccio: Float, t: Float) {
        val a = t * 0.35f
        val fine = Offset(c.x + cos(a) * braccio, c.y + sin(a) * braccio)
        val contro = Offset(c.x - cos(a) * braccio * 0.3f, c.y - sin(a) * braccio * 0.3f)
        val sp = (braccio * 0.07f).coerceAtLeast(2f)
        drawLine(GIALLO, contro, fine, sp)
        drawRect(Color(0xFF616161), Offset(contro.x - sp * 1.5f, contro.y - sp * 1.5f), Size(sp * 3f, sp * 3f))
        val g = 0.45f + 0.4f * sin(t * 0.9f)
        drawCircle(NERO, sp * 0.9f, Offset(c.x + cos(a) * braccio * g, c.y + sin(a) * braccio * g))
        drawRect(GIALLO, Offset(c.x - sp * 1.5f, c.y - sp * 1.5f), Size(sp * 3f, sp * 3f))
    }

    /**
     * Un cantiere completo in [r]: bordo a strisce, terra dentro, mucchio di sabbia, ruspa e camion al lavoro,
     * gru se c'è spazio. [n] cambia la posizione dei mezzi da un cantiere all'altro.
     */
    fun DrawScope.cantiere(r: Rect, t: Float, n: Int) {
        val lato = minOf(r.width, r.height)
        val bordo = (lato * 0.16f).coerceIn(3f, 12f)
        strisce(r, bordo * 0.9f)
        val dentro = Rect(r.left + bordo, r.top + bordo, r.right - bordo, r.bottom - bordo)
        if (dentro.width < 8f || dentro.height < 8f) return    // fascia sottile (skybox, maxischermo): solo strisce
        drawRect(TERRA, dentro.topLeft, dentro.size)
        val m = minOf(dentro.width, dentro.height)
        drawCircle(Color(0xFFD7B98E), m * 0.18f, Offset(dentro.left + dentro.width * 0.2f, dentro.top + dentro.height * 0.3f))
        ruspa(Offset(dentro.left + dentro.width * (0.35f + 0.1f * (n % 3)), dentro.center.y), m * 0.45f, t + n)
        if (dentro.width > m * 1.6f) camion(Offset(dentro.left + m * 0.3f, dentro.bottom - m * 0.2f), Offset(dentro.right - m * 0.3f, dentro.bottom - m * 0.2f), m * 0.36f, t + n * 1.7f)
        if (m > 28f) gru(Offset(dentro.right - m * 0.25f, dentro.top + m * 0.25f), m * 0.7f, t + n)
    }

    /** Lotto della fascia esterna: edificio costruito (colore del club e icona), cantiere, o terreno vuoto tratteggiato. */
    fun DrawScope.lotto(r: Rect, m: Miglioria, stato: Int, club: Color, t: Float, n: Int) {
        when (stato) {
            2 -> {   // costruito: tetto nel colore del club con l'icona
                drawRoundRect(club, r.topLeft, r.size, CornerRadius(4f))
                drawRoundRect(Color.Black.copy(alpha = 0.45f), r.topLeft, r.size, CornerRadius(4f), style = Stroke(1.5f))
                drawRect(Color.White.copy(alpha = 0.25f), r.topLeft, Size(r.width, r.height * 0.22f))
                icona(m.icona, r.center, minOf(r.width, r.height) * 0.6f)
            }
            1 -> cantiere(r, t, n)
            else -> {
                drawRect(Color.White.copy(alpha = 0.05f), r.topLeft, r.size)
                drawRect(Color.White.copy(alpha = 0.18f), r.topLeft, r.size, style = Stroke(1f,
                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(4f, 4f))))
            }
        }
    }

    private val pennello = android.graphics.Paint().apply { textAlign = android.graphics.Paint.Align.CENTER; isAntiAlias = true }
    fun DrawScope.icona(testo: String, c: Offset, alto: Float) {
        pennello.textSize = alto
        drawContext.canvas.nativeCanvas.drawText(testo, c.x, c.y + alto * 0.36f, pennello)
    }

    /**
     * Fascia esterna in [r]: un lotto per ogni miglioria di [lista] in due file.
     * Stato del lotto: 2 costruita, 1 in cantiere, 0 non ancora.
     */
    fun DrawScope.fasciaLotti(r: Rect, lista: List<Miglioria>, fatte: Set<String>, inCorso: Set<String>, club: Color, t: Float) {
        if (lista.isEmpty()) return
        val file = if (lista.size > 8) 2 else 1
        val col = (lista.size + file - 1) / file
        val gw = r.width / col; val gh = r.height / file
        lista.forEachIndexed { i, m ->
            val x = r.left + (i % col) * gw; val y = r.top + (i / col) * gh
            val lr = Rect(x + gw * 0.06f, y + gh * 0.08f, x + gw * 0.94f, y + gh * 0.92f)
            lotto(lr, m, when (m.id) { in fatte -> 2; in inCorso -> 1; else -> 0 }, club, t, i)
        }
    }
}
