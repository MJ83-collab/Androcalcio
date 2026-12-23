package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import it.androcalcio.engine.SerieRigori

/** Dialogo dei rigori a scelta: tiri e parate, un tiro alla volta. */
@Composable
fun RigoriDialog(s: SerieRigori, nomeCasa: String, nomeOspiti: String, tick: Int, onScegli: (Int) -> Unit, onChiudi: () -> Unit) {
    @Suppress("UNUSED_VARIABLE") val t = tick
    val finita = s.finita
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text("Rigori: $nomeCasa ${s.golCasa} - ${s.golOspiti} $nomeOspiti") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                s.tiri.takeLast(6).forEachIndexed { _, x ->
                    val chi = (if (x.casa) nomeCasa else nomeOspiti) + if (x.chi.isNotEmpty()) " (${x.chi})" else ""
                    val esito = if (x.gol) "GOL" else if (x.lato == x.tuffo) "PARATO" else "FUORI"
                    Text("$chi: $esito (tiro ${SerieRigori.nomeLato(x.lato)}, portiere ${SerieRigori.nomeLato(x.tuffo)})", fontSize = 12.sp)
                }
                if (!finita) {
                    Text(if (s.tocca) "Tocca a te: dove tiri?" else "Tira l'avversario: dove ti tuffi?", fontSize = 14.sp)
                    s.aiuto()?.let { AiutoAnalista(it) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sinistra", "Centro", "Destra").forEachIndexed { i, n ->
                            Button(onClick = { onScegli(i) }) { Text(n, fontSize = 12.sp) }
                        }
                    }
                } else {
                    val miaVince = if (s.casaMia) s.golCasa > s.golOspiti else s.golOspiti > s.golCasa
                    Text(if (miaVince) "Hai vinto ai rigori!" else "Hai perso ai rigori.", fontSize = 15.sp)
                }
            }
        },
        confirmButton = { if (finita) Button(onClick = onChiudi) { Text("Continua") } }
    )
}

/** Rigore durante la partita (lavoro 11): scegli dove tirare o dove tuffarti; "Decide il computer" lo lascia all'IA. */
@Composable
fun RigoreLiveDialog(r: it.androcalcio.engine.LiveMatch.RigoreInAttesa, squadra: String, onScegli: (Int) -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text("⚽ Rigore per $squadra!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (r.tuTiri) "Tira ${r.tiratore.name}. Dove tiri?" else "Tira ${r.tiratore.name}. Dove si tuffa il tuo portiere?", fontSize = 14.sp)
                r.aiuto?.let { AiutoAnalista(it) }
                FrecceMira(r.tuTiri, onScegli)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sinistra", "Centro", "Destra").forEachIndexed { i, n ->
                        Button(onClick = { onScegli(i) }, modifier = Modifier.weight(1f)) { Text(n, fontSize = 12.sp) }
                    }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { onScegli(-1) }) { Text("Decide il computer") } }
    )
}

/**
 * Frecce per mirare come in ISS Deluxe (07/12, video di Marco): la porta vista da dietro il pallone e tre frecce blu
 * (sinistra, centro, destra). Si tocca la freccia per tirare (o per far tuffare il portiere da quella parte).
 */
@Composable
private fun FrecceMira(tuTiri: Boolean, onScegli: (Int) -> Unit) {
    val tempo = androidx.compose.runtime.produceState(0f) { val t0 = System.nanoTime(); while (true) androidx.compose.runtime.withFrameNanos { value = (it - t0) / 1e9f } }
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().aspectRatio(2.2f)
        .then(Modifier.pointerInputScelta { x -> onScegli(if (x < 0.36f) 0 else if (x > 0.64f) 2 else 1) })) {
        val w = size.width; val h = size.height
        drawRect(androidx.compose.ui.graphics.Color(0xFF2E9E3E))
        for (k in 0 until 6) if (k % 2 == 0) drawRect(androidx.compose.ui.graphics.Color(0xFF38B048), androidx.compose.ui.geometry.Offset(0f, h * k / 6f), androidx.compose.ui.geometry.Size(w, h / 6f))
        // Porta: pali, traversa, rete a quadretti
        val l = w * 0.14f; val rr = w * 0.86f; val top = h * 0.12f; val base = h * 0.52f
        val rete = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.45f)
        for (i in 0..14) { val x = l + (rr - l) * i / 14f; drawLine(rete, androidx.compose.ui.geometry.Offset(x, top), androidx.compose.ui.geometry.Offset(x, base), 1f) }
        for (j in 0..5) { val y = top + (base - top) * j / 5f; drawLine(rete, androidx.compose.ui.geometry.Offset(l, y), androidx.compose.ui.geometry.Offset(rr, y), 1f) }
        val palo = androidx.compose.ui.graphics.Color.White
        drawLine(palo, androidx.compose.ui.geometry.Offset(l, base), androidx.compose.ui.geometry.Offset(l, top), w * 0.018f)
        drawLine(palo, androidx.compose.ui.geometry.Offset(rr, base), androidx.compose.ui.geometry.Offset(rr, top), w * 0.018f)
        drawLine(palo, androidx.compose.ui.geometry.Offset(l, top), androidx.compose.ui.geometry.Offset(rr, top), w * 0.018f)
        // Portiere al centro (giallo) e pallone sul dischetto
        drawCircle(androidx.compose.ui.graphics.Color(0xFFFFD21F), h * 0.07f, androidx.compose.ui.geometry.Offset(w / 2f, base - h * 0.1f))
        val palla = androidx.compose.ui.geometry.Offset(w / 2f, h * 0.9f)
        drawCircle(palo, h * 0.045f, palla); drawCircle(androidx.compose.ui.graphics.Color.Black, h * 0.045f, palla, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        // Tre frecce blu che pulsano verso sinistra, centro e destra
        val pulsa = 0.5f + 0.5f * kotlin.math.sin(tempo.value * 6f)
        listOf(0.28f, 0.5f, 0.72f).forEach { fx ->
            val fine = androidx.compose.ui.geometry.Offset(w * fx, base - h * 0.16f)
            val dx = fine.x - palla.x; val dy = fine.y - palla.y
            val len = kotlin.math.hypot(dx, dy); val ux = dx / len; val uy = dy / len
            for (n in 0 until 3) {   // tre frecce in fila, come in ISS
                val c = androidx.compose.ui.geometry.Offset(palla.x + dx * (0.25f + n * 0.25f), palla.y + dy * (0.25f + n * 0.25f))
                val sz = h * 0.07f
                val punta = androidx.compose.ui.geometry.Offset(c.x + ux * sz, c.y + uy * sz)
                val sx = androidx.compose.ui.geometry.Offset(c.x - uy * sz * 0.8f, c.y + ux * sz * 0.8f)
                val dxp = androidx.compose.ui.geometry.Offset(c.x + uy * sz * 0.8f, c.y - ux * sz * 0.8f)
                val path = androidx.compose.ui.graphics.Path().apply { moveTo(punta.x, punta.y); lineTo(sx.x, sx.y); lineTo(dxp.x, dxp.y); close() }
                val acceso = ((tempo.value * 4f).toInt() % 3) == n
                drawPath(path, if (acceso) androidx.compose.ui.graphics.Color(0xFF7FB2FF) else androidx.compose.ui.graphics.Color(0xFF2F5BD8).copy(alpha = 0.75f + 0.25f * pulsa))
                drawPath(path, androidx.compose.ui.graphics.Color(0xFF0D1F6B), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
            }
        }
    }
    Text(if (tuTiri) "Tocca una freccia per tirare." else "Tocca una freccia: il portiere si tuffa da quella parte.", fontSize = 12.sp)
}

/** Tocco sul riquadro: [scelta] riceve la x del tocco da 0 a 1. */
private fun Modifier.pointerInputScelta(scelta: (Float) -> Unit): Modifier =
    this.then(Modifier.pointerInput(Unit) { detectTapGestures { o -> scelta(o.x / size.width) } })

/**
 * Parata giocabile (miglioria 14, 07/12): tiro in porta dell'avversario. Hai 4 secondi per scegliere il tuffo
 * toccando una freccia; se non scegli, decide il computer.
 */
@Composable
fun ParataLiveDialog(pa: it.androcalcio.engine.LiveMatch.ParataInAttesa, onScegli: (Int) -> Unit) {
    val scelto = androidx.compose.runtime.remember(pa) { androidx.compose.runtime.mutableStateOf(false) }
    val resta = androidx.compose.runtime.produceState(4f, pa) {
        val t0 = System.nanoTime()
        while (value > 0f) { androidx.compose.runtime.withFrameNanos { value = (4f - (it - t0) / 1e9f).coerceAtLeast(0f) } }
        if (!scelto.value) { scelto.value = true; onScegli(-1) }
    }
    fun scegli(i: Int) { if (!scelto.value) { scelto.value = true; onScegli(i) } }
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text("🧤 Tiro di ${pa.tiratore?.name ?: "un attaccante"}!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Dove si tuffa il tuo portiere? ${"%.1f".format(resta.value)} s", fontSize = 14.sp)
                FrecceMira(false) { scegli(it) }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { scegli(-1) }) { Text("Decide il computer") } }
    )
}

/**
 * Piazzati giocabili (Marco 09/12): punizione diretta o calcio d'angolo della tua squadra. Indizio in alto (giusto 2 volte
 * su 3), 8 secondi per scegliere, poi decide il computer. Punizione: a giro o secco, poi freccia. Angolo: tocca un bersaglio.
 */
@Composable
fun PiazzatoLiveDialog(pz: it.androcalcio.engine.LiveMatch.PiazzatoInAttesa, onScegli: (Int) -> Unit) {
    val durata = it.androcalcio.engine.PiazzatiGiocabili.SECONDI
    val scelto = androidx.compose.runtime.remember(pz) { androidx.compose.runtime.mutableStateOf(false) }
    val giro = androidx.compose.runtime.remember(pz) { androidx.compose.runtime.mutableStateOf(true) }
    val resta = androidx.compose.runtime.produceState(durata, pz) {
        val t0 = System.nanoTime()
        while (value > 0f) { androidx.compose.runtime.withFrameNanos { value = (durata - (it - t0) / 1e9f).coerceAtLeast(0f) } }
        if (!scelto.value) { scelto.value = true; onScegli(-1) }
    }
    fun scegli(i: Int) { if (!scelto.value) { scelto.value = true; onScegli(i) } }
    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        title = { Text(if (pz.angolo) "🎯 Calcio d'angolo!" else "🎯 Punizione!") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Batte ${pz.battitore.name}. ${"%.1f".format(resta.value)} s", fontSize = 14.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("💡", fontSize = 13.sp)
                    Text(pz.indizio, fontSize = 13.sp, color = androidx.compose.ui.graphics.Color(0xFFFFD21F))
                }
                if (pz.angolo) {
                    MiraAngolo { scegli(it) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Primo palo", "Centro", "Secondo palo").forEachIndexed { i, n ->
                            Button(onClick = { scegli(i) }, modifier = Modifier.weight(1f)) { Text(n, fontSize = 11.sp) }
                        }
                    }
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("A giro" to true, "Tiro secco" to false).forEach { (n, g) ->
                            if (giro.value == g) Button(onClick = { giro.value = g }, modifier = Modifier.weight(1f)) { Text("✓ $n", fontSize = 12.sp) }
                            else androidx.compose.material3.OutlinedButton(onClick = { giro.value = g }, modifier = Modifier.weight(1f)) { Text(n, fontSize = 12.sp) }
                        }
                    }
                    FrecceMira(true) { lato -> scegli(lato + if (giro.value) 0 else 3) }
                }
            }
        },
        confirmButton = { androidx.compose.material3.TextButton(onClick = { scegli(-1) }) { Text("Decide il computer") } }
    )
}

/** Area di rigore vista dall'alto con tre bersagli gialli: primo palo (vicino alla bandierina), centro, secondo palo. */
@Composable
private fun MiraAngolo(onScegli: (Int) -> Unit) {
    val tempo = androidx.compose.runtime.produceState(0f) { val t0 = System.nanoTime(); while (true) androidx.compose.runtime.withFrameNanos { value = (it - t0) / 1e9f } }
    androidx.compose.foundation.Canvas(Modifier.fillMaxWidth().aspectRatio(2.2f)
        .then(Modifier.pointerInputScelta { x -> onScegli(if (x < 0.4f) 0 else if (x > 0.62f) 2 else 1) })) {
        val w = size.width; val h = size.height
        val bianco = androidx.compose.ui.graphics.Color.White
        drawRect(androidx.compose.ui.graphics.Color(0xFF2E9E3E))
        for (k in 0 until 6) if (k % 2 == 0) drawRect(androidx.compose.ui.graphics.Color(0xFF38B048), androidx.compose.ui.geometry.Offset(w * k / 6f, 0f), androidx.compose.ui.geometry.Size(w / 6f, h))
        // Linea di fondo in alto, area grande e piccola, porta
        drawLine(bianco, androidx.compose.ui.geometry.Offset(0f, h * 0.08f), androidx.compose.ui.geometry.Offset(w, h * 0.08f), 2f)
        drawRect(bianco, androidx.compose.ui.geometry.Offset(w * 0.18f, h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.62f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        drawRect(bianco, androidx.compose.ui.geometry.Offset(w * 0.36f, h * 0.08f), androidx.compose.ui.geometry.Size(w * 0.28f, h * 0.2f), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        drawLine(bianco, androidx.compose.ui.geometry.Offset(w * 0.43f, h * 0.05f), androidx.compose.ui.geometry.Offset(w * 0.57f, h * 0.05f), w * 0.012f)
        // Bandierina e pallone in basso a sinistra (si batte da lì)
        val pal = androidx.compose.ui.geometry.Offset(w * 0.03f, h * 0.1f)
        drawLine(androidx.compose.ui.graphics.Color(0xFFFFD21F), pal, pal.copy(y = pal.y - h * 0.08f), 2f)
        drawCircle(bianco, h * 0.035f, pal)
        // Tre bersagli che pulsano
        val pulsa = 0.5f + 0.5f * kotlin.math.sin(tempo.value * 6f)
        listOf(0.2f, 0.42f, 0.24f).forEachIndexed { i, fy ->
            val c = androidx.compose.ui.geometry.Offset(w * (if (i == 2) 0.62f else if (i == 0) 0.4f else 0.51f), h * fy)
            drawLine(androidx.compose.ui.graphics.Color(0xFF7FB2FF).copy(alpha = 0.6f), pal, c, 2f)
            drawCircle(androidx.compose.ui.graphics.Color(0xFFFFD21F).copy(alpha = 0.35f + 0.35f * pulsa), h * 0.09f, c)
            drawCircle(androidx.compose.ui.graphics.Color(0xFFFF8A00), h * 0.09f, c, style = androidx.compose.ui.graphics.drawscope.Stroke(3f))
        }
    }
    Text("Tocca un bersaglio: il cross va lì.", fontSize = 12.sp)
}

/** Aiuto dell'analista video sui rigori (lavoro 96): l'emoji a parte, così il testo si traduce. */
@Composable
private fun AiutoAnalista(testo: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("💡", fontSize = 13.sp)
        Text(testo, fontSize = 13.sp, color = androidx.compose.ui.graphics.Color(0xFFFFD21F))
    }
}
