package it.androcalcio.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Formation
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.ui.components.Avatar
import it.androcalcio.ui.components.FlagBox

/**
 * Formazione a carte su un campo in prospettiva, dentro lo stadio di sera (24/12, richiesta di Marco).
 * Carte e stadio sono disegni nostri: scudo coi colori del club, bordo oro, argento o bronzo secondo la media del giocatore.
 */
@Composable
internal fun FormazioneACarte(squadra: Team, xi: List<Player>, f: Formation, modifier: Modifier = Modifier) {
    val posti = numbered(xi, f); val coords = f.coords()
    var via by remember(squadra.id) { mutableStateOf(false) }
    LaunchedEffect(squadra.id) { via = true }
    BoxWithConstraints(modifier) {
        val w = maxWidth; val h = maxHeight; val righe = f.lines.size + 1
        val piu = (f.lines.maxOrNull() ?: 4).coerceAtLeast(4)
        // la carta più grande che ci sta: in larghezza (la riga più piena) e in altezza (le righe del modulo)
        // telefono steso (26/12): il campo si gira, il portiere a sinistra e gli attaccanti a destra, così le carte restano grandi
        val steso = w > h * 1.25f
        val largo = if (steso) min(min(h / (piu * 1.38f), w / (righe * 1.12f)), 110.dp) else min(min(w / (piu + 0.35f), h / (righe * 1.42f)), 92.dp)
        androidx.compose.runtime.CompositionLocalProvider(it.androcalcio.ui.components.LocalMagliaSquadra provides (Color(squadra.colorPrimary) to Color(squadra.colorSecondary))) {
        Canvas(Modifier.fillMaxSize()) { if (steso) campoSteso() else stadio(Color(squadra.colorPrimary), Color(squadra.colorSecondary)) }
        posti.forEachIndexed { i, (n, p) ->
            // riga del modulo (0 portiere): righe a distanza uguale, così le carte non si coprono
            var riga = 0; var inizio = 0; var quanti = 1
            if (i > 0) { var k = i - 1; riga = 1; inizio = 1; for (q in f.lines) { quanti = q; if (k < q) break; k -= q; riga++; inizio += q } }
            // da sinistra a destra come nel modulo, a distanza uguale: le carte non si toccano mai
            val ordine = (inizio until inizio + quanti).sortedBy { j -> coords.getOrNull(j)?.second ?: 0.5f }.indexOf(i)
            val su = riga / (righe - 1f)
            val scala = if (steso) 1f else 1f - 0.12f * su
            val passo = min(w / (quanti + 0.12f), largo * (if (quanti <= 2) 1.75f else 1.30f))
            val alto = largo * 1.36f
            val cx = if (steso) largo * 0.62f + (w - largo * 1.24f) * su else w * 0.5f + passo * (ordine - (quanti - 1) / 2f)
            val cy = if (steso) h * 0.5f + min(h / quanti.toFloat(), alto * 1.35f) * (ordine - (quanti - 1) / 2f) else h - alto * 0.52f - (h - alto * 1.06f) * su
            val k by animateFloatAsState(if (via) 1f else 0f, tween(380, delayMillis = 60 * i, easing = FastOutSlowInEasing), label = "carta")
            Carta(n, p, squadra, largo, Modifier
                .offset((cx - largo / 2).coerceIn(0.dp, (w - largo).coerceAtLeast(0.dp)), cy - alto / 2)
                .graphicsLayer { alpha = k; scaleX = scala * (0.7f + 0.3f * k); scaleY = scala * (0.7f + 0.3f * k); translationY = (1f - k) * 60f })
        }
        }
    }
}

private fun scudo(s: Size, m: Float = 0f): Path = Path().apply {
    val w = s.width; val h = s.height; val t = w * 0.11f
    moveTo(m, t + m * 0.4f); lineTo(w * 0.26f, m + t * 0.35f); lineTo(w * 0.5f, m + t * 0.75f); lineTo(w * 0.74f, m + t * 0.35f); lineTo(w - m, t + m * 0.4f)
    lineTo(w - m, h * 0.80f); lineTo(w * 0.5f, h - m); lineTo(m, h * 0.80f); close()
}

/** Bordo della carta: oro da 80, argento da 70, bronzo sotto. */
private fun metallo(v: Int) = when { v >= 80 -> Color(0xFFFFE08A) to Color(0xFFB07A14); v >= 70 -> Color(0xFFF2F5FA) to Color(0xFF7E8794); else -> Color(0xFFE9B384) to Color(0xFF7A4520) }

@Composable
private fun Carta(numero: Int, p: Player, squadra: Team, largo: Dp, modifier: Modifier) {
    val alto = largo * 1.36f; val (chiaro, scuro) = metallo(p.overall); val c1 = Color(squadra.colorPrimary); val c2 = Color(squadra.colorSecondary)
    val fondo = lerp(c1, Color(0xFF0A0F1E), 0.62f)
    // testo grande quanto la carta, qualunque sia la grandezza dei caratteri scelta sul telefono
    val d = LocalDensity.current; fun corpo(q: Float) = with(d) { (largo * q).toSp() }
    Box(modifier.size(largo, alto).apriScheda(p)) {
        Canvas(Modifier.fillMaxSize()) {
            drawPath(scudo(Size(size.width, size.height)).apply { translate(Offset(0f, size.width * 0.035f)) }, Color(0x66000000))
            val fuori = scudo(size); drawPath(fuori, Brush.linearGradient(listOf(chiaro, scuro, chiaro, scuro), Offset.Zero, Offset(size.width, size.height)))
            val dentro = scudo(size, size.width * 0.035f)
            drawPath(dentro, Brush.verticalGradient(listOf(lerp(c1, Color.White, 0.12f), fondo, Color(0xFF080C18))))
            clipPath(dentro) {
                // raggi diagonali nei colori del club dietro al volto
                for (i in -2..6) { val x = size.width * 0.24f * i; val r = Path().apply { moveTo(x, 0f); lineTo(x + size.width * 0.09f, 0f); lineTo(x + size.width * 0.52f, size.height); lineTo(x + size.width * 0.43f, size.height); close() }
                    drawPath(r, c2.copy(alpha = 0.13f)) }
                drawCircle(Brush.radialGradient(listOf(Color.White.copy(alpha = 0.28f), Color.Transparent), Offset(size.width * 0.60f, size.height * 0.36f), size.width * 0.5f), size.width * 0.5f, Offset(size.width * 0.60f, size.height * 0.36f))
            }
        }
        Avatar(p.name, largo * 0.60f, Modifier.align(Alignment.TopEnd).offset(-largo * 0.06f, largo * 0.17f))
        androidx.compose.material3.Text("${p.overall}", Modifier.offset(largo * 0.08f, largo * 0.13f), color = chiaro, fontSize = corpo(0.24f), lineHeight = corpo(0.25f), fontWeight = FontWeight.Black)
        androidx.compose.material3.Text(TacticalRoles.assigned(p), Modifier.offset(largo * 0.09f, largo * 0.37f), color = Color.White, fontSize = corpo(0.125f), lineHeight = corpo(0.14f), fontWeight = FontWeight.Bold)
        androidx.compose.material3.Text("$numero", Modifier.offset(largo * 0.10f, largo * 0.53f), color = Color.White.copy(alpha = 0.75f), fontSize = corpo(0.115f), lineHeight = corpo(0.13f), fontWeight = FontWeight.Bold)
        // targhetta col nome
        Box(Modifier.align(Alignment.TopCenter).offset(y = largo * 0.77f).fillMaxWidth(0.94f).size(largo * 0.94f, largo * 0.19f).background(Color(0xE6060A14)), contentAlignment = Alignment.Center) {
            val nome = p.name.trim().substringAfterLast(' ').uppercase()
            androidx.compose.material3.Text(nome, color = Color.White, fontSize = corpo(if (nome.length > 9) 0.105f else 0.135f), lineHeight = corpo(0.16f), fontWeight = FontWeight.Black, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
        // condizione e bandiera
        Box(Modifier.align(Alignment.TopCenter).offset(y = largo * 0.985f).size(largo * 0.62f, largo * 0.05f).background(Color(0x88000000))) {
            val q = p.condition.coerceIn(0, 100)
            Box(Modifier.fillMaxHeight().fillMaxWidth(q / 100f).background(when { q >= 85 -> Color(0xFF4CE07A); q >= 70 -> Color(0xFFFFD54A); else -> Color(0xFFFF5A4A) }))
        }
        FlagBox(p.nationality, Modifier.align(Alignment.TopCenter).offset(y = largo * 1.075f).size(largo * 0.20f, largo * 0.13f))
    }
}

/** Campo visto dall'alto, sdraiato: per il telefono in orizzontale. */
private fun DrawScope.campoSteso() {
    val w = size.width; val h = size.height; val n = 12
    for (i in 0 until n) drawRect(if (i % 2 == 0) Color(0xFF2F9444) else Color(0xFF27843A), Offset(w * i / n, 0f), Size(w / n + 1f, h))
    val b = Color(0xB3FFFFFF); val st = Stroke(h * 0.009f); val m = h * 0.03f; val W = w - 2 * m; val H = h - 2 * m
    fun r(x: Float, y: Float, l: Float, a: Float) = drawRect(b, Offset(m + W * x, m + H * y), Size(W * l, H * a), style = st)
    r(0f, 0f, 1f, 1f); r(0f, 0.20f, 0.157f, 0.60f); r(0.843f, 0.20f, 0.157f, 0.60f); r(0f, 0.365f, 0.052f, 0.27f); r(0.948f, 0.365f, 0.052f, 0.27f)
    drawLine(b, Offset(w / 2, m), Offset(w / 2, h - m), st.width); drawCircle(b, H * 0.135f, Offset(w / 2, h / 2), style = st)
    drawRect(Brush.radialGradient(listOf(Color(0x30FFFFFF), Color(0x00FFFFFF), Color(0x55000000)), Offset(w * 0.5f, h * 0.45f), w * 0.62f))
}

/** Stadio di sera visto da dietro la porta: tribune ai lati, fari, campo che si stringe verso il fondo. */
private fun DrawScope.stadio(c1: Color, c2: Color) {
    val w = size.width; val h = size.height; val oriz = h * 0.055f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1230), Color(0xFF060A18))))
    fun quad(a: Offset, b: Offset, c: Offset, d: Offset) = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); lineTo(d.x, d.y); close() }
    val sx = w * 0.17f; val dx = w * 0.83f                      // angoli lontani del campo
    val bs = -w * 0.10f; val bd = w * 1.10f
    // tribune: file di seggiolini che si allargano verso chi guarda, con i colori del club
    for (lato in 0..1) { val file = 9
        for (i in 0 until file) { val a = i / file.toFloat(); val b = (i + 0.72f) / file
            fun lontano(q: Float) = if (lato == 0) sx - sx * 1.05f * q else dx + (w - dx) * 1.05f * q
            fun vicino(q: Float) = if (lato == 0) bs - w * 0.55f * q else bd + w * 0.55f * q
            val col = if (i % 3 == 1) lerp(c2, Color(0xFF0A1024), 0.62f) else lerp(c1, Color(0xFF0A1024), 0.55f)
            drawPath(quad(Offset(lontano(a), oriz + h * 0.012f * (1 - a)), Offset(lontano(b), oriz + h * 0.012f * (1 - b)), Offset(vicino(b), h), Offset(vicino(a), h)), col) } }
    // tribuna di fondo e fari
    for (i in 0..3) drawRect(if (i % 2 == 0) lerp(c1, Color(0xFF0A1024), 0.6f) else Color(0xFF141C3A), Offset(sx, oriz * (0.25f + 0.18f * i)), Size(dx - sx, oriz * 0.13f))
    for (x in listOf(0.10f, 0.36f, 0.64f, 0.90f)) drawCircle(Brush.radialGradient(listOf(Color(0xCCEAF2FF), Color(0x33BFD4FF), Color.Transparent), Offset(w * x, h * 0.012f), w * 0.16f), w * 0.16f, Offset(w * x, h * 0.012f))
    fun pt(x: Float, y: Float): Offset { val q = 1f - (1f - y) * (1f - y) * 0.25f - (1f - y) * 0.75f; val m = sx + (bs - sx) * q; val n = dx + (bd - dx) * q; return Offset(m + (n - m) * x, oriz + (h - oriz) * q) }
    drawPath(quad(pt(-0.03f, 0f), pt(1.03f, 0f), pt(1.03f, 1f), pt(-0.03f, 1f)), Color(0xFF1F6A30))
    val n = 10
    for (i in 0 until n) drawPath(quad(pt(0f, i / n.toFloat()), pt(1f, i / n.toFloat()), pt(1f, (i + 1f) / n), pt(0f, (i + 1f) / n)), if (i % 2 == 0) Color(0xFF2F9444) else Color(0xFF27843A))
    val bianco = Color(0xCCFFFFFF); val st = Stroke(w * 0.005f)
    fun area(x0: Float, x1: Float, y0: Float, y1: Float) = drawPath(quad(pt(x0, y0), pt(x1, y0), pt(x1, y1), pt(x0, y1)), bianco, style = st)
    area(0.02f, 0.98f, 0f, 0.985f); area(0.24f, 0.76f, 0f, 0.13f); area(0.37f, 0.63f, 0f, 0.05f); area(0.24f, 0.76f, 0.84f, 0.985f); area(0.37f, 0.63f, 0.93f, 0.985f)
    drawLine(bianco, pt(0.02f, 0.46f), pt(0.98f, 0.46f), st.width)
    val centro = pt(0.5f, 0.46f); drawOval(bianco, Offset(centro.x - w * 0.15f, centro.y - h * 0.052f), Size(w * 0.30f, h * 0.104f), style = st)
    // luce dei fari sul prato e bordi scuri
    drawRect(Brush.radialGradient(listOf(Color(0x30FFFFFF), Color.Transparent), Offset(w * 0.5f, h * 0.42f), w * 0.75f))
    drawRect(Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent, Color(0x66000000))))
}
