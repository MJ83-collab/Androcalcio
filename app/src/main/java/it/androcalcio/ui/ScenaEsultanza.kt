package it.androcalcio.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import it.androcalcio.engine.Cartelloni
import it.androcalcio.engine.Esultanza
import kotlin.math.sin

/** Cartelloni a bordo campo della partita in corso (li imposta la schermata della partita). */
object CartelliCampo {
    var nomi: List<String> = emptyList()
    var lcd: Boolean = false
}

private val SFONDI = listOf(0xFFFFD600, 0xFFFFFFFF, 0xFFE53935, 0xFF00C853, 0xFF1565C0)

private val PennelloCartelli = android.graphics.Paint().apply {
    isAntiAlias = false; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
    typeface = android.graphics.Typeface.MONOSPACE   // scritta a pixel come in ISS
}

/** Un cartellone con il nome dello sponsor: normale (fisso) oppure LCD (luminoso, a rotazione). */
internal fun DrawScope.cartellone(posto: Int, x: Float, y: Float, w: Float, h: Float) {
    val secondi = System.nanoTime() / 1_000_000_000L
    val lcd = CartelliCampo.lcd
    val giro = Math.floorMod(posto + if (lcd) (secondi / Cartelloni.SECONDI_ROTAZIONE).toInt() else 0, SFONDI.size)
    val colore = Color(SFONDI[giro])
    val chiaro = giro == 0 || giro == 1
    drawRect(if (lcd) Color(0xFF05070F) else colore, Offset(x, y), Size(w, h))
    if (lcd) drawRect(colore, Offset(x, y), Size(w, h), style = Stroke(width = (h * 0.1f).coerceAtLeast(2f)))
    val nomeVisibile = Cartelloni.visibile(CartelliCampo.nomi, posto, secondi, lcd)
    val testo = nomeVisibile.uppercase()
    // Logo inventato dello sponsor a sinistra (lo stesso di contratti e pianta); non per "SPAZIO LIBERO"
    val conLogo = CartelliCampo.nomi.isNotEmpty() && w > h * 3f
    val latoLogo = h * 0.84f
    if (conLogo) disegnaLogo(nomeVisibile, x + h * 0.08f, y + (h - latoLogo) / 2f, latoLogo)
    val margine = if (conLogo) h * 1.0f else 0f
    val paint = PennelloCartelli.apply {   // un solo pennello riusato (22/12: prima uno nuovo per cartellone a ogni fotogramma)
        textSize = h * 0.7f
        color = if (lcd) android.graphics.Color.rgb((colore.red * 255).toInt(), (colore.green * 255).toInt(), (colore.blue * 255).toInt())
            else if (chiaro) android.graphics.Color.BLACK else android.graphics.Color.WHITE
        if (lcd) setShadowLayer(h * 0.25f, 0f, 0f, color) else clearShadowLayer()
    }
    val largo = paint.measureText(testo)
    val utile = (w - margine) * 0.92f
    if (largo > utile) paint.textSize *= utile / largo
    drawContext.canvas.nativeCanvas.drawText(testo, x + margine + (w - margine) / 2, y + h / 2 + paint.textSize * 0.36f, paint)
}

/**
 * Cartellone in prospettiva: lo stesso disegno di [cartellone] steso sui quattro angoli dati
 * (basso sinistra, basso destra, alto destra, alto sinistra sullo schermo).
 */
internal fun DrawScope.cartellonePiano(posto: Int, bs: Offset, bd: Offset, ad: Offset, `as`: Offset) {
    val w = 220f; val h = 36f
    val m = android.graphics.Matrix()
    val ok = m.setPolyToPoly(floatArrayOf(0f, h, w, h, w, 0f, 0f, 0f), 0,
        floatArrayOf(bs.x, bs.y, bd.x, bd.y, ad.x, ad.y, `as`.x, `as`.y), 0, 4)
    if (!ok) return
    val tela = drawContext.canvas.nativeCanvas
    tela.save()
    tela.concat(m)
    cartellone(posto, 0f, 0f, w, h)
    tela.restore()
}

/** Oggetti e personaggi dell'esultanza vicino al marcatore: [piedi] sul prato, [u] altezza di un omino, [t] secondi. */
internal fun DrawScope.scenaEsultanza(e: Esultanza.Tipo, piedi: Offset, u: Float, t: Float) {
    val x = piedi.x; val y = piedi.y
    val nero = Color(0xFF111111)
    fun linea(a: Offset, b: Offset, c: Color, s: Float) = drawLine(c, a, b, s, StrokeCap.Round)
    when (e.extra) {
        Esultanza.Extra.TELEFONO -> {
            linea(Offset(x, y - u * 0.6f), Offset(x + u * 0.55f, y - u * 1.05f), Color(0xFFB0BEC5), u * 0.07f)
            drawRect(nero, Offset(x + u * 0.45f, y - u * 1.3f), Size(u * 0.3f, u * 0.42f))
            if ((t * 2f).toInt() % 3 == 0) drawCircle(Color.White.copy(alpha = 0.85f), u * 0.7f, Offset(x + u * 0.6f, y - u * 1.1f))
        }
        Esultanza.Extra.BIRILLI -> {
            val k = (t / 1.2f).coerceAtMost(1f)
            val c = Offset(x - u * 0.4f - u * 2.4f * k, y - u * 0.25f)
            drawCircle(Color(0xFF6A1B9A), u * 0.3f, c)
            drawCircle(Color.White, u * 0.05f, Offset(c.x + u * 0.08f, c.y - u * 0.1f))
        }
        Esultanza.Extra.CANNA -> {
            val punta = Offset(x + u * 1.4f, y - u * 1.7f)
            linea(Offset(x + u * 0.2f, y - u * 0.5f), punta, Color(0xFF8D6E63), u * 0.08f)
            val amo = Offset(punta.x + u * 0.2f, y - u * (0.4f + 0.3f * sin(t * 5f)))
            linea(punta, amo, Color.White, u * 0.03f)
            drawOval(Color(0xFF29B6F6), Offset(amo.x - u * 0.25f, amo.y), Size(u * 0.5f, u * 0.25f))
        }
        Esultanza.Extra.CULLA -> {
            val d = u * 0.35f * sin(t * 4f)
            drawOval(Color.White, Offset(x - u * 0.3f + d, y - u * 0.75f), Size(u * 0.6f, u * 0.35f))
            drawCircle(Color(0xFFF1C9A0), u * 0.13f, Offset(x + u * 0.22f + d, y - u * 0.7f))
        }
        Esultanza.Extra.MASCHERA -> {
            drawRect(Color(0xFFD50000), Offset(x - u * 0.28f, y - u * 1.12f), Size(u * 0.56f, u * 0.2f))
            for (l in listOf(-1f, 1f)) drawCircle(Color.White, u * 0.055f, Offset(x + l * u * 0.11f, y - u * 1.02f))
            linea(Offset(x - u * 0.2f, y - u * 0.75f), Offset(x - u * 0.8f, y - u * (0.35f + 0.15f * sin(t * 9f))), Color(0xFFD50000), u * 0.2f)
        }
        Esultanza.Extra.CHITARRA -> {
            val corpo = Offset(x + u * 0.15f, y - u * 0.4f)
            linea(corpo, Offset(x - u * 0.55f, y - u * 1.1f), Color(0xFFEEEEEE), u * 0.08f)
            drawRect(Color(0xFFFFD600), Offset(x - u * 0.9f, y - u * 1.3f), Size(u * 0.35f, u * 0.25f))
            drawCircle(Color(0xFFFF6D00), u * 0.22f, corpo)
            for (k in 0..2) {
                val su = (t * 0.8f + k * 0.33f) % 1f
                val n = Offset(x + u * (0.5f + 0.3f * k), y - u * (0.8f + su))
                drawCircle(nero, u * 0.09f, n); linea(Offset(n.x + u * 0.08f, n.y), Offset(n.x + u * 0.08f, n.y - u * 0.3f), nero, u * 0.04f)
            }
        }
        Esultanza.Extra.TELECAMERA -> {
            val c = Offset(x + u * 0.8f, y - u * 0.95f)
            linea(Offset(c.x + u * 0.25f, c.y), Offset(c.x + u * 0.25f, y), nero, u * 0.08f)
            drawRect(Color(0xFF37474F), c, Size(u * 0.6f, u * 0.4f))
            drawCircle(Color(0xFF90CAF9), u * 0.16f, Offset(c.x, c.y + u * 0.2f))
            if ((t * 3f).toInt() % 2 == 0) drawCircle(Color.Red, u * 0.08f, Offset(c.x + u * 0.45f, c.y - u * 0.08f))
        }
        Esultanza.Extra.FUMOGENI -> for (k in 0 until 12) {
            val su = (t * 0.5f + k * 0.137f) % 1f
            val dx = u * ((k % 6) - 2.5f) * 0.8f
            drawCircle(listOf(Color(0xFFFF5252), Color.White, Color(0xFFFFD740))[k % 3].copy(alpha = 0.55f * (1f - su)),
                u * (0.2f + 0.45f * su), Offset(x + dx, y - u * (1.2f + 1.6f * su)))
        }
        Esultanza.Extra.MISTER -> {
            val m = Offset(x + u * 0.45f, y)
            drawRect(Color(0xFF263238), Offset(m.x - u * 0.22f, m.y - u * 0.85f), Size(u * 0.44f, u * 0.85f))
            linea(Offset(m.x, m.y - u * 0.8f), Offset(m.x, m.y - u * 0.4f), Color(0xFFD32F2F), u * 0.07f)
            drawCircle(Color(0xFFF1C9A0), u * 0.2f, Offset(m.x, m.y - u * 1.03f))
            drawCircle(Color(0xFF9E9E9E), u * 0.12f, Offset(m.x, m.y - u * 1.18f))
            linea(Offset(m.x - u * 0.15f, m.y - u * 0.65f), Offset(x - u * 0.2f, y - u * 0.9f), Color(0xFF263238), u * 0.13f)
        }
        Esultanza.Extra.RETRO -> for (k in 0 until 14) {   // coriandoli quadrati a scatti
            val passo = (t * 6f).toInt()
            val cx = x + u * (((k * 37 + passo * 5) % 40) / 10f - 2f)
            val cy = y - u * (2.4f - ((k * 11 + passo * 3) % 22) / 10f)
            drawRect(listOf(Color.Yellow, Color.Cyan, Color.Magenta, Color.White)[k % 4], Offset(cx, cy), Size(u * 0.12f, u * 0.12f))
        }
        else -> {}
    }
}

/** Scritta grande dell'esultanza in alto sul campo, che pulsa. */
internal fun DrawScope.scrittaEsultanza(testo: String, t: Float, retro: Boolean) {
    if (testo.isEmpty()) return
    val paint = android.graphics.Paint().apply {
        isAntiAlias = !retro; textAlign = android.graphics.Paint.Align.CENTER
        typeface = android.graphics.Typeface.create(if (retro) android.graphics.Typeface.MONOSPACE else android.graphics.Typeface.DEFAULT,
            android.graphics.Typeface.BOLD)
        textSize = minOf(size.width, size.height * 1.15f) * 0.055f * (1f + 0.08f * sin(t * 10f))
    }
    // Lavoro 99: più piccola e in basso, sopra il radar, per non coprire chi esulta
    val x = size.width / 2; val y = size.height * 0.80f
    paint.style = android.graphics.Paint.Style.STROKE; paint.strokeWidth = paint.textSize * 0.16f; paint.color = android.graphics.Color.BLACK
    drawContext.canvas.nativeCanvas.drawText(testo, x, y, paint)
    paint.style = android.graphics.Paint.Style.FILL; paint.color = android.graphics.Color.rgb(255, 226, 61)
    drawContext.canvas.nativeCanvas.drawText(testo, x, y, paint)
}
