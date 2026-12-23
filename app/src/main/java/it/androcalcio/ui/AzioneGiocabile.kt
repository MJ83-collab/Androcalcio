package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.LiveMatch
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.Text
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Azione giocabile (lavori 9 e 10, 07/12): l'occasione da gol si gioca con la croce e i tasti come in ISS Deluxe.
 * Con la palla: B passaggio, A pallonetto, X tiro, Y corsa. Senza palla: X scivolata, R cambia giocatore, Y corsa.
 * L = lascia decidere al computer. Il risultato (0 gol, 1 parata, 2 fuori, 3 palla persa/recuperata) va al motore.
 */
@Composable
fun AzioneGiocabile(a: LiveMatch.AzioneInAttesa, casa: Team, ospiti: Team, onFine: (Int, Player?) -> Unit) {
    val g = remember(a) { Arcade(a) }
    var tick by remember(a) { mutableIntStateOf(0) }
    val fineOra by rememberUpdatedState(onFine)
    LaunchedEffect(a) {
        var prima = 0L
        while (!g.chiusa) withFrameNanos { ns ->
            val dt = if (prima == 0L) 0.016f else ((ns - prima) / 1e9f).coerceIn(0.001f, 0.05f)
            prima = ns
            g.passo(dt); tick++
        }
        fineOra(g.esito, g.marcatore)
    }
    val tAtt = if (a.casaAttacca) casa else ospiti
    val tDif = if (a.casaAttacca) ospiti else casa
    val cAtt = Color(tAtt.colorPrimary.toInt())
    var cDif = Color(tDif.colorPrimary.toInt())
    if (abs(cAtt.red - cDif.red) + abs(cAtt.green - cDif.green) + abs(cAtt.blue - cDif.blue) < 0.45f) cDif = Color(tDif.colorSecondary.toInt())
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            @Suppress("UNUSED_VARIABLE") val t = tick
            Campo3D(g.omini(cAtt, cDif), Offset(g.gx - g.dir * 0.45f, 0.12f), g.bx, g.by, g.bz, Modifier.fillMaxSize(), riempi = true)
            Column(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).background(Color(0xCC000000), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                val fine = g.fine
                if (fine != null) Text(fine, color = Color(0xFFFFD600), fontSize = 26.sp, fontWeight = FontWeight.Black)
                else {
                    Text(if (a.tuAttacchi) "TOCCA A TE: ATTACCA!" else "TOCCA A TE: DIFENDI!", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                    Text("${tAtt.shortName} all'attacco · ${(14 - g.tempo).toInt().coerceAtLeast(0)} s", color = Color.White, fontSize = 12.sp)
                }
            }
            Tasto("L", "AUTO", Color(0xFF8A8A8A), Modifier.align(Alignment.TopStart).padding(12.dp), { g.premi('L') })
            if (!a.tuAttacchi) Tasto("R", "CAMBIA", Color(0xFF8A8A8A), Modifier.align(Alignment.TopEnd).padding(12.dp), { g.premi('R') })
            Croce(Modifier.align(Alignment.BottomStart).padding(20.dp).size(160.dp)) { x, y -> g.joyX = x; g.joyY = y }
            Box(Modifier.align(Alignment.BottomEnd).padding(14.dp).size(210.dp)) {
                Tasto("X", if (a.tuAttacchi) "TIRO" else "SCIVOLATA", Color(0xFF3B5BDB), Modifier.align(Alignment.TopCenter), { g.premi('X') })
                Tasto("Y", "CORSA", Color(0xFF2F9E44), Modifier.align(Alignment.CenterStart), { g.corsa = true }, { g.corsa = false })
                Tasto("A", if (a.tuAttacchi) "PALLONETTO" else "—", Color(0xFFE03131), Modifier.align(Alignment.CenterEnd), { g.premi('A') })
                Tasto("B", if (a.tuAttacchi) "PASSAGGIO" else "—", Color(0xFFF2C200), Modifier.align(Alignment.BottomCenter), { g.premi('B') })
            }
        }
    }
}

@Composable
private fun Tasto(lettera: String, etichetta: String, colore: Color, modifier: Modifier, giu: () -> Unit, su: () -> Unit = {}) {
    val giuOra by rememberUpdatedState(giu)
    val suOra by rememberUpdatedState(su)
    var premuto by remember { mutableStateOf(false) }
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(60.dp).clip(CircleShape).background(if (premuto) colore.copy(alpha = 0.6f) else colore)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(); premuto = true; giuOra()
                    waitForUpOrCancellation(); premuto = false; suOra()
                }
            }, contentAlignment = Alignment.Center) {
            Text(lettera, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
        }
        Text(etichetta, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

/** Croce direzionale: tieni premuto e trascina; la direzione va da -1 a 1 in x (destra) e y (giù). */
@Composable
private fun Croce(modifier: Modifier, onDir: (Float, Float) -> Unit) {
    val cb by rememberUpdatedState(onDir)
    var knob by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown()
            fun upd(p: Offset) {
                val r = size.width / 2f
                var v = Offset((p.x - r) / r, (p.y - size.height / 2f) / r)
                val l = v.getDistance(); if (l > 1f) v /= l
                knob = v; cb(v.x, v.y)
            }
            upd(down.position)
            while (true) {
                val ev = awaitPointerEvent()
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                if (!ch.pressed) break
                upd(ch.position)
            }
            knob = Offset.Zero; cb(0f, 0f)
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val c = Offset(size.width / 2f, size.height / 2f); val b = size.width * 0.17f; val l = size.width * 0.44f
            val grigio = Color(0xFF3A3A3A)
            drawRoundRect(grigio, Offset(c.x - b, c.y - l), Size(b * 2, l * 2), CornerRadius(8f))
            drawRoundRect(grigio, Offset(c.x - l, c.y - b), Size(l * 2, b * 2), CornerRadius(8f))
            drawCircle(Color.White.copy(alpha = 0.85f), b * 0.9f, Offset(c.x + knob.x * l * 0.7f, c.y + knob.y * l * 0.7f))
        }
    }
}

/** La piccola partita dell'azione: 4 attaccanti contro 4 difensori e il portiere. Coordinate del campo 0..1. */
private class Arcade(val a: LiveMatch.AzioneInAttesa) {
    val dir = if (a.casaAttacca) 1f else -1f
    val gx = if (a.casaAttacca) 1f else 0f
    val att = Array(4) { FloatArray(2) }
    val dif = Array(5) { FloatArray(2) }   // 0 = portiere
    private val baseY = floatArrayOf(0.5f, 0.25f, 0.75f, 0.5f)
    val attGioc: List<Player?>
    val difGioc: List<Player?>
    var owner = 0              // attaccante con la palla; -1 = palla in volo; -2 = azione finita
    var bx = 0f; var by = 0f; var bz = 0f
    private var fx0 = 0f; private var fy0 = 0f; private var fx1 = 0f; private var fy1 = 0f
    private var ft = 0f; private var fdur = 1f; private var fpicco = 0f; private var fTo = -1
    private var fTiro = -1     // esito del tiro in volo (-1 = è un passaggio)
    private var tiratore = 0
    var joyX = 0f; var joyY = 0f; var corsa = false
    var sel = 1
    var tempo = 0f
    var fine by mutableStateOf<String?>(null)
    private var fineT = 0f
    var esito = -1; var marcatore: Player? = null; var chiusa = false
    private var aTerra = 0f
    private var timerAI = 0f
    private val rnd = java.util.Random()

    init {
        val altri = a.giocatori.filter { it.role != "P" && it.id != a.tiratore?.id }.shuffled(rnd)
        attGioc = listOf(a.tiratore ?: altri.firstOrNull()) + altri.drop(if (a.tiratore == null) 1 else 0).take(3).let { l -> l + List(3 - l.size) { null } }
        val por = a.difensori.firstOrNull { it.role == "P" }
        val dd = a.difensori.filter { it.role != "P" }.sortedBy { if (it.role == "D") 0 else 1 }.take(4)
        difGioc = listOf(por) + dd + List(4 - dd.size) { null }
        val y0 = a.y.coerceIn(0.3f, 0.7f)
        att[0][0] = gx - dir * 0.30f; att[0][1] = y0
        att[1][0] = gx - dir * 0.22f; att[1][1] = 0.25f
        att[2][0] = gx - dir * 0.20f; att[2][1] = 0.75f
        att[3][0] = gx - dir * 0.36f; att[3][1] = 0.5f
        dif[0][0] = gx - dir * 0.015f; dif[0][1] = 0.5f
        floatArrayOf(0.3f, 0.45f, 0.55f, 0.7f).forEachIndexed { i, y -> dif[i + 1][0] = gx - dir * 0.13f; dif[i + 1][1] = y }
        bx = att[0][0]; by = att[0][1]
        sel = vicinoDif()
    }

    private fun d(x1: Float, y1: Float, x2: Float, y2: Float) = hypot(x1 - x2, (y1 - y2) * 0.65f)
    private fun verso(p: FloatArray, tx: Float, ty: Float, v: Float) {
        val dx = tx - p[0]; val dy = (ty - p[1]) * 0.65f
        val l = hypot(dx, dy); if (l < 0.002f) return
        val k = (v / l).coerceAtMost(1f)
        p[0] += dx * k; p[1] += dy * k / 0.65f
    }
    private fun vicinoDif() = (1..4).minByOrNull { d(dif[it][0], dif[it][1], bx, by) } ?: 1
    fun controllato() = if (owner >= 0) owner else if (fTo >= 0) fTo else 0

    private fun chiudi(es: Int, testo: String?) {
        if (fine != null || chiusa) return
        esito = es; owner = -2
        if (testo == null) chiusa = true else fine = testo
    }

    fun premi(t: Char) {
        if (fine != null) return
        when (t) {
            'L' -> chiudi(-1, null)
            'R' -> if (!a.tuAttacchi) sel = vicinoDif()
            'B' -> if (a.tuAttacchi && owner >= 0) passa(false)
            'A' -> if (a.tuAttacchi && owner >= 0) passa(true)
            'X' -> if (a.tuAttacchi) { if (owner >= 0) tira(true) } else scivolata()
        }
    }

    private fun passa(alto: Boolean) {
        val o = owner
        val dx0 = if (abs(joyX) + abs(joyY) > 0.2f) joyX else dir
        val dy0 = if (abs(joyX) + abs(joyY) > 0.2f) joyY else 0f
        val bersaglio = (0..3).filter { it != o }.minByOrNull { j ->
            val vx = att[j][0] - att[o][0]; val vy = att[j][1] - att[o][1]
            val l = hypot(vx, vy).coerceAtLeast(0.001f)
            1f - (vx * dx0 + vy * dy0) / (l * hypot(dx0, dy0).coerceAtLeast(0.001f)) + l * 0.5f
        } ?: return
        vola(att[bersaglio][0] + dir * 0.02f, att[bersaglio][1], if (alto) 0.38f else 0.5f, if (alto) 1.1f else 0f, bersaglio, -1)
    }

    private fun vola(tx: Float, ty: Float, vel: Float, picco: Float, to: Int, tiro: Int) {
        fx0 = bx; fy0 = by; fx1 = tx; fy1 = ty; ft = 0f
        fdur = (d(bx, by, tx, ty) / vel).coerceAtLeast(0.12f); fpicco = picco; fTo = to; fTiro = tiro; owner = -1
    }

    /** Tiro: la qualità dipende dalla distanza dalla porta, dai difensori davanti e dalla mira (croce in su o in giù). */
    private fun tira(utente: Boolean) {
        val o = owner.coerceAtLeast(0); tiratore = o
        val metri = hypot((gx - bx) * 105f, (0.5f - by) * 68f)
        var f = (16f / metri.coerceAtLeast(3f)).coerceIn(0.3f, 2.6f)
        val muro = (1..4).any { i -> d(dif[i][0], dif[i][1], bx, by) < 0.035f && dir * (dif[i][0] - bx) > 0f }
        if (muro) f *= 0.55f
        if (utente && abs(joyY) > 0.5f) f *= 1.15f
        val pg = (a.pGoal * f * (if (utente) 1.2 else 1.0)).coerceIn(0.03, 0.8)
        val r = rnd.nextDouble()
        val es = if (r < pg) 0 else if (r < pg + (1 - pg) * 0.55) 1 else 2
        val lato = if (abs(joyY) > 0.3f && utente) Math.signum(joyY) else if (rnd.nextBoolean()) 1f else -1f
        when (es) {
            0 -> vola(gx + dir * 0.012f, 0.5f + lato * 0.028f, 0.8f, 0.3f, -1, 0)
            1 -> vola(dif[0][0], dif[0][1], 0.8f, 0.25f, -1, 1)
            else -> vola(gx + dir * 0.02f, 0.5f + lato * 0.08f, 0.8f, 0.45f, -1, 2)
        }
    }

    private fun scivolata() {
        if (aTerra > 0f) return
        val p = dif[sel]
        if (d(p[0], p[1], bx, by) < 0.04f && bz < 0.5f && rnd.nextFloat() < 0.75f) { verso(p, bx, by, 0.03f); chiudi(3, "PALLA RECUPERATA!"); return }
        verso(p, bx, by, 0.03f); aTerra = 0.8f
    }

    fun passo(dt: Float) {
        if (fine != null) {
            fineT += dt; volo(dt)
            if (fineT > 1.7f) chiusa = true
            return
        }
        tempo += dt
        if (tempo > 14f) { if (a.tuAttacchi) chiudi(-1, "TEMPO SCADUTO") else if (owner >= 0) tira(false) }
        val v = (if (corsa) 0.085f else 0.062f) * dt
        val jl = hypot(joyX, joyY)
        // Giocatore comandato
        if (a.tuAttacchi) {
            val c = att[controllato()]
            if (jl > 0.15f) { c[0] += joyX / jl * v * jl.coerceAtMost(1f); c[1] += joyY / jl * v * jl.coerceAtMost(1f) * 1.54f }
        } else if (aTerra > 0f) aTerra -= dt
        else if (jl > 0.15f) { val c = dif[sel]; c[0] += joyX / jl * v * jl.coerceAtMost(1f); c[1] += joyY / jl * v * jl.coerceAtMost(1f) * 1.54f }
        // Portiere: sulla linea, segue la palla
        verso(dif[0], gx - dir * 0.015f, by.coerceIn(0.45f, 0.55f), 0.05f * dt)
        if (a.tuAttacchi) aiDifesa(dt) else aiAttacco(dt)
        for (p in att + dif) { p[0] = p[0].coerceIn(0.01f, 0.99f); p[1] = p[1].coerceIn(0.02f, 0.98f) }
        volo(dt)
    }

    /** Tu attacchi: i difensori pressano chi ha la palla e marcano gli altri; i tuoi compagni salgono. */
    private fun aiDifesa(dt: Float) {
        val pressa = vicinoDif()
        for (i in 1..4) {
            if (i == pressa) verso(dif[i], bx, by, 0.055f * dt)
            else { val j = (i - 1).coerceAtMost(3).let { if (it == controllato()) (it + 1) % 4 else it }
                verso(dif[i], att[j][0] + (gx - att[j][0]) * 0.15f, att[j][1], 0.045f * dt) }
        }
        for (j in 0..3) if (j != controllato()) verso(att[j], gx - dir * 0.12f, baseY[j], 0.035f * dt)
        if (owner >= 0 && d(dif[pressa][0], dif[pressa][1], att[owner][0], att[owner][1]) < 0.016f && rnd.nextFloat() < dt * 1.4f) chiudi(3, "PALLA PERSA")
    }

    /** Tu difendi: chi ha la palla corre verso la porta, a volte passa, e tira dal limite. */
    private fun aiAttacco(dt: Float) {
        timerAI += dt
        if (owner >= 0) {
            verso(att[owner], gx - dir * 0.1f, 0.5f + kotlin.math.sin(tempo * 1.7f) * 0.12f, 0.05f * dt)
            if (timerAI > 1.2f && rnd.nextFloat() < dt * 0.6f) {
                val libero = (0..3).filter { it != owner && dir * (att[it][0] - att[owner][0]) > -0.02f }
                    .maxByOrNull { j -> (1..4).minOf { i -> d(dif[i][0], dif[i][1], att[j][0], att[j][1]) } }
                if (libero != null) { timerAI = 0f; vola(att[libero][0] + dir * 0.02f, att[libero][1], 0.5f, 0f, libero, -1) }
            } else if (abs(gx - att[owner][0]) < 0.17f) tira(false)
        }
        for (j in 0..3) if (j != owner && j != fTo) verso(att[j], gx - dir * 0.12f, baseY[j], 0.04f * dt)
        for (i in 1..4) if (i != sel) {
            val j = (i - 1).coerceAtMost(3)
            verso(dif[i], att[j][0] + (gx - att[j][0]) * 0.15f, att[j][1], 0.045f * dt)
            if (owner == j && d(dif[i][0], dif[i][1], att[j][0], att[j][1]) < 0.016f && rnd.nextFloat() < dt * 0.4f) chiudi(3, "PALLA RECUPERATA!")
        }
    }

    private fun volo(dt: Float) {
        if (owner >= 0) { bx = att[owner][0] + dir * 0.006f; by = att[owner][1]; bz = 0f; return }
        if (owner != -1 && fTiro < 0) return
        if (ft >= fdur && fTiro < 0) return
        ft += dt
        val t = (ft / fdur).coerceAtMost(1f)
        bx = fx0 + (fx1 - fx0) * t; by = fy0 + (fy1 - fy0) * t; bz = fpicco * 4f * t * (1f - t)
        // Intercetto sui passaggi rasoterra
        if (fTiro < 0 && fpicco == 0f && t > 0.15f && fine == null &&
            (1..4).any { i -> d(dif[i][0], dif[i][1], bx, by) < 0.022f } && rnd.nextFloat() < dt * 5f) {
            chiudi(3, if (a.tuAttacchi) "INTERCETTO" else "PALLA RECUPERATA!"); return
        }
        if (t >= 1f) {
            if (fTiro >= 0) {
                if (fine == null) {
                    marcatore = attGioc.getOrNull(tiratore)
                    chiudi(fTiro, when (fTiro) { 0 -> "GOOOL!"; 1 -> "PARATA!"; else -> "FUORI!" })
                }
            } else if (owner == -1) { owner = fTo; fTo = -1 }
        }
    }

    fun omini(cAtt: Color, cDif: Color): List<Omino3D> {
        val pelle = Color(0xFFE8B98F); val capelli = Color(0xFF3A2A1A)
        val l = ArrayList<Omino3D>(9)
        for (j in 0..3) l += Omino3D(att[j][0], att[j][1], cAtt, Color.White, Color(0xFF1A1A1A), pelle, capelli,
            casa = a.casaAttacca, mio = a.tuAttacchi && j == controllato(), id = 900L + j, nome = attGioc[j]?.name.orEmpty(), num = 7 + j)
        for (i in 0..4) l += Omino3D(dif[i][0], dif[i][1], if (i == 0) Color(0xFF2E7D32) else cDif, Color.White, Color(0xFF1A1A1A), pelle, capelli,
            casa = !a.casaAttacca, mio = !a.tuAttacchi && i == sel, id = 950L + i, nome = difGioc[i]?.name.orEmpty(),
            ruolo = if (i == 0) "P" else "", num = if (i == 0) 1 else 1 + i,
            forza = if (!a.tuAttacchi && i == sel && aTerra > 0f) Animazioni.Gesto.SCIVOLATA else null, forzaT = 0.8f - aTerra)
        return l
    }
}
