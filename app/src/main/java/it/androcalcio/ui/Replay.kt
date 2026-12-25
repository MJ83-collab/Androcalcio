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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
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
    val tiro: ScenaTiro.Tiro?, val fermo: String?, val difensori: List<it.androcalcio.engine.Difesa.Reazione> = emptyList()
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
 * Lavoro 107 (Marco 14/12): a tutto schermo in orizzontale, senza bande nere; regia automatica delle telecamere
 * (larga, poi dietro chi tira, poi seconda visione vicina al rallentatore) e pulsante 🎥 per sceglierla a mano.
 * Comandi in una fascia che si nasconde da sola: tocca il campo per farli ricomparire.
 */
@Composable
fun ReplayGol(e: MatchEvent, m: LiveMatch, pubblico: it.androcalcio.ui.components.TifoVista? = null, onChiudi: () -> Unit) {
    var vel by remember { mutableFloatStateOf(1f) }
    var inPausa by remember { mutableStateOf(false) }
    val velOra = androidx.compose.runtime.rememberUpdatedState(vel)
    val pausaOra = androidx.compose.runtime.rememberUpdatedState(inPausa || StilePartita.prepara)
    // Azione da rigiocare: senza percorso si parte da metà campo e si tira dal punto del gol
    val azione = remember(e) {
        if (e.percorso.size >= 2) e
        else e.copy(percorso = listOf((if (e.home) 0.55f else 0.45f) to 0.5f) + e.percorso.ifEmpty { listOf(e.x to e.y) })
    }
    val registro = remember(e) { ArrayList<FotoReplay>() }
    var registrato by remember(e) { mutableStateOf(false) }
    var tReg by remember(e) { mutableFloatStateOf(0f) }
    var visto by remember(e) { mutableStateOf(false) }   // la scena del tiro è cominciata
    var inizioTiro by remember(e) { mutableStateOf<Float?>(null) }   // secondo del replay in cui parte il tiro
    var seconda by remember(e) { mutableStateOf(false) }   // seconda visione: moviola vicina al rallentatore
    // Telecamera: null = regia automatica; altrimenti fissa (pulsante 🎥). Vista 3D o 2D solo per questo replay.
    var camManuale by remember { mutableStateOf<Telecamera.Tipo?>(null) }
    var in3D by remember { mutableStateOf(Vista3D.attiva) }
    var comandi by remember { mutableStateOf(true) }
    var tocchi by remember { mutableStateOf(0) }
    LaunchedEffect(comandi, tocchi) { if (comandi) { kotlinx.coroutines.delay(3500); comandi = false } }
    // Pubblico nel replay: la festa parte quando la palla arriva in porta, col risultato di quel minuto
    var golNs by remember(e) { mutableStateOf(0L) }
    LaunchedEffect(e, inizioTiro != null) {
        if (inizioTiro != null && golNs == 0L) { kotlinx.coroutines.delay(1000); golNs = System.nanoTime() }
    }
    val golFinora = m.events.filter { ev -> ev.type == it.androcalcio.engine.EventType.GOAL && ev.minute <= e.minute }
    val tifo = pubblico?.copy(spettacolo = pubblico.spettacolo?.copy(golNs = golNs, golDiCasa = e.home,
        golCasa = golFinora.count { it.home }, golOspiti = golFinora.count { !it.home }, minuto = e.minute))
    // Prima visione: palla simulata e registrata
    val palla = rememberPalla(listOf(azione), azione.minute, m.possessoCasa, false, m.homeF, m.awayF,
        inPausa = inPausa || StilePartita.prepara, scalaTempo = vel, partenza = Offset(azione.percorso.first().first, azione.percorso.first().second))
    val pallaOra = androidx.compose.runtime.rememberUpdatedState(palla)
    val registra: (Float, List<Offset>) -> Unit = registra@{ dt, pos ->
        if (registrato) return@registra
        val s = pallaOra.value.sim ?: return@registra
        val p = pallaOra.value
        tReg += dt
        registro.add(FotoReplay(tReg, pos.toList(), s.x + s.dx, s.y + s.dy, s.z, p.attacco, p.scia.toList(), p.inVolo, s.scenaTiro, s.fermo, s.reazioni))
        if (s.scenaTiro != null) { visto = true; if (inizioTiro == null && s.scenaTiro!!.t >= 0f) inizioTiro = tReg }   // il tocco, non la rincorsa
        // fine: finita la scena del tiro (tuffo, rete, reazione), o 40 s di sicurezza
        if ((visto && s.scenaTiro == null) || tReg > 40f) registrato = true
    }
    // Moviola sulla registrazione: finita la prima visione parte da sola la seconda, vicina e al rallentatore
    var t by remember(e) { mutableFloatStateOf(0f) }
    val vetrina = remember(e) { PallonePista() }
    var foto by remember(e) { mutableStateOf<FotoReplay?>(null) }
    LaunchedEffect(e, registrato) {
        if (!registrato) return@LaunchedEffect
        t = it.androcalcio.engine.RegiaReplay.inizioMoviola(inizioTiro, tReg)
        vel = it.androcalcio.engine.RegiaReplay.RALLENTATORE
        seconda = true
        var ultimo = 0L
        while (true) androidx.compose.runtime.withFrameNanos { ns ->
            if (ultimo != 0L && !pausaOra.value) t = (t + (ns - ultimo) / 1e9f * velOra.value).coerceIn(0f, tReg)
            ultimo = ns
            fotoAl(registro, t)?.let { f -> vetrina.ripristina(f.x, f.y, f.z, f.tiro, f.fermo, f.difensori); foto = f }
        }
    }
    val f = if (registrato) (foto ?: registro.lastOrNull()) else null
    val auto = it.androcalcio.engine.RegiaReplay.inquadratura(seconda, if (registrato) t else tReg, inizioTiro)
    val cam = camManuale ?: when (auto) {
        it.androcalcio.engine.RegiaReplay.Cam.LARGA -> Telecamera.Tipo.TV
        it.androcalcio.engine.RegiaReplay.Cam.DIETRO -> Telecamera.Tipo.DIETRO
        it.androcalcio.engine.RegiaReplay.Cam.VICINA -> Telecamera.Tipo.VICINA
    }

    // Tutto schermo in orizzontale: lo schermo torna com'era alla chiusura
    val ctx = androidx.compose.ui.platform.LocalContext.current
    androidx.compose.runtime.DisposableEffect(Unit) {
        val att = ctx.attivitaReplay()
        val prima = att?.requestedOrientation
        att?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        onDispose { if (att != null && prima != null) att.requestedOrientation = prima }
    }
    androidx.compose.ui.window.Dialog(onDismissRequest = onChiudi,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        val vista = androidx.compose.ui.platform.LocalView.current
        LaunchedEffect(vista) {
            (vista.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window?.let { w ->
                w.setLayout(android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT)
                androidx.core.view.WindowCompat.getInsetsController(w, w.decorView).apply {
                    systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
                }
            }
        }
        val c = m.meteo
        val ora = c?.let { Meteo.alMinuto(it, e.minute) }
        androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().background(Color.Black)) {
            val pieno = Modifier.fillMaxSize()
            // 24/12: col tabellone il replay usa lo stile scelto (anche 83Kfake), non più sempre retroHD
            val gol = e.minute
            val tabellone = if (StilePartita.in83K) it.androcalcio.ui.components.Hud3D(m.home, m.away,
                m.events.count { g -> g.type == it.androcalcio.engine.EventType.GOAL && g.home && g.minute <= gol },
                m.events.count { g -> g.type == it.androcalcio.engine.EventType.GOAL && !g.home && g.minute <= gol }, "", "") else null
            if (f == null) MangaPitch(m.home, m.away, palla.x, palla.y, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), palla.attacco, palla.scia, palla.quota, palla.inVolo,
                ora?.first, ora?.second, m.lineH, m.lineA, palla.sim,
                m.homePiano?.ruoliNonPoss.orEmpty(), m.awayPiano?.ruoliNonPoss.orEmpty(),
                vista3D = in3D, hud3D = tabellone, sera = c?.sera == true,
                usura = c?.let { Meteo.usuraPartita(it, e.minute) } ?: 0f, pozze = c?.let { Meteo.pozzanghere(it, e.minute) } ?: 0,
                neve = c?.let { Meteo.neveATerra(it, e.minute) } ?: 0f,
                tatticaCasa = it.androcalcio.engine.Cervello.Tattica.di(m.pressH, m.lineH, m.ampH, m.mH),
                tatticaOspiti = it.androcalcio.engine.Cervello.Tattica.di(m.pressA, m.lineA, m.ampA, m.mA),
                spostamentiCasa = spostamentiDi(m, true), spostamentiOspiti = spostamentiDi(m, false),
                tattiche = remember(m, e) { m.interpretazione(true) to m.interpretazione(false) },
                riquadro = pieno, ritmo = if (inPausa || StilePartita.prepara) 0f else vel, registra = registra, telecamera = cam, tifo = tifo)
            else MangaPitch(m.home, m.away, f.x, f.y, m.homeF, m.awayF, m.xiH.toList(), m.xiA.toList(), f.attacco, f.scia, f.z, f.inVolo,
                ora?.first, ora?.second, m.lineH, m.lineA, vetrina,
                vista3D = in3D, hud3D = tabellone, sera = c?.sera == true,
                usura = c?.let { Meteo.usuraPartita(it, e.minute) } ?: 0f, pozze = c?.let { Meteo.pozzanghere(it, e.minute) } ?: 0,
                neve = c?.let { Meteo.neveATerra(it, e.minute) } ?: 0f,
                riquadro = pieno, ritmo = if (inPausa || StilePartita.prepara) 0f else vel, fotogramma = f.pos, tifo = tifo, telecamera = cam)
            // Tocco sul campo: mostra o nasconde i comandi
            androidx.compose.foundation.layout.Box(Modifier.fillMaxSize().clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }, indication = null) {
                comandi = !comandi; tocchi++
            })
            // In alto a sinistra: REPLAY che lampeggia (come ISS) e minuto; seconda visione = moviola
            val acceso = (System.currentTimeMillis() / 500) % 2 == 0L
            Row(Modifier.align(androidx.compose.ui.Alignment.TopStart).padding(start = 8.dp, top = if (tabellone != null) 40.dp else 8.dp)
                .background(Color(0xCC0A1440), androidx.compose.foundation.shape.RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("◉ REPLAY", color = if (acceso) Color(0xFFFF5252) else Color(0xFF5A1A1A), fontSize = 13.sp,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Black, fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
                Text("  ${etichettaMinuto(e.minute)}'" + if (seconda) " · MOVIOLA" else "", color = Color.White, fontSize = 12.sp, maxLines = 1)
            }
            // In alto a destra: Salta, sempre visibile
            TextButton(onClick = onChiudi, modifier = Modifier.align(androidx.compose.ui.Alignment.TopEnd).padding(4.dp)
                .background(Color(0xCC000000), androidx.compose.foundation.shape.RoundedCornerShape(6.dp))) {
                Text("Salta replay ⏭", color = Color.White, fontSize = 13.sp)
            }
            // In basso: comandi della moviola e telecamera (si nascondono da soli)
            if (comandi) Row(Modifier.align(androidx.compose.ui.Alignment.BottomCenter).fillMaxWidth()
                .background(Color(0xB3000000)).padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                val bianco = Color.White
                fun tocca(a: () -> Unit) { a(); tocchi++ }
                TextButton(onClick = { tocca { t = (t - 1f).coerceAtLeast(0f) } }, enabled = registrato) { Text("‹ 1 s", color = bianco) }
                TextButton(onClick = { tocca { inPausa = !inPausa } }) { Text(if (inPausa) "▶" else "⏸", color = bianco) }
                TextButton(onClick = { tocca { t = (t + 1f).coerceAtMost(tReg) } }, enabled = registrato) { Text("1 s ›", color = bianco) }
                listOf(1f to "×1", 0.5f to "×½", 0.25f to "×¼").forEach { (v, nome) ->
                    TextButton(onClick = { tocca { vel = v } }) {
                        Text(nome, color = if (vel == v) Color(0xFFFFD21F) else bianco,
                            fontWeight = if (vel == v) androidx.compose.ui.text.font.FontWeight.ExtraBold else null)
                    }
                }
                TextButton(onClick = { tocca { t = 0f; inPausa = false; seconda = false; vel = 1f } }, enabled = registrato) { Text("Rivedi", color = bianco) }
                // 🎥 Auto → ISS → TV → Alta → Dietro → Vicina → Auto (solo per questo replay)
                if (in3D) TextButton(onClick = { tocca {
                    val tipi = Telecamera.Tipo.values()
                    camManuale = when (val ora2 = camManuale) { null -> tipi.first(); tipi.last() -> null; else -> tipi[ora2.ordinal + 1] }
                } }) { Text("🎥 " + (camManuale?.nome ?: "Auto"), color = bianco) }
                TextButton(onClick = { tocca { in3D = !in3D } }) { Text(if (in3D) "2D" else "3D", color = bianco) }
            }
        }
    }
}

/** Activity che ospita la schermata (per girare lo schermo durante il replay). */
private fun android.content.Context.attivitaReplay(): android.app.Activity? {
    var c: android.content.Context? = this
    while (c is android.content.ContextWrapper) { if (c is android.app.Activity) return c; c = c.baseContext }
    return null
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
