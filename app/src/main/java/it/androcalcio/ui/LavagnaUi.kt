package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Cervello
import it.androcalcio.engine.Formation
import it.androcalcio.engine.Lavagna
import it.androcalcio.engine.PosizioniFase
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.Text

private val Ardesia = Color(0xFF1E3A2C)
private val Gesso = Color(0xFFF2F2EA)
private val GessoRosso = Color(0xFFFF8A80)
private val GessoGiallo = Color(0xFFFFE082)

/**
 * Lavagna tattica animata (miglioria 6, 07/12): il modulo e le istruzioni di squadra mostrati come su una lavagna
 * da allenatore. "Animata" fa scorrere le quattro fasi (difesa, pressing, costruzione, attacco); toccando una fase
 * si ferma lì; "Frecce" mostra i movimenti principali; "Disegna" lascia scrivere col dito, in gesso giallo.
 * Con una fase ferma si tocca un tuo giocatore e lo si trascina dove si vuole (Marco 09/12): la posizione vale per
 * quella fase, si salva e cambia la tattica vera (movimenti in partita e motore, vedi PosizioniFase).
 */
@Composable
fun LavagnaDialog(formazione: Formation, tattica: Cervello.Tattica, numeri: List<Int>,
                  piano: PosizioniFase.Piano = PosizioniFase.Piano(), onPiano: (PosizioniFase.Piano) -> Unit = {},
                  squadra: it.androcalcio.engine.Interpretazione.Squadra? = null,   // 25/12: stile, compiti e istruzioni al singolo
                  onChiudi: () -> Unit) {
    var faseFissa by remember { mutableStateOf<Lavagna.Fase?>(null) }
    var frecce by remember { mutableStateOf(true) }
    var disegna by remember { mutableStateOf(false) }
    val tratti = remember { mutableStateListOf<List<Offset>>() }
    var tratto by remember { mutableStateOf<List<Offset>>(emptyList()) }
    val tempo by produceState(0f) { val t0 = System.nanoTime(); while (true) withFrameNanos { value = (it - t0) / 1e9f } }
    // Giocatore che stai trascinando (posto 0..10) e dove si trova adesso
    var preso by remember { mutableStateOf(-1) }
    var dovePreso by remember { mutableStateOf(Offset.Zero) }
    val pianoOra = androidx.compose.runtime.rememberUpdatedState(piano)
    val q0 = remember(formazione, tattica, faseFissa, piano, squadra, if (faseFissa == null) (tempo * 30).toInt() else 0) {
        faseFissa?.let { f -> Lavagna.Quadro(f, Lavagna.posizioni(formazione, tattica, f, piano, squadra), f.bx, f.by) }
            ?: Lavagna.quadro(formazione, tattica, tempo, piano = piano, squadra = squadra)
    }
    val q = if (preso >= 0) q0.copy(pos = q0.pos.mapIndexed { i, p -> if (i == preso) dovePreso.x to dovePreso.y else p }) else q0
    val qOra = androidx.compose.runtime.rememberUpdatedState(q)
    val movimenti = remember(formazione, tattica, piano, squadra) { Lavagna.frecce(formazione, tattica, piano, squadra) }
    val effetto = remember(formazione, tattica, piano) { PosizioniFase.effetto(piano, formazione, tattica) }
    val misura = rememberTextMeasurer()

    AlertDialog(
        onDismissRequest = onChiudi,
        title = { Text("Lavagna tattica · ${formazione.label}", fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PcChip(faseFissa == null, { faseFissa = null }, { Text("▶ Animata", fontSize = 11.sp) })
                    Lavagna.Fase.values().forEach { f -> PcChip(faseFissa == f, { faseFissa = f }, { Text(f.nome, fontSize = 11.sp) }) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PcChip(frecce, { frecce = !frecce }, { Text("Frecce", fontSize = 11.sp) })
                    PcChip(disegna, { disegna = !disegna }, { Text("✎ Disegna", fontSize = 11.sp) })
                    if (tratti.isNotEmpty()) PcChip(false, { tratti.clear() }, { Text("Cancella", fontSize = 11.sp) })
                    faseFissa?.takeIf { piano.di(formazione, it).isNotEmpty() }?.let { f ->
                        PcChip(false, { onPiano(piano.ripristina(formazione, f)) }, { Text("↺ Ripristina fase", fontSize = 11.sp) })
                    }
                }
                Canvas(Modifier.fillMaxWidth().aspectRatio(1.5f).pointerInput(disegna, faseFissa, formazione) {
                    val m = size.width * 0.04f
                    fun campo(o: Offset) = Offset((o.x - m) / (size.width - 2 * m), (o.y - m) / (size.height - 2 * m))
                    val fase = faseFissa
                    if (disegna) detectDragGestures(
                        onDragStart = { o -> tratto = listOf(Offset(o.x / size.width, o.y / size.height)) },
                        onDragEnd = { if (tratto.size > 1) tratti.add(tratto); tratto = emptyList() },
                        onDrag = { c, _ -> tratto = tratto + Offset(c.position.x / size.width, c.position.y / size.height) })
                    else if (fase != null) detectDragGestures(
                        onDragStart = { o ->
                            // si prende il tuo giocatore più vicino al dito (entro un cerchio e mezzo)
                            val c = campo(o); val pos = qOra.value.pos
                            val i = (0 until 11).minByOrNull { kotlin.math.hypot(pos[it].first - c.x, (pos[it].second - c.y) / 1.5f) } ?: -1
                            if (i >= 0 && kotlin.math.hypot(pos[i].first - c.x, (pos[i].second - c.y) / 1.5f) < 0.06f) {
                                preso = i; dovePreso = Offset(pos[i].first, pos[i].second)
                            }
                        },
                        onDragEnd = {
                            if (preso >= 0) onPiano(pianoOra.value.sposta(formazione, fase, preso, dovePreso.x, dovePreso.y))
                            preso = -1
                        },
                        onDragCancel = { preso = -1 },
                        onDrag = { c, _ ->
                            if (preso >= 0) { val p = campo(c.position); dovePreso = Offset(p.x.coerceIn(0.02f, 0.98f), p.y.coerceIn(0.03f, 0.97f)) }
                        })
                }) {
                    val w = size.width; val h = size.height
                    val m = w * 0.04f
                    fun p(x: Float, y: Float) = Offset(m + x * (w - 2 * m), m + y * (h - 2 * m))
                    // Lavagna: legno attorno, ardesia, campo in gesso
                    drawRoundRect(Color(0xFF6D4C2F), cornerRadius = CornerRadius(12f))
                    drawRoundRect(Ardesia, Offset(m * 0.5f, m * 0.5f), Size(w - m, h - m), CornerRadius(8f))
                    campoGesso(::p, w)
                    // Frecce dei movimenti (da difesa ad attacco)
                    if (frecce) movimenti.forEach { (a, b) -> frecciaGesso(p(a.first, a.second), p(b.first, b.second), GessoGiallo.copy(alpha = 0.55f), w * 0.004f) }
                    // Avversari: croci rosse; i tuoi: cerchi bianchi col numero
                    val r = w * 0.022f
                    for (i in 11 until 22) {
                        val c = p(q.pos[i].first, q.pos[i].second)
                        drawLine(GessoRosso, Offset(c.x - r * 0.7f, c.y - r * 0.7f), Offset(c.x + r * 0.7f, c.y + r * 0.7f), r * 0.28f, StrokeCap.Round)
                        drawLine(GessoRosso, Offset(c.x + r * 0.7f, c.y - r * 0.7f), Offset(c.x - r * 0.7f, c.y + r * 0.7f), r * 0.28f, StrokeCap.Round)
                    }
                    for (i in 0 until 11) {
                        val c = p(q.pos[i].first, q.pos[i].second)
                        val spostato = faseFissa?.let { f -> piano.di(formazione, f).containsKey(i) } == true
                        if (i == preso) drawCircle(GessoGiallo.copy(alpha = 0.35f), r * 1.6f, c)
                        drawCircle(Ardesia, r, c); drawCircle(if (i == preso || spostato) GessoGiallo else Gesso, r, c, style = Stroke(r * 0.25f))
                        val num = numeri.getOrNull(i)?.takeIf { it > 0 } ?: (i + 1)
                        val t = misura.measure("$num", TextStyle(color = Gesso, fontSize = 9.sp, fontWeight = FontWeight.Bold))
                        drawText(t, topLeft = Offset(c.x - t.size.width / 2f, c.y - t.size.height / 2f))
                    }
                    // Palla
                    val b = p(q.bx, q.by)
                    drawCircle(Gesso, r * 0.45f, b); drawCircle(Color.Black, r * 0.45f, b, style = Stroke(1.5f))
                    // Gesso del mister
                    (tratti + listOf(tratto)).forEach { l ->
                        if (l.size > 1) {
                            val path = Path().apply { moveTo(l[0].x * w, l[0].y * h); l.drop(1).forEach { o -> lineTo(o.x * w, o.y * h) } }
                            drawPath(path, GessoGiallo, style = Stroke(w * 0.007f, cap = StrokeCap.Round))
                        }
                    }
                }
                Text(q.fase.nome, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(q.fase.spiega, fontSize = 12.sp)
                Text("Cerchi = la tua squadra (attacca verso destra), croci = avversario. Le posizioni seguono modulo, stile, compiti e istruzioni scelti, come in partita.", fontSize = 11.sp)
                Text(if (faseFissa == null) "Scegli una fase e trascina un tuo giocatore col dito: lo sposti solo in quella fase."
                    else "Trascina un tuo giocatore col dito: la posizione vale per questa fase, si salva e conta in partita. Cerchio giallo = spostato.", fontSize = 11.sp)
                PosizioniFase.riassunto(effetto).takeIf { it.isNotEmpty() }?.let { Text("Effetto in partita: $it", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
            }
        },
        confirmButton = { TextButton(onClick = onChiudi) { Text("Chiudi") } }
    )
}

private fun DrawScope.campoGesso(p: (Float, Float) -> Offset, w: Float) {
    val g = Gesso.copy(alpha = 0.7f); val s = Stroke(w * 0.004f)
    val a = p(0f, 0f); val b = p(1f, 1f)
    drawRect(g, a, Size(b.x - a.x, b.y - a.y), style = s)
    drawLine(g, p(0.5f, 0f), p(0.5f, 1f), w * 0.004f)
    drawCircle(g, (b.x - a.x) * 0.087f, p(0.5f, 0.5f), style = s)
    for (x0 in listOf(0f, 1f)) {
        val d = if (x0 == 0f) 1f else -1f
        val area = p(x0, 0.2f); val area2 = p(x0 + d * 0.157f, 0.8f)
        drawRect(g, Offset(minOf(area.x, area2.x), area.y), Size(kotlin.math.abs(area2.x - area.x), area2.y - area.y), style = s)
        val pic = p(x0, 0.37f); val pic2 = p(x0 + d * 0.052f, 0.63f)
        drawRect(g, Offset(minOf(pic.x, pic2.x), pic.y), Size(kotlin.math.abs(pic2.x - pic.x), pic2.y - pic.y), style = s)
    }
}

private fun DrawScope.frecciaGesso(a: Offset, b: Offset, col: Color, larg: Float) {
    drawLine(col, a, b, larg, StrokeCap.Round, PathEffect.dashPathEffect(floatArrayOf(larg * 4f, larg * 3f)))
    val dx = b.x - a.x; val dy = b.y - a.y; val l = kotlin.math.hypot(dx, dy).coerceAtLeast(1f)
    val ux = dx / l; val uy = dy / l; val k = larg * 5f
    drawLine(col, b, Offset(b.x - ux * k - uy * k * 0.6f, b.y - uy * k + ux * k * 0.6f), larg, StrokeCap.Round)
    drawLine(col, b, Offset(b.x - ux * k + uy * k * 0.6f, b.y - uy * k - ux * k * 0.6f), larg, StrokeCap.Round)
}
