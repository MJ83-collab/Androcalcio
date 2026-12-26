package it.androcalcio.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Team
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.theme.PcTitle
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.cos

private val Ink = Color(0xFF111111)

/**
 * Scene prima del fischio d'inizio, in stile fumetto. Solo scena: non cambiano il gioco.
 * Monetina: scegli testa o croce, la moneta gira; chi vince decide calcio d'inizio o lato del campo.
 */
@Composable
fun MonetinaScena(mia: Team, avversaria: Team, onFine: () -> Unit) {
    var fase by remember { mutableStateOf(0) }            // 0 scelta, 1 lancio, 2 esito, 3 conclusione
    var miaTesta by remember { mutableStateOf(true) }
    val esitoTesta = remember { kotlin.random.Random.Default.nextBoolean() }
    val vinto = miaTesta == esitoTesta
    var frase by remember { mutableStateOf("") }
    val giro = remember { Animatable(0f) }
    val avversariaScegliePrima = remember { kotlin.random.Random.Default.nextBoolean() }

    LaunchedEffect(fase) {
        when (fase) {
            1 -> { giro.animateTo(1f, tween(1800, easing = FastOutSlowInEasing)); fase = 2 }
            3 -> { delay(1400); onFine() }
        }
    }
    // Tre giri interi finiscono su testa, tre e mezzo su croce
    val angolo = Math.toRadians((giro.value * (if (esitoTesta) 1080.0 else 1260.0)))
    val faccia = if (cos(angolo) >= 0) "TESTA" else "CROCE"
    val c1 = Color(mia.colorPrimary)

    Box(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.align(Alignment.Center).verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Titolo("SORTEGGIO", Color(0xFFFFE23D), -4f)
            Text("${mia.name} – ${avversaria.name}", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, textAlign = TextAlign.Center)
            Box(
                Modifier.size(130.dp).graphicsLayer { scaleY = (abs(cos(angolo)).toFloat()).coerceAtLeast(0.06f) }
                    .background(Color(0xFFFFC107), CircleShape).border(6.dp, Ink, CircleShape),
                contentAlignment = Alignment.Center
            ) { Text(faccia, color = Ink, fontFamily = PcTitle, fontSize = 22.sp) }

            when (fase) {
                0 -> {
                    Text("Scegli: testa o croce?", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PcAction(onClick = { miaTesta = true; fase = 1 }) { Text("TESTA") }
                        PcAction(onClick = { miaTesta = false; fase = 1 }) { Text("CROCE") }
                    }
                }
                1 -> Text("La moneta gira...", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                2 -> {
                    Text("È uscita ${if (esitoTesta) "TESTA" else "CROCE"}!", color = c1, fontFamily = PcTitle, fontSize = 26.sp)
                    if (vinto) {
                        Text("Hai vinto il sorteggio! Cosa scegli?", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PcAction(onClick = { frase = "${mia.name} batte il calcio d'inizio"; fase = 3 }) { Text("CALCIO D'INIZIO") }
                            PcAction(onClick = { frase = "${mia.name} sceglie il lato: ${avversaria.name} batte il calcio d'inizio"; fase = 3 }) { Text("LATO") }
                        }
                    } else {
                        val scelta = if (avversariaScegliePrima) "il calcio d'inizio" else "il lato del campo"
                        Text("Ha vinto ${avversaria.name}: sceglie $scelta.", color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, textAlign = TextAlign.Center)
                        PcAction(onClick = {
                            frase = if (avversariaScegliePrima) "${avversaria.name} batte il calcio d'inizio" else "${avversaria.name} sceglie il lato: ${mia.name} batte il calcio d'inizio"
                            fase = 3
                        }) { Text("OK") }
                    }
                }
                else -> Text(frase, color = Ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Titolo con il contorno nero, leggermente inclinato come nei fumetti. */
@Composable
internal fun Titolo(testo: String, colore: Color, inclina: Float, dimensione: Int = 44) {
    Box(Modifier.graphicsLayer { rotationZ = inclina }) {
        val base = TextStyle(fontFamily = PcTitle, fontSize = dimensione.sp, textAlign = TextAlign.Center)
        Text(testo, style = base.copy(color = Ink, drawStyle = androidx.compose.ui.graphics.drawscope.Stroke(width = 14f)))
        Text(testo, style = base.copy(color = colore))
    }
}

/**
 * Presentazione delle partite importanti: pannelli squadra, bandiere, titolo e "inni" (onde sonore disegnate, nessun audio).
 * Si chiude toccando il pulsante o da sola dopo qualche secondo.
 */
@Composable
fun PresentazioneScena(info: it.androcalcio.engine.Presentazione.Info, casa: Team, ospiti: Team, suoni: Boolean = true, onFine: () -> Unit) {
    val ctx = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val t = androidx.compose.animation.core.rememberInfiniteTransition(label = "inni")
    val fase by t.animateFloat(0f, 6.2832f,
        androidx.compose.animation.core.infiniteRepeatable(tween(1400, easing = androidx.compose.animation.core.LinearEasing)), label = "f")
    // Inno della squadra di casa, poi quello degli ospiti (solo audio generato, nessun file esterno)
    androidx.compose.runtime.DisposableEffect(Unit) {
        var player: android.media.MediaPlayer? = null
        val coda = listOf(casa.nazione, ospiti.nazione).map { n -> it.androcalcio.engine.Presentazione.innoDi(n) }
        fun avvia(i: Int) {
            if (!suoni || i >= coda.size) return
            val id = ctx.resources.getIdentifier(coda[i], "raw", ctx.packageName)
            if (id == 0) return
            player = try {
                android.media.MediaPlayer.create(ctx, id)?.apply { setOnCompletionListener { release(); avvia(i + 1) }; start() }
            } catch (e: RuntimeException) { null }
        }
        avvia(0)
        onDispose { try { player?.release() } catch (e: IllegalStateException) {} }
    }
    LaunchedEffect(Unit) { delay(12000); onFine() }
    Box(Modifier.fillMaxSize().background(Color(0xEE000000)).padding(16.dp), contentAlignment = Alignment.Center) {
        Column(Modifier.verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Titolo(info.turno.uppercase(), Color(0xFFFFD600), -3f, 36)
            Text(info.competizione, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
                style = TextStyle(fontSize = 16.sp))
            IngressoSquadre3D(casa, ospiti, Modifier.fillMaxWidth().height(170.dp))
            PannelloSquadra(casa, fase, 0f)
            Text("VS", color = Color.White, fontWeight = FontWeight.Black, style = TextStyle(fontSize = 22.sp))
            PannelloSquadra(ospiti, fase, 1.5f)
            Text("Inni delle squadre", color = Color(0xFFBBBBBB), style = TextStyle(fontSize = 12.sp))
            PcAction(onClick = onFine) { Text("AVANTI") }
        }
    }
}

@Composable
private fun PannelloSquadra(t: Team, fase: Float, sfasa: Float) {
    val c1 = Color(t.colorPrimary.toInt())
    val c2 = Color(t.colorSecondary.toInt())
    Column(Modifier.fillMaxWidth().background(c1).border(3.dp, Ink).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${flagOf(t.nazione)} ${t.name}".trim(), color = c2, fontWeight = FontWeight.Black, textAlign = TextAlign.Center,
            style = TextStyle(fontSize = 20.sp))
        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
            for (i in 0 until 16) {
                val h = 6f + 16f * abs(kotlin.math.sin(fase + sfasa + i * 0.5f))
                Box(Modifier.size(width = 5.dp, height = h.dp).background(c2))
            }
        }
    }
}

/**
 * Ingresso in campo (07/12, richiesta di Marco): le due squadre escono dal tunnel in fila indiana e si schierano
 * a centrocampo, con la telecamera 3D stile ISS. Solo scena: non cambia il gioco.
 */
@Composable
fun IngressoSquadre3D(casa: Team, ospiti: Team, modifier: Modifier = Modifier) {
    var t by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val zero = androidx.compose.runtime.withFrameNanos { it }
        while (true) androidx.compose.runtime.withFrameNanos { ns -> t = (ns - zero) / 1e9f }
    }
    // 24/12 (foto di Marco): nello stile 83Kfake anche l'ingresso è in 83Kfake; le due file escono dal lato delle panchine e si schierano
    if (StilePartita.in83K) { Ingresso83K(casa, ospiti, emptyList(), emptyList(), 0, modifier); return }
    val cc = Color(casa.colorPrimary.toInt()); var co = Color(ospiti.colorPrimary.toInt())
    if (abs(cc.red - co.red) + abs(cc.green - co.green) + abs(cc.blue - co.blue) < 0.45f) co = Color(ospiti.colorSecondary.toInt())
    val pelli = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B), Color(0xFFE8B98F))
    val capelli = listOf(Color(0xFF3A2A1A), Color(0xFF111111), Color(0xFFC9A04A), Color(0xFF5A3A1A))
    val omini = ArrayList<it.androcalcio.ui.components.Omino3D>()
    for (sq in 0..1) for (i in 0 until 11) {
        val portiere = i == 0
        val maglia = if (portiere) (if (sq == 0) Color(0xFF2E7D32) else Color(0xFFFF8A1E)) else if (sq == 0) cc else co
        val inizio = i * 0.38f + sq * 0.2f
        val k = ((t - inizio) / 3.4f).coerceIn(0f, 1f)
        val destX = 0.395f + i * 0.021f; val destY = if (sq == 0) 0.47f else 0.54f
        // 22/12: escono dal sottopassaggio sotto la tribuna, così si vedono curva, fumogeni e megaschermi
        val x = 0.5f + (destX - 0.5f) * k * k
        val y = 1.10f + (destY - 1.10f) * k
        omini.add(it.androcalcio.ui.components.Omino3D(x, y, maglia, Color.White, Color(0xFF1A1A1A), pelli[(i + sq) % 4], capelli[(i * 3 + sq) % 4],
            casa = sq == 0, id = 100L + sq * 20 + i, ruolo = if (portiere) "P" else "", num = i + 1, guanti = Color.White))
    }
    val arbitroK = ((t - 1f) / 3f).coerceIn(0f, 1f)
    // Ingresso in campo con fumogeni, bandieroni e megaschermi (22/12)
    val tifo = remember(casa.id, ospiti.id) {
        it.androcalcio.ui.components.TifoVista(it.androcalcio.engine.Tifo.Gesto.SALTANO, it.androcalcio.engine.Tifo.Gesto.SALTANO, System.nanoTime(), 60f, 1f,
            cc to Color(casa.colorSecondary.toInt()), co to Color.White,
            it.androcalcio.ui.components.SpettacoloVista(it.androcalcio.engine.Pubblico.Coreo.FUMOGENI, casa.id, "", casa.name,
                casa.shortName.take(5).uppercase(), ospiti.shortName.take(5).uppercase(), 0, 0, 0,
                listOf("Pizzeria Vesuvio", "Officina Saetta", "Gelateria Polare"), inglese = Lingua.inglese))
    }
    val vista = ((t - 1.5f) / 4.5f).coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
    it.androcalcio.ui.components.Campo3D(omini, Offset(0.5f + 0.06f * arbitroK, 1.08f - 0.56f * arbitroK), 0.5f, 0.93f - 0.38f * vista, 0f, modifier,
        riempi = true, proporzioniIss = false, tifo = tifo, telecamera = Telecamera.Tipo.TV)
}

/**
 * Ingresso in campo prima di ogni partita in 3D (22/12). In 83Kfake (24/12) dopo l'ingresso c'è la foto di squadra: prima la casa, poi gli ospiti.
 * Un tocco salta alla scena dopo.
 */
@Composable
fun IngressoInCampo(casa: Team, ospiti: Team, undiciCasa: List<it.androcalcio.data.Player> = emptyList(), undiciOspiti: List<it.androcalcio.data.Player> = emptyList(), onFine: () -> Unit) {
    val moderno = StilePartita.in83K
    var fase by remember { mutableStateOf(0) }            // 0 ingresso, 1 foto della squadra di casa, 2 foto degli ospiti
    val fine by androidx.compose.runtime.rememberUpdatedState(onFine)
    fun avanti() { if (moderno && fase < 2) fase++ else fine() }
    AscoltaController(tutto = true) { t, giu -> if (giu && t == it.androcalcio.engine.Comandi.Tasto.A) avanti(); true }
    androidx.compose.runtime.DisposableEffect(moderno) { if (moderno) StilePartita.scenaSopra++; onDispose { if (moderno) StilePartita.scenaSopra-- } }
    LaunchedEffect(fase) {
        if (moderno && fase == 0) { delay(400); var n = 0; while (StilePartita.prepara && n++ < 250) delay(100) }   // il conto parte quando lo stadio è pronto
        delay(if (!moderno) 8000L else if (fase == 0) (it.androcalcio.engine.Intro83K.INGRESSO * 1000).toLong() else (it.androcalcio.engine.Intro83K.FOTO * 1000).toLong())
        avanti()
    }
    Box(Modifier.fillMaxSize().background(Color.Black).clickable { avanti() }) {
        if (moderno) Ingresso83K(casa, ospiti, undiciCasa, undiciOspiti, fase, Modifier.fillMaxSize()) else IngressoSquadre3D(casa, ospiti, Modifier.fillMaxSize())
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xB3000000)).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Titolo(if (fase == 0) "LE SQUADRE IN CAMPO" else "FOTO DI SQUADRA", Color(0xFFFFD600), -2f, 24)
            Text(if (fase == 0) "${casa.name}  –  ${ospiti.name}" else if (fase == 1) casa.name else ospiti.name, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, style = TextStyle(fontSize = 15.sp))
            Text("Tocca per saltare", color = Color(0xFFBBBBBB), style = TextStyle(fontSize = 12.sp))
        }
    }
}
