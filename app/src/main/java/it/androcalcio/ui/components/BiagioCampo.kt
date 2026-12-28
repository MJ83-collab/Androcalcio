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
import it.androcalcio.engine.BiagioScenette
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Prospettiva
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.max
import kotlin.math.roundToInt

/** Figure retroHD di Biagio: lette una volta, tenute in memoria (sono piccole). */
internal object BiagioFigure {
    class Pronta(val img: ImageBitmap, val ax: Int, val ay: Int, val ppm: Int)
    @Volatile private var con: Biagio.Figure? = null
    @Volatile private var senza: Biagio.Figure? = null
    /** Con o senza cappellino: lo decide ui/Cappellino. */
    @Volatile var cappellino = true
    val figure: Biagio.Figure? get() = if (cappellino) con else senza ?: con
    private val memoria = LinkedHashMap<String, Pronta>(64, 0.75f, true)

    @Synchronized fun carica(ctx: Context) {
        fun leggi(nome: String) = runCatching { Biagio.Figure(ctx.assets.open(nome).use { it.readBytes() }) }.getOrNull()
        if (con == null) con = leggi("biagio.bin")
        if (senza == null) senza = leggi("biagio_b.bin")
    }

    fun prendi(mossa: String, elev: Float, k: Float, yaw: Float): Pronta? {
        val fig = figure ?: return null; val v = fig.voce(mossa, elev) ?: return null
        val f = (k * v.n).toInt().coerceIn(0, v.n - 1); val d = Math.floorMod((yaw / (2 * PI.toFloat()) * v.dir).roundToInt(), v.dir)
        val chiave = "${if (fig === con) "" else "b"}$mossa${v.elev}/$f/$d"
        return memoria.getOrPut(chiave) {
            if (memoria.size > 260) memoria.keys.firstOrNull()?.let { memoria.remove(it) }
            val a = fig.apri(v, (f + 0.5f) / v.n, yaw)
            Pronta(Bitmap.createBitmap(a.colori, a.w, a.h, Bitmap.Config.ARGB_8888).asImageBitmap(), a.ax, a.ay, v.ppm)
        }
    }
}

/** Biagio adesso, in coordinate del campo (0..1). */
/** Una cosa della scenetta; [mano] = indice dell'uomo che la tiene, -1 nessuno. */
internal class CosaOra(val first: BiagioScenette.Cosa, val second: Triple<Float, Float, Float>, val mano: Int, val bocca: Boolean = false, val palleggio: Boolean = false)
internal class BiagioOra(val x: Float, val y: Float, val mossa: String, val k: Float, val versoX: Float, val pallina: Triple<Float, Float, Float>?, val quarto: QuartoOra?,
    val uomini: List<UomoOra> = emptyList(), val corda: List<Triple<Float, Float, Float>> = emptyList(), val oggetti: List<CosaOra> = emptyList(), val battuta: String? = null, val parla: Triple<Float, Float, Float>? = null)
internal class UomoOra(val x: Float, val y: Float, val gesto: it.androcalcio.engine.Animazioni.Gesto?, val t: Float, val cappello: Boolean, val veste: BiagioScenette.Veste)
internal class QuartoOra(val x: Float, val y: Float, val gesto: it.androcalcio.engine.Animazioni.Gesto?, val t: Float)

/** Decide quando Biagio entra in scena: la prima volta dopo una ventina di secondi, poi ogni minuto o due. */
internal class BiagioRegia(seme: Long = System.nanoTime()) {
    private val rng = kotlin.random.Random(seme)
    private var ultimo = 0L
    private var attesa = 16f + rng.nextFloat() * 14f
    private var scena: Biagio.Scena? = null
    private val viste = HashSet<Biagio.Scena>()
    private var t = 0f; private var x0 = 0f; private var verso = 1; private var alto = true

    fun forza(s: Biagio.Scena, bx: Float, by: Float) { scena = s; t = 0f; prepara(bx, by) }

    private fun prepara(bx: Float, by: Float) {
        alto = by >= 0.45f
        if (scena == Biagio.Scena.PIPI) { verso = if (bx > 0.5f) 1 else -1; x0 = if (bx > 0.5f) Falso3D.LUNGHEZZA else 0f }
        else { verso = if (rng.nextBoolean()) 1 else -1; x0 = bx * Falso3D.LUNGHEZZA - verso * (if (scena == Biagio.Scena.PALLINA) 15f else 7f) }
    }

    fun aggiorna(ns: Long, bx: Float, by: Float): BiagioOra? {
        val dt = if (ultimo == 0L) 0f else ((ns - ultimo) / 1e9f).coerceIn(0f, 0.1f); ultimo = ns
        if (scena == null) { attesa -= dt; if (attesa > 0f) return null; scena = Biagio.scena(bx, rng, viste).also { if (viste.size >= Biagio.Scena.values().size - 2) viste.clear(); viste += it }; t = 0f; prepara(bx, by) } else t += dt
        val sk = BiagioScenette.attimo(scena!!, t)
        val a = Biagio.attimo(scena!!, t) ?: run { scena = null; attesa = 55f + rng.nextFloat() * 60f; return null }
        val pipi = scena == Biagio.Scena.PIPI
        fun px(m: Float) = (x0 + verso * m) / Falso3D.LUNGHEZZA
        fun py(m: Float): Float { val f = (if (pipi) m else m + 1.0f) / Falso3D.LARGHEZZA; return if (alto) 1f + f else -f }
        return BiagioOra(px(a.x), py(a.y), a.mossa, a.k, (a.verso * verso).toFloat(), a.pallina?.let { Triple(px(it.first), py(it.second), it.third) },
            a.quarto?.let { QuartoOra(px(it.x), py(it.y), it.gesto, it.t) },
            sk?.uomini?.map { UomoOra(px(it.x), py(it.y), it.gesto, it.t, it.cappello, it.veste) } ?: emptyList(), sk?.let { q -> BiagioScenette.corda(q, t).map { Triple(px(it.first), py(it.second), it.third) } } ?: emptyList(),
            sk?.oggetti?.map { CosaOra(it.cosa, Triple(px(it.x), py(it.y), it.z), it.mano, it.bocca, it.palleggio) } ?: emptyList(), sk?.battuta?.let { frase -> if (it.androcalcio.ui.Lingua.inglese) it.androcalcio.ui.Traduzioni.en(frase) else frase },
            sk?.let { q -> when { q.parla == 1 && q.uomini.isNotEmpty() -> Triple(px(q.uomini[0].x), py(q.uomini[0].y), 1.9f)
                q.parla == 2 -> q.oggetti.firstOrNull()?.let { o -> Triple(px(o.x), py(o.y), o.z + 0.3f) }; else -> null } })
    }
}

/** Gli addetti alla sicurezza: pettorina gialla, pantaloni scuri. */
internal fun BiagioOra.addetti(): List<Omino3D> = uomini.mapIndexed { i, u ->
    val (m, n, c) = when (u.veste) {      // maglia, numero, calzoncini
        BiagioScenette.Veste.SICUREZZA -> Triple(Color(0xFFE6F01E), Color(0xFF1A1D26), Color(0xFF20242E)); BiagioScenette.Veste.QUARTO_UOMO -> Triple(Color(0xFF1A1D26), Color(0xFFE8E8E8), Color(0xFF14161C))
        BiagioScenette.Veste.MISTER -> Triple(Color(0xFF1C3E8C), Color(0xFFD8202A), Color(0xFF1C3E8C)); BiagioScenette.Veste.RACCATTAPALLE -> Triple(Color(0xFFFF8A1E), Color.White, Color(0xFF2050A0)); BiagioScenette.Veste.FOTOGRAFO -> Triple(Color(0xFF6A7078), Color.White, Color(0xFF3A3024)) }
    val mister = u.veste == BiagioScenette.Veste.MISTER
    Omino3D(u.x, u.y, m, n, c, if (i == 0) Color(0xFFE8B98F) else Color(0xFF9A6240), if (mister) Color(0xFF8A8A8E) else if (i == 0) Color(0xFF3A2A1A) else Color(0xFF15100C),
        casa = false, id = -891L - i, scarpe = Color(0xFF15161A), forza = u.gesto, forzaT = u.t) }

private val ARANCIO = Color(0xFFFF7A12)
private val ARANCIO_SCURO = Color(0xFF8A3400)

/** Guinzaglio, cappellini, panino e fumetto: sopra i giocatori, così non spariscono dietro le gambe. */
internal fun DrawScope.biagioSopra(b: BiagioOra, cam: Prospettiva, mano: (Int) -> FloatArray? = { null }) {
    fun p(q: Triple<Float, Float, Float>): Offset { val m = cam.metri((q.first - 0.5f) * Falso3D.LUNGHEZZA, (q.second - 0.5f) * Falso3D.LARGHEZZA, 0f); return Offset(m.x, m.y - q.third * 1.25f * m.pxMetro) }
    val u = cam.metri((b.x - 0.5f) * Falso3D.LUNGHEZZA, (b.y - 0.5f) * Falso3D.LARGHEZZA, 0f).pxMetro
    if (u < 1f) return
    if (b.corda.size > 1) {
        val w = (0.075f * u).coerceAtLeast(2f)
        for (i in 1 until b.corda.size) drawLine(ARANCIO_SCURO, p(b.corda[i - 1]), p(b.corda[i]), w * 1.9f)
        for (i in 1 until b.corda.size) drawLine(ARANCIO, p(b.corda[i - 1]), p(b.corda[i]), w)
    }
    for (ob in b.oggetti) {
        val cosa = ob.first
        // In mano a qualcuno: la cosa sta nella mano disegnata in questo fotogramma e si muove col braccio
        val h = (if (ob.mano >= 0) mano(ob.mano) else null)?.let { m -> if (ob.palleggio) floatArrayOf(m[0], m[1], 0.05f + (m[2] - 0.05f) * ob.second.third) else m }   // palleggio: fra la mano e l'erba
        val dove = if (h == null) (if (ob.palleggio) ob.second.copy(third = 0.06f + 0.8f * ob.second.third) else ob.second) else Triple(0.5f + h[0] / Falso3D.LUNGHEZZA, 0.5f + h[1] / Falso3D.LARGHEZZA, h[2])
        val o = if (h == null) p(dove) else cam.metri(h[0], h[1], h[2] - 0.05f).let { m -> Offset(m.x, m.y) }; val r = 0.17f * u
        if (cosa == BiagioScenette.Cosa.PALLINA || cosa == BiagioScenette.Cosa.LIMONE) {
            val q = (if (h != null) (0.085f * u).coerceAtLeast(2.4f) else (0.115f * u).coerceAtLeast(3f)); val lim = cosa == BiagioScenette.Cosa.LIMONE
            drawOval(Color(0x55000000), cam.metri((dove.first - 0.5f) * Falso3D.LUNGHEZZA, (dove.second - 0.5f) * Falso3D.LARGHEZZA, 0f).let { m -> Offset(m.x - q, m.y - q * 0.3f) }, Size(q * 2f, q * 0.6f))
            drawOval(Color(0xFF3E4A08), Offset(o.x - q * 1.22f, o.y - q * 1.22f), Size(q * 2.44f, q * 2.44f)); drawOval(if (lim) Color(0xFFFFE030) else Color(0xFFD8F020), Offset(o.x - q * (if (lim) 1.15f else 1f), o.y - q * (if (lim) 0.85f else 1f)), Size(q * (if (lim) 2.3f else 2f), q * (if (lim) 1.7f else 2f)))
            if (!lim) drawLine(Color.White, Offset(o.x - q * 0.7f, o.y - q * 0.5f), Offset(o.x + q * 0.7f, o.y + q * 0.25f), q * 0.28f)
        } else if (cosa == BiagioScenette.Cosa.CAPPELLO) {
            drawOval(Color(0xFF10131A), Offset(o.x - r * 1.9f, o.y - r * 0.35f), Size(r * 3.8f, r * 0.8f)); drawOval(Color(0xFF2A3350), Offset(o.x - r * 1.1f, o.y - r * 1.2f), Size(r * 2.2f, r * 1.7f))
        } else {
            drawOval(Color(0xFF6B3A10), Offset(o.x - r * 1.5f, o.y - r * 0.8f), Size(r * 3f, r * 1.6f)); drawOval(Color(0xFFE8A848), Offset(o.x - r * 1.35f, o.y - r * 0.7f), Size(r * 2.7f, r * 0.8f))
            drawRect(Color(0xFFE05A6A), Offset(o.x - r * 1.35f, o.y - r * 0.05f), Size(r * 2.7f, r * 0.3f))
        }
    }
    b.battuta?.let { fumetto(it, p(b.parla ?: Triple(b.x, b.y, 1.05f)), u) }
}

/** Fumetto a punti sopra la testa di Biagio; resta sempre dentro lo schermo. */
private fun DrawScope.fumetto(testo: String, punta: Offset, u: Float) {
    if (punta.x < 0f || punta.x > size.width) return
    val g = testo.map { PixelFont.glifo(it) }; val colonne = g.sumOf { it[0].length + 1 } - 1; val righe = g[0].size; val l0 = g[0][0].length
    val q = (u * 0.075f).coerceIn(2f, (size.width * 0.86f / colonne).coerceAtLeast(2f)); val w = colonne * q; val h = righe * q; val m = q * 3f
    val x = (punta.x - w / 2).coerceIn(m + q, (size.width - w - m - q).coerceAtLeast(m + q)); val y = (punta.y - h - m * 2.6f).coerceAtLeast(m + q)
    drawRect(Color(0xFF14161C), Offset(x - m - q, y - m - q), Size(w + 2 * m + 2 * q, h + 2 * m + 2 * q))
    drawRect(Color.White, Offset(x - m, y - m), Size(w + 2 * m, h + 2 * m))
    for (i in 0..3) drawRect(Color.White, Offset(punta.x - (3 - i) * q, y + h + m + i * q), Size((3 - i) * 2 * q + q, q))
    var cx = x
    testo.forEachIndexed { i, ch -> if (ch in "ÀÈÉÌÒÙ") { val ax = x + i * (l0 + 1) * q; val su = ch == 'É'; drawRect(Color(0xFF14161C), Offset(ax + (if (su) 3 else 1) * q, y - 2.6f * q), Size(q, q)); drawRect(Color(0xFF14161C), Offset(ax + 2 * q, y - 1.8f * q), Size(q, q)) } }
    for (l in g) { l.forEachIndexed { r, riga -> riga.forEachIndexed { c, ch -> if (ch != '.' && ch != ' ') drawRect(Color(0xFF14161C), Offset(cx + c * q, y + r * q), Size(q + 0.5f, q + 0.5f)) } }; cx += (l[0].length + 1) * q }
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
