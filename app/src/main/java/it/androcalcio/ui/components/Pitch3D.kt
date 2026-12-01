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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import it.androcalcio.engine.Falso3D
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
private const val VISTA_METRI = 52f
private const val RAPPORTO = 1.45f
/** Altezza massima della palla in metri (quota 1). */
private const val QUOTA_MAX = 6f

private val ErbaA = Color(0xFF3E9C3A)
private val ErbaB = Color(0xFF358A33)
private val Fuori = Color(0xFF2B6E2A)
private val Linea = Color.White.copy(alpha = 0.9f)
private val AnelloCasa = Color(0xFF2F6BFF)
private val AnelloOspiti = Color(0xFFFF8A1E)

/**
 * Campo in falso 3D (lavoro 7, passo 2): campo ruotato e schiacciato, telecamera che segue la palla,
 * omini pixel con ombra e due passi, anelli blu (casa) e arancio (ospiti) sotto chi è più vicino alla palla.
 * Le posizioni arrivano già calcolate dalla partita 2D (stesso motore).
 */
@Composable
fun Campo3D(omini: List<Omino3D>, arbitro: Offset, bx: Float, by: Float, quota: Float, modifier: Modifier = Modifier,
            hud: Hud3D? = null) {
    val cam = remember { Falso3D.Telecamera(VISTA_METRI, VISTA_METRI / RAPPORTO).also { it.salta(bx, by) } }
    val palla = rememberUpdatedState(bx to by)
    val fotogramma = remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) withFrameNanos { ns ->
            val (x, y) = palla.value
            cam.segui(x, y)
            fotogramma.longValue = ns
        }
    }

    Box(modifier.fillMaxWidth().aspectRatio(RAPPORTO)) {
    Canvas(Modifier.fillMaxSize()) {
        fotogramma.longValue   // ridisegna a ogni passo della telecamera
        val scala = size.width / VISTA_METRI
        fun s(x: Float, y: Float, q: Float = 0f): Offset {
            val v = cam.aVista(Falso3D.proj(x, y, q))
            return Offset(v.x * scala, v.y * scala)
        }
        drawRect(Fuori)
        prato(::s)
        linee(::s, scala)
        porta(::s, 0f, scala)
        porta(::s, 1f, scala)

        // Omini dal fondo verso lo schermo: chi è più in basso copre chi è dietro
        val vicinoCasa = omini.filter { it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) }
        val vicinoOspiti = omini.filter { !it.casa }.minByOrNull { hypot(it.x - bx, it.y - by) }
        val arb = Omino3D(arbitro.x, arbitro.y, Color(0xFFFFE23D), Color(0xFF111111), Color(0xFF111111),
            Color(0xFFF1C9A0), Color(0xFF3A2A1A), casa = false)
        val tutti = (omini + arb).sortedBy { s(it.x, it.y).y }
        val pallaTerra = s(bx, by)
        var pallaDisegnata = false
        val px = scala * 0.11f   // un pixel dell'omino: 17 pixel ≈ 1,9 m
        for (o in tutti) {
            val piedi = s(o.x, o.y)
            if (!pallaDisegnata && pallaTerra.y < piedi.y) { palla(::s, bx, by, quota, scala); pallaDisegnata = true }
            if (o === vicinoCasa) anello(piedi, AnelloCasa, px)
            if (o === vicinoOspiti) anello(piedi, AnelloOspiti, px)
            omino(o, piedi, px)
        }
        if (!pallaDisegnata) palla(::s, bx, by, quota, scala)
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
private fun DrawScope.prato(s: Proietta) {
    val n = 14
    for (i in 0 until n) {
        val x0 = i / n.toFloat(); val x1 = (i + 1) / n.toFloat()
        quad(s(x0, 0f, 0f), s(x1, 0f, 0f), s(x1, 1f, 0f), s(x0, 1f, 0f), if (i % 2 == 0) ErbaA else ErbaB)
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

/** Omino pixel con ombra: i piedi in [piedi], disegno da [Falso3D.PASSI]. */
private fun DrawScope.omino(o: Omino3D, piedi: Offset, px: Float) {
    drawOval(Color.Black.copy(alpha = 0.32f), Offset(piedi.x - px * 4.5f, piedi.y - px * 0.9f), Size(px * 10f, px * 2.2f))
    val disegno = Falso3D.PASSI[Falso3D.passo(o.x, o.y)]
    val x0 = piedi.x - px * Falso3D.PIXEL_LARGO / 2f
    val y0 = piedi.y - px * Falso3D.PIXEL_ALTO
    disegno.forEachIndexed { r, riga ->
        riga.forEachIndexed { c, ch ->
            val col = when (ch) {
                'H' -> o.capelli; 'S' -> o.pelle; 'M' -> o.maglia; 'N' -> o.numero
                'C' -> o.calzoncini; 'K' -> o.maglia; 'B' -> Color(0xFF111111); else -> null
            } ?: return@forEachIndexed
            drawRect(col, Offset(x0 + c * px, y0 + r * px), Size(px + 0.5f, px + 0.5f))
        }
    }
}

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
