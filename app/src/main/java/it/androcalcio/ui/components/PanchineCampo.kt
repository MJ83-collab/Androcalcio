package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Esultanza
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Panchina
import it.androcalcio.engine.Prospettiva
import kotlin.math.hypot

/** Fango addosso ai giocatori della partita in corso (22/12): resta anche passando a tutto schermo. */
internal object FangoPartita {
    private val quanto = HashMap<Long, Float>()
    fun azzera() = quanto.clear()
    fun sporca(id: Long, q: Float) { quanto[id] = ((quanto[id] ?: 0f) + q).coerceAtMost(1f) }
    fun di(id: Long): Float = quanto[id] ?: 0f
}

/** Ultimi secondi dell'azione, registrati dal campo, per rivedere il gol sul megaschermo durante l'esultanza (22/12). */
internal object RegistroAzione {
    class Istante(val ns: Long, val bx: Float, val by: Float, val q: Float, val x: FloatArray, val y: FloatArray, val casa: BooleanArray)
    private const val PASSO = 50_000_000L
    private const val MAX = 80                       // 4 secondi
    private val coda = ArrayDeque<Istante>()
    /** Secondi dall'inizio dell'esultanza; null = si gioca. */
    var festa: Float? = null; private set

    fun azzera() { coda.clear(); festa = null }

    fun passo(ns: Long, omini: List<Omino3D>, bx: Float, by: Float, q: Float, inFesta: Float?) {
        festa = inFesta
        if (inFesta != null) return                  // durante la festa si riguarda, non si registra
        val u = coda.lastOrNull()
        if (u != null && (ns < u.ns || ns - u.ns > 1_000_000_000L)) coda.clear()
        else if (u != null && ns - u.ns < PASSO) return
        val n = omini.size
        coda.addLast(Istante(ns, bx, by, q, FloatArray(n) { omini[it].x }, FloatArray(n) { omini[it].y }, BooleanArray(n) { omini[it].casa }))
        while (coda.size > MAX) coda.removeFirst()
    }

    /** Istante da mostrare al secondo [t] del replay, che ricomincia da capo; null = niente di registrato. */
    fun istante(t: Float): Istante? {
        if (coda.size < 12) return null
        val i = (t * 20f * 0.7f).toInt() % (coda.size + 10)   // rallentato, con mezzo secondo fermo alla fine
        return coda[i.coerceAtMost(coda.size - 1)]
    }
    fun ultimo(): Istante? = coda.lastOrNull()
}

private const val FUORI_CAMPO = 2.35f

/** Le due strutture: pedana, schienale e tettuccio trasparente. */
internal fun DrawScope.panchine(cam: Prospettiva) {
    val W = Falso3D.LARGHEZZA / 2
    fun p(x: Float, y: Float, z: Float) = cam.metri(x, y, z)
    fun riq(x0: Float, x1: Float, y0: Float, z0: Float, y1: Float, z1: Float, c: Color) {
        val a = p(x0, y0, z0); val b = p(x1, y0, z0); val d = p(x1, y1, z1); val e = p(x0, y1, z1)
        if (!a.davanti || !b.davanti || !d.davanti || !e.davanti) return
        if (maxOf(a.x, b.x) < 0f || minOf(a.x, b.x) > size.width) return
        drawPath(Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(d.x, d.y); lineTo(e.x, e.y); close() }, c)
    }
    for (casa in listOf(true, false)) {
        val c = Panchina.centro(casa); val x0 = c - 3.4f; val x1 = c + 3.4f; val y = W + FUORI_CAMPO
        riq(x0, x1, y + 0.55f, 0f, y + 0.55f, 1.9f, Color(0xFF6FA8C4))            // vetro dietro
        riq(x0, x1, y + 0.55f, 0f, y + 0.55f, 0.75f, Color(0xFF23407A))           // schienale
        riq(x0, x1, y - 0.25f, 0.42f, y + 0.4f, 0.42f, Color(0xFF8A5A30))         // seduta
        riq(x0 - 0.15f, x1 + 0.15f, y - 0.45f, 2.05f, y + 0.65f, 1.85f, Color(0x99BFE6F5))   // tettuccio
        for (x in listOf(x0, x1)) {
            val a = p(x, y + 0.55f, 0f); val b = p(x, y + 0.55f, 1.9f)
            if (a.davanti && b.davanti) drawLine(Color(0xFFE8ECF0), Offset(a.x, a.y), Offset(b.x, b.y), (a.pxMetro * 0.09f).coerceAtLeast(1f))
        }
    }
}

/** Allenatori e riserve come omini del campo: si muovono con le stesse animazioni dei giocatori. */
internal fun genteInPanchina(sp: SpettacoloVista, tifo: TifoVista, ora: Long, livello: Int): List<Omino3D> {
    val l = ArrayList<Omino3D>(12)
    val t = (ora / 1_000_000L % 3_600_000L) / 1000f
    val dalGol = sp.secondiDalGol(ora)
    fun x(m: Float) = 0.5f + m / Falso3D.LUNGHEZZA
    fun y(m: Float) = 1f + m / Falso3D.LARGHEZZA
    for (casa in listOf(true, false)) {
        val centro = Panchina.centro(casa); val suo = sp.golDiCasa == casa
        val sotto = if (casa) sp.golCasa < sp.golOspiti else sp.golOspiti < sp.golCasa
        val colori = if (casa) tifo.coloriCasa else tifo.coloriOspiti
        val id0 = if (casa) -1000L else -1020L
        // L'allenatore di casa è il Mister dell'intro: tuta blu, ricci grigi
        val umore = Panchina.umore(t, casa, dalGol, suo, sotto, sp.minuto)
        val tuta = if (casa) Color(0xFF2448B8) else Color(0xFF2B2B33)
        val gesto = when (umore) { Panchina.Umore.URLA, Panchina.Umore.DISPERATO, Panchina.Umore.SPRONA -> Animazioni.Gesto.PROTESTA; else -> null }
        l += Omino3D(x(centro + if (umore == Panchina.Umore.CAMMINA) Panchina.passo(t, casa) else Panchina.passo(((t / 4.5f).toInt() * 4.5f), casa)), y(1.0f),
            tuta, Color.White, tuta, Color(0xFFEFB58E), if (casa) Color(0xFFB4B6C0) else Color(0xFF3A2A1A), casa, id = id0,
            scarpe = Color.White, forza = gesto, forzaT = (t * 0.6f) % 1f, braccia = umore == Panchina.Umore.ESULTA,
            mossa = when (umore) { Panchina.Umore.URLA, Panchina.Umore.SPRONA -> "incita"; Panchina.Umore.DISPERATO -> "capelli"; Panchina.Umore.BRACCIA_CONSERTE -> "fianchi"; else -> null }, mossaK = (t * 0.7f) % 1f,
            pose = if (umore == Panchina.Umore.ESULTA) Esultanza.Pose(dy = Panchina.saltello(t, 0) * 1.4f) else Esultanza.Pose.FERMA)
        // Il vice (23/12 sera): dopo un gol subito si alza e batte le mani accanto all'allenatore
        if (Panchina.viceInPiedi(dalGol, suo)) l += Omino3D(x(centro + 2.6f), y(1.25f), tuta, Color.White, Color(0xFF1C2238), Color(0xFFC68B5E), Color(0xFF2A1F14), casa, id = id0 - 15,
            scarpe = Color.White, braccia = (t * 2f).toInt() % 3 != 0, mossa = "applauso", mossaK = (t * 0.9f) % 1f)
        if (livello >= 2) for (k in 0 until Panchina.SEDUTI) {
            val su = Panchina.inPiedi(k, dalGol, suo)
            l += Omino3D(x(centro - 2.6f + k * 1.3f), y(if (su) 1.7f else FUORI_CAMPO), colori.first, Color.White, Color(0xFF1C2238),
                listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B))[k % 3], listOf(Color(0xFF111111), Color(0xFF5A3A1A), Color(0xFFC9A04A))[(k + 1) % 3],
                casa, id = id0 - 1 - k, seduto = !su, braccia = su, pose = if (su) Esultanza.Pose(dy = Panchina.saltello(t, k)) else Esultanza.Pose.FERMA)
        }
    }
    return l
}

/** Replay del gol dentro il megaschermo (280×144): campo visto dall'alto vicino alla porta, giocatori e scia della palla. */
internal fun DrawScope.replaySchermo(tifo: TifoVista, t: Float): Boolean {
    val i = RegistroAzione.istante(t) ?: return false
    val fine = RegistroAzione.ultimo() ?: return false
    val destra = fine.bx >= 0.5f
    val x0 = if (destra) 0.62f else -0.02f; val largo = 0.40f
    fun px(x: Float) = (x - x0) / largo * 280f
    fun py(y: Float) = (1f - (y - 0.5f) / 0.62f - 0.5f) * 144f
    for (k in 0 until 8) drawRect(if (k % 2 == 0) Color(0xFF3E9A34) else Color(0xFF348A2C), Offset(k * 35f, 0f), androidx.compose.ui.geometry.Size(35.5f, 144f))
    val porta = if (destra) 1f else 0f; val area = if (destra) 1f - 0.157f else 0.157f
    val b = Color.White.copy(alpha = 0.8f)
    drawLine(b, Offset(px(porta), 0f), Offset(px(porta), 144f), 2.5f)
    drawLine(b, Offset(px(area), py(0.2f)), Offset(px(area), py(0.8f)), 2.5f)
    for (y in listOf(0.2f, 0.8f)) drawLine(b, Offset(px(porta), py(y)), Offset(px(area), py(y)), 2.5f)
    drawLine(Color.White, Offset(px(porta), py(0.445f)), Offset(px(porta), py(0.555f)), 7f)
    for (k in i.x.indices) {
        val c = if (i.casa[k]) tifo.coloriCasa else tifo.coloriOspiti
        val o = Offset(px(i.x[k]), py(i.y[k]))
        drawCircle(Color(0x66000000), 7f, Offset(o.x + 2f, o.y + 3f)); drawCircle(c.second, 7f, o); drawCircle(c.first, 5.2f, o)
    }
    // scia: gli istanti prima di questo
    var prima: Offset? = null
    for (k in 8 downTo 0) {
        val j = RegistroAzione.istante((t - k * 0.07f).coerceAtLeast(0f)) ?: continue
        val o = Offset(px(j.bx), py(j.by) - j.q * 16f)
        prima?.let { a -> if (hypot(a.x - o.x, a.y - o.y) < 60f) drawLine(Color(0xFFFFF3A0).copy(alpha = 0.75f - k * 0.08f), a, o, 5f - k * 0.4f) }
        prima = o
    }
    prima?.let { drawCircle(Color.Black, 6f, it); drawCircle(Color.White, 4.6f, it) }
    return true
}
