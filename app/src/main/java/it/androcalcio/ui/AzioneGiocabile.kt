package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Comandi
import it.androcalcio.engine.Giocata
import it.androcalcio.engine.LiveMatch
import it.androcalcio.engine.Portieri
import it.androcalcio.engine.ScenaTiro
import it.androcalcio.ui.components.LocalAvatarModificati
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Hud3D
import it.androcalcio.ui.components.Omino3D
import it.androcalcio.ui.components.SegnaliFx
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.TifoVista

/**
 * L'occasione giocata da te (riscritta il 25/12 sera, Marco: "non deve cambiare motore grafico, comandi come i giochi di oggi").
 * Stesso campo della partita: stile scelto (83Kfake o retroHD), stessa telecamera, divise, volti, stadio, luce e tabellone. Le regole sono in engine/Giocata.
 * Leva libera nella metà sinistra: nasce dove metti il dito. A destra i tasti; tiro e passaggio si caricano tenendo premuto.
 */
@Composable
internal fun AzioneGiocabile(a: LiveMatch.AzioneInAttesa, casa: Team, ospiti: Team, golCasa: Int, golOspiti: Int, minuto: String, sera: Boolean, tifo: TifoVista?, onFine: (Int, Player?) -> Unit) {
    val g = remember(a) { Giocata(a.casaAttacca, a.tuAttacchi, a.tiratore, a.giocatori, a.difensori, a.pGoal, a.y) }
    var tick by remember(a) { mutableIntStateOf(0) }
    val fineOra by rememberUpdatedState(onFine)
    val moderno = StilePartita.in83K
    DisposableEffect(moderno) { if (moderno) StilePartita.scenaSopra++; onDispose { if (moderno) StilePartita.scenaSopra-- } }
    // controller: stesse azioni dei tasti a video, più quelle di FC 27
    val lettore = remember(a) { Comandi.Lettore({ Controller.mappa }, { if (a.tuAttacchi) Comandi.Fase.ATTACCO else Comandi.Fase.DIFESA }) { az, giu -> g.azione(az, giu) } }
    val scattata = remember(a) { booleanArrayOf(false) }
    LaunchedEffect(a) {
        var prima = 0L; var attesa = 0f
        while (!g.chiusa) withFrameNanos { ns ->
            val dt = if (prima == 0L) 0.008f else ((ns - prima) / 1e9f).coerceIn(0.001f, 0.05f)
            prima = ns
            if (Controller.inUso) {
                val (x, y) = nelCampo(g, Controller.lx, Controller.ly); g.levaX = x; g.levaY = y
                // leva destra: un colpo secco sceglie l'uomo, poi deve tornare al centro
                val forte = kotlin.math.hypot(Controller.rx, Controller.ry)
                if (forte > 0.6f && !scattata[0]) { scattata[0] = true; val (u, v) = nelCampo(g, Controller.rx, Controller.ry); g.scegliVerso(u, v) } else if (forte < 0.3f) scattata[0] = false
            }
            // si parte quando lo stadio è pronto, dopo un attimo per guardare il campo
            if (!StilePartita.prepara) attesa += dt
            if (attesa > 0.6f) { val n = if (dt > 0.02f) 3 else 1; repeat(n) { g.passo(dt / n) } }
            tick++
        }
        fineOra(g.esito, g.marcatore)
    }
    val mappa = LocalAvatarModificati.current
    val vestiti = remember(casa.id, ospiti.id, mappa) { Vestiti(casa, ospiti, mappa) }
    val base = remember(a, vestiti) { g.uomini.map { u -> val diCasa = (u.posto < 11) == a.casaAttacca
        vestiti.omino(u.chi, if (u.chi == null && u.posto % 11 == 0) 10 else u.posto % 11, diCasa, 0f, 0f, "", 0f, 0f).copy(mossa = null, verso = null) } }
    val hud = remember(golCasa, golOspiti, minuto) { Hud3D(casa, ospiti, golCasa, golOspiti, minuto, "") }
    Dialog(onDismissRequest = {}, properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnBackPress = false, dismissOnClickOutside = false)) {
        AgganciaFinestra()
        AscoltaController(tutto = true) { t, giu -> lettore.evento(t, giu); true }
        Box(Modifier.fillMaxSize().background(Color.Black).pointerInput(Unit) { awaitEachGesture { awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial); if (Controller.inUso) { Controller.inUso = false; lettore.rilasciaTutto(); g.levaX = 0f; g.levaY = 0f } } }) {
            @Suppress("UNUSED_VARIABLE") val t = tick
            val tiro = g.tiro
            val inMano = tiro != null && tiro.esito == ScenaTiro.Esito.PARATA && tiro.t >= tiro.volo && Portieri.trattiene(tiro)
            Campo3D(g.uomini.mapIndexed { i, u -> disegna(g, u, base[i], tiro) }, Offset((g.px / 105f - g.dir * 0.14f).coerceIn(0.05f, 0.95f), if (g.py > 34f) 0.30f else 0.70f),
                g.px / 105f, g.py / 68f, (g.pz / it.androcalcio.ui.components.QUOTA_MAX).coerceIn(0f, 1f), Modifier.fillMaxSize(), riempi = true, hud = hud, proporzioniIss = false, largo = true,
                sera = sera, tifo = tifo, attaccoCasa = a.casaAttacca, reteCasaAttacca = a.casaAttacca, rete = tiro?.rete ?: 0f,
                tiene = if (inMano) base[11].id else 0L,
                segnali = SegnaliFx(tiro, null, null, it.androcalcio.engine.Vento.CALMO, golDiCasa = a.casaAttacca))
            // leva: tutta la metà sinistra dello schermo (col controller in mano spariscono leva e tasti: basta un tocco per riaverli)
            if (!Controller.inUso) Leva(Modifier.align(Alignment.BottomStart).fillMaxHeight(0.82f).fillMaxWidth(0.46f)) { x, y ->
                val (u, v) = nelCampo(g, x, y); g.levaX = u; g.levaY = v
            }
            Column(Modifier.align(Alignment.TopCenter).padding(top = 34.dp).background(Color(0xA6000000), RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                val fine = g.fine
                if (fine != null) Text(fine, color = Color(0xFFFFD600), fontSize = 26.sp, fontWeight = FontWeight.Black)
                else Text(if (a.tuAttacchi) "TOCCA A TE: ATTACCA!" else "TOCCA A TE: DIFENDI!", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                if (fine == null) Text("${(if (a.casaAttacca) casa else ospiti).shortName} all'attacco · ${(g.massimo - g.tempo).toInt().coerceAtLeast(0)} s", color = Color.White, fontSize = 11.sp)
            }
            if (Controller.inUso) Legenda(g, a.tuAttacchi, Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp))
            Box(Modifier.align(Alignment.TopEnd).padding(top = 40.dp, end = 12.dp)) { Tasto("AUTO", Color(0xFF6B7280), 44, 0f, Modifier, { g.premi('L') }) }
            // tasti a destra, sotto il pollice
            if (!Controller.inUso) Box(Modifier.align(Alignment.BottomEnd).padding(end = 18.dp, bottom = 22.dp).size(236.dp, 226.dp)) {
                fun c(t: Char) = if (g.tasto == t) g.carica else 0f
                Tasto(if (a.tuAttacchi) "TIRO" else "SCIVOLATA", Color(0xFFE03131), 82, c('T'), Modifier.align(Alignment.CenterEnd), { g.premi('T') }, { g.lascia('T') })
                Tasto(if (a.tuAttacchi) "PASSAGGIO" else "CONTRASTO", Color(0xFF2F9E44), 78, c('P'), Modifier.align(Alignment.BottomCenter), { g.premi('P') }, { g.lascia('P') })
                Tasto(if (a.tuAttacchi) "FILTRANTE" else "CAMBIA", Color(0xFF1C7ED6), 68, c('F'), Modifier.align(Alignment.TopCenter), { g.premi('F') }, { g.lascia('F') })
                Tasto("SCATTO", Color(0xFFF08C00), 68, 0f, Modifier.align(Alignment.CenterStart), { g.scatta = true }, { g.scatta = false })
            }
        }
    }
}

/** Dallo schermo al campo: dalla telecamera "Dietro" l'alto è la porta da attaccare; dalle altre è il lato lontano. */
private fun nelCampo(g: Giocata, x: Float, y: Float): Pair<Float, Float> = if (Telecamera.tipo == Telecamera.Tipo.DIETRO) -y * g.dir to -x * g.dir else x to -y

/** Col controller: i quattro comandi principali in una riga, e la potenza mentre carichi. */
@Composable
private fun Legenda(g: Giocata, attacco: Boolean, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (g.tasto != ' ') Box(Modifier.padding(bottom = 6.dp).size(180.dp, 9.dp).clip(RoundedCornerShape(5.dp)).background(Color(0x99000000))) {
            Box(Modifier.fillMaxHeight().fillMaxWidth(g.carica.coerceIn(0.02f, 1f)).background(if (g.carica < 0.7f) Color(0xFF69DB7C) else if (g.carica < 0.92f) Color(0xFFFFE066) else Color(0xFFFF6B6B)))
        }
        Row(Modifier.background(Color(0x8C000000), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            val voci = if (attacco) listOf(Comandi.Azione.PASSAGGIO to "PASSAGGIO", Comandi.Azione.TIRO to "TIRO", Comandi.Azione.FILTRANTE to "FILTRANTE", Comandi.Azione.SCATTO to "SCATTO")
                else listOf(Comandi.Azione.CONTRASTO to "CONTRASTO", Comandi.Azione.SCIVOLATA to "SCIVOLATA", Comandi.Azione.CAMBIA to "CAMBIA", Comandi.Azione.SCATTO_DIF to "SCATTO")
            for ((az, nome) in voci) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) { ComboDisegnata(Controller.mappa.getValue(az), piccolo = true); Text(nome, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
        }
    }
}

/** Un uomo della giocata come lo disegna il campo: posizione, direzione, gesto; chi tira e chi para con le stesse scene della partita. */
private fun disegna(g: Giocata, u: Giocata.Uomo, o: Omino3D, t: ScenaTiro.Tiro?): Omino3D {
    val q = o.copy(x = u.x / 105f, y = u.y / 68f, verso = u.guarda, mio = u.posto == g.scelto && g.fine == null && t == null)
    if (u.posto == 11 && t != null && t.t < ScenaTiro.DURATA) {
        if (Portieri.guarda(t) || Portieri.attende(t)) return q.copy(marca = true, verso = Portieri.direzione(t))
        val sec = Portieri.secondi(t); val mo = Portieri.mossa(t); val gol = t.esito == ScenaTiro.Esito.GOL
        return q.copy(forza = Animazioni.Gesto.TUFFO, forzaT = sec ?: 2.7f,
            mossa = if (sec == null || (gol && mo.lati && sec > 1.45f)) (if (gol) "seduto_gol" else "pronto") else mo.nome, mossaK = if (sec == null) 0.3f else sec / mo.durata, mossaLati = mo.lati,
            verso = Portieri.direzione(t), forzaLato = Portieri.lato(t), forzaAlto = t.alto, forzaStile = ScenaTiro.stileParata(t),
            forzaEsito = when (t.esito) { ScenaTiro.Esito.GOL -> 0; ScenaTiro.Esito.PARATA -> 1; else -> 2 })
    }
    if (u.gesto == Animazioni.Gesto.NESSUNO) return q
    val durata = if (u.gesto == Animazioni.Gesto.CALCIO) 0.7f else u.gesto.durata
    return q.copy(forza = u.gesto, forzaT = (u.gestoT / durata).coerceIn(0f, 1f))
}

/** Tasto tondo: risponde appena lo tocchi; [carica] 0..1 disegna la potenza tutt'intorno (verde, giallo, rosso). */
@Composable
private fun Tasto(etichetta: String, colore: Color, lato: Int, carica: Float, modifier: Modifier, giu: () -> Unit, su: () -> Unit = {}) {
    val giuOra by rememberUpdatedState(giu)
    val suOra by rememberUpdatedState(su)
    var premuto by remember { mutableStateOf(false) }
    Box(modifier.size(lato.dp).clip(CircleShape).background(colore.copy(alpha = if (premuto) 0.95f else 0.62f))
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false); premuto = true; giuOra()
                try { waitForUpOrCancellation() } finally { premuto = false; suOra() }
            }
        }, contentAlignment = Alignment.Center) {
        if (carica > 0f) Canvas(Modifier.fillMaxSize()) {
            val w = 7.dp.toPx()
            drawArc(if (carica < 0.7f) Color(0xFFB2F2BB) else if (carica < 0.92f) Color(0xFFFFE066) else Color(0xFFFF6B6B), -90f, 360f * carica, false, Offset(w / 2, w / 2), Size(size.width - w, size.height - w), style = Stroke(w))
        }
        Text(etichetta, color = Color.White, fontSize = if (lato < 50) 10.sp else 11.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}

/** Leva libera: il centro nasce dove appoggi il dito e lo segue se esci dal bordo, così il pollice non perde mai il comando. x a destra, y in giù, -1..1. */
@Composable
private fun Leva(modifier: Modifier, onDir: (Float, Float) -> Unit) {
    val cb by rememberUpdatedState(onDir)
    var centro by remember { mutableStateOf<Offset?>(null) }
    var dito by remember { mutableStateOf(Offset.Zero) }
    Box(modifier.pointerInput(Unit) {
        val r = 58.dp.toPx()
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            var c = down.position; centro = c; dito = c; cb(0f, 0f)
            try {
                while (true) {
                    val ev = awaitPointerEvent()
                    val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    ch.consume()
                    var v = ch.position - c; val l = v.getDistance()
                    if (l > r) { c = ch.position - v * (r / l); centro = c; v = ch.position - c }
                    dito = ch.position; cb(v.x / r, v.y / r)
                }
            } finally { centro = null; cb(0f, 0f) }
        }
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val r = 58.dp.toPx(); val c = centro ?: Offset(r + 34.dp.toPx(), size.height - r - 34.dp.toPx())
            drawCircle(Color.White.copy(alpha = if (centro == null) 0.10f else 0.20f), r, c)
            drawCircle(Color.White.copy(alpha = 0.45f), r, c, style = Stroke(2.dp.toPx()))
            drawCircle(Color.White.copy(alpha = if (centro == null) 0.35f else 0.85f), r * 0.42f, if (centro == null) c else dito)
        }
    }
}
