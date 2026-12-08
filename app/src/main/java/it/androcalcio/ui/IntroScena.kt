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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.drawscope.rotate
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
    const val FOLLA = 15.5f                           // 08/12: la tribuna con le bandiere
    const val LETTERE = 18.5f                         // ANDROCALCIO a lettere di bandiere
    const val TITOLO = 22.0f                          // schermata del titolo
    const val ANNUNCIO = 22.6f
    /** Dissolvenza di una sezione che va da [a] a [b]. */
    fun sezione(t: Float, a: Float, b: Float) = minOf(((t - a + 0.4f) / 0.4f), ((b - t) / 0.4f)).coerceIn(0f, 1f)
    fun titolo(t: Float) = ((t - TITOLO) / 0.8f).coerceIn(0f, 1f)
    fun flash(t: Float) = if (t < FLASH) 0f else (1f - (t - FLASH) / 0.7f).coerceIn(0f, 1f)
}

/**
 * Due squadre a caso tra tutte quelle del gioco (assets/squadre.json), diverse a ogni avvio (Marco 07/12:
 * niente nazionali né bandiere). La prima tira il rigore.
 */
private fun squadreACaso(c: android.content.Context): Pair<it.androcalcio.data.Team, it.androcalcio.data.Team> {
    fun sq(id: Long, nome: String, sigla: String, c1: Long, c2: Long) = it.androcalcio.data.Team(
        id = id, name = nome, shortName = sigla, colorPrimary = c1, colorSecondary = c2, budget = 0L, stadiumCapacity = 0, ticketPrice = 0, sponsor = "")
    val riserva = sq(-1, "Androcalcio", "AND", 0xFFD62828, 0xFFFFFFFF) to sq(-2, "Avversari", "AVV", 0xFF1E4FD8, 0xFFFFD21F)
    return runCatching {
        val arr = org.json.JSONArray(c.assets.open("squadre.json").bufferedReader().use { it.readText() })
        fun colore(h: String) = (0xFF000000L or h.removePrefix("#").toLong(16))
        val scelte = (0 until arr.length()).shuffled().take(2).map { arr.getJSONObject(it) }
        val a = scelte[0]; val b = scelte[1]
        sq(-1, a.getString("squadra"), a.optString("sigla", "A"), colore(a.getString("colore1")), colore(a.optString("colore2", "#FFFFFF"))) to
            sq(-2, b.getString("squadra"), b.optString("sigla", "B"), colore(b.getString("colore1")), colore(b.optString("colore2", "#FFFFFF")))
    }.getOrDefault(riserva)
}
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
    val squadre = remember { squadreACaso(c) }
    val fine by rememberUpdatedState(onFine)
    var t by remember { mutableFloatStateOf(0f) }
    val suoni = remember { c.getSharedPreferences("androcalcio", 0).getBoolean("suoni_on", true) }

    // Musica (stessi tempi dell'azione) e voce dell'annuncio
    val tts = remember { arrayOfNulls<TextToSpeech>(1) }
    val pronti = true   // intro 3D dal vivo: niente fotogrammi da caricare
    DisposableEffect(pronti) {
        if (!pronti) return@DisposableEffect onDispose { }
        val mp: MediaPlayer? = null   // 07/12: niente più traccia unica; suoni a tempo (battito, fischio, tiro, rete, boato)
        if (suoni) tts[0] = try {
            TextToSpeech(c) { stato ->
                if (stato == TextToSpeech.SUCCESS) tts[0]?.apply { language = if (Lingua.inglese) Locale.ENGLISH else Locale.ITALIAN; setPitch(0.85f); setSpeechRate(0.9f) }
            }
        } catch (_: RuntimeException) { null }
        onDispose {
            try { mp?.release() } catch (_: IllegalStateException) {}
            tts[0]?.let { try { it.stop(); it.shutdown() } catch (_: RuntimeException) {} }
        }
    }

    // Suoni dell'intro (Marco 07/12): battito del cuore, fischio, tiro, poi rete, urlo del tiratore e boato dei tifosi
    val audio = remember { if (suoni) it.androcalcio.audio.Riproduttore(c) else null }
    DisposableEffect(Unit) { onDispose { audio?.rilascia() } }
    val urla = remember { listOf("Gooool!", "Sììì! Evvai!", "Siamo campioni!", "Grandeee!", "Gol! Gol! Gol!").random() }
    val urlaEn = remember { listOf("Goooal!", "Yes! Come on!", "We are the champions!", "Get in!", "Goal! Goal! Goal!").random() }
    LaunchedEffect(pronti) {
        if (!pronti) return@LaunchedEffect
        val zero = withFrameNanos { it }
        var annunciato = false
        val scaletta = mutableListOf(0.05f to it.androcalcio.engine.Suoni.Effetto.FOLLA_TENSIONE, 2.5f to it.androcalcio.engine.Suoni.Effetto.FISCHIO_FALLO, 4.4f to it.androcalcio.engine.Suoni.Effetto.TIRO,
            Rig.FLASH to it.androcalcio.engine.Suoni.Effetto.GOL, Rig.FLASH + 0.05f to it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO, Rig.FLASH + 2.2f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO,
            Rig.FOLLA to it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO, Rig.FOLLA + 1.2f to it.androcalcio.engine.Suoni.Effetto.FOLLA_CORO,
            Rig.LETTERE to it.androcalcio.engine.Suoni.Effetto.FISCHIO_INIZIO, Rig.TITOLO to it.androcalcio.engine.Suoni.Effetto.GOL,
            Rig.TITOLO + 0.05f to it.androcalcio.engine.Suoni.Effetto.FOLLA_BOATO)
        // il cuore batte sempre più veloce fino al tiro
        var b = 0.2f; var passo = 0.95f
        while (b < 4.5f) { scaletta += b to it.androcalcio.engine.Suoni.Effetto.CUORE; b += passo; passo = (passo * 0.9f).coerceAtLeast(0.5f) }
        scaletta.sortBy { it.first }
        var prossimo = 0
        var urlato = false
        // Dopo il titolo resta fermo su "TOCCA PER GIOCARE": si va avanti solo toccando lo schermo
        while (true) {
            withFrameNanos { ns -> t = (ns - zero) / 1e9f }
            while (prossimo < scaletta.size && t >= scaletta[prossimo].first) { audio?.suona(scaletta[prossimo].second); prossimo++ }
            if (!urlato && t >= Rig.FLASH + 0.3f) {   // esultanza a voce del tiratore (a caso)
                urlato = true
                tts[0]?.speak(if (Lingua.inglese) urlaEn else urla, TextToSpeech.QUEUE_FLUSH, null, "urlo")
            }
            if (!annunciato && t >= Rig.ANNUNCIO) {
                annunciato = true
                tts[0]?.speak("Androcalcio!", TextToSpeech.QUEUE_ADD, null, "intro")
            }
        }
    }

    Box(
        Modifier.fillMaxSize().background(Color.Black)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { fine() },
        contentAlignment = Alignment.Center
    ) {
        // Scossa della telecamera al gol
        val scossa = ((0.6f - (t - Rig.FLASH)) / 0.6f).coerceIn(0f, 1f) * (if (t >= Rig.FLASH) 1f else 0f)
        val vScena = Rig.sezione(t, 0f, Rig.FOLLA + 0.3f)
        if (vScena > 0f) ScenaRigore3D(t, squadre, Modifier.fillMaxSize().alpha(vScena).graphicsLayer {
            translationX = scossa * 22f * kotlin.math.sin(t * 90f); translationY = scossa * 16f * kotlin.math.cos(t * 77f)
        })
        // 08/12 (foto di Marco): tribuna con le bandiere, poi il nome a lettere di bandiere, poi il titolo
        val vFolla = Rig.sezione(t, Rig.FOLLA, Rig.LETTERE + 0.3f)
        if (vFolla > 0f) Tribuna(t - Rig.FOLLA, Color(squadre.first.colorPrimary), Color(squadre.first.colorSecondary), Modifier.fillMaxSize().alpha(vFolla))
        val vLettere = Rig.sezione(t, Rig.LETTERE, Rig.TITOLO + 0.3f)
        if (vLettere > 0f) LettereBandiere(t - Rig.LETTERE, Modifier.fillMaxSize().alpha(vLettere))
        if (t >= Rig.TITOLO - 0.3f) SfondoTitolo(t - Rig.TITOLO, Color(squadre.first.colorPrimary), Color(squadre.second.colorPrimary),
            Modifier.fillMaxSize().alpha(((t - Rig.TITOLO + 0.3f) / 0.5f).coerceIn(0f, 1f)))
        EffettiIntro(t)
        // bagliore alla palla in rete
        val fl = Rig.flash(t)
        if (fl > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = fl)))
        if (t >= Rig.FLASH + 0.1f) {
            val k = ((t - Rig.FLASH) / 0.3f).coerceIn(0f, 1f)
            if (t < Rig.FLASH + 3f) Titolone("GOL!", 64, Modifier.scale(2.2f - 1.2f * k).alpha(((Rig.FLASH + 3f - t) / 0.5f).coerceIn(0f, 1f)))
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
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxWidth().align(Alignment.Center).offset(y = (-70).dp), horizontalAlignment = Alignment.CenterHorizontally) {
            // Fasce tricolore che scorrono dentro da sinistra
            listOf(Color(0xFF1FA84F), Color.White, Color(0xFFD62828)).forEachIndexed { i, col ->
                Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (i * 10).dp).background(col))
            }
            Titolone("ANDROCALCIO", 46, Modifier.padding(vertical = 8.dp).scale(3f - 2f * k).alpha(k))
            listOf(Color(0xFFD62828), Color.White, Color(0xFF1FA84F)).forEachIndexed { i, col ->
                Box(Modifier.fillMaxWidth(k).height(5.dp).offset(x = (-i * 10).dp).background(col))
            }
            Text("by Marco Jannino", Modifier.padding(top = 10.dp).alpha(k), color = Color(0xFF0A1440),
                fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
        Column(Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(bottom = 48.dp).alpha(k),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Copyright("© 2026 MARCO JANNINO")
            Copyright("ALL RIGHTS RESERVED")
            if (t > Rig.ANNUNCIO + 0.4f) {
                val lampeggia = ((t * 2.5f).toInt() % 2 == 0)
                Text("TOCCA PER GIOCARE", Modifier.padding(top = 18.dp).alpha(if (lampeggia) 1f else 0.25f),
                    color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
            }
        }
    }
}

/** Scritta gialla a quadretti con bordo scuro, come i crediti dei giochi anni '90. */
@Composable
private fun Copyright(testo: String) {
    val st = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace, letterSpacing = 1.sp)
    Box(contentAlignment = Alignment.Center) {
        listOf(-1 to -1, 1 to -1, -1 to 1, 1 to 1, 0 to 2).forEach { (x, y) ->
            androidx.compose.material3.Text(testo, Modifier.offset((1.5f * x).dp, (1.5f * y).dp), style = st.copy(color = Color(0xFF5A2A00)))
        }
        androidx.compose.material3.Text(testo, style = st.copy(brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFFB300)))))
    }
}

/** Disegna la bandiera [n] nel rettangolo, con [modo] (SrcIn = solo dentro la lettera già disegnata). */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.bandiera(n: Int, x: Float, y: Float, w: Float, h: Float,
                                                                       modo: androidx.compose.ui.graphics.BlendMode) {
    fun r(c: Color, x0: Float, y0: Float, x1: Float, y1: Float) =
        drawRect(c, Offset(x + w * x0, y + h * y0), Size(w * (x1 - x0), h * (y1 - y0)), blendMode = modo)
    fun verticali(vararg c: Color) = c.forEachIndexed { i, col -> r(col, i / c.size.toFloat(), 0f, (i + 1) / c.size.toFloat(), 1f) }
    fun orizzontali(vararg c: Color) = c.forEachIndexed { i, col -> r(col, 0f, i / c.size.toFloat(), 1f, (i + 1) / c.size.toFloat()) }
    val rosso = Color(0xFFE53935); val bianco = Color.White; val blu = Color(0xFF1E5BFF); val verde = Color(0xFF1B7F3A)
    val giallo = Color(0xFFFFCC00); val celeste = Color(0xFF6CB4EE)
    when (n % 12) {
        0 -> verticali(verde, bianco, rosso)                                   // Italia
        1 -> verticali(blu, bianco, rosso)                                     // Francia
        2 -> orizzontali(Color(0xFF111111), rosso, giallo)                     // Germania
        3 -> orizzontali(rosso, giallo, giallo, rosso)                         // Spagna
        4 -> orizzontali(celeste, bianco, celeste)                             // Argentina
        5 -> {                                                                 // Brasile
            r(verde, 0f, 0f, 1f, 1f)
            drawPath(androidx.compose.ui.graphics.Path().apply {
                moveTo(x + w * 0.5f, y + h * 0.1f); lineTo(x + w * 0.92f, y + h * 0.5f)
                lineTo(x + w * 0.5f, y + h * 0.9f); lineTo(x + w * 0.08f, y + h * 0.5f); close()
            }, giallo, blendMode = modo)
            drawCircle(Color(0xFF0D2F8A), minOf(w, h) * 0.22f, Offset(x + w / 2, y + h / 2), blendMode = modo)
        }
        6 -> orizzontali(rosso, bianco, blu)                                   // Olanda
        7 -> { r(blu, 0f, 0f, 1f, 1f); r(giallo, 0.3f, 0f, 0.42f, 1f); r(giallo, 0f, 0.42f, 1f, 0.58f) }   // Svezia
        8 -> { r(bianco, 0f, 0f, 1f, 1f); drawCircle(rosso, minOf(w, h) * 0.28f, Offset(x + w / 2, y + h / 2), blendMode = modo) }   // Giappone
        9 -> { r(bianco, 0f, 0f, 1f, 1f); r(rosso, 0.43f, 0f, 0.57f, 1f); r(rosso, 0f, 0.4f, 1f, 0.6f) }   // Inghilterra
        10 -> { for (i in 0 until 7) r(if (i % 2 == 0) rosso else bianco, 0f, i / 7f, 1f, (i + 1) / 7f)   // USA
                r(Color(0xFF1A3A8F), 0f, 0f, 0.45f, 4f / 7f)
                for (i in 0 until 4) for (j in 0 until 3) drawCircle(bianco, w * 0.022f, Offset(x + w * (0.07f + i * 0.1f), y + h * (0.1f + j * 0.15f)), blendMode = modo) }
        else -> { r(rosso, 0f, 0f, 0.27f, 1f); r(bianco, 0.27f, 0f, 0.73f, 1f); r(rosso, 0.73f, 0f, 1f, 1f)   // Canada
                 drawCircle(rosso, minOf(w, h) * 0.17f, Offset(x + w / 2, y + h / 2), blendMode = modo) }
    }
}

/** Tribuna piena sotto la copertura, con bandiere e sciarpe dei colori della squadra che sventolano (foto di Marco 08/12). */
@Composable
private fun Tribuna(t: Float, c1: Color, c2: Color, modifier: Modifier = Modifier) {
    val celle = remember { val r = java.util.Random(23); IntArray(60 * 110) { r.nextInt(100) } }
    val bandiere = remember { val r = java.util.Random(5); List(14) { floatArrayOf(r.nextFloat(), 0.33f + r.nextFloat() * 0.5f, r.nextFloat() * 6f, r.nextInt(2).toFloat(), 0.6f + r.nextFloat() * 0.6f) } }
    val pelli = listOf(Color(0xFFE0A57A), Color(0xFFB9784F), Color(0xFF8A5638), Color(0xFFF2C39A))
    val maglie = listOf(Color(0xFF2B4FA8), Color(0xFF6F8FD8), Color(0xFFE8EEF8), c1, c2, Color(0xFF3A2A22))
    Canvas(modifier.background(Color.Black)) {
        val w = size.width; val h = size.height
        val tetto = h * 0.26f; val pubblicita = h * 0.88f
        // Copertura: travi e fari
        drawRect(Brush.verticalGradient(listOf(Color(0xFF123238), Color(0xFF2E6E78)), 0f, tetto), Offset.Zero, Size(w, tetto))
        for (i in -6..12) drawLine(Color(0xFF9FD8E0).copy(alpha = 0.35f), Offset(w * i / 6f, 0f), Offset(w * (i + 3) / 6f, tetto * 0.8f), 3f)
        for (i in -6..12) drawLine(Color(0xFF9FD8E0).copy(alpha = 0.35f), Offset(w * i / 6f, 0f), Offset(w * (i - 3) / 6f, tetto * 0.8f), 3f)
        drawRect(Color(0xFFDDF6FA), Offset(0f, tetto * 0.8f), Size(w, tetto * 0.12f))
        for (i in 0 until 4) {
            val c = Offset(w * (0.14f + i * 0.24f), tetto * 0.65f)
            drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFF7FC8D4).copy(alpha = 0f)), c, w * 0.09f), w * 0.09f, c)
        }
        // Pubblico: quadretti di volti e maglie che saltano a onde
        val lato = w / 40f
        val righe = ((pubblicita - tetto * 0.92f) / lato).toInt() + 1
        for (rr in 0 until righe) for (cc in 0 until 40) {
            val v = celle[(rr * 40 + cc) % celle.size]
            val salto = (kotlin.math.sin(t * 7f + cc * 0.35f + rr * 0.9f)).coerceAtLeast(0f) * lato * 0.35f * (if ((rr + cc / 6) % 3 == 0) 1f else 0.3f)
            val y0 = tetto * 0.92f + rr * lato - salto
            drawRect(maglie[v % maglie.size], Offset(cc * lato, y0 + lato * 0.45f), Size(lato, lato * 0.6f))
            drawRect(pelli[v % pelli.size], Offset(cc * lato + lato * 0.2f, y0), Size(lato * 0.6f, lato * 0.5f))
        }
        // Bandiere e sciarpe che sventolano
        bandiere.forEach { b ->
            val px = b[0] * w; val py = b[1] * h; val lw = w * 0.16f * b[4]; val lh = lw * 0.5f
            val sciarpa = b[3] > 0.5f
            val strisce = 12
            for (k in 0 until strisce) {
                val f = k / strisce.toFloat()
                val onda = kotlin.math.sin(t * 6f + b[2] + f * 5f) * lh * 0.22f * f
                val col = if (sciarpa) (if (k % 3 == 0) c2 else c1) else (if (f < 0.5f) c1 else c2)
                drawRect(col, Offset(px + f * lw, py + onda), Size(lw / strisce + 1f, if (sciarpa) lh * 0.35f else lh))
            }
            if (!sciarpa) drawLine(Color(0xFFCCCCCC), Offset(px, py - lh * 0.2f), Offset(px - lw * 0.15f, py + lh * 1.6f), 4f)
        }
        // Cartelloni a bordo campo
        drawRect(Color(0xFFC9C6E6), Offset(0f, pubblicita), Size(w, h - pubblicita))
        for (i in 0 until 5) drawRect(Color(0xFF3A3850), Offset(w * (0.02f + i * 0.2f), pubblicita + h * 0.012f), Size(w * 0.16f, h * 0.03f))
    }
}

/** ANDROCALCIO a lettere piene di bandiere che cambiano (foto "SOCCER" di Marco 08/12). */
@Composable
private fun LettereBandiere(t: Float, modifier: Modifier = Modifier) {
    val st = TextStyle(fontSize = 72.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.SansSerif, color = Color.White)
    Box(modifier.background(Color.Black), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            var n = 0
            listOf("ANDRO", "CALCIO").forEach { parola ->
                androidx.compose.foundation.layout.Row {
                    parola.forEach { lettera ->
                        val i = n++
                        val k = ((t - 0.2f - i * 0.16f) / 0.25f).coerceIn(0f, 1f)
                        val giro = (t / 0.55f).toInt()
                        Box(Modifier.scale(0.4f + 0.6f * k).alpha(k)
                            .graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
                            .drawWithContent {
                                drawContent()
                                val m = androidx.compose.ui.graphics.BlendMode.SrcIn
                                bandiera(i * 5 + giro * 7, 0f, 0f, size.width, size.height / 2f, m)
                                bandiera(i * 3 + giro * 5 + 4, 0f, size.height / 2f, size.width, size.height / 2f, m)
                            }) {
                            androidx.compose.material3.Text(lettera.toString(), style = st)
                        }
                    }
                }
            }
        }
    }
}

/** Sfondo della schermata del titolo: cielo chiaro, prato, pennellata rossa e due giocatori che saltano di testa. */
@Composable
private fun SfondoTitolo(t: Float, c1: Color, c2: Color, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width; val h = size.height
        val orizzonte = h * 0.5f
        drawRect(Brush.verticalGradient(listOf(Color(0xFFE6E6EA), Color(0xFFD5D5DC)), 0f, orizzonte), Offset.Zero, Size(w, orizzonte))
        drawRect(Brush.verticalGradient(listOf(Color(0xFF7FA35A), Color(0xFF4F7A33)), orizzonte, h), Offset(0f, orizzonte), Size(w, h - orizzonte))
        for (i in 0 until 8) drawRect(Color.Black.copy(alpha = 0.05f), Offset(0f, orizzonte + (h - orizzonte) * i / 8f), Size(w, (h - orizzonte) / 16f))
        // Pennellata rossa e arancio dietro il nome
        val cy = h * 0.5f - 70.dp.toPx()
        val k = (t / 0.6f).coerceIn(0f, 1f)
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.04f, cy + h * 0.05f)
            for (i in 0..10) lineTo(w * (0.04f + 0.92f * k * i / 10f), cy - h * 0.06f + (if (i % 2 == 0) 0f else h * 0.015f))
            for (i in 10 downTo 0) lineTo(w * (0.04f + 0.92f * k * i / 10f) + (if (i % 2 == 0) w * 0.03f else 0f), cy + h * 0.07f)
            close()
        }
        drawPath(p, Brush.horizontalGradient(listOf(Color(0xFFD50000), Color(0xFFFF6F00), Color(0xFFFFB300).copy(alpha = 0.6f))))
        // Due giocatori che saltano insieme per colpire di testa; la palla rimbalza tra le teste
        val base = h * 0.7f; val u = w * 0.03f
        fun omino(x: Float, maglia: Color, fase: Float, verso: Float) {
            val salto = kotlin.math.abs(kotlin.math.sin(t * 2.6f + fase)) * u * 2.2f
            drawOval(Color(0xFF2E4A1E), Offset(x - u * 1.3f, base + u * 3.3f), Size(u * 2.6f, u * 0.7f))
            val y = base - salto
            drawLine(Color(0xFFE6B48A), Offset(x - u * 0.4f, y + u * 1.6f), Offset(x - u * 0.6f, y + u * 3.4f), u * 0.45f)
            drawLine(Color(0xFFE6B48A), Offset(x + u * 0.4f, y + u * 1.6f), Offset(x + u * 0.7f, y + u * 3.3f), u * 0.45f)
            drawRect(Color.White, Offset(x - u * 0.85f, y + u * 1.0f), Size(u * 1.7f, u * 0.8f))
            drawRect(maglia, Offset(x - u * 0.9f, y - u * 0.9f), Size(u * 1.8f, u * 2.0f))
            drawLine(Color(0xFFE6B48A), Offset(x - u * 0.9f, y - u * 0.6f), Offset(x - u * 1.7f, y - u * 1.6f * verso.coerceAtLeast(0.5f)), u * 0.4f)
            drawLine(Color(0xFFE6B48A), Offset(x + u * 0.9f, y - u * 0.6f), Offset(x + u * 1.7f, y + u * 0.4f), u * 0.4f)
            drawCircle(Color(0xFFE6B48A), u * 0.7f, Offset(x, y - u * 1.6f))
            drawArc(Color(0xFF3A2A1A), 180f, 180f, true, Offset(x - u * 0.7f, y - u * 2.3f), Size(u * 1.4f, u * 1.4f))
        }
        omino(w * 0.43f, c1, 0f, 1f)
        omino(w * 0.57f, c2, 0.15f, -1f)
        val bx = w * 0.5f + kotlin.math.sin(t * 1.3f) * w * 0.03f
        val by = base - u * 5.2f - kotlin.math.abs(kotlin.math.sin(t * 2.6f + 0.07f)) * u * 2.4f
        drawCircle(Color.White, u * 0.55f, Offset(bx, by)); drawCircle(Color(0xFF222222), u * 0.2f, Offset(bx, by))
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
 * Intro in 3D dal vivo (07/12, rifatta "spettacolare" per Marco): finale di notte, rigore all'ultimo minuto.
 * Tempi dell'audio: 0-2,5 s battito (primo piano del rigorista), 2,5-4,4 fischio e rincorsa,
 * 4,4-8,75 tiro al rallentatore con i flash dei fotografi, poi la rete, la festa e il titolo.
 */
@Composable
private fun ScenaRigore3D(t: Float, squadre: Pair<it.androcalcio.data.Team, it.androcalcio.data.Team>, modifier: Modifier = Modifier) {
    val (squadraA, squadraB) = squadre
    // Esultanza scelta a caso tra quelle del gioco (Marco 07/12)
    val esultanza = remember { it.androcalcio.engine.Esultanza.Tipo.values().random() }
    val festa0 = t - Rig.FLASH
    val hud = remember(festa0 >= 0f) {
        it.androcalcio.ui.components.Hud3D(squadraA, squadraB, if (festa0 >= 0f) 1 else 0, 0, "90'+4", "", stemmi = true, scala = 0.6f)
    }
    val rosso = Color(squadraA.colorPrimary); val giallo = Color(0xFFFFD21F)
    val blu = Color(squadraB.colorPrimary).let { if (it == rosso) Color(squadraB.colorSecondary) else it }
    fun o(x: Float, y: Float, m: Color, n: Int, casa: Boolean, portiere: Boolean = false, forza: it.androcalcio.engine.Animazioni.Gesto? = null,
          forzaT: Float = 0f, lato: Float = 1f, id: Long = 0L, pose: it.androcalcio.engine.Esultanza.Pose = it.androcalcio.engine.Esultanza.Pose.FERMA) =
        Omino3D(x, y, m, Color.White, Color(0xFF1A1A1A), Pelli[n % Pelli.size], Capelli[n % Capelli.size],
            casa = casa, id = id, ruolo = if (portiere) "P" else "", num = n, guanti = if (portiere) Color(0xFFFF7A00) else Color.White,
            forza = forza, forzaT = forzaT, forzaLato = lato, forzaEsito = 0, pose = pose)
    fun lungo(a: Float, b: Float, k: Float) = a + (b - a) * k.coerceIn(0f, 1f)
    fun liscio(k: Float) = k.coerceIn(0f, 1f).let { it * it * (3f - 2f * it) }
    val dopoTiro = t - 4.4f
    val festa = t - Rig.FLASH
    // Rigorista: sistema la palla, indietreggia, rincorsa, tiro; poi corre verso la bandierina saltando
    val kRun = liscio((t - 2.5f) / 1.9f)
    val kPos = when {
        t < 1.2f -> Offset(lungo(0.893f, 0.892f, t), 0.5f)
        t < 2.5f -> Offset(lungo(0.892f, 0.86f, liscio((t - 1.2f) / 1.0f)), lungo(0.5f, 0.535f, liscio((t - 1.2f) / 1.0f)))
        dopoTiro < 0f -> Offset(lungo(0.86f, 0.888f, kRun), lungo(0.535f, 0.505f, kRun))
        festa < 0f -> Offset(lungo(0.888f, 0.9f, dopoTiro / 1.5f), lungo(0.505f, 0.495f, dopoTiro / 1.5f))
        else -> Offset(lungo(0.9f, 0.975f, liscio(festa / 4.2f)), lungo(0.495f, 0.1f, liscio(festa / 4.2f)))   // ~7 m/s (prima 13)
    }
    // Il piede tocca la palla esattamente quando parte (impatto a 0,43 del gesto, come nella partita)
    val calcio = if (dopoTiro in -0.6f..0.8f) it.androcalcio.engine.Animazioni.Gesto.CALCIO else null
    val poseKicker = if (festa > 4.2f) it.androcalcio.engine.Esultanza.poseMarcatore(esultanza, festa - 4.2f)   // esulta quando è arrivato
        else it.androcalcio.engine.Esultanza.Pose.FERMA
    val kicker = o(kPos.x, kPos.y, rosso, 9, true, forza = calcio, forzaT = ((dopoTiro + 0.6f) / 1.4f).coerceIn(0f, 1f), id = 9L, pose = poseKicker)
    val tuffo = t >= 6.0f
    // il portiere intuisce il lato sbagliato: si tuffa a sinistra, la palla va a destra
    val portiere = o(0.987f, lungo(0.5f, 0.47f, (t - 6.0f) / 1.2f), giallo, 1, false, portiere = true,
        forza = if (tuffo) it.androcalcio.engine.Animazioni.Gesto.TUFFO else null, forzaT = ((t - 6.0f) * 0.55f).coerceIn(0f, 1.4f), lato = -1f, id = 1L)   // 08/12: resta a terra (prima si rialzava girando)
    // Gli altri al limite dell'area; al gol i compagni corrono dal rigorista, gli avversari restano a terra o con le mani in testa
    val base = listOf(0.3f, 0.38f, 0.46f, 0.54f, 0.62f, 0.7f)
    val altri = base.mapIndexed { i, y ->
        val compagno = i % 2 == 0
        val x0 = if (i < 3) 0.815f else 0.805f
        val pos = if (compagno && festa > 0.6f) Offset(lungo(x0, kPos.x - 0.012f * (i + 1), liscio((festa - 0.6f) / 4.6f)),
            lungo(y, kPos.y + 0.02f * (i - 2), liscio((festa - 0.6f) / 4.6f))) else Offset(x0 + 0.004f * kotlin.math.sin(t * 1.3f + i), y)
        val p = if (compagno && festa > 5.2f) it.androcalcio.engine.Esultanza.poseCompagno(esultanza, festa - 5.2f, i)
            else it.androcalcio.engine.Esultanza.Pose.FERMA
        o(pos.x, pos.y, if (compagno) rosso else blu, 4 + i, compagno, id = 20L + i, pose = p)
    }
    val omini = listOf(kicker, portiere) + altri
    // Palla: sul dischetto, il rigorista la sistema; tiro al rallentatore all'incrocio basso a destra del portiere
    val kb = (dopoTiro / 4.35f).coerceIn(0f, 1f).let { 1f - (1f - it) * (1f - it) }   // parte più veloce, poi rallenta
    // Tiro a mezza altezza (1,2 m) all'angolo: passa sotto la traversa, arriva al fondo della rete (2,8 m dietro la linea),
    // la spinge fuori mentre si gonfia, poi cade a terra e rimbalza piano dentro la porta (Marco 07/12)
    val rete = ((t - Rig.FLASH) / 0.6f).coerceIn(0f, 1f)
    val fondo = 1f + 2.8f / 105f
    val bx = when {
        dopoTiro < 0f -> if (t < 1.2f) lungo(0.889f, 0.895f, t / 1.2f) else 0.895f
        festa < 0f -> lungo(0.895f, fondo, kb)
        else -> fondo + 0.012f * kotlin.math.sin(kotlin.math.PI.toFloat() * rete) - 0.006f * liscio((festa - 0.6f) / 0.8f)
    }
    val by = if (dopoTiro < 0f) 0.5f else lungo(0.5f, 0.535f, kb)
    val quota = when {
        dopoTiro <= 0f -> 0f
        festa < 0f -> 0.2f * kotlin.math.min(1f, kb * 1.4f) * (1f - 0.3f * kotlin.math.max(0f, kb - 0.85f) / 0.15f)
        else -> 0.14f * (1f - liscio(festa / 0.45f)) + 0.03f * kotlin.math.abs(kotlin.math.sin(festa * 7f)) * (1f - (festa / 1.2f).coerceIn(0f, 1f)) * (if (festa > 0.45f) 1f else 0f)
    }
    // Regia: primo piano, carrellata sulla rincorsa, inseguimento della palla, poi campo largo sulla festa
    val (focus, zoom) = when {
        t < 2.5f -> Offset(0.87f, 0.5f) to 1.1f
        t < 4.4f -> Offset(lungo(0.87f, 0.9f, kRun), 0.5f) to 1.0f
        t < Rig.FLASH -> Offset(lungo(0.9f, 0.95f, kb), 0.5f) to 1.0f
        else -> Offset(lungo(0.95f, 0.93f, festa / 4.5f), lungo(0.5f, 0.25f, liscio(festa / 4.5f))) to 1.0f
    }.let { (f, z) -> f to z * 0.85f }   // 07/12 sera: Marco vuole vedere tutta la porta e il portiere (prima 1,45)
    Campo3D(omini, Offset(lungo(0.86f, 0.9f, festa / 4.5f), 0.2f), bx, by, quota, modifier, riempi = true, reteCasaAttacca = true,
        rete = rete, focus = focus, zoom = zoom, hud = hud, proporzioniIss = false)
}

/** Effetti sopra la scena: bande cinema, battito, flash dei fotografi, coriandoli, fuochi e raggi del titolo. */
@Composable
private fun EffettiIntro(t: Float) {
    val coriandoli = remember {
        val r = java.util.Random(7)
        List(170) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.6f + 0.25f, r.nextFloat() * 6.28f, r.nextFloat(), r.nextInt(6).toFloat()) }
    }
    val flash = remember { val r = java.util.Random(11); List(60) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.35f, 4.4f + r.nextFloat() * 4.3f) } }
    val colori = listOf(Color(0xFFFFD600), Color(0xFFD62828), Color(0xFF1FA84F), Color.White, Color(0xFF3A86FF), Color(0xFFFF6F00))
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        // Battito del cuore: alone rosso ai bordi che pulsa (fino al fischio)
        if (t < 4.4f) {
            val b = (t * 1.15f) % 1f
            val pulsa = (if (b < 0.12f) b / 0.12f else (1f - (b - 0.12f) / 0.5f)).coerceIn(0f, 1f) * (1f - t / 4.4f * 0.5f)
            drawRect(Brush.radialGradient(listOf(Color.Transparent, Color(0xFF8B0000).copy(alpha = 0.55f * pulsa)), Offset(w / 2, h / 2), maxOf(w, h) * 0.7f))
        }
        // Flash dei fotografi in tribuna durante il rallentatore
        if (t in 4.4f..9f) flash.forEach { f ->
            val d = t - f[2]
            if (d in 0f..0.18f) {
                val c = Offset(f[0] * w, f[1] * h); val a = 1f - d / 0.18f
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = a), Color.Transparent), c, w * 0.06f), w * 0.06f, c)
            }
        }
        // Raggi di luce dietro il titolo
        if (t > Rig.TITOLO - 0.2f) {
            val k = ((t - Rig.TITOLO + 0.2f) / 0.8f).coerceIn(0f, 1f)
            val c = Offset(w / 2, h / 2); val r = maxOf(w, h)
            for (i in 0 until 14) {
                val a0 = i * (2 * Math.PI / 14) + t * 0.25
                val p = androidx.compose.ui.graphics.Path().apply {
                    moveTo(c.x, c.y)
                    lineTo(c.x + (r * kotlin.math.cos(a0)).toFloat(), c.y + (r * kotlin.math.sin(a0)).toFloat())
                    lineTo(c.x + (r * kotlin.math.cos(a0 + 0.13)).toFloat(), c.y + (r * kotlin.math.sin(a0 + 0.13)).toFloat()); close()
                }
                drawPath(p, Brush.radialGradient(listOf(Color(0xFFFFE082).copy(alpha = 0.28f * k), Color.Transparent), c, r * 0.8f))
            }
        }
        // Fuochi d'artificio sul titolo
        for ((n, t0) in listOf(9.4f, 10.6f, 11.8f, Rig.TITOLO + 0.1f, Rig.TITOLO + 1.0f, Rig.TITOLO + 1.9f, Rig.TITOLO + 2.8f).withIndex()) {
            val d = t - t0
            if (d !in 0f..1.4f) continue
            val c = Offset(w * (0.2f + 0.6f * ((n * 37) % 10) / 10f), h * (0.15f + 0.1f * (n % 3)))
            val col = colori[n % colori.size]
            for (i in 0 until 26) {
                val a = i * (2 * Math.PI / 26)
                val rr = w * 0.22f * (1f - (1f - d / 1.4f).let { it * it })
                val p = Offset(c.x + (rr * kotlin.math.cos(a)).toFloat(), c.y + (rr * kotlin.math.sin(a)).toFloat() + d * d * h * 0.04f)
                drawCircle(col.copy(alpha = (1f - d / 1.4f)), w * 0.008f, p)
            }
        }
        // Coriandoli dopo il gol
        val dg = t - Rig.FLASH
        if (dg > 0f && t < Rig.FOLLA) coriandoli.forEach { c ->
            val y = (-0.1f + dg * c[1] * 0.45f) * h
            if (y > h + 20f) return@forEach
            val x = (c[0] + 0.03f * kotlin.math.sin(dg * 2.5f + c[2])) * w
            val lato = w * 0.012f
            rotate((dg * 220f + c[2] * 57f) % 360f, Offset(x, y)) {
                drawRect(colori[c[4].toInt()], Offset(x - lato, y - lato * 0.5f), Size(lato * 2f, lato))
            }
        }
        // Bande nere da cinema che si aprono al gol
        val banda = h * 0.11f * (1f - ((t - Rig.FLASH) / 0.5f).coerceIn(0f, 1f))
        if (banda > 0f) { drawRect(Color.Black, Offset.Zero, Size(w, banda)); drawRect(Color.Black, Offset(0f, h - banda), Size(w, banda)) }
    }
    // Scritte del racconto
    val scritta = when {
        t in 0.3f..2.4f -> "FINALE · 90'+4 · 0-0"
        t in 2.5f..3.6f -> "RIGORE!"
        t in 4.6f..8.6f -> "● RALLENTATORE"
        else -> null
    }
    if (scritta != null) Box(Modifier.fillMaxSize().padding(top = 70.dp, start = 18.dp)) {
        val grande = scritta == "RIGORE!"
        if (grande) Titolone(scritta, 52, Modifier.align(Alignment.Center).scale(1f + 0.6f * (1f - ((t - 2.5f) / 0.25f).coerceIn(0f, 1f))))
        else {
            val piena = if (Lingua.inglese) Traduzioni.en(scritta) else scritta
            val lettere = if (scritta.startsWith("FINALE")) (((t - 0.3f) * 14).toInt()).coerceIn(0, piena.length) else piena.length
            val vis = if (scritta.startsWith("●") && ((t * 2).toInt() % 2 == 1)) 0.35f else 1f
            androidx.compose.material3.Text(piena.take(lettere), Modifier.alpha(vis), color = if (scritta.startsWith("●")) Color(0xFFFF5252) else Color.White,
                fontSize = 17.sp, fontWeight = FontWeight.Black, fontFamily = FontFamily.Monospace)
        }
    }
}
