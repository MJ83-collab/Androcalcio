package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

private val Inchiostro = Color(0xFF0B0B10)
private val Pelle = Color(0xFFE2B48C)
private val PelleOmbra = Color(0xFFB98660)

private fun ease(x: Float): Float { val t = x.coerceIn(0f, 1f); return t * t * (3 - 2 * t) }
private fun fase(t: Float, a: Float, b: Float) = ((t - a) / (b - a)).coerceIn(0f, 1f)

/**
 * Apertura manga (lavoro 13, richiesta di Marco: stile manga, portiere, bandiere che sventolano, pallone con cuciture,
 * linee di velocità, posa a gambe larghe prima del tiro). Stadio di notte con retini, tratto nero spesso, giocatore
 * di spalle. Tempi in secondi, coerenti con engine/Intro: tiro a 3,4 s, gol a 4,9 s. Solo disegno, nessuna immagine.
 */
@Composable
fun StadioIntro(t: Float, maglia: Color, calzoncini: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        val u = h * 0.0105f
        val orizz = h * 0.40f
        val tiro = fase(t, 3.4f, 4.5f)                 // volo del pallone
        val scossa = if (t in 3.4f..3.75f) sin(t * 90f) * u * 0.35f * (1f - fase(t, 3.4f, 3.75f)) else 0f
        val zoom = 1f + 0.22f * ease(t / 4.9f)
        withTransform({
            translate(scossa, abs(scossa) * 0.6f)
            scale(zoom, zoom, Offset(w / 2f, h * 0.92f))
        }) {
            cielo(w, orizz, t)
            tribune(w, orizz, t, u)
            bandiere(w, orizz, t, u)
            prato(w, h, orizz)
            val porta = porta(w, h, orizz, t, tiro)
            // Giocatore di spalle: ground più in alto durante la rincorsa
            val rinc = ease(fase(t, 2.3f, 3.4f))
            val cx = w * 0.46f + u * 1.2f * rinc
            val terra = h * 0.95f - u * 3.2f * rinc
            val pallaX0 = cx + 3.2f * u; val pallaY0 = terra - 9.5f * u
            // Pallone
            val bp = palla(t, tiro, pallaX0, pallaY0, porta, u)
            ball(bp.first, bp.second, bp.third, t, u, tiro)
            giocatore(cx, terra, u, t, maglia, calzoncini)
            portiere(porta, t, tiro, u)
        }
        lineeVelocita(w, h, t, orizz)
        if (t in 4.9f..5.2f) drawRect(Color.White.copy(alpha = 0.7f * (1f - (t - 4.9f) / 0.3f)), Offset.Zero, Size(w, h))
        // Cornice da pannello manga
        drawRect(Inchiostro, Offset.Zero, size, style = Stroke(width = u * 1.1f))
    }
}

// ---------- Sfondo ----------

private fun DrawScope.cielo(w: Float, orizz: Float, t: Float) {
    drawRect(Brush.verticalGradient(listOf(Color(0xFF05060F), Color(0xFF16224A)), 0f, orizz), Offset.Zero, Size(w, orizz))
    // Retino: puntini che si diradano verso il basso
    val passo = w / 34f
    var y = passo / 2
    var riga = 0
    while (y < orizz) {
        val x0 = if (riga % 2 == 0) 0f else passo / 2
        val r = passo * 0.34f * (1f - y / orizz * 0.8f)
        var x = x0
        while (x < w) { drawCircle(Color(0x33FFFFFF), r, Offset(x, y)); x += passo }
        y += passo * 0.55f; riga++
    }
}

private fun DrawScope.tribune(w: Float, orizz: Float, t: Float, u: Float) {
    val righe = 8
    for (r in 0 until righe) {
        val y = orizz * (0.20f + 0.095f * r)
        val alto = orizz * 0.085f
        drawRect(Color(0xFF0E1530), Offset(0f, y), Size(w, alto))
        drawLine(Inchiostro, Offset(0f, y + alto), Offset(w, y + alto), u * 0.35f)
        val n = 46
        for (c in 0 until n) {
            val x = (c + 0.5f + (r % 2) * 0.5f) * w / n
            val k = (c * 11 + r * 17) % 7
            val col = when (k) { 0 -> Color(0xFFE63946); 1 -> Color(0xFFF1FAEE); 2 -> Color(0xFFFFB703); 3 -> Color(0xFF3A86FF); 4 -> Color(0xFF2A9D8F); 5 -> Color(0xFF8338EC); else -> Color(0xFFADB5BD) }
            val flash = sin(t * 8f + c * 3.1f + r * 1.7f) > 0.985f
            val salto = if (t > 4.3f) abs(sin(t * 11f + c)) * u * 1.4f else abs(sin(t * 2.2f + c * 0.7f)) * u * 0.25f
            val rr = w / n * 0.30f
            drawCircle(if (flash) Color.White else col, rr, Offset(x, y + alto * 0.55f - salto))
            drawCircle(Inchiostro, rr, Offset(x, y + alto * 0.55f - salto), style = Stroke(width = u * 0.18f))
        }
    }
    // Riflettori
    for (px in listOf(0.08f, 0.32f, 0.68f, 0.92f)) {
        val c = Offset(w * px, orizz * 0.10f)
        drawCircle(Brush.radialGradient(listOf(Color(0xE6FFFFFF), Color(0x00FFFFFF)), c, w * 0.12f), w * 0.12f, c)
        drawRect(Color.White, Offset(c.x - w * 0.02f, c.y - orizz * 0.03f), Size(w * 0.04f, orizz * 0.05f))
        drawRect(Inchiostro, Offset(c.x - w * 0.02f, c.y - orizz * 0.03f), Size(w * 0.04f, orizz * 0.05f), style = Stroke(width = u * 0.3f))
    }
}

/** Bandiere sulle tribune: asta, drappo che ondeggia (onda che cresce verso la punta), bordo nero. */
private fun DrawScope.bandiere(w: Float, orizz: Float, t: Float, u: Float) {
    val colori = listOf(
        listOf(Color(0xFF1E4FD8), Color.White), listOf(Color(0xFFD62828), Color.White),
        listOf(Color(0xFF1FA84F), Color.White, Color(0xFFD62828)), listOf(Color(0xFFFFD60A), Color(0xFF111111)),
        listOf(Color(0xFF8338EC), Color.White), listOf(Color(0xFFD62828), Color(0xFFFFD60A)))
    val n = 7
    for (i in 0 until n) {
        val x = w * (0.07f + 0.86f * i / (n - 1))
        val base = orizz * (0.60f + 0.05f * (i % 2))
        val alta = orizz * 0.32f
        drawLine(Inchiostro, Offset(x, base), Offset(x, base - alta), u * 0.55f, StrokeCap.Round)
        drawLine(Color(0xFFCCCCCC), Offset(x, base), Offset(x, base - alta), u * 0.25f, StrokeCap.Round)
        val col = colori[i % colori.size]
        val lar = w * 0.085f; val alt = alta * 0.42f
        val passi = 10
        val vento = t * 5f + i * 1.3f
        val strisce = col.size
        for (s in 0 until strisce) {
            val y0 = s.toFloat() / strisce; val y1 = (s + 1f) / strisce
            val p = Path()
            for (k in 0..passi) {
                val f = k / passi.toFloat()
                val onda = sin(vento - f * 5f) * u * 1.3f * f
                val px = x + f * lar
                val py = base - alta + y0 * alt + onda
                if (k == 0) p.moveTo(px, py) else p.lineTo(px, py)
            }
            for (k in passi downTo 0) {
                val f = k / passi.toFloat()
                val onda = sin(vento - f * 5f) * u * 1.3f * f
                p.lineTo(x + f * lar, base - alta + y1 * alt + onda)
            }
            p.close()
            drawPath(p, col[s])
        }
        // Bordo
        val b = Path()
        for (k in 0..passi) { val f = k / passi.toFloat(); val px = x + f * lar; val py = base - alta + sin(vento - f * 5f) * u * 1.3f * f; if (k == 0) b.moveTo(px, py) else b.lineTo(px, py) }
        for (k in passi downTo 0) { val f = k / passi.toFloat(); b.lineTo(x + f * lar, base - alta + alt + sin(vento - f * 5f) * u * 1.3f * f) }
        b.close()
        drawPath(b, Inchiostro, style = Stroke(width = u * 0.28f, join = StrokeJoin.Round))
    }
}

private fun DrawScope.prato(w: Float, h: Float, orizz: Float) {
    val strisce = 10
    for (i in 0 until strisce) {
        val y0 = orizz + (h - orizz) * i / strisce; val y1 = orizz + (h - orizz) * (i + 1) / strisce
        drawRect(if (i % 2 == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32), Offset(0f, y0), Size(w, y1 - y0 + 1f))
    }
    drawLine(Inchiostro, Offset(0f, orizz), Offset(w, orizz), 4f)
}

// ---------- Porta e portiere ----------

private data class Porta(val x: Float, val y: Float, val w: Float, val h: Float)

private fun DrawScope.porta(w: Float, h: Float, orizz: Float, t: Float, tiro: Float): Porta {
    val pw = w * 0.34f; val ph = h * 0.115f
    val px = (w - pw) / 2f; val py = orizz - ph * 0.25f
    drawRect(Color(0xFF080C16), Offset(px, py), Size(pw, ph))
    // Rete che si gonfia quando entra il pallone
    val gonfia = if (tiro > 0.9f) sin(((tiro - 0.9f) * 10f).coerceIn(0f, 1f) * PI.toFloat()) * ph * 0.10f else 0f
    for (i in 1 until 16) drawLine(Color(0x55FFFFFF), Offset(px + pw * i / 16f, py), Offset(px + pw * i / 16f + gonfia * 0.4f, py + ph + gonfia), 1.5f)
    for (i in 1 until 7) drawLine(Color(0x55FFFFFF), Offset(px, py + ph * i / 7f), Offset(px + pw, py + ph * i / 7f + gonfia), 1.5f)
    val palo = w * 0.012f
    drawRect(Inchiostro, Offset(px - palo * 1.4f, py - palo * 1.4f), Size(pw + palo * 2.8f, ph + palo * 1.4f))
    drawRect(Color.White, Offset(px - palo, py - palo), Size(pw + palo * 2f, palo))
    drawRect(Color.White, Offset(px - palo, py - palo), Size(palo, ph + palo))
    drawRect(Color.White, Offset(px + pw, py - palo), Size(palo, ph + palo))
    return Porta(px, py, pw, ph)
}

private fun DrawScope.portiere(g: Porta, t: Float, tiro: Float, u: Float) {
    val alt = g.h * 0.80f; val k = alt / 20f
    val respiro = sin(t * 6f) * k * 0.4f
    val tuffo = ease(fase(tiro, 0.12f, 0.75f))                 // il portiere si butta dal lato sbagliato
    val cx = g.x + g.w / 2f + tuffo * g.w * 0.30f
    val terra = g.y + g.h - k * (if (tuffo > 0f) -tuffo * 4f else 0f)
    withTransform({
        translate(0f, -tuffo * k * 3f)
        rotate(tuffo * 68f, Offset(cx, terra - alt * 0.5f))
    }) {
        fun arto(a: Offset, b: Offset, wd: Float, col: Color) {
            drawLine(Inchiostro, a, b, wd + u * 0.5f, StrokeCap.Round); drawLine(col, a, b, wd, StrokeCap.Round)
        }
        val gialla = Color(0xFFFFD60A); val nera = Color(0xFF1A1A1A)
        val anca = Offset(cx, terra - 9f * k); val spalla = Offset(cx, terra - 15.5f * k + respiro)
        arto(Offset(cx - 1.6f * k, anca.y), Offset(cx - 3.4f * k, terra), 2.2f * k, nera)
        arto(Offset(cx + 1.6f * k, anca.y), Offset(cx + 3.4f * k, terra), 2.2f * k, nera)
        arto(anca, spalla, 5f * k, gialla)                                   // busto
        val alza = if (tuffo > 0f) tuffo else 0f
        val mano = Offset(4.6f * k + alza * 3f * k, -(2f + alza * 7f) * k)
        arto(Offset(cx - 2.4f * k, spalla.y + k), Offset(cx - mano.x, spalla.y + mano.y + 4f * k), 1.9f * k, gialla)
        arto(Offset(cx + 2.4f * k, spalla.y + k), Offset(cx + mano.x, spalla.y + mano.y + 4f * k), 1.9f * k, gialla)
        drawCircle(Color.White, 1.5f * k, Offset(cx - mano.x, spalla.y + mano.y + 4f * k)); drawCircle(Inchiostro, 1.5f * k, Offset(cx - mano.x, spalla.y + mano.y + 4f * k), style = Stroke(width = u * 0.25f))
        drawCircle(Color.White, 1.5f * k, Offset(cx + mano.x, spalla.y + mano.y + 4f * k)); drawCircle(Inchiostro, 1.5f * k, Offset(cx + mano.x, spalla.y + mano.y + 4f * k), style = Stroke(width = u * 0.25f))
        drawCircle(Pelle, 2.1f * k, Offset(cx, spalla.y - 3.2f * k)); drawCircle(Inchiostro, 2.1f * k, Offset(cx, spalla.y - 3.2f * k), style = Stroke(width = u * 0.25f))
        drawArc(Inchiostro, 180f, 180f, true, Offset(cx - 2.1f * k, spalla.y - 5.3f * k), Size(4.2f * k, 2.4f * k))
    }
}

// ---------- Pallone ----------

/** Posizione (x, y, raggio) del pallone: fermo a terra, poi vola verso l'incrocio alto (sinistra del portiere che si butta a destra). */
private fun palla(t: Float, tiro: Float, x0: Float, y0: Float, g: Porta, u: Float): Triple<Float, Float, Float> {
    val r0 = 2.3f * u
    if (t < 3.4f) {
        val rinc = ease(fase(t, 2.3f, 3.4f))
        return Triple(x0, y0 + sin(t * 1.5f) * 0f + rinc * 0f, r0)
    }
    val f = tiro.coerceIn(0f, 1f)
    val bersaglio = Offset(g.x + g.w * 0.20f, g.y + g.h * 0.24f)
    val e = f * f * (3 - 2 * f) * 0.35f + f * 0.65f
    val x = x0 + (bersaglio.x - x0) * e
    val y = y0 + (bersaglio.y - y0) * e - sin(PI.toFloat() * f) * g.h * 0.35f   // arco
    return Triple(x, y, r0 * (1f - 0.72f * e))
}

/** Pallone con cuciture: pentagoni neri che ruotano, ombra, riflesso, tratto nero. */
private fun DrawScope.ball(x: Float, y: Float, r: Float, t: Float, u: Float, tiro: Float) {
    val vola = tiro > 0f && tiro < 1f
    if (!vola) drawOval(Color(0x66000000), Offset(x - r * 1.1f, y + r * 0.8f), Size(r * 2.2f, r * 0.6f))
    drawCircle(Color.White, r, Offset(x, y))
    val giro = if (t >= 3.4f) (t - 3.4f) * 14f else 0f
    // Pentagono centrale e cinque ai bordi, spostati dalla rotazione
    fun pent(cx: Float, cy: Float, rr: Float, rot: Float) {
        val p = Path()
        for (k in 0 until 5) {
            val a = rot + k * 2f * PI.toFloat() / 5f - PI.toFloat() / 2f
            val px = cx + cos(a) * rr; val py = cy + sin(a) * rr
            if (k == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close(); drawPath(p, Inchiostro)
    }
    val dx = cos(giro) * r * 0.30f; val dy = sin(giro * 0.8f) * r * 0.20f
    pent(x + dx, y + dy, r * 0.36f, giro * 0.4f)
    for (k in 0 until 5) {
        val a = giro * 0.4f + k * 2f * PI.toFloat() / 5f
        val dist = r * 0.88f
        val px = x + dx * 0.5f + cos(a) * dist; val py = y + dy * 0.5f + sin(a) * dist
        if (hypot2(px - x, py - y) < r * 1.05f) pent(px, py, r * 0.28f, a + PI.toFloat() / 2f)
        drawLine(Inchiostro, Offset(x + dx + cos(a) * r * 0.36f, y + dy + sin(a) * r * 0.36f), Offset(x + cos(a) * r * 0.80f, y + sin(a) * r * 0.80f), r * 0.07f)
    }
    drawCircle(Color(0x55FFFFFF), r * 0.28f, Offset(x - r * 0.35f, y - r * 0.4f))
    drawCircle(Inchiostro, r, Offset(x, y), style = Stroke(width = max(u * 0.35f, r * 0.10f)))
}

private fun hypot2(a: Float, b: Float) = kotlin.math.sqrt(a * a + b * b)

// ---------- Linee di velocità ----------

private fun DrawScope.lineeVelocita(w: Float, h: Float, t: Float, orizz: Float) {
    if (t < 3.4f || t > 4.45f) return
    val c = Offset(w * 0.46f, orizz + (h - orizz) * 0.08f)
    val forza = 1f - fase(t, 3.4f, 4.45f)
    for (i in 0 until 46) {
        val a = i * 2f * PI.toFloat() / 46f + (i % 3) * 0.04f
        val lungo = (0.55f + 0.45f * ((i * 37) % 10) / 10f)
        val dentro = 0.30f + 0.25f * ((i * 53) % 10) / 10f
        val R = hypot2(w, h)
        val p0 = Offset(c.x + cos(a) * R * dentro, c.y + sin(a) * R * dentro)
        val p1 = Offset(c.x + cos(a) * R * (dentro + 0.35f * lungo), c.y + sin(a) * R * (dentro + 0.35f * lungo))
        drawLine(Inchiostro.copy(alpha = 0.75f * forza), p0, p1, (1.5f + (i % 4)) * 1.6f * forza + 0.5f, StrokeCap.Round)
    }
}

// ---------- Giocatore di spalle ----------

/**
 * Giocatore visto da dietro: gambe larghe e braccia lungo i fianchi mentre respira (posa di concentrazione),
 * poi rincorsa a due passi, tiro con la gamba destra e seguito del gesto. Scheletro semplice, tratto nero.
 */
private fun DrawScope.giocatore(cx: Float, terra: Float, u: Float, t: Float, maglia: Color, calzoncini: Color) {
    val respiro = sin(t * 2.6f) * 0.35f * u * (1f - fase(t, 2.2f, 2.6f))
    val rinc = fase(t, 2.3f, 3.4f)
    val tiroF = fase(t, 3.35f, 3.95f)
    val seguito = fase(t, 3.95f, 4.9f)
    val larghezza = (7f - 4.2f * ease(rinc)) * u          // gambe larghe che si richiudono nella rincorsa
    val passo = if (t in 2.3f..3.4f) sin((t - 2.3f) * 2f * PI.toFloat() * 1.6f) else 0f

    fun arto(a: Offset, b: Offset, wd: Float, col: Color) {
        drawLine(Inchiostro, a, b, wd + u * 0.6f, StrokeCap.Round); drawLine(col, a, b, wd, StrokeCap.Round)
    }
    val anca = Offset(cx, terra - 17f * u)
    val spalla = Offset(cx, anca.y - 11f * u + respiro)
    // Gamba sinistra (appoggio): fa un passo nella rincorsa, poi si pianta
    val piedeSx = Offset(cx - larghezza + (if (passo > 0) 0f else 0f), terra - max(0f, passo) * 3f * u * (1f - tiroF))
    // Gamba destra: indietro, poi calcia (piede in alto verso il pallone), poi seguito
    val kick = if (t < 3.35f) -0.6f * ease(rinc) else (-0.6f + 2.4f * ease(tiroF))
    val piedeDx = Offset(cx + larghezza - kick * 3.2f * u + seguito * 1.5f * u,
        terra - (if (kick > 0f) kick * 8.5f * u else max(0f, -passo) * 3f * u + (-kick) * 1.2f * u))
    fun ginocchio(a: Offset, b: Offset, lato: Float): Offset = Offset((a.x + b.x) / 2f + lato * 1.6f * u, (a.y + b.y) / 2f - 0.5f * u)
    val gsx = Offset(anca.x - 2.2f * u, anca.y); val gdx = Offset(anca.x + 2.2f * u, anca.y)
    val kSx = ginocchio(gsx, piedeSx, -1f); val kDx = ginocchio(gdx, piedeDx, 1f)
    // Calzettoni, polpacci, cosce
    val calza = maglia
    arto(kSx, piedeSx, 3.3f * u, calza); arto(gsx, kSx, 4.2f * u, Pelle)
    arto(kDx, piedeDx, 3.3f * u, calza); arto(gdx, kDx, 4.2f * u, Pelle)
    drawLine(Color.White, Offset(piedeSx.x, piedeSx.y - 3.5f * u), Offset(piedeSx.x, piedeSx.y - 4.3f * u), 3.4f * u)
    drawLine(Color.White, Offset(piedeDx.x, piedeDx.y - 3.5f * u), Offset(piedeDx.x, piedeDx.y - 4.3f * u), 3.4f * u)
    // Scarpini
    for (p in listOf(piedeSx, piedeDx)) {
        drawOval(Inchiostro, Offset(p.x - 2.6f * u, p.y - 0.8f * u), Size(5.2f * u, 2.4f * u))
        drawOval(Color(0xFFF2F2F2), Offset(p.x - 2.0f * u, p.y - 0.5f * u), Size(4.0f * u, 1.0f * u))
    }
    // Calzoncini
    val sh = Path().apply {
        moveTo(anca.x - 5.2f * u, anca.y - 2.4f * u); lineTo(anca.x + 5.2f * u, anca.y - 2.4f * u)
        lineTo(anca.x + 5.8f * u, anca.y + 4.6f * u); lineTo(anca.x + 0.4f * u, anca.y + 4.0f * u)
        lineTo(anca.x - 0.4f * u, anca.y + 4.0f * u); lineTo(anca.x - 5.8f * u, anca.y + 4.6f * u); close()
    }
    drawPath(sh, calzoncini); drawPath(sh, Inchiostro, style = Stroke(width = u * 0.5f, join = StrokeJoin.Round))
    // Braccia: lungo i fianchi nella posa, si muovono nella rincorsa, si aprono nel tiro e nel seguito
    val aperte = max(ease(tiroF) * 0.6f, 0f) + seguito * 0.4f
    val manoSx = Offset(spalla.x - (6.4f + aperte * 6f) * u, spalla.y + (10.5f - aperte * 5f - passo * 1.8f) * u)
    val manoDx = Offset(spalla.x + (6.4f + aperte * 7f) * u, spalla.y + (10.5f - aperte * 6f + passo * 1.8f) * u)
    val gomSx = Offset((spalla.x - 5.2f * u + manoSx.x) / 2f - 0.8f * u, (spalla.y + manoSx.y) / 2f)
    val gomDx = Offset((spalla.x + 5.2f * u + manoDx.x) / 2f + 0.8f * u, (spalla.y + manoDx.y) / 2f)
    // Busto: trapezio con il numero
    val busto = Path().apply {
        moveTo(spalla.x - 6.6f * u, spalla.y - 0.8f * u); lineTo(spalla.x + 6.6f * u, spalla.y - 0.8f * u)
        lineTo(anca.x + 5.4f * u, anca.y - 1.6f * u); lineTo(anca.x - 5.4f * u, anca.y - 1.6f * u); close()
    }
    arto(Offset(spalla.x - 5.4f * u, spalla.y + 0.6f * u), gomSx, 3.2f * u, maglia); arto(gomSx, manoSx, 2.6f * u, Pelle)
    drawPath(busto, maglia); drawPath(busto, Inchiostro, style = Stroke(width = u * 0.55f, join = StrokeJoin.Round))
    arto(Offset(spalla.x + 5.4f * u, spalla.y + 0.6f * u), gomDx, 3.2f * u, maglia); arto(gomDx, manoDx, 2.6f * u, Pelle)
    drawCircle(Pelle, 1.5f * u, manoSx); drawCircle(Inchiostro, 1.5f * u, manoSx, style = Stroke(width = u * 0.35f))
    drawCircle(Pelle, 1.5f * u, manoDx); drawCircle(Inchiostro, 1.5f * u, manoDx, style = Stroke(width = u * 0.35f))
    // Numero e piega della maglia (ombra a tratti)
    drawRect(Color.White, Offset(spalla.x - 2.8f * u, spalla.y + 2.4f * u), Size(5.6f * u, 1.1f * u))
    drawRect(Color.White, Offset(spalla.x - 0.55f * u, spalla.y + 2.4f * u), Size(1.1f * u, 5.2f * u))
    for (k in 0 until 4) drawLine(Color(0x33000000), Offset(spalla.x - 5f * u + k * 3.3f * u, spalla.y + 9f * u), Offset(spalla.x - 4f * u + k * 3.3f * u, anca.y - 2f * u), u * 0.35f)
    // Collo e testa: leggermente alzata nella posa, abbassata nel tiro
    val inclina = -0.5f * u * (1f - ease(tiroF)) + 1.1f * u * ease(tiroF)
    val testa = Offset(spalla.x, spalla.y - 4.6f * u + inclina)
    arto(Offset(spalla.x, spalla.y), Offset(testa.x, testa.y + 2f * u), 2.8f * u, PelleOmbra)
    drawCircle(Pelle, 3.3f * u, testa); drawCircle(Inchiostro, 3.3f * u, testa, style = Stroke(width = u * 0.5f))
    val capelli = Path().apply {
        moveTo(testa.x - 3.4f * u, testa.y + 0.8f * u); lineTo(testa.x - 3.2f * u, testa.y - 2.6f * u)
        lineTo(testa.x - 1.2f * u, testa.y - 4.2f * u); lineTo(testa.x + 1.4f * u, testa.y - 4.0f * u)
        lineTo(testa.x + 3.3f * u, testa.y - 2.4f * u); lineTo(testa.x + 3.4f * u, testa.y + 0.8f * u)
        lineTo(testa.x + 1.8f * u, testa.y + 1.4f * u); lineTo(testa.x - 1.8f * u, testa.y + 1.4f * u); close()
    }
    drawPath(capelli, Color(0xFF1A120B)); drawPath(capelli, Inchiostro, style = Stroke(width = u * 0.4f, join = StrokeJoin.Round))
    drawLine(Color(0x88FFFFFF), Offset(testa.x - 1.4f * u, testa.y - 3.3f * u), Offset(testa.x + 0.6f * u, testa.y - 3.5f * u), u * 0.35f, StrokeCap.Round)
}
