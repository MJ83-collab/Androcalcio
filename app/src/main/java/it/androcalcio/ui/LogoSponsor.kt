package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import it.androcalcio.engine.SponsorCane

private val PALETTE_LOGHI = listOf(
    Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFF43A047), Color(0xFFFB8C00), Color(0xFF8E24AA),
    Color(0xFF00897B), Color(0xFFFDD835), Color(0xFF6D4C41), Color(0xFF3949AB), Color(0xFFD81B60)
)

private val PennaLoghi = android.graphics.Paint().apply {
    isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
    color = android.graphics.Color.WHITE; typeface = android.graphics.Typeface.DEFAULT_BOLD
}

/** Iniziali (al massimo due) del nome di uno sponsor o marchio. */
internal fun inizialiLogo(nome: String): String =
    nome.split(' ').filter { it.isNotBlank() && it[0].isLetter() }.take(2).joinToString("") { it.take(1).uppercase() }

/**
 * Disegna il logo inventato di [nome] in un quadrato di lato [lato] con l'angolo in alto a sinistra in ([x], [y]).
 * Forma, colori e iniziali dipendono solo dal nome: lo stesso sponsor ha sempre lo stesso logo,
 * in contratti, cartelloni 2D e 3D, pianta dello stadio e maglie.
 */
internal fun DrawScope.disegnaLogo(nome: String, x: Float, y: Float, lato: Float) {
    if (lato < 1f) return
    val h = nome.hashCode()
    val c1 = PALETTE_LOGHI[Math.floorMod(h, PALETTE_LOGHI.size)]
    val c2 = PALETTE_LOGHI[Math.floorMod(h / 7 + 3, PALETTE_LOGHI.size)].let { if (it == c1) Color.White else it }
    val forma = Math.floorMod(h / 13, 4)
    val w = lato
    translate(x, y) {
        when (forma) {
            0 -> { val m = Offset(w / 2, w / 2); drawCircle(c1, w / 2, m); drawCircle(c2, w / 2, m, style = Stroke(w * 0.08f)) }   // centro dato: senza, il cerchio finiva a metà schermo
            1 -> { drawRect(c1, Offset.Zero, androidx.compose.ui.geometry.Size(w, w)); drawRect(c2, Offset.Zero, androidx.compose.ui.geometry.Size(w, w), style = Stroke(w * 0.08f)) }
            2 -> { val p = Path().apply { moveTo(w * 0.1f, 0f); lineTo(w * 0.9f, 0f); lineTo(w * 0.9f, w * 0.55f); lineTo(w / 2, w); lineTo(w * 0.1f, w * 0.55f); close() }
                drawPath(p, c1); drawPath(p, c2, style = Stroke(w * 0.07f)) }
            else -> { val p = Path().apply { moveTo(w / 2, 0f); lineTo(w, w / 2); lineTo(w / 2, w); lineTo(0f, w / 2); close() }
                drawPath(p, c1); drawPath(p, c2, style = Stroke(w * 0.07f)) }
        }
        if (SponsorCane.di(nome) == null) drawLine(c2, Offset(w * 0.2f, w * 0.78f), Offset(w * 0.8f, w * 0.78f), w * 0.05f)
        if (SponsorCane.di(nome) != null) { zampa(w); return@translate }   // aziende per cani: un'impronta al posto delle iniziali
        val sigla = inizialiLogo(nome)
        if (sigla.isNotEmpty() && w >= 8f) {
            val penna = PennaLoghi.apply { textSize = w * 0.32f }
            drawContext.canvas.nativeCanvas.drawText(sigla, w / 2, w / 2 + penna.textSize * 0.35f, penna)
        }
    }
}

/** Impronta di zampa bianca al centro di un logo di lato [w]: cuscinetto e quattro dita. */
private fun DrawScope.zampa(w: Float) {
    val b = Color.White
    drawOval(b, Offset(w * 0.34f, w * 0.47f), androidx.compose.ui.geometry.Size(w * 0.32f, w * 0.25f))
    drawCircle(b, w * 0.062f, Offset(w * 0.29f, w * 0.44f)); drawCircle(b, w * 0.072f, Offset(w * 0.42f, w * 0.33f))
    drawCircle(b, w * 0.072f, Offset(w * 0.58f, w * 0.33f)); drawCircle(b, w * 0.062f, Offset(w * 0.71f, w * 0.44f))
}

/** Logo inventato di un marchio o sponsor (Marco: "loghi inventati"), sempre uguale per lo stesso nome. */
@Composable
fun LogoInventato(nome: String, lato: Dp) {
    Canvas(Modifier.size(lato)) { disegnaLogo(nome, 0f, 0f, size.width) }
}
