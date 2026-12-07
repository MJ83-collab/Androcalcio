package it.androcalcio.ui

import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.engine.Intro
import it.androcalcio.ui.components.Campo3D
import it.androcalcio.ui.components.Omino3D
import java.util.Locale

/** Tempi dell'intro del rigore (fotogrammi pixel generati da strumenti/intro_ps1/rigore.py). */
private object Rig {
    const val FOTOGRAMMI = 70
    const val FPS = 8f
    const val FINE_FOTOGRAMMI = FOTOGRAMMI / FPS      // 8,75 s: la palla è in rete
    const val FLASH = FINE_FOTOGRAMMI                 // bagliore e boato; la musica parte qui
    const val TITOLO = 9.3f
    const val ANNUNCIO = 9.9f
    const val DURATA = 12.5f
    fun titolo(t: Float) = ((t - TITOLO) / 0.8f).coerceIn(0f, 1f)
    fun flash(t: Float) = if (t < FLASH) 0f else (1f - (t - FLASH) / 0.7f).coerceIn(0f, 1f)
}

private val MagliaCasa = Color(0xFF1E4FD8)
private val MagliaOspiti = Color(0xFFD62828)
private val Pelli = listOf(Color(0xFFF1C9A0), Color(0xFFC68B5E), Color(0xFF8D5A3B), Color(0xFFE8B98F))
private val Capelli = listOf(Color(0xFF3A2A1A), Color(0xFF111111), Color(0xFFC9A04A), Color(0xFF5A3A1A))

/**
 * Intro all'avvio (lavoro "intro"): azione in falso 3D, scritta GOL!, poi titolo ANDROCALCIO in stile anni '90
 * con l'annuncio a voce (sintesi vocale del telefono). Un tocco in qualunque punto la salta. Musica e voce solo
 * con "Suoni e musica" acceso nelle Opzioni.
 */
@Composable
fun IntroScena(onFine: () -> Unit) {
    val c = LocalContext.current
    val fine by rememberUpdatedState(onFine)
    var t by remember { mutableFloatStateOf(0f) }
    val suoni = remember { c.getSharedPreferences("androcalcio", 0).getBoolean("suoni_on", true) }

    // Musica (stessi tempi dell'azione) e voce dell'annuncio
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    val pronti = true   // intro 3D dal vivo: niente fotogrammi da caricare
    DisposableEffect(pronti) {
        if (!pronti) return@DisposableEffect onDispose { }
        val mp = if (suoni) try { MediaPlayer.create(c, it.androcalcio.R.raw.intro)?.apply { setVolume(0.8f, 0.8f); start() } } catch (_: RuntimeException) { null } else null
        if (suoni) tts[0] = try {
            TextToSpeech(c) { stato ->
                if (stato == TextToSpeech.SUCCESS) tts[0]?.apply { language = Locale.ITALIAN; setPitch(0.85f); setSpeechRate(0.9f) }
            }
        } catch (_: RuntimeException) { null }
        onDispose {
            try { mp?.release() } catch (_: IllegalStateException) {}
            tts[0]?.let { try { it.stop(); it.shutdown() } catch (_: RuntimeException) {} }
        }
    }

    LaunchedEffect(pronti) {
        if (!pronti) return@LaunchedEffect
        val zero = withFrameNanos { it }
        var annunciato = false
        // Dopo il titolo resta fermo su "TOCCA PER GIOCARE": si va avanti solo toccando lo schermo
        while (true) {
            withFrameNanos { ns -> t = (ns - zero) / 1e9f }
            if (!annunciato && t >= Rig.ANNUNCIO) {
                annunciato = true
                tts[0]?.speak("Androcalcio!", TextToSpeech.QUEUE_FLUSH, null, "intro")
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fine() },
        contentAlignment = Alignment.Center
    ) {
        ScenaRigore3D(t, Modifier.fillMaxSize().alpha(1f - 0.55f * Rig.titolo(t)))
        // bagliore alla palla in rete
        val fl = Rig.flash(t)
        if (fl > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = fl)))
        if (t >= Rig.FLASH + 0.1f) {
            val k = ((t - Rig.FLASH) / 0.3f).coerceIn(0f, 1f)
            if (t < Rig.TITOLO + 0.2f) Titolone("GOL!", 64, Modifier.scale(2.2f - 1.2f * k).alpha(1f - Rig.titolo(t)))
        }
        if (t >= Rig.TITOLO) Titolo(t)
        Text("SALTA ▸", Modifier.align(Alignment.TopEnd).padding(14.dp), color = Color.White.copy(alpha = 0.75f),
            fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

/** Titolo in stile ISS anni '90: lettere spesse e inclinate, oro→rosso con bordo blu scuro, fasce che entrano. */
@Composable
private fun Titolo(t: Float) {
    val k = Rig.titolo(t)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        // Fasce tricolore che scorrono dentro da sinistra
        listOf(Color(0xFF1FA84F), Color.White, Color(0xFFD62828)).forEachIndexed { i, col ->
            Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (i * 10).dp).background(col))
        }
        Titolone("ANDROCALCIO", 46, Modifier.padding(vertical = 8.dp).scale(3f - 2f * k).alpha(k))
        listOf(Color(0xFFD62828), Color.White, Color(0xFF1FA84F)).forEachIndexed { i, col ->
            Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (-i * 10).dp).background(col))
        }
        Text("by Marco Jannino", Modifier.padding(top = 10.dp).alpha(k), color = Color.White,
            fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        if (t > Rig.ANNUNCIO + 0.4f) {
            val lampeggia = ((t * 2.5f).toInt() % 2 == 0)
            Text("TOCCA PER GIOCARE", Modifier.padding(top = 18.dp).alpha(if (lampeggia) 1f else 0.25f),
                color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
    }
}

/** Scritta grande con bordo spesso: otto copie scure spostate sotto quella colorata. */
@Composable
internal fun Titolone(testo: String, dimensione: Int, modifier: Modifier = Modifier) {
    val base = TextStyle(fontSize = dimensione.sp, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
        fontFamily = FontFamily.SansSerif, letterSpacing = 1.sp)
    Box(modifier.graphicsLayer { rotationZ = -4f }, contentAlignment = Alignment.Center) {
        val d = 3.dp
        listOf(-1 to -1, 0 to -1, 1 to -1, -1 to 0, 1 to 0, -1 to 1, 0 to 1, 1 to 1).forEach { (x, y) ->
            Text(testo, Modifier.offset(d * x, d * y), style = base.copy(color = Color(0xFF0A1440)))
        }
        Text(testo, style = base.copy(
            brush = Brush.verticalGradient(listOf(Color(0xFFFFF59D), Color(0xFFFFC107), Color(0xFFFF6F00), Color(0xFFD50000))),
            shadow = Shadow(Color.Black, Offset(6f, 8f), 2f)))
    }
}


/**
 * Intro in 3D dal vivo (07/12, richiesta di Marco): il rigore con la telecamera stile ISS Deluxe, sugli stessi tempi
 * dell'audio: 0-2,5 s primo piano del portiere, 2,5-4,4 rincorsa, 4,4-8,75 tiro al rallentatore, poi la rete.
 */
@Composable
private fun ScenaRigore3D(t: Float, modifier: Modifier = Modifier) {
    val rosso = Color(0xFFD62828); val giallo = Color(0xFFFFD21F); val blu = MagliaCasa
    fun o(x: Float, y: Float, m: Color, n: Int, casa: Boolean, portiere: Boolean = false, forza: it.androcalcio.engine.Animazioni.Gesto? = null,
          forzaT: Float = 0f, lato: Float = 1f, id: Long = 0L) = Omino3D(x, y, m, Color.White, Color(0xFF1A1A1A), Pelli[n % Pelli.size], Capelli[n % Capelli.size],
        casa = casa, id = id, ruolo = if (portiere) "P" else "", num = n, guanti = if (portiere) Color(0xFFFF7A00) else Color.White,
        forza = forza, forzaT = forzaT, forzaLato = lato, forzaEsito = 0)
    fun lungo(a: Float, b: Float, k: Float) = a + (b - a) * k.coerceIn(0f, 1f)
    val kRun = ((t - 2.5f) / 1.9f).coerceIn(0f, 1f)
    val kx = lungo(0.78f, 0.888f, kRun); val ky = lungo(0.66f, 0.505f, kRun)
    val dopoTiro = t - 4.4f
    val kPos = if (dopoTiro > 0f) Offset(lungo(0.888f, 0.905f, dopoTiro / 1.5f), lungo(0.505f, 0.49f, dopoTiro / 1.5f)) else Offset(kx, ky)
    val calcio = if (dopoTiro in 0f..1.2f) it.androcalcio.engine.Animazioni.Gesto.CALCIO else null
    val kicker = o(kPos.x, kPos.y, rosso, 9, true, forza = calcio, forzaT = (dopoTiro / 1.2f).coerceIn(0f, 1f), id = 9L)
    val tuffo = t >= 6.2f
    val portiere = o(0.985f, 0.5f, giallo, 1, false, portiere = true,
        forza = if (tuffo) it.androcalcio.engine.Animazioni.Gesto.TUFFO else null, forzaT = ((t - 6.2f) * 0.7f).coerceAtLeast(0f), lato = -1f, id = 1L)
    val altri = listOf(
        o(0.80f, 0.30f, rosso, 7, true, id = 7L), o(0.80f, 0.40f, blu, 4, false, id = 14L), o(0.80f, 0.60f, rosso, 10, true, id = 10L),
        o(0.80f, 0.70f, blu, 5, false, id = 15L), o(0.76f, 0.34f, blu, 6, false, id = 16L), o(0.76f, 0.64f, rosso, 11, true, id = 11L))
    val omini = listOf(kicker, portiere) + altri
    // Palla: ferma sul dischetto, poi tiro al rallentatore verso l'incrocio dei pali
    val kb = (dopoTiro / 4.35f).coerceIn(0f, 1f)
    val bx = lungo(0.895f, 1.004f, kb); val by = lungo(0.5f, 0.452f, kb)
    val quota = if (dopoTiro > 0f) 0.05f + 0.31f * kb else 0f
    val rete = ((t - Rig.FLASH) / 0.6f).coerceIn(0f, 1f)
    val (focus, zoom) = when {
        t < 2.5f -> Offset(0.985f, 0.5f) to 1.7f
        t < 4.4f -> Offset(lungo(0.86f, 0.9f, kRun), 0.52f) to 1.3f
        t < Rig.FLASH -> Offset(lungo(0.9f, 0.97f, kb), 0.5f) to 1.25f
        else -> Offset(0.97f, 0.5f) to 1.5f
    }
    Campo3D(omini, Offset(0.82f, 0.22f), bx, by, quota, modifier, riempi = true, reteCasaAttacca = true, rete = rete, focus = focus, zoom = zoom)
}
