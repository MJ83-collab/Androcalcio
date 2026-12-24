package it.androcalcio.ui.components

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.FigureHD
import it.androcalcio.engine.Maglie
import it.androcalcio.engine.Prospettiva
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Figure dei giocatori nuovi (23/12): lette una volta sola, colorate quando servono e tenute in memoria finché c'è posto. */
internal object FigureVista {
    class Pronta(val img: ImageBitmap, val ax: Float, val ay: Float, val scala: Float, val peso: Int)
    private data class Chiave(val voce: FigureHD.Voce, val f: Int, val d: Int, val taglio: Int, val tinta: FigureHD.Tinta, val meta: Boolean)

    @Volatile var figure: FigureHD? = null
        private set
    private const val MASSIMO = 40_000_000          // byte di figure colorate
    private const val TEMPO_NS = 5_000_000L         // tempo massimo per le figure nuove in un fotogramma
    private val memoria = LinkedHashMap<Chiave, Pronta>(512, 0.75f, true)
    private val vestiti = HashMap<FigureHD.Tinta, FigureHD.Vestito>()
    private var peso = 0
    private var finestra = 0L
    private var speso = 0L

    /** Da chiamare fuori dal filo dello schermo. Se il file manca o è rovinato restano i giocatori di prima. */
    @Synchronized fun carica(ctx: Context) {
        if (figure != null) return
        figure = runCatching { FigureHD(ctx.assets.open("giocatori.bin").use { it.readBytes() }) }.getOrNull()
    }

    /** null = in questo fotogramma si è già lavorato abbastanza: chi chiama usa la figura di prima. */
    fun prendi(fig: FigureHD, voce: FigureHD.Voce, f: Int, d: Int, taglio: Int, tinta: FigureHD.Tinta, meta: Boolean, subito: Boolean): Pronta? {
        val k = Chiave(voce, f, d, taglio, tinta, meta)
        memoria[k]?.let { return it }
        val ora = System.nanoTime()
        if (ora - finestra > 8_000_000L) { finestra = ora; speso = 0L }
        if (speso > TEMPO_NS && !subito) return null
        if (vestiti.size > 120) vestiti.clear()
        val vest = vestiti.getOrPut(tinta) { FigureHD.Vestito(tinta) }
        val a = fig.apri(voce, f, d, taglio)
        var c = FigureHD.colora(a, vest); var w = a.w; var h = a.h
        if (meta) { c = FigureHD.meta(c, w, h); w = (w + 1) / 2; h = (h + 1) / 2 }
        val s = if (meta) 0.5f else 1f
        val p = Pronta(Bitmap.createBitmap(c, w, h, Bitmap.Config.ARGB_8888).asImageBitmap(), a.ax * s, a.ay * s, voce.ppm * s, w * h * 4)
        memoria[k] = p; peso += p.peso
        val i = memoria.entries.iterator()
        while (peso > MASSIMO && i.hasNext()) { val e = i.next(); if (e.value === p) break; peso -= e.value.peso; i.remove() }
        speso += System.nanoTime() - ora
        return p
    }
}

private fun rgb(c: Color) = ((c.red * 255f).roundToInt() shl 16) or ((c.green * 255f).roundToInt() shl 8) or (c.blue * 255f).roundToInt()

/** Colori della figura dai dati dell'omino. */
private fun tintaDi(o: Omino3D): FigureHD.Tinta {
    val c1 = rgb(vivo(o.maglia)); val k = o.kit; val pelato = o.aspetto?.taglio == 3
    val c2 = if (k != null) rgb(vivo(Color(k.c2))) else c1
    val c3 = if (k != null) rgb(vivo(Color(k.c3))) else rgb(o.numero)
    return FigureHD.Tinta(
        pelle = rgb(o.pelle), capelli = rgb(if (pelato) o.pelle else o.capelli), barba = if ((o.aspetto?.barba ?: 0) > 0) rgb(o.barba) else -1,
        c1 = c1, c2 = c2, c3 = c3, stile = k?.stile ?: Maglie.Stile.TINTA,
        manica = if (k != null && (k.stile == Maglie.Stile.MANICHE || k.stile == Maglie.Stile.SPALLE)) c2 else c1,
        calzoncini = rgb(vivo(o.calzoncini)), scarpe = rgb(o.scarpe), guanti = rgb(vivo(o.guanti)), portiere = o.ruolo == "P",
        num = o.num, colNum = rgb(o.numero), sporco = (o.sporco.coerceIn(0f, 1f) * 3f).roundToInt())
}

/**
 * Disegna il giocatore con le figure nuove. false = questo gesto (testa, tuffo, scivolata, panchina...) non c'è ancora
 * e lo disegna [atletaHD]. Con la grafica leggera (livello 0) restano i giocatori di prima.
 */
internal fun DrawScope.giocatoreNuovo(o: Omino3D, wx: Float, wy: Float, cam: Prospettiva, s: Animazioni.Stato?, sera: Boolean): Boolean {
    val fig = FigureVista.figure ?: return false
    if (o.corpo != 1f || o.testa != 1f) return false      // Modalità Testoni: li disegna atletaHD, che sa ingrandire la testa
    if (it.androcalcio.ui.Grafica.livello < 1 || o.seduto || o.id <= -1000L) return false
    val gesto = o.forza ?: s?.gesto ?: Animazioni.Gesto.NESSUNO
    val calcia = gesto == Animazioni.Gesto.CALCIO || gesto == Animazioni.Gesto.PASSAGGIO
    if (gesto != Animazioni.Gesto.NESSUNO && !calcia) return false
    val tc = if (calcia) FigureHD.puntoCalcio((if (o.forza != null) o.forzaT else s?.t ?: 0f).coerceIn(0f, 1f), o.forza != null) else 0f
    val vel = s?.vel ?: 0f; val tempo = s?.tempo ?: 0f
    val pronto = o.ruolo == "P" || s?.marca == true      // braccia larghe solo a due passi dalla palla (24/12)
    val mo = if (calcia) FigureHD.calcio(gesto == Animazioni.Gesto.CALCIO, tc) else FigureHD.mossa(o.pose, vel, (s?.fase ?: 0f) / (2f * PI.toFloat()), tempo, abs(o.id), pronto, o.braccia) ?: return false
    val voce = fig.voce(mo.nome, cam.inclinazione) ?: return false
    val m = cam.metri(wx, wy, 0f)
    if (m.pxMetro < 1f) return true

    // Direzione sullo schermo: 0 = viene verso chi guarda, 90° = verso destra
    val fx = cos(s?.ang ?: 0f); val fy = sin(s?.ang ?: 0f)
    val avanti = fx * cam.avantiX + fy * cam.avantiY
    val destra = fx * cam.avantiY - fy * cam.avantiX + cam.taglio * avanti
    val mira = if (mo.viso) ((abs(o.id) % 5) - 2) * 0.28f else atan2(destra, -avanti)
    val giro2 = 2f * PI.toFloat()
    fun corto(a: Float): Float { var d = a % giro2; if (d > PI) d -= giro2; if (d < -PI) d += giro2; return d }
    var ang = mira
    if (s != null) {   // quando comincia o finisce di esultare si gira in un attimo, non di scatto
        val dt = (tempo - s.tempoFigura).coerceIn(0f, 0.1f); s.tempoFigura = tempo
        if (!s.angFigura.isNaN()) { val d = corto(mira - s.angFigura); val passo = 11f * dt; ang = s.angFigura + if (abs(d) <= passo) d else if (d > 0) passo else -passo }
        s.angFigura = ang
    }
    val giri = corto(ang + mo.giro) / giro2 * voce.dir
    var d = Math.floorMod(giri.roundToInt(), voce.dir)
    val prima = s?.dirFigura ?: -1
    if (prima in 0 until voce.dir && mo.giro == 0f) {   // resta sulla direzione di prima finché non la supera bene: niente tremolii in curva
        var q = abs(giri - prima) % voce.dir; if (q > voce.dir / 2f) q = voce.dir - q
        if (q < 0.62f) d = prima
    }
    s?.dirFigura = d

    val meta = m.pxMetro < voce.ppm * 0.62f
    val ultima = s?.ultimaFigura as? FigureVista.Pronta
    val f = min(voce.n - 1, (mo.k * voce.n).toInt())
    val pr = FigureVista.prendi(fig, voce, f, d, FigureHD.taglio(o.aspetto?.taglio, abs(o.id)), tintaDi(o), meta, ultima == null) ?: ultima ?: return false
    s?.ultimaFigura = pr

    // Mano destra di questa figura: chi tiene la pallina la tiene davvero (engine/Mani)
    s?.let { q -> val h = it.androcalcio.engine.Mani.destra(mo.nome, (f + 0.5f) / voce.n); val o1 = q.mano ?: FloatArray(3).also { n -> q.mano = n }
        o1[0] = wx + fx * h[2] - fy * h[0]; o1[1] = wy + fy * h[2] + fx * h[0]; o1[2] = h[1] + mo.salto }
    ombraNuova(m.x, m.y, m.pxMetro, mo, wx, wy, cam, sera)
    if (gesto == Animazioni.Gesto.CALCIO && tc in 0.35f..0.9f) zolle(Offset(m.x, m.y), m.pxMetro, (tc - 0.35f) / 0.55f, o.id)
    val k = m.pxMetro / pr.scala * (if (voce.elev > 40) 1.10f else 1f)   // dall'alto un po' più grandi, come in ISS
    drawImage(pr.img, dstOffset = IntOffset((m.x - pr.ax * k).roundToInt(), (m.y - pr.ay * k - mo.salto * m.pxMetro).roundToInt()),
        dstSize = IntSize(max(1, (pr.img.width * k).roundToInt()), max(1, (pr.img.height * k).roundToInt())),
        filterQuality = if (k >= 1.2f) FilterQuality.None else FilterQuality.Low)
    return true
}

/** Ombra a terra come prima: macchia corta in diagonale; di sera quattro ombre leggere, una per torre faro. */
private fun DrawScope.ombraNuova(x: Float, y: Float, m: Float, mo: FigureHD.Companion.Mossa, wx: Float, wy: Float, cam: Prospettiva, sera: Boolean) {
    val a = 0.5f / (1f + mo.salto * 1.2f); val largo = if (mo.nome == "disteso") 1.7f else 0.95f
    val alto = largo * (0.12f + 0.30f * sin(cam.inclinazione * PI.toFloat() / 180f))
    drawOval(Color(0xFF173A12).copy(alpha = a), Offset(x - (largo / 2f - 0.19f) * m, y - alto * 0.5f * m), Size(largo * m, alto * m))
    if (sera) for (i in 0 until 4) {
        val dx = if (i % 2 == 0) -1.15f else 1.15f; val dy = if (i < 2) -0.95f else 0.95f
        val p = cam.metri(wx + dx * (1f + mo.salto), wy + dy * (1f + mo.salto), 0f)
        drawLine(Color(0xFF06140A).copy(alpha = 0.17f), Offset(x, y), Offset(p.x, p.y), 0.30f * m, StrokeCap.Round)
    }
}
