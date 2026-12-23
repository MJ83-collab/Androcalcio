package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * 21/12: l'allenatore dell'intro (personaggio originale di Androcalcio, "il Mister"): capelli grigi ricci, baffoni neri,
 * pancia, tuta blu con le righe rosse e fischietto. Scena a bordo campo dopo il tiro:
 * gol → il marcatore gli corre incontro e lui esulta in modo comico (giacca roteata o scivolata in ginocchio, a caso);
 * errore → si strappa la giacca, la scaglia a terra e ci salta sopra.
 * [d] = secondi dall'inizio della scena, [maglia]/[calzoncini] = colori del marcatore.
 */
@Composable
fun ScenaAllenatore(d: Float, gol: Boolean, maglia: Color, calzoncini: Color, modifier: Modifier = Modifier.fillMaxSize()) {
    val scivolata = remember { Math.random() < 0.5 }
    val battuta = remember {
        if (gol) listOf("SÌÌÌÌ!", "CHE GOL!", "TE L'AVEVO DETTO!", "VIENI QUA!").random()
        else listOf("MA COSA FAI?!", "NOOO!", "MIA NONNA LA METTEVA!", "DA LÌ?!").random()
    }
    Canvas(modifier) {
        val w = size.width; val h = size.height
        // --- Sfondo: tribuna, panchina con il tettuccio, prato, linea laterale ---
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0D1B3A), Color(0xFF233A6B)), 0f, h * 0.45f), size = Size(w, h * 0.45f))
        for (r in 0 until 7) for (k in 0 until 30) {
            val salta = if (gol) abs(sin(d * 7f + k * 0.7f + r)) * h * 0.006f else 0f
            drawCircle(if ((r + k) % 4 == 0) maglia.copy(alpha = 0.8f) else Color(0xFF5C6B8A), w / 75f,
                Offset(k * w / 29f, h * 0.06f + r * h * 0.05f - salta))
        }
        drawRect(Color(0xFF2E7D32), Offset(0f, h * 0.45f), Size(w, h * 0.55f))
        for (i in 0 until 6) if (i % 2 == 0) drawRect(Color(0xFF388E3C), Offset(0f, h * (0.45f + i * 0.0917f)), Size(w, h * 0.0917f))
        drawLine(Color.White, Offset(0f, h * 0.62f), Offset(w, h * 0.62f), h * 0.008f)
        // panchina (tettuccio in plexiglass) a sinistra
        drawRect(Color(0x55B3E5FC), Offset(-w * 0.05f, h * 0.36f), Size(w * 0.42f, h * 0.2f))
        drawRect(Color(0xFF90A4AE), Offset(-w * 0.05f, h * 0.35f), Size(w * 0.42f, h * 0.02f))
        drawRect(Color(0xFF455A64), Offset(0f, h * 0.5f), Size(w * 0.34f, h * 0.04f))

        val u = h / 13f
        val piedi = h * 0.9f
        if (gol) {
            // il marcatore arriva di corsa da destra e salta col mister
            val arrivo = (d / 1.8f).coerceIn(0f, 1f)
            val px = w * (1.1f - 0.42f * (1f - (1f - arrivo) * (1f - arrivo)))
            val festa = d > 1.8f
            val salto = if (festa) abs(sin((d - 1.8f) * 6f)) * u * 0.9f else abs(sin(d * 12f)) * u * 0.25f
            giocatore(px + (if (scivolata && d > 2.2f) w * 0.12f * ((d - 2.2f) / 0.8f).coerceIn(0f, 1f) else 0f), piedi - salto, u, maglia, calzoncini,
                braccia = if (festa) -1f else 0.4f, corsa = if (!festa) d * 14f else 0f)
            val (mx, dy, scivola) = if (scivolata && d > 2.2f) {
                val k = ((d - 2.2f) / 0.9f).coerceIn(0f, 1f); val e = 1f - (1f - k) * (1f - k)
                Triple(w * (0.3f + 0.28f * e), 0f, true)
            } else Triple(w * 0.3f, abs(sin(d * 8f)) * u * (if (d > 1.5f) 1.1f else 0.6f), false)
            val senzaGiacca = !scivolata && d > 2.4f
            mister(mx, piedi - dy, u, d, giacca = !senzaGiacca, bocca = 1f,
                bracciaSu = true, ginocchio = scivola, giaccaRotante = if (senzaGiacca) (d - 2.4f) * 900f else null)
        } else {
            // errore: il tiratore con le mani nei capelli, il mister si strappa la giacca e la scaglia a terra
            giocatore(w * 0.78f, piedi, u, maglia, calzoncini, braccia = 2f, corsa = 0f)
            val strappo = ((d - 1.0f) / 0.6f).coerceIn(0f, 1f)
            val lancio = ((d - 1.6f) / 0.5f).coerceIn(0f, 1f)
            val pesta = d > 2.1f
            val gx = w * 0.3f
            if (lancio > 0f) {   // la giacca vola a terra davanti a lui
                val jx = gx + w * 0.16f * lancio; val jy = piedi - u * 6f + (u * 5.6f) * lancio - u * 2.5f * sin(3.14f * lancio)
                giaccaATerra(jx, jy, u, lancio)
            }
            val dy = if (pesta) abs(sin((d - 2.1f) * 9f)) * u * 0.8f else 0f
            mister(gx + (if (pesta) w * 0.12f else 0f), piedi - dy, u, d, giacca = strappo < 1f, bocca = 1f,
                bracciaSu = d < 1.0f, strappa = if (strappo in 0.01f..0.99f) strappo else null, pugni = d < 1.0f || pesta)
        }
        // nuvoletta con la battuta
        if (d > 0.5f) {
            val bx = w * 0.06f; val by = h * 0.1f; val bw = w * 0.6f; val bh = h * 0.11f
            drawRoundRect(Color.White, Offset(bx, by), Size(bw, bh), androidx.compose.ui.geometry.CornerRadius(bh / 2, bh / 2))
            drawRoundRect(Color.Black, Offset(bx, by), Size(bw, bh), androidx.compose.ui.geometry.CornerRadius(bh / 2, bh / 2), style = Stroke(4f))
            drawContext.canvas.nativeCanvas.drawText(battuta, bx + bw / 2, by + bh * 0.66f, android.graphics.Paint().apply {
                isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; textSize = bh * 0.48f
                typeface = android.graphics.Typeface.DEFAULT_BOLD; color = android.graphics.Color.rgb(200, 30, 30)
            })
        }
    }
}

private val Pelle = Color(0xFFE8B98F)
private val Tuta = Color(0xFF1A2F6B)
private val Riga = Color(0xFFD32F2F)

/** Il Mister. [strappa] 0..1 mentre si toglie la giacca; [giaccaRotante] angolo della giacca roteata sopra la testa. */
private fun DrawScope.mister(cx: Float, piedi: Float, u: Float, d: Float, giacca: Boolean, bocca: Float, bracciaSu: Boolean,
                             ginocchio: Boolean = false, strappa: Float? = null, pugni: Boolean = false, giaccaRotante: Float? = null) {
    // gambe (pantaloni della tuta con riga rossa) e scarpe
    val anca = if (ginocchio) piedi - 2.2f * u else piedi - 4.2f * u
    if (ginocchio) {
        drawLine(Tuta, Offset(cx - 0.8f * u, anca), Offset(cx - 2.6f * u, piedi - 0.3f * u), 1.3f * u)
        drawLine(Tuta, Offset(cx + 0.8f * u, anca), Offset(cx + 2.4f * u, piedi - 0.3f * u), 1.3f * u)
    } else for (s in listOf(-1f, 1f)) {
        val passo = if (bracciaSu) 0f else 0.3f * u * sin(d * 10f) * s
        drawLine(Tuta, Offset(cx + s * 0.8f * u, anca), Offset(cx + s * 1.0f * u + passo, piedi - 0.4f * u), 1.3f * u)
        drawLine(Riga, Offset(cx + s * 1.3f * u, anca + 0.3f * u), Offset(cx + s * 1.5f * u + passo, piedi - 0.5f * u), 0.2f * u)
        drawOval(Color(0xFF111111), Offset(cx + s * 1.0f * u + passo - 0.9f * u, piedi - 0.6f * u), Size(1.8f * u, 0.7f * u))
    }
    // pancia (camicia bianca) e giacca della tuta aperta sopra
    val spalla = anca - 4.6f * u
    drawOval(Color.White, Offset(cx - 2.2f * u, spalla + 0.4f * u), Size(4.4f * u, 4.6f * u))
    if (giacca) {
        val apre = (strappa ?: 0f)
        drawRect(Tuta, Offset(cx - 2.4f * u - apre * u, spalla), Size(1.6f * u, 4.2f * u))
        drawRect(Tuta, Offset(cx + 0.8f * u + apre * u, spalla), Size(1.6f * u, 4.2f * u))
        drawRect(Riga, Offset(cx - 1.0f * u - apre * u, spalla), Size(0.25f * u, 4.2f * u))
        drawRect(Riga, Offset(cx + 0.75f * u + apre * u, spalla), Size(0.25f * u, 4.2f * u))
    }
    // fischietto
    drawLine(Color(0xFF222222), Offset(cx - 0.6f * u, spalla - 0.2f * u), Offset(cx, spalla + 1.6f * u), 0.08f * u)
    drawLine(Color(0xFF222222), Offset(cx + 0.6f * u, spalla - 0.2f * u), Offset(cx, spalla + 1.6f * u), 0.08f * u)
    drawCircle(Color(0xFFB0BEC5), 0.3f * u, Offset(cx, spalla + 1.8f * u))
    // braccia
    val manica = if (giacca) Tuta else Color.White
    fun braccio(s: Float, mano: Offset) {
        drawLine(manica, Offset(cx + s * 1.9f * u, spalla + 0.4f * u), mano, 0.9f * u)
        if (giacca) drawLine(Riga, Offset(cx + s * 2.2f * u, spalla + 0.4f * u), mano, 0.18f * u)
        drawCircle(Pelle, (if (pugni) 0.55f else 0.45f) * u, mano)
    }
    when {
        giaccaRotante != null -> {
            braccio(-1f, Offset(cx - 2.8f * u, spalla + 2.6f * u))
            val mano = Offset(cx + 1.2f * u, spalla - 3.6f * u)
            braccio(1f, mano)
            rotate(giaccaRotante, mano) { drawRect(Tuta, Offset(mano.x, mano.y - 0.8f * u), Size(3.2f * u, 1.6f * u))
                drawRect(Riga, Offset(mano.x, mano.y - 0.1f * u), Size(3.2f * u, 0.2f * u)) }
        }
        strappa != null -> {   // tira la giacca via dalle spalle
            braccio(-1f, Offset(cx - (2.4f + 1.6f * strappa) * u, spalla + 0.5f * u - 2f * strappa * u))
            braccio(1f, Offset(cx + (2.4f + 1.6f * strappa) * u, spalla + 0.5f * u - 2f * strappa * u))
        }
        bracciaSu -> {
            val dondola = 0.4f * u * sin(d * 9f)
            braccio(-1f, Offset(cx - 3.2f * u, spalla - 2.4f * u + dondola))
            braccio(1f, Offset(cx + 3.2f * u, spalla - 2.4f * u - dondola))
        }
        else -> {   // pugni che si agitano verso il basso
            braccio(-1f, Offset(cx - 3.0f * u, spalla + 2.6f * u + 0.5f * u * sin(d * 14f)))
            braccio(1f, Offset(cx + 3.0f * u, spalla + 2.6f * u - 0.5f * u * sin(d * 14f)))
        }
    }
    // testa: faccia, capelli grigi ricci, sopracciglia, baffoni neri, bocca spalancata
    val tc = Offset(cx, spalla - 1.5f * u)
    val rossore = if (strappa != null || pugni) 0.25f else 0f
    drawCircle(Color(Pelle.red, Pelle.green * (1f - rossore), Pelle.blue * (1f - rossore)), 1.6f * u, tc)
    for (a in 0 until 11) {
        val ang = Math.toRadians(180.0 + a * 18.0)
        drawCircle(Color(0xFFB8B8B8), 0.55f * u, Offset(tc.x + (1.6f * u * cos(ang)).toFloat(), tc.y + (1.5f * u * sin(ang)).toFloat()))
    }
    drawCircle(Color(0xFFCFCFCF), 0.7f * u, Offset(tc.x, tc.y - 1.6f * u))
    drawLine(Color(0xFF222222), Offset(tc.x - 1.0f * u, tc.y - 0.7f * u), Offset(tc.x - 0.25f * u, tc.y - 0.45f * u), 0.25f * u)
    drawLine(Color(0xFF222222), Offset(tc.x + 1.0f * u, tc.y - 0.7f * u), Offset(tc.x + 0.25f * u, tc.y - 0.45f * u), 0.25f * u)
    drawCircle(Color(0xFF222222), 0.15f * u, Offset(tc.x - 0.6f * u, tc.y - 0.15f * u))
    drawCircle(Color(0xFF222222), 0.15f * u, Offset(tc.x + 0.6f * u, tc.y - 0.15f * u))
    drawCircle(Color(0xFFD9A07A), 0.3f * u, Offset(tc.x, tc.y + 0.2f * u))   // naso
    val apri = (0.35f + 0.35f * abs(sin(d * 10f))) * bocca
    drawOval(Color(0xFF5A0E0E), Offset(tc.x - 0.55f * u, tc.y + 0.75f * u), Size(1.1f * u, apri * u + 0.2f * u))
    drawOval(Color(0xFF1B1B1B), Offset(tc.x - 1.15f * u, tc.y + 0.45f * u), Size(2.3f * u, 0.55f * u))   // baffoni
}

/** Giacca a terra (si appiattisce mentre cade). */
private fun DrawScope.giaccaATerra(x: Float, y: Float, u: Float, k: Float) {
    val alt = u * (1.8f - 1.1f * k)
    rotate(25f * (1f - k), Offset(x, y)) {
        drawRect(Tuta, Offset(x - 1.8f * u, y - alt / 2), Size(3.6f * u, alt))
        drawRect(Riga, Offset(x - 1.8f * u, y - 0.1f * u), Size(3.6f * u, 0.2f * u))
    }
}

/** Il giocatore: [braccia] -1 alzate, 0..1 aperte in corsa, 2 mani nei capelli; [corsa] fase delle gambe. */
private fun DrawScope.giocatore(cx: Float, piedi: Float, u: Float, maglia: Color, calzoncini: Color, braccia: Float, corsa: Float) {
    val anca = piedi - 4f * u
    for (s in listOf(-1f, 1f)) {
        val passo = 0.9f * u * sin(corsa) * s
        drawLine(Pelle, Offset(cx + s * 0.6f * u, anca), Offset(cx + s * 0.6f * u + passo, piedi - 0.3f * u), 0.8f * u)
        drawOval(Color(0xFF111111), Offset(cx + s * 0.6f * u + passo - 0.6f * u, piedi - 0.5f * u), Size(1.2f * u, 0.5f * u))
    }
    drawRect(calzoncini, Offset(cx - 1.3f * u, anca - 1.2f * u), Size(2.6f * u, 1.5f * u))
    val spalla = anca - 4.4f * u
    drawRect(maglia, Offset(cx - 1.5f * u, spalla), Size(3f * u, 3.3f * u))
    fun braccio(s: Float, mano: Offset) { drawLine(maglia, Offset(cx + s * 1.4f * u, spalla + 0.3f * u), mano, 0.8f * u); drawCircle(Pelle, 0.4f * u, mano) }
    val tc = Offset(cx, spalla - 1.2f * u)
    when {
        braccia < 0f -> { braccio(-1f, Offset(cx - 2.6f * u, spalla - 2.6f * u)); braccio(1f, Offset(cx + 2.6f * u, spalla - 2.6f * u)) }
        braccia >= 2f -> { braccio(-1f, Offset(tc.x - 1.1f * u, tc.y - 0.6f * u)); braccio(1f, Offset(tc.x + 1.1f * u, tc.y - 0.6f * u)) }
        else -> { braccio(-1f, Offset(cx - 3f * u, spalla + 0.6f * u)); braccio(1f, Offset(cx + 3f * u, spalla + 0.6f * u)) }
    }
    drawCircle(Pelle, 1.2f * u, tc)
    drawRect(Color(0xFF3A2A1A), Offset(tc.x - 1.2f * u, tc.y - 1.3f * u), Size(2.4f * u, 0.7f * u))
    drawOval(Color(0xFF5A0E0E), Offset(tc.x - 0.4f * u, tc.y + 0.3f * u), Size(0.8f * u, 0.6f * u))
}
