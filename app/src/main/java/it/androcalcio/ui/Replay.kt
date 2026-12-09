package it.androcalcio.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import it.androcalcio.engine.LiveMatch
import it.androcalcio.engine.MatchEvent
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.ScenaTiro
import it.androcalcio.engine.etichettaMinuto
import kotlin.math.PI
import kotlin.math.hypot
import kotlin.math.sin

/** Un fotogramma del replay registrato: giocatori, palla e scritte in quel momento (t = secondi di gioco). */
class FotoReplay(
    val t: Float, val pos: List<Offset>, val x: Float, val y: Float, val z: Float,
    val attacco: Boolean?, val scia: List<Offset>, val inVolo: Boolean,
    val tiro: ScenaTiro.Tiro?, val fermo: String?
)

/** Cerca il fotogramma al tempo t (ricerca binaria). */
fun fotoAl(lista: List<FotoReplay>, t: Float): FotoReplay? {
    if (lista.isEmpty()) return null
    var a = 0; var b = lista.lastIndex
    while (a < b) { val c = (a + b + 1) / 2; if (lista[c].t <= t) a = c else b = c - 1 }
    return lista[a]
}

/**
 * Replay di un gol (lavoro A, Marco 07/12): l'azione si rigioca con la palla vera come dal vivo
 * (passaggi da giocatore a compagno, conduzione, tiro), con i moduli, le tattiche e la velocità dei giocatori.
 * La prima visione si registra; poi la moviola (pausa, ×1 ×½ ×¼, salti di 1 s) lavora sulla registrazione.
 */
@Composable
fun ReplayGol(e: MatchEvent, m: LiveMatch, curva: @Composable () -> Unit = {}, onChiudi: () -> Unit) {
    var vel by remember { mutableFloatStateOf(1f) }
    var inPausa by remember { mutableStateOf(false) }
    val velOra = androidx.compose.runtime.rememberUpdatedState(vel)
    val pausaOra = androidx.compose.runtime.rememberUpdatedState(inPausa)
    // Azione da rigiocare: senza percorso si parte da metà campo e si tira dal punto del gol
    val azione = remember(e) {
        if (e.percorso.size >= 2) e
        else e.copy(percorso = listOf((if (e.home) 0.55f else 0.45f) to 0.5f) + e.percorso.ifEmpty { listOf(e.x to e.y) })
    }
    val registro = remember(e) { ArrayList<FotoReplay>() }
    var registrato by remember(e) { mutableStateOf(false) }
    var tReg by remember(e) { mutableFloatStateOf(0f) }
    var visto by remember(e) { mutableStateOf(false) }   // la scena del tiro è cominciata
    // Prima visione: palla simulata e registrata
    val palla = rememberPalla(listOf(azione), azione.minute, m.possessoCasa, false, m.homeF, m.awayF,
        inPausa = inPausa, scalaTempo = vel, partenza = Offset(azione.percorso.first().first, azione.percorso.first().second))
    val pallaOra = androidx.compose.runtime.rememberUpdatedState(palla)
    val registra: (Float, List<Offset>) -> Unit = registra@{ dt, pos ->
        if (registrato) return@registra
        val s = pallaOra.value.sim ?: return@registra
        val p = pallaOra.value
        tReg += dt
        registro.add(FotoReplay(tReg, pos.toList(), s.x + s.dx, s.y + s.dy, s.z, p.attacco, p.scia.toList(), p.inVolo, s.scenaTiro, s.fermo))
        if (s.scenaTiro != null) visto = true
        // fine: finita la scena del tiro (tuffo, rete, reazione), o 40 s di sicurezza
        if ((visto && s.scenaTiro == null) || tReg > 40f) registrato = true
    }
    // Moviola sulla registrazione
    var t by remember(e) { mutableFloatStateOf(0f) }
    val vetrina = remember(e) { PallonePista() }
    var foto by remember(e) { mutableStateOf<FotoReplay?>(null) }
    LaunchedEffect(e, registrato) {
        if (!registrato) return@LaunchedEffect
        t = tReg   // alla fine della prima visione resta l'ultimo fotogramma
        var ultimo = 0L
        while (true) androidx.compose.runtime.withFrameNanos { ns ->
            if (ultimo != 0L && !pausaOra.value) t = (t + (ns - ultimo) / 1e9f * velOra.value).coerceIn(0f, tReg)
            ultimo = ns
            fotoAl(registro, t)?.let { f -> vetrina.ripristina(f.x, f.y, f.z, f.tiro, f.fermo); foto = f }
        }
    }
    val f = if (registrato) (foto ?: registro.lastOrNull()) else null
    AlertDialog(
        onDismissRequest = onChiudi,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier.fillMaxWidth(0.97f),
        title = { Text("Replay · ${etichettaMinuto(e.minute)}' ${e.text}", fontSize = 14.sp, maxLines = 2) },
        text = {
            val c = m.meteo
            val ora = c?.let { Meteo.alMinuto(it, e.minute) }
            Column(Modifier.verticalScroll(rememberScrollState())) {
            curva()
            // Scritta REPLAY che lampeggia, come in ISS
            androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().background(Color(0xFF0A1440)).padding(vertical = 2.dp),
                contentAlignment = androidx.compose.ui.Alignment.Center) {
                val acceso = (System.currentTimeMillis() / 500) % 2 == 0L
                Text("◉ REPLAY", color = if (acceso) Color(0xFFFF5252) else Color(0xFF5A1A1A), fontSize = 16.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
            }
            if (f == null) MangaPitch(m.home, m.away, palla.x, palla.y, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), palla.attacco, palla.scia, palla.quota, palla.inVolo,
                ora?.first, ora?.second, m.lineH, m.lineA, palla.sim,
                m.homePiano?.ruoliNonPoss.orEmpty(), m.awayPiano?.ruoliNonPoss.orEmpty(),
                vista3D = Vista3D.attiva, sera = c?.sera == true,
                usura = c?.let { Meteo.usuraPartita(it, e.minute) } ?: 0f, pozze = c?.let { Meteo.pozzanghere(it, e.minute) } ?: 0,
                neve = c?.let { Meteo.neveATerra(it, e.minute) } ?: 0f,
                tatticaCasa = it.androcalcio.engine.Cervello.Tattica.di(m.pressH, m.lineH, m.ampH, m.mH),
                tatticaOspiti = it.androcalcio.engine.Cervello.Tattica.di(m.pressA, m.lineA, m.ampA, m.mA),
                spostamentiCasa = spostamentiDi(m, true), spostamentiOspiti = spostamentiDi(m, false),
                ritmo = if (inPausa) 0f else vel, registra = registra)
            else MangaPitch(m.home, m.away, f.x, f.y, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), f.attacco, f.scia, f.z, f.inVolo,
                ora?.first, ora?.second, m.lineH, m.lineA, vetrina,
                vista3D = Vista3D.attiva, sera = c?.sera == true,
                usura = c?.let { Meteo.usuraPartita(it, e.minute) } ?: 0f, pozze = c?.let { Meteo.pozzanghere(it, e.minute) } ?: 0,
                neve = c?.let { Meteo.neveATerra(it, e.minute) } ?: 0f,
                ritmo = if (inPausa) 0f else vel, fotogramma = f.pos)
            // Comandi della moviola
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { t = (t - 1f).coerceAtLeast(0f) }, enabled = registrato) { Text("‹ 1 s") }
                TextButton(onClick = { inPausa = !inPausa }) { Text(if (inPausa) "▶" else "⏸") }
                TextButton(onClick = { t = (t + 1f).coerceAtMost(tReg) }, enabled = registrato) { Text("1 s ›") }
                listOf(1f to "×1", 0.5f to "×½", 0.25f to "×¼").forEach { (v, nome) ->
                    TextButton(onClick = { vel = v }) { Text(nome, fontWeight = if (vel == v) androidx.compose.ui.text.font.FontWeight.ExtraBold else null) }
                }
            }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Salta replay ⏭") } },
        dismissButton = { TextButton(onClick = { t = 0f; inPausa = false }, enabled = registrato) { Text("Rivedi") } }
    )
}

/** Mappa di calore di un giocatore: 8 colonne x 5 righe, più rosso = più tempo passato in quella zona. */
@Composable
fun MappaCalore(nome: String, calore: IntArray?, casa: Boolean, onChiudi: () -> Unit) {
    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("Mappa di calore · $nome", fontSize = 14.sp) },
        text = {
            Column {
                Canvas(Modifier.fillMaxWidth().aspectRatio(1.45f)) {
                    drawRect(Color(0xFF2F8A3E))
                    val mx = (calore?.maxOrNull() ?: 0).coerceAtLeast(1)
                    val cw = size.width / 8f; val ch = size.height / 5f
                    for (r in 0 until 5) for (c in 0 until 8) {
                        val v = calore?.getOrNull(r * 8 + c) ?: 0
                        if (v > 0) drawRect(Color(0xFFFF2D2D).copy(alpha = 0.15f + 0.7f * v / mx), Offset(c * cw, r * ch), androidx.compose.ui.geometry.Size(cw, ch))
                    }
                    val l = Color.White.copy(alpha = 0.8f)
                    drawLine(l, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 2f)
                    drawRect(l, Offset(1f, 1f), androidx.compose.ui.geometry.Size(size.width - 2f, size.height - 2f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                }
                Text(if (casa) "La squadra di casa attacca verso destra." else "La squadra ospite attacca verso sinistra.", fontSize = 11.sp)
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}

/** Spostamenti delle posizioni per fase della lavagna per una squadra della partita (null = nessuno). */
@Composable
fun spostamentiDi(m: LiveMatch, casa: Boolean): it.androcalcio.engine.PosizioniFase.Spostamenti? {
    val piano = if (casa) m.homePosizioni else m.awayPosizioni
    val f = if (casa) m.homeF else m.awayF
    val t = it.androcalcio.engine.Cervello.Tattica.di(if (casa) m.pressH else m.pressA, if (casa) m.lineH else m.lineA,
        if (casa) m.ampH else m.ampA, it.androcalcio.engine.Mentality.EQUILIBRATA)
    return androidx.compose.runtime.remember(piano, f, t) { it.androcalcio.engine.PosizioniFase.spostamenti(piano, f, t) }
}
