package it.androcalcio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Team
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import it.androcalcio.engine.Animazioni
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Meteo
import it.androcalcio.engine.OminiVolto
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Un omino del falso 3D: posizione sul campo (0..1) e colori. */
data class Omino3D(
    val x: Float, val y: Float,
    val maglia: Color, val numero: Color, val calzoncini: Color,
    val pelle: Color, val capelli: Color,
    val casa: Boolean, val mio: Boolean = false,
    val id: Long = 0, val nome: String = "", val ruolo: String = "", val num: Int = 0,
    // Volto della scheda (null = omino base: arbitro e intro)
    val aspetto: OminiVolto.Aspetto? = null,
    val barba: Color = capelli, val fascia: Color = Color.White,
    val scarpe: Color = Color(0xFF111111), val guanti: Color = Color.White,
    // Gesto di esultanza (salto, capriola, giro...): vedi Esultanza.pose
    val pose: it.androcalcio.engine.Esultanza.Pose = it.androcalcio.engine.Esultanza.Pose.FERMA,
)

/**
 * Dati delle scritte del falso 3D (passo 3): squadre, punteggio, minuto, icona del tempo,
 * cartellini (1 giallo, 2 rosso) e ultima scritta grande (numero dell'evento, righe).
 */
data class Hud3D(
    val casa: Team, val ospiti: Team, val golCasa: Int, val golOspiti: Int,
    val minuto: String, val meteo: String,
    val cartellini: Map<Long, Int> = emptyMap(),
    val scritta: Pair<Int, List<String>>? = null,
)

/** Larghezza della vista in metri: circa metà campo, come ISS. */
private const val VISTA_METRI = 40f   // era 52: omini più grandi (lavoro 13)
private const val RAPPORTO = 1.45f
/** Altezza massima della palla in metri (quota 1). */
private const val QUOTA_MAX = 6f

private val ErbaA = Color(0xFF3E9C3A)
private val ErbaB = Color(0xFF358A33)
private val Fuori = Color(0xFF2B6E2A)
private val Linea = Color.White.copy(alpha = 0.9f)
private val AnelloCasa = Color(0xFF2F6BFF)
private val AnelloOspiti = Color(0xFFFF8A1E)

/** Zone che si rovinano per prime (aree di porta, centrocampo, fasce), in coordinate campo: uguali in 2D e 3D. */
internal val ZONE_USURA = listOf(0.07f to 0.50f, 0.93f to 0.50f, 0.50f to 0.50f, 0.14f to 0.50f, 0.86f to 0.50f,
    0.40f to 0.46f, 0.60f to 0.55f, 0.30f to 0.10f, 0.70f to 0.90f, 0.70f to 0.10f, 0.30f to 0.90f)
/** Posti fissi delle pozzanghere, uguali in 2D e 3D. */
internal val POSTI_POZZE = listOf(0.12f to 0.62f, 0.52f to 0.40f, 0.82f to 0.34f, 0.34f to 0.76f, 0.66f to 0.70f,
    0.22f to 0.24f, 0.90f to 0.72f, 0.45f to 0.16f, 0.74f to 0.52f, 0.08f to 0.28f)

/**
 * Campo in falso 3D (lavoro 7, passo 2): campo ruotato e schiacciato, telecamera che segue la palla,
 * omini pixel con ombra e due passi, anelli blu (casa) e arancio (ospiti) sotto chi è più vicino alla palla.
 * Le posizioni arrivano già calcolate dalla partita 2D (stesso motore).
 */
@Composable
fun Campo3D(omini: List<Omino3D>, arbitro: Offset, bx: Float, by: Float, quota: Float, modifier: Modifier = Modifier,
            hud: Hud3D? = null,
            meteo: Meteo.Tempo? = null, prato: Meteo.Campo? = null,
            sera: Boolean = false, usura: Float = 0f, pozze: Int = 0, neve: Float = 0f) {
    val cam = remember { it.androcalcio.engine.Prospettiva().also { it.salta(bx, by) } }   // stile PES (lavoro 13)
    val palla = rememberUpdatedState(bx to by)
    val fotogramma = remember { mutableLongStateOf(0L) }
    val animazioni = remember { Animazioni.Memoria() }   // corsa e gesti (lavoro 14b)
    LaunchedEffect(Unit) {
        while (true) withFrameNanos { ns ->
            val (x, y) = palla.value
            cam.segui(x, y)
            fotogramma.longValue = ns
        }
    }

    Box(modifier.fillMaxWidth().aspectRatio(RAPPORTO)) {
    Canvas(Modifier.fillMaxSize().clipToBounds()) {   // il campo non esce più dal riquadro
        val ns = fotogramma.longValue   // ridisegna a ogni passo della telecamera
        cam.schermo(size.width, size.height)
        fun s(x: Float, y: Float, q: Float = 0f): Offset { val v = cam.proietta(x, y, q); return Offset(v.x, v.y) }
        fun metro(x: Float, y: Float) = cam.proietta(x, y).pxMetro   // pixel per metro in quel punto
        val scala = metro(0.5f + cam.tx / Falso3D.LUNGHEZZA, 0.5f + cam.ty / Falso3D.LARGHEZZA)
        tribuna(cam, ns)
        drawRect(Fuori, Offset(0f, s(0.5f, 1.04f).y), Size(size.width, size.height))
        strisce(::s)
        pratoRovinato3D(::s, prato, usura, pozze, neve)
        linee(::s, scala)
        porta(::s, 0f, metro(0f, 0.5f))
        porta(::s, 1f, metro(1f, 0.5f))
        // Il buio della sera va sotto omini e palla, che restano ben visibili
        if (sera) luciSera3D()

        // Omini dal fondo verso lo schermo: chi è più in basso copre chi è dietro; più lontano = più piccolo
        val vicinoCasa = omini.filter { it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) }
        val vicinoOspiti = omini.filter { !it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) }
        val arb = Omino3D(arbitro.x, arbitro.y, Color(0xFFFFE23D), Color(0xFF111111), Color(0xFF111111),
            Color(0xFFF1C9A0), Color(0xFF3A2A1A), casa = false)
        // Animazioni: chiave = id del giocatore (o posto nella lista), arbitro a parte
        fun chiave(o: Omino3D, i: Int) = if (o === arb) -999L else if (o.id != 0L) o.id else -(i + 1L)
        val elenco = omini + arb
        val dt = if (animazioni.ultimoNs == 0L) 0f else (ns - animazioni.ultimoNs) / 1e9f
        if (ns != animazioni.ultimoNs) {
            Animazioni.aggiorna(animazioni, elenco.mapIndexed { i, o ->
                Animazioni.Giocatore(chiave(o, i), o.x * Falso3D.LUNGHEZZA, o.y * Falso3D.LARGHEZZA, o.casa, o.ruolo == "P")
            }, bx * Falso3D.LUNGHEZZA, by * Falso3D.LARGHEZZA, dt)
            animazioni.ultimoNs = ns
        }
        val chiavi = elenco.withIndex().associate { (i, o) -> o to chiave(o, i) }
        val tutti = elenco.sortedBy { s(it.x, it.y).y }
        val pallaTerra = s(bx, by)
        var pallaDisegnata = false
        val conPalla = omini.minByOrNull { hypot(it.x - bx, it.y - by) }
        for (o in tutti) {
            val piedi = s(o.x, o.y)
            val px = metro(o.x, o.y) * 0.11f   // 17 unità ≈ 1,9 m
            if (!pallaDisegnata && pallaTerra.y < piedi.y) { palla(::s, bx, by, quota, metro(bx, by)); pallaDisegnata = true }
            if (o === vicinoCasa) anello(piedi, AnelloCasa, px)
            if (o === vicinoOspiti) anello(piedi, AnelloOspiti, px)
            atleta(o, piedi, metro(o.x, o.y), animazioni.st[chiavi[o]])   // proporzioni e animazioni stile PES
            // Nome sopra chi ha la palla, come in PES
            if (o === conPalla && o.nome.isNotEmpty()) nomeSopra(o.nome, piedi, px, o.casa)
        }
        if (!pallaDisegnata) palla(::s, bx, by, quota, metro(bx, by))
        cielo3D(meteo, ns, scala)
        if (hud != null) radar(omini, bx, by)
    }
    if (hud != null) Scritte3D(hud, omini.minByOrNull { hypot(it.x - bx, it.y - by) })
    }
}

private val Pannello = Color(0xFF0B1E4A).copy(alpha = 0.88f)
private val Bordo = Color(0xFF8FB4FF)
private val Pixel = TextStyle(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, color = Color.White,
    shadow = Shadow(Color.Black, Offset(2f, 2f), 0f))

private fun nomeRuolo(r: String) = when (r) {
    "P" -> "PORTIERE"; "D" -> "DIFENSORE"; "C" -> "CENTROCAMPISTA"; "A" -> "ATTACCANTE"; else -> r
}

/** Scritte sopra il campo: tabellone in alto, pannello di chi ha la palla, scritte grandi degli eventi. */
@Composable
private fun BoxScope.Scritte3D(hud: Hud3D, conPalla: Omino3D?) {
    // In alto: bandiere, sigle, punteggio; a destra icona del tempo e cronometro
    Row(Modifier.align(Alignment.TopStart).fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween) {
        Row(Modifier.background(Pannello).border(1.dp, Bordo).padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            FlagBox(hud.casa.nazione)
            Text(hud.casa.shortName.uppercase(), style = Pixel, fontSize = 12.sp)
            Text("${hud.golCasa}-${hud.golOspiti}", style = Pixel.copy(color = Color(0xFFFFE23D)), fontSize = 14.sp)
            Text(hud.ospiti.shortName.uppercase(), style = Pixel, fontSize = 12.sp)
            FlagBox(hud.ospiti.nazione)
        }
        Row(Modifier.background(Pannello).border(1.dp, Bordo).padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(hud.meteo, fontSize = 12.sp)
            Text(hud.minuto, style = Pixel, fontSize = 12.sp)
        }
    }
    // In basso a sinistra: numero, nome, ruolo e cartellino di chi è più vicino alla palla
    if (conPalla != null && conPalla.nome.isNotEmpty()) {
        Row(Modifier.align(Alignment.BottomStart).padding(6.dp).background(Pannello)
            .border(1.dp, if (conPalla.casa) Color(0xFF2F6BFF) else Color(0xFFFF8A1E)).padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(conPalla.num.toString(), style = Pixel.copy(color = Color(0xFFFFE23D)), fontSize = 16.sp)
            Column {
                Text(conPalla.nome.uppercase(), style = Pixel, fontSize = 11.sp)
                Text(nomeRuolo(conPalla.ruolo), style = Pixel.copy(color = Bordo), fontSize = 9.sp)
            }
            when (hud.cartellini[conPalla.id]) {
                1 -> Box(Modifier.size(8.dp, 11.dp).background(Color(0xFFFFE23D)))
                2 -> Box(Modifier.size(8.dp, 11.dp).background(Color(0xFFE53935)))
                else -> {}
            }
        }
    }
    // Scritta grande al centro per 2,5 secondi (non all'apertura, solo per gli eventi nuovi)
    val primo = remember { hud.scritta?.first }
    var righe by remember { mutableStateOf<List<String>?>(null) }
    LaunchedEffect(hud.scritta?.first) {
        val s = hud.scritta ?: return@LaunchedEffect
        if (s.first == primo) return@LaunchedEffect
        righe = s.second; delay(2500); righe = null
    }
    righe?.let { r ->
        Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
            r.forEach { riga ->
                val col = when (riga) { "GOL!", "AMMONITO" -> Color(0xFFFFE23D); "ESPULSO" -> Color(0xFFFF3B3B); else -> Color.White }
                Text(riga, style = Pixel.copy(color = col, shadow = Shadow(Color.Black, Offset(4f, 4f), 0f)),
                    fontSize = if (riga == "GOL!") 44.sp else 30.sp)
            }
        }
    }
}

/** Nome del giocatore con la palla, sopra la testa (testo nativo: nessuna dipendenza in più). */
private fun DrawScope.nomeSopra(nome: String, piedi: Offset, px: Float, casa: Boolean) {
    val paint = android.graphics.Paint().apply {
        isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER
        textSize = (px * 4.2f).coerceIn(22f, 44f); typeface = android.graphics.Typeface.create(android.graphics.Typeface.MONOSPACE, android.graphics.Typeface.BOLD)
        color = android.graphics.Color.WHITE; setShadowLayer(3f, 2f, 2f, android.graphics.Color.BLACK)
    }
    val y = piedi.y - px * 19.5f
    val testo = nome.substringAfterLast(' ').uppercase()
    val larga = paint.measureText(testo) / 2 + 8f
    drawRect(if (casa) AnelloCasa.copy(alpha = 0.75f) else AnelloOspiti.copy(alpha = 0.75f),
        Offset(piedi.x - larga, y - paint.textSize), Size(larga * 2, paint.textSize * 1.25f))
    drawContext.canvas.nativeCanvas.drawText(testo, piedi.x, y, paint)
}

/** Tribuna sul lato lontano e cielo, stile PES: muro di pubblico a puntini colorati, con piccoli flash. */
private fun DrawScope.tribuna(cam: it.androcalcio.engine.Prospettiva, ns: Long) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0E1A3A), Color(0xFF26375F))))
    val L = Falso3D.LUNGHEZZA / 2; val y0 = Falso3D.LARGHEZZA / 2 + 6f
    // Gradoni: 10 file che salgono e si allontanano
    val colori = listOf(Color(0xFFD62828), Color(0xFFF1FAEE), Color(0xFFFFB703), Color(0xFF3A86FF), Color(0xFF2A9D8F), Color(0xFF6C757D))
    val fase = (ns / 90_000_000L).toInt()
    for (r in 0 until 10) {
        val yy = y0 + r * 1.6f; val z = 1.2f + r * 1.1f
        val a = cam.metri(-L - 12f, yy, z)
        val a2 = cam.metri(-L - 12f, yy + 1.6f, z + 1.1f)
        val alto = (a.y - a2.y).coerceAtLeast(2f)
        drawRect(Color(0xFF1C2541), Offset(0f, a2.y), Size(size.width, alto + 1f))
        val passo = 1.4f
        var mx = cam.tx - 30f; mx -= mx % passo
        while (mx < cam.tx + 30f) {
            val p = cam.metri(mx, yy + 0.8f, z + 0.5f)
            if (p.x in -10f..size.width + 10f) {
                val k = ((mx / passo).toInt() * 7 + r * 13).let { if (it < 0) -it else it }
                val flash = (k + fase) % 97 == 0
                val lato = p.pxMetro * 0.55f
                drawRect(if (flash) Color.White else colori[k % colori.size], Offset(p.x - lato / 2, p.y - lato), Size(lato, lato * 1.3f))
            }
            mx += passo
        }

    }
    // Cartelloni pubblicitari a bordo campo
    val c0 = cam.metri(-L - 5f, Falso3D.LARGHEZZA / 2 + 3f, 0f); val c1 = cam.metri(-L - 5f, Falso3D.LARGHEZZA / 2 + 3f, 1f)
    drawRect(Color(0xFF0D47A1), Offset(0f, c1.y), Size(size.width, (c0.y - c1.y).coerceAtLeast(2f)))
    var mx = cam.tx - 30f; mx -= mx % 8f
    while (mx < cam.tx + 30f) {
        val p0 = cam.metri(mx, Falso3D.LARGHEZZA / 2 + 3f, 0.15f); val p1 = cam.metri(mx + 7f, Falso3D.LARGHEZZA / 2 + 3f, 0.85f)
        val ii = ((mx / 8f).toInt() and 3)
        drawRect(listOf(Color(0xFFFFD600), Color.White, Color(0xFFE53935), Color(0xFF00C853))[ii], Offset(p0.x, p1.y), Size(p1.x - p0.x, p0.y - p1.y))
        mx += 8f
    }
}

/** Radar in basso a destra: campo visto dall'alto, pallini blu (casa) e arancio (ospiti), palla bianca. */
private fun DrawScope.radar(omini: List<Omino3D>, bx: Float, by: Float) {
    val rw = size.width * 0.24f
    val rh = rw * Falso3D.LARGHEZZA / Falso3D.LUNGHEZZA
    val o = Offset(size.width - rw - size.width * 0.015f, size.height - rh - size.width * 0.015f)
    drawRect(Color(0xFF0B1E4A).copy(alpha = 0.75f), o, Size(rw, rh))
    drawRect(Color(0xFF8FB4FF), o, Size(rw, rh), style = Stroke(width = 2f))
    drawLine(Color(0xFF8FB4FF).copy(alpha = 0.6f), Offset(o.x + rw / 2, o.y), Offset(o.x + rw / 2, o.y + rh), 1.5f)
    val r = rw * 0.022f
    for (g in omini) drawCircle(if (g.casa) AnelloCasa else AnelloOspiti, r, Offset(o.x + g.x * rw, o.y + g.y * rh))
    drawCircle(Color.White, r * 1.1f, Offset(o.x + bx * rw, o.y + by * rh))
}

private typealias Proietta = (Float, Float, Float) -> Offset

private fun DrawScope.quad(a: Offset, b: Offset, c: Offset, d: Offset, col: Color) {
    val p = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
    drawPath(p, col)
}

/** Prato a strisce lungo il campo. */
private fun DrawScope.strisce(s: Proietta) {
    val n = 14
    for (i in 0 until n) {
        val x0 = i / n.toFloat(); val x1 = (i + 1) / n.toFloat()
        quad(s(x0, 0f, 0f), s(x1, 0f, 0f), s(x1, 1f, 0f), s(x0, 1f, 0f), if (i % 2 == 0) ErbaA else ErbaB)
    }
}

/** Macchia rotonda sul terreno (raggio in metri): proiettata, quindi segue la prospettiva. */
private fun DrawScope.macchia(s: Proietta, x: Float, y: Float, rx: Float, ry: Float, col: Color) {
    val p = Path()
    for (k in 0 until 16) {
        val a = k / 16.0 * 2 * PI
        val q = s(x + (rx * cos(a)).toFloat() / Falso3D.LUNGHEZZA, y + (ry * sin(a)).toFloat() / Falso3D.LARGHEZZA, 0f)
        if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
    }
    p.close()
    drawPath(p, col)
}

/** Neve a terra, chiazze di terra, pozzanghere e velo scuro del campo pesante. */
private fun DrawScope.pratoRovinato3D(s: Proietta, campo: Meteo.Campo?, usura: Float, pozze: Int, neve: Float) {
    if (campo == Meteo.Campo.PESANTE || campo == Meteo.Campo.PESSIMO)
        drawRect(Color(0xFF5A3B1E).copy(alpha = if (campo == Meteo.Campo.PESSIMO) 0.20f else 0.11f))
    if (neve > 0f) {
        drawRect(Color.White.copy(alpha = 0.38f * neve))
        for (k in 0 until (60 * neve).toInt())
            macchia(s, ((k * 61 + 13) % 97) / 97f, ((k * 37 + 5) % 89) / 89f, 2.2f, 1.6f, Color.White.copy(alpha = 0.45f))
    }
    if (usura > 0.05f) {
        val quante = (3 + usura * 8).toInt().coerceAtMost(ZONE_USURA.size)
        ZONE_USURA.take(quante).forEachIndexed { i, (x, y) ->
            val terra = Color(0xFF6B4A22).copy(alpha = 0.20f + 0.40f * usura)
            macchia(s, x, y, 1.9f + 3.1f * usura, 1.6f + 2.9f * usura, terra)
            macchia(s, x + 0.022f, y + if (i % 2 == 0) 0.03f else -0.03f, 1.3f, 1.1f, terra)
        }
    }
    POSTI_POZZE.take(pozze.coerceIn(0, POSTI_POZZE.size)).forEachIndexed { i, (x, y) ->
        val rx = 2.9f + 0.6f * (i % 3); val ry = 1.6f + 0.3f * (i % 2)
        macchia(s, x, y, rx * 1.15f, ry * 1.2f, Color(0xFF4A3A22).copy(alpha = 0.45f))
        macchia(s, x, y, rx, ry, Color(0xFF7FA6C9).copy(alpha = 0.70f))
        macchia(s, x - 0.008f, y - 0.006f, rx * 0.35f, ry * 0.22f, Color.White.copy(alpha = 0.65f))
    }
}

/** Partita di sera: velo blu notte e aloni dei riflettori dai quattro angoli dello schermo. */
private fun DrawScope.luciSera3D() {
    val w = size.width; val h = size.height
    drawRect(Color(0xFF06102B).copy(alpha = 0.38f))
    for (a in listOf(Offset(0f, 0f), Offset(w, 0f), Offset(0f, h), Offset(w, h)))
        drawCircle(Brush.radialGradient(listOf(Color(0xFFFFF4C2).copy(alpha = 0.34f), Color.Transparent), a, w * 0.45f), w * 0.45f, a)
}

/** Il tempo sopra il campo: pioggia, neve, nebbia, vento, caldo. [ns] = tempo del fotogramma, per il movimento. */
private fun DrawScope.cielo3D(meteo: Meteo.Tempo?, ns: Long, scala: Float) {
    val w = size.width; val h = size.height
    fun fase(millis: Long) = (ns / 1_000_000L % millis) / millis.toFloat()
    when (meteo) {
        Meteo.Tempo.PIOGGIA -> {
            drawRect(Color(0xFF1B2A44).copy(alpha = 0.14f))
            val f = fase(1100)
            for (k in 0 until 110) {
                val x = ((k * 97) % 101) / 101f * w
                val y = ((((k * 53) % 103) / 103f + f) % 1f) * h
                drawLine(Color(0xFFBFD8FF).copy(alpha = 0.55f), Offset(x, y), Offset(x - scala * 0.35f, y + scala * 1.2f), 2f)
            }
        }
        Meteo.Tempo.NEVE -> {
            val f = fase(4000)
            for (k in 0 until 90) {
                val x = ((k * 97) % 101) / 101f * w + sin(f * 2 * PI + k).toFloat() * scala * 0.8f
                val y = ((((k * 53) % 103) / 103f + f) % 1f) * h
                drawCircle(Color.White.copy(alpha = 0.85f), scala * (0.10f + 0.04f * (k % 3)), Offset(x, y))
            }
        }
        // Più fitta in alto, cioè nella parte lontana del campo
        Meteo.Tempo.NEBBIA -> drawRect(Brush.verticalGradient(
            listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.10f))))
        Meteo.Tempo.VENTO -> {
            val f = fase(1100)
            for (k in 0 until 16) {
                val x = ((((k * 37) % 101) / 101f + f) % 1f) * w
                val y = ((k * 71) % 103) / 103f * h
                drawLine(Color.White.copy(alpha = 0.35f), Offset(x, y), Offset(x + scala * 3f, y), 2f, StrokeCap.Round)
            }
        }
        Meteo.Tempo.CALDO -> drawRect(Brush.verticalGradient(
            listOf(Color(0xFFFFB300).copy(alpha = 0.22f), Color(0xFFFF8A00).copy(alpha = 0.08f))))
        else -> {}
    }
}

private fun DrawScope.linea(s: Proietta, x0: Float, y0: Float, x1: Float, y1: Float, w: Float) =
    drawLine(Linea, s(x0, y0, 0f), s(x1, y1, 0f), w)

/** Linee del campo in misure reali (area 16,5 m, area piccola 5,5 m, cerchio 9,15 m). */
private fun DrawScope.linee(s: Proietta, scala: Float) {
    val w = scala * 0.18f
    val L = Falso3D.LUNGHEZZA; val W = Falso3D.LARGHEZZA
    fun rett(x0: Float, y0: Float, x1: Float, y1: Float) {
        linea(s, x0, y0, x1, y0, w); linea(s, x1, y0, x1, y1, w); linea(s, x1, y1, x0, y1, w); linea(s, x0, y1, x0, y0, w)
    }
    rett(0f, 0f, 1f, 1f)
    linea(s, 0.5f, 0f, 0.5f, 1f, w)
    val ay = 20.16f / W; val py = 9.16f / W
    rett(0f, 0.5f - ay, 16.5f / L, 0.5f + ay)
    rett(1f - 16.5f / L, 0.5f - ay, 1f, 0.5f + ay)
    rett(0f, 0.5f - py, 5.5f / L, 0.5f + py)
    rett(1f - 5.5f / L, 0.5f - py, 1f, 0.5f + py)
    // Cerchio di centrocampo: poligono di 40 lati, già deformato dalla proiezione
    val p = Path()
    for (k in 0..40) {
        val a = k / 40.0 * 2 * PI
        val q = s(0.5f + (9.15f * cos(a)).toFloat() / L, 0.5f + (9.15f * sin(a)).toFloat() / W, 0f)
        if (k == 0) p.moveTo(q.x, q.y) else p.lineTo(q.x, q.y)
    }
    drawPath(p, Linea, style = Stroke(width = w))
    for (x in listOf(0.5f, 11f / L, 1f - 11f / L)) drawCircle(Linea, w * 1.2f, s(x, 0.5f, 0f))
}

/** Porta in piedi: pali alti 2,44 m, larga 7,32 m, rete dietro. */
private fun DrawScope.porta(s: Proietta, x: Float, scala: Float) {
    val mezza = 3.66f / Falso3D.LARGHEZZA
    val h = 2.44f
    val dietro = if (x == 0f) -2f / Falso3D.LUNGHEZZA else 2f / Falso3D.LUNGHEZZA
    val y0 = 0.5f - mezza; val y1 = 0.5f + mezza
    val rete = Color.White.copy(alpha = 0.28f)
    quad(s(x, y0, h), s(x, y1, h), s(x + dietro, y1, h * 0.8f), s(x + dietro, y0, h * 0.8f), rete)
    quad(s(x + dietro, y0, h * 0.8f), s(x + dietro, y1, h * 0.8f), s(x + dietro, y1, 0f), s(x + dietro, y0, 0f), rete)
    val pw = scala * 0.22f
    drawLine(Color.White, s(x, y0, 0f), s(x, y0, h), pw)
    drawLine(Color.White, s(x, y1, 0f), s(x, y1, h), pw)
    drawLine(Color.White, s(x, y0, h), s(x, y1, h), pw)
}

private fun DrawScope.anello(c: Offset, col: Color, px: Float) =
    drawOval(col, Offset(c.x - px * 6.5f, c.y - px * 1.6f), Size(px * 13f, px * 3.2f), style = Stroke(width = px * 0.9f))

/** Omino pixel con ombra: i piedi in [piedi], disegno da [Falso3D.PASSI] o dal volto ([OminiVolto]). */
private fun DrawScope.omino(o: Omino3D, piedi: Offset, px: Float) {
    drawOval(Color.Black.copy(alpha = 0.32f), Offset(piedi.x - px * 4.5f, piedi.y - px * 0.9f), Size(px * 10f, px * 2.2f))
    val lato = px / 2   // pixel HD: metà dell'unità, l'omino resta alto come prima
    val x0 = piedi.x - lato * Falso3D.PIXEL_LARGO / 2f
    val y0 = piedi.y - lato * Falso3D.PIXEL_ALTO
    val a = o.aspetto
    val passo = Falso3D.passo(o.x, o.y)
    val pz = o.pose
    // Salto e capriola: l'omino si alza, ruota attorno ai piedi e si schiaccia o si gira (giro su se stesso)
    val alza = pz.dy * lato * Falso3D.PIXEL_ALTO
    val sopra = if (a == null) 0 else OminiVolto.SOPRA   // i tagli alti escono sopra la testa
    withTransform({
        translate(0f, -alza)
        if (pz.rot != 0f) rotate(pz.rot, Offset(piedi.x, piedi.y))
        if (pz.sx != 1f || pz.sy != 1f) scale(pz.sx, pz.sy, Offset(piedi.x, piedi.y))
    }) {
        for (tr in if (a == null) Falso3D.TRATTI[passo] else OminiVolto.tratti(a)[passo]) {
            val col = when (tr.tipo) {
                'H' -> o.capelli; 'h' -> ombra(o.capelli); 'S' -> o.pelle; 's' -> ombra(o.pelle)
                'E', 'G' -> Color(0xFF111111); 'B' -> o.scarpe; 'M', 'K' -> o.maglia; 'm' -> ombra(o.maglia); 'N' -> o.numero
                'C' -> o.calzoncini; 'c' -> ombra(o.calzoncini)
                'b' -> o.barba; 'd' -> ombra(o.barba); 'z' -> lerp(o.pelle, o.barba, 0.45f)
                'V' -> Color(0xFF29B6F6); 'F' -> o.fascia; 'O' -> Color(0xFFFFD54F)
                'W' -> o.guanti; 'w' -> ombra(o.guanti); else -> continue
            }
            drawRect(col, Offset(x0 + tr.colonna * lato, y0 + (tr.riga - sopra) * lato), Size(tr.lungo * lato + 0.5f, lato + 0.5f))
        }
    }
}

/** Lo stesso colore un po' più scuro, per le ombre dell'omino. */
private fun ombra(c: Color) = Color(c.red * 0.74f, c.green * 0.74f, c.blue * 0.74f, c.alpha)

/** Pallone con ombra a terra: più è alto, più l'ombra resta lontana e piccola. */
private fun DrawScope.palla(s: Proietta, bx: Float, by: Float, quota: Float, scala: Float) {
    val q = quota.coerceIn(0f, 1f) * QUOTA_MAX
    val terra = s(bx, by, 0f)
    val aria = s(bx, by, q + 0.3f)
    val r = scala * 0.32f
    val om = 1f - 0.4f * quota.coerceIn(0f, 1f)
    drawOval(Color.Black.copy(alpha = 0.35f * om), Offset(terra.x - r * om, terra.y - r * 0.4f * om), Size(2 * r * om, 0.8f * r * om))
    drawCircle(Color.White, r, aria)
    drawCircle(Color(0xFF111111), r * 0.35f, aria)
    drawCircle(Color(0xFF111111), r, aria, style = Stroke(width = r * 0.22f))
}
