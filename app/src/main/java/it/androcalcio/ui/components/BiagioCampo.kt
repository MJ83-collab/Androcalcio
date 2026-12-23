package it.androcalcio.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import it.androcalcio.engine.Biagio
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Prospettiva
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt

/** Figure retroHD di Biagio: lette una volta, tenute in memoria (sono piccole). */
internal object BiagioFigure {
    class Pronta(val img: ImageBitmap, val ax: Int, val ay: Int, val ppm: Int)
    @Volatile var figure: Biagio.Figure? = null
        private set
    private val memoria = LinkedHashMap<String, Pronta>(64, 0.75f, true)

    @Synchronized fun carica(ctx: Context) {
        if (figure != null) return
        figure = runCatching { Biagio.Figure(ctx.assets.open("biagio.bin").use { it.readBytes() }) }.getOrNull()
    }

    fun prendi(mossa: String, elev: Float, k: Float, yaw: Float): Pronta? {
        val v = figure?.voce(mossa, elev) ?: return null
        val f = (k * v.n).toInt().coerceIn(0, v.n - 1); val d = Math.floorMod((yaw / (2 * PI.toFloat()) * v.dir).roundToInt(), v.dir)
        val chiave = "$mossa${v.elev}/$f/$d"
        return memoria.getOrPut(chiave) {
            if (memoria.size > 260) memoria.keys.firstOrNull()?.let { memoria.remove(it) }
            val a = figure!!.apri(v, (f + 0.5f) / v.n, yaw)
            Pronta(Bitmap.createBitmap(a.colori, a.w, a.h, Bitmap.Config.ARGB_8888).asImageBitmap(), a.ax, a.ay, v.ppm)
        }
    }
}

/** Biagio adesso, in coordinate del campo (0..1). */
internal class BiagioOra(val x: Float, val y: Float, val mossa: String, val k: Float, val versoX: Float, val pallina: Triple<Float, Float, Float>?, val quarto: QuartoOra?)
internal class QuartoOra(val x: Float, val y: Float, val gesto: it.androcalcio.engine.Animazioni.Gesto?, val t: Float)

/** Decide quando Biagio entra in scena: la prima volta dopo una ventina di secondi, poi ogni minuto o due. */
internal class BiagioRegia(seme: Long = System.nanoTime()) {
    private val rng = kotlin.random.Random(seme)
    private var ultimo = 0L
    private var attesa = 16f + rng.nextFloat() * 14f
    private var scena: Biagio.Scena? = null
    private var t = 0f; private var x0 = 0f; private var verso = 1; private var alto = true

    fun forza(s: Biagio.Scena, bx: Float, by: Float) { scena = s; t = 0f; prepara(bx, by) }

    private fun prepara(bx: Float, by: Float) {
        alto = by >= 0.45f
        if (scena == Biagio.Scena.PIPI) { verso = if (bx > 0.5f) 1 else -1; x0 = if (bx > 0.5f) Falso3D.LUNGHEZZA else 0f }
        else { verso = if (rng.nextBoolean()) 1 else -1; x0 = bx * Falso3D.LUNGHEZZA - verso * (if (scena == Biagio.Scena.PALLINA) 15f else 7f) }
    }

    fun aggiorna(ns: Long, bx: Float, by: Float): BiagioOra? {
        val dt = if (ultimo == 0L) 0f else ((ns - ultimo) / 1e9f).coerceIn(0f, 0.1f); ultimo = ns
        if (scena == null) { attesa -= dt; if (attesa > 0f) return null; scena = Biagio.scena(bx, rng); t = 0f; prepara(bx, by) } else t += dt
        val a = Biagio.attimo(scena!!, t) ?: run { scena = null; attesa = 55f + rng.nextFloat() * 60f; return null }
        val pipi = scena == Biagio.Scena.PIPI
        fun px(m: Float) = (x0 + verso * m) / Falso3D.LUNGHEZZA
        fun py(m: Float): Float { val f = (if (pipi) m else m + 1.0f) / Falso3D.LARGHEZZA; return if (alto) 1f + f else -f }
        return BiagioOra(px(a.x), py(a.y), a.mossa, a.k, (a.verso * verso).toFloat(), a.pallina?.let { Triple(px(it.first), py(it.second), it.third) },
            a.quarto?.let { QuartoOra(px(it.x), py(it.y), it.gesto, it.t) })
    }
}

/** Disegna Biagio (e la pallina da tennis) nel campo 3D. */
internal fun DrawScope.biagioInCampo(b: BiagioOra, cam: Prospettiva) {
    val wx = (b.x - 0.5f) * Falso3D.LUNGHEZZA; val wy = (b.y - 0.5f) * Falso3D.LARGHEZZA
    val m = cam.metri(wx, wy, 0f)
    if (m.pxMetro < 1f || m.x < -200f || m.x > size.width + 200f) return
    val avanti = b.versoX * cam.avantiX; val destra = b.versoX * cam.avantiY + cam.taglio * avanti
    val yaw = if (b.versoX == 0f) 0.25f else atan2(destra, -avanti)
    val pr = BiagioFigure.prendi(b.mossa, cam.inclinazione, b.k, yaw) ?: return
    val u = m.pxMetro
    drawOval(Color(0xFF173A12).copy(alpha = 0.45f), Offset(m.x - 0.42f * u, m.y - 0.14f * u), Size(0.84f * u, 0.28f * u))
    if (b.mossa == "pipi" && b.k > 0.1f) {   // lo zampillo, dalla parte della bandierina
        val r = (0.05f * u).coerceAtLeast(1f)
        for (i in 0..5) { val q = i / 5f; drawCircle(Color(0xFFFFE45C).copy(alpha = 0.9f), r, Offset(m.x + (0.10f + 0.28f * q) * u, m.y - (0.30f - 0.30f * q * q) * u)) }
    }
    figura(pr, m.x, m.y, u / pr.ppm * 1.5f)   // più grande del vero: deve farsi notare
    b.pallina?.let { p ->
        val q = cam.metri((p.first - 0.5f) * Falso3D.LUNGHEZZA, (p.second - 0.5f) * Falso3D.LARGHEZZA, 0f)
        val r = (0.09f * q.pxMetro).coerceAtLeast(2f)
        drawOval(Color.Black.copy(alpha = 0.3f), Offset(q.x - r, q.y - r * 0.4f), Size(r * 2f, r * 0.8f))
        drawCircle(Color(0xFF3A4A08), r * 1.25f, Offset(q.x, q.y - p.third * q.pxMetro)); drawCircle(Color(0xFFD8F03C), r, Offset(q.x, q.y - p.third * q.pxMetro))
    }
}

private fun DrawScope.figura(pr: BiagioFigure.Pronta, x: Float, y: Float, k: Float) =
    drawImage(pr.img, dstOffset = IntOffset((x - pr.ax * k).roundToInt(), (y - pr.ay * k).roundToInt()),
        dstSize = IntSize(max(1, (pr.img.width * k).roundToInt()), max(1, (pr.img.height * k).roundToInt())),
        filterQuality = if (k >= 1.2f) FilterQuality.None else FilterQuality.Low)

/** Biagio nella schermata del titolo, davanti ai due giocatori: attraversa di corsa dietro la pallina, torna e si siede. */
internal object BiagioTitolo {
    fun DrawScope.biagioNelTitolo(t: Float, u: Float, y: Float) {
        if (t < 0.6f) return
        val w = size.width; val s = t - 0.6f; val corsa = 1.9f; val ritorno = 1.5f
        val sosta = w * 0.80f
        val k = u * 3.4f / (0.60f * 92f)   // alto poco più della vita dei giocatori
        val giro = 90f * PI.toFloat() / 180f
        val (x, pr) = when {
            s < corsa -> { val x = -w * 0.15f + w * 1.35f * (s / corsa)
                val bx = x + u * 4.2f; val by = y - u * (0.3f + 1.6f * kotlin.math.abs(kotlin.math.sin(s * 7f)))
                drawCircle(Color(0xFF3A4A08), u * 0.34f, Offset(bx, by)); drawCircle(Color(0xFFD8F03C), u * 0.27f, Offset(bx, by))
                x to BiagioFigure.prendi("galoppa", 10f, (s * 2.5f) % 1f, giro) }
            s < corsa + ritorno -> { val q = (s - corsa) / ritorno; (w * 1.2f + (sosta - w * 1.2f) * q) to BiagioFigure.prendi("trotta", 10f, (s * 2f) % 1f, -giro) }
            else -> sosta to BiagioFigure.prendi("seduto", 10f, ((s - corsa - ritorno) * 0.4f) % 1f, -0.3f)
        }
        drawOval(Color(0x66203A12), Offset(x - u * 1.9f, y - u * 0.35f), Size(u * 3.8f, u * 0.8f))
        if (pr != null) figura(pr, x, y, k)
    }
}
