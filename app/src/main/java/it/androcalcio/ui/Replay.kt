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

/** Replay di un gol: la palla ripercorre l'azione con la traiettoria blu tratteggiata. */
@Composable
fun ReplayGol(e: MatchEvent, m: LiveMatch, curva: @Composable () -> Unit = {}, onChiudi: () -> Unit) {
    var giro by remember { mutableStateOf(0) }
    // Ad ogni "Rivedi" l'animazione e il campo ripartono da zero (stato nuovo, non solo un valore riportato a 0)
    // Moviola (07/12): orologio manuale con rallentatore (×1, ×½, ×¼), pausa e salti di 1 secondo.
    // t = secondi di replay: 0..4 azione, poi 2,3 s dopo il calcio.
    var t by remember(e, giro) { mutableFloatStateOf(0f) }
    var vel by remember { mutableFloatStateOf(1f) }
    var inPausa by remember { mutableStateOf(false) }
    val velOra = androidx.compose.runtime.rememberUpdatedState(vel)
    val pausaOra = androidx.compose.runtime.rememberUpdatedState(inPausa)
    LaunchedEffect(e, giro) {
        var ultimo = 0L
        while (true) androidx.compose.runtime.withFrameNanos { ns ->
            if (ultimo != 0L && !pausaOra.value) t = (t + (ns - ultimo) / 1e9f * velOra.value).coerceIn(0f, 6.3f)
            ultimo = ns
        }
    }
    val progV = (t / 4f).coerceIn(0f, 1f)
    val dopoV = (t - 4f).coerceIn(0f, 2.3f)
    val pts = remember(e) {
        val base = e.percorso.map { Offset(it.first, it.second) }
        if (base.size >= 2) base else listOf(Offset(0.5f, 0.5f)) + base + Offset(e.x, e.y)
    }
    val n = pts.size - 1
    val pos = progV * n
    val i = pos.toInt().coerceIn(0, n - 1)
    val f = (pos - i).coerceIn(0f, 1f)
    val a = pts[i]; val b = pts[i + 1]
    val bx = a.x + (b.x - a.x) * f
    val by = a.y + (b.y - a.y) * f
    // Tiro finale: calcio, volo fino in rete, portiere in tuffo
    val esito = ScenaTiro.esitoDi(e.type)
    val da = pts.last()
    val (ax, ay) = ScenaTiro.bersaglio(esito, e.home, da.y, Vista3D.attiva)
    val volo = 0.4f
    val tTiro = if (progV < 1f) -(1f - progV) * 4f else dopoV
    val tiro = ScenaTiro.Tiro(e.home, esito, da.x, da.y, ax, ay, tTiro, volo, e.playerId)
    val k = (dopoV / volo).coerceIn(0f, 1f)
    val px = if (progV < 1f) bx else da.x + (ax - da.x) * k
    val py = if (progV < 1f) by else da.y + (ay - da.y) * k
    val scia = pts.take(i + 1) + Offset(bx, by) + (if (progV < 1f) emptyList() else listOf(Offset(px, py)))
    val lungo = hypot(b.x - a.x, (b.y - a.y) * 0.55f) > 0.30f
    val quota = if (lungo) sin(PI * f).toFloat() else 0f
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
            androidx.compose.runtime.key(giro) { MangaPitch(m.home, m.away, px, py, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), e.home, scia, if (progV < 1f) quota else 0f, progV < 1f || k < 1f, tiroScena = tiro,
                meteo = ora?.first, prato = ora?.second, vista3D = Vista3D.attiva, sera = c?.sera == true,
                usura = c?.let { Meteo.usuraPartita(it, e.minute) } ?: 0f, pozze = c?.let { Meteo.pozzanghere(it, e.minute) } ?: 0,
                neve = c?.let { Meteo.neveATerra(it, e.minute) } ?: 0f) }
            // Comandi della moviola
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { t = (t - 1f).coerceAtLeast(0f) }) { Text("‹ 1 s") }
                TextButton(onClick = { inPausa = !inPausa }) { Text(if (inPausa) "▶" else "⏸") }
                TextButton(onClick = { t = (t + 1f).coerceAtMost(6.3f) }) { Text("1 s ›") }
                listOf(1f to "×1", 0.5f to "×½", 0.25f to "×¼").forEach { (v, nome) ->
                    TextButton(onClick = { vel = v }) { Text(nome, fontWeight = if (vel == v) androidx.compose.ui.text.font.FontWeight.ExtraBold else null) }
                }
            }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Salta replay ⏭") } },
        dismissButton = { TextButton(onClick = { giro++ }) { Text("Rivedi") } }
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
