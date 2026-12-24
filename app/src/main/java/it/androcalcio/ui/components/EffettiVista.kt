package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Arbitri
import it.androcalcio.engine.EffettiSpeciali
import it.androcalcio.engine.Esultanza
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.ScenaTiro
import it.androcalcio.engine.Vento
import it.androcalcio.ui.EffettiScelti
import it.androcalcio.ui.Grafica
import kotlin.math.abs

/** Quello che la partita dice agli effetti speciali (il resto lo leggono dagli omini). [golSuoi] di chi esulta, [rigore] = gol su rigore. */
class SegnaliFx(val tiro: ScenaTiro.Tiro?, val fermo: String?, val meteo: Meteo.Tempo?, val vento: Vento.Stato, val golSuoi: Int = 1, val rigore: Boolean = false, val golDiCasa: Boolean = true, val cure: Pair<Float, Float>? = null)

/** Gli omini e la palla di questo fotogramma, come li guardano gli effetti (uguale nei due stili). */
internal fun scenaFx(f: SegnaliFx, omini: List<Omino3D>, stati: Map<Long, Animazioni.Stato>, bx: Float, by: Float, zPalla: Float, dt: Float, arbitro: Offset, gesto: Arbitri.Gesto,
                     festa: Triple<Esultanza.Tipo, Offset, Float>?, piazzato: Boolean, inMano: Boolean, colori: Pair<Color, Color>): EffettiSpeciali.Scena {
    fun c(k: Color) = ((k.red * 255f).toInt() shl 16) or ((k.green * 255f).toInt() shl 8) or (k.blue * 255f).toInt()
    val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
    val uomini = omini.filter { it.id > 0L }.map { o ->
        EffettiSpeciali.Uomo(o.id, o.x * L, o.y * W, o.casa, o.ruolo == "P", o.forza ?: stati[o.id]?.gesto ?: Animazioni.Gesto.NESSUNO,
            aTerra = o.mossa == "caduta" || (abs(o.pose.rot) in 80f..100f && o.pose.gesto == Esultanza.Gesto.NESSUNO))
    }
    return EffettiSpeciali.Scena(dt, bx * L, by * W, zPalla, uomini, f.tiro, f.fermo, gesto, arbitro.x * L to arbitro.y * W,
        festa?.let { (tipo, dove, t) -> EffettiSpeciali.Festa(dove.x * L, dove.y * W, t, f.golDiCasa, tipo.gesto == Esultanza.Gesto.GINOCCHIA || tipo.schema == Esultanza.Schema.SCIVOLATA, f.golSuoi, f.rigore) },
        f.meteo == Meteo.Tempo.PIOGGIA, f.meteo == Meteo.Tempo.NEVE, f.vento, piazzato, inMano, f.cure?.let { it.first * L to it.second * W }, c(colori.first) to c(colori.second), EffettiScelti.testoni, Grafica.livello)
}

/** Effetti sul campo retroHD: stesse particelle, a pixel. */
internal fun DrawScope.effettiVista(m: EffettiSpeciali.Memoria, s: EffettiSpeciali.Scena, posto: (Float, Float, Float) -> Offset, metro: (Float, Float) -> Float) {
    val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
    fun uno(x: Float, y: Float, z: Float, d: Float, tinta: Int, a: Float, forma: Int) {
        val u = metro(x / L, y / W); if (u < 1f) return
        val p = posto(x / L, y / W, z); val r = d * u
        if (p.x < -r * 3 || p.y < -r * 3 || p.x > size.width + r * 3 || p.y > size.height + r * 3) return
        val c = Color(0xFF000000L or tinta.toLong())
        when (forma) {
            EffettiSpeciali.LUCE -> { drawCircle(c.copy(alpha = 0.30f * a), r, p); drawCircle(c.copy(alpha = 0.85f * a), r * 0.55f, p); drawCircle(Color.White.copy(alpha = 0.75f * a), r * 0.24f, p) }
            EffettiSpeciali.FUMO -> { drawCircle(c.copy(alpha = 0.45f * a), r * 0.85f, p); drawCircle(c.copy(alpha = 0.35f * a), r * 0.5f, p) }
            EffettiSpeciali.QUADRO -> drawRect(c.copy(alpha = a), Offset(p.x - r / 2, p.y - r / 2), Size(r.coerceAtLeast(1.5f), r.coerceAtLeast(1.5f)))
            EffettiSpeciali.ANELLO_TERRA -> drawOval(c.copy(alpha = 0.8f * a), Offset(p.x - r, p.y - r * 0.4f), Size(2 * r, 0.8f * r), style = Stroke((0.10f * u).coerceAtLeast(1.5f)))
            EffettiSpeciali.ANELLO -> drawCircle(c.copy(alpha = 0.8f * a), r, p, style = Stroke((0.09f * u).coerceAtLeast(1.5f)))
            EffettiSpeciali.LINEA -> { val q = posto((x - m.versoX * d) / L, (y - m.versoY * d) / W, z); val q2 = posto((x + m.versoX * d) / L, (y + m.versoY * d) / W, z); drawLine(c.copy(alpha = 0.75f * a), q, q2, (0.09f * u).coerceAtLeast(1.5f)) }
            else -> simboloFx(EffettiSpeciali.SIMBOLI.getOrNull(forma - EffettiSpeciali.SIMBOLO) ?: return, p, r, a)
        }
    }
    for (q in m.vive) uno(q.x, q.y, q.z, q.misura, q.tinta, q.a, q.forma)
    for (f in EffettiSpeciali.figure(m, s)) uno(f[0], f[1], f[2], f[3], 0xFFFFFF, 1f, f[4].toInt())
}

/** Emoji o scritta da fumetto, centrata in [p] e alta circa [r]. */
internal fun DrawScope.simboloFx(t: String, p: Offset, r: Float, a: Float) {
    val scritta = t.any { it in 'A'..'Z' }
    val pen = android.graphics.Paint().apply { isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; textSize = (if (scritta) r * 0.42f else r * 0.8f).coerceAtLeast(7f)
        typeface = android.graphics.Typeface.DEFAULT_BOLD; alpha = (a * 255f).toInt().coerceIn(0, 255) }
    val y = p.y + pen.textSize * 0.35f; val cv = drawContext.canvas.nativeCanvas
    if (scritta) {
        val al = (a * 255f).toInt().coerceIn(0, 255); val b = (pen.textSize * 0.09f).coerceAtLeast(1f)
        pen.color = android.graphics.Color.argb(al, 200, 20, 30); for ((dx, dy) in listOf(-b to 0f, b to 0f, 0f to -b, 0f to b, b to b)) cv.drawText(t, p.x + dx, y + dy, pen)
        pen.color = android.graphics.Color.argb(al, 255, 230, 32)
    }
    cv.drawText(t, p.x, y, pen)
}
