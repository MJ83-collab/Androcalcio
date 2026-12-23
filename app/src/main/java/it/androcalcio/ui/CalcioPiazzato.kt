package it.androcalcio.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.MatchEvent
import it.androcalcio.engine.Piazzato

/** Rigore o punizione visti da dietro il battitore (lavoro 13). Si salta toccando lo schermo. */
@Composable
fun CalcioPiazzato(ev: MatchEvent, piano: Piazzato.Piano, squadra: Team, battitore: Player?, onFine: () -> Unit) {
    val t = remember(ev) { Animatable(0f) }
    LaunchedEffect(ev) { t.animateTo(1f, tween(Piazzato.DURATA_MS, easing = LinearEasing)); kotlinx.coroutines.delay(500); onFine() }
    val maglia = Color(squadra.colorPrimary.toInt())
    val calzoncini = Color(squadra.colorSecondary.toInt())
    Box(Modifier.fillMaxSize().background(Color.Black).clickable { onFine() }) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            val tt = t.value
            val orizz = h * 0.34f                       // linea dell'orizzonte (fondo porta)
            // Cielo + tribune con pubblico a puntini
            drawRect(Color(0xFF14213D), Offset.Zero, Size(w, orizz))
            val fila = (h * 0.025f).coerceAtLeast(6f)
            for (r in 0 until 7) for (c in 0 until 60) {
                val x = (c + 0.5f) * w / 60f; val y = orizz * 0.15f + r * fila
                val k = (c * 7 + r * 13) % 6
                val col = when (k) { 0 -> Color(0xFFE63946); 1 -> Color(0xFFF1FAEE); 2 -> Color(0xFFFFB703); 3 -> Color(0xFF457B9D); 4 -> Color(0xFFA8DADC); else -> Color(0xFF2A9D8F) }
                val salta = if (tt > Piazzato.INIZIO_ESITO && piano.esito == Piazzato.Esito.GOL) ((c + r) % 3) * fila * 0.3f * kotlin.math.abs(kotlin.math.sin(tt * 40f + c)) else 0f
                drawRect(col, Offset(x - fila * 0.3f, y - salta), Size(fila * 0.6f, fila * 0.6f))
            }
            // Prato a strisce in prospettiva
            val strisce = 8
            for (i in 0 until strisce) {
                val y0 = orizz + (h - orizz) * i / strisce; val y1 = orizz + (h - orizz) * (i + 1) / strisce
                drawRect(if (i % 2 == 0) Color(0xFF2E7D32) else Color(0xFF388E3C), Offset(0f, y0), Size(w, y1 - y0 + 1f))
            }
            // Porta
            val pw = w * 0.50f; val ph = h * 0.20f
            val px = (w - pw) / 2f; val py = orizz - ph * 0.15f
            val palo = (w * 0.012f).coerceAtLeast(4f)
            drawRect(Color(0xFF0B1320), Offset(px, py), Size(pw, ph))                              // fondo rete scuro
            for (i in 1 until 14) drawRect(Color(0x33FFFFFF), Offset(px + pw * i / 14f, py), Size(1.5f, ph))
            for (i in 1 until 6) drawRect(Color(0x33FFFFFF), Offset(px, py + ph * i / 6f), Size(pw, 1.5f))
            drawRect(Color.White, Offset(px - palo, py - palo), Size(pw + palo * 2, palo))         // traversa
            drawRect(Color.White, Offset(px - palo, py - palo), Size(palo, ph + palo))             // palo sx
            drawRect(Color.White, Offset(px + pw, py - palo), Size(palo, ph + palo))               // palo dx
            // Posizione di un punto della porta (x -1..1, quota 0..1) sullo schermo
            fun px(x: Float) = px + pw / 2f + x * pw / 2f
            fun py(q: Float) = py + ph - q * ph
            // Barriera (solo punizioni): giocatori davanti alla porta, sfocati a rettangoli
            if (piano.muro > 0) {
                val bw = pw * 0.07f; val bh = ph * 1.05f
                val x0 = w / 2f - piano.muro * bw / 2f
                for (i in 0 until piano.muro) {
                    val salto = if (tt in 0.3f..0.45f) bh * 0.12f else 0f
                    drawRect(Color(0xFFD9D9D9), Offset(x0 + i * bw, py + ph * 0.25f - salto), Size(bw * 0.9f, bh * 0.75f))
                    drawRect(Color(0xFFE0B48B), Offset(x0 + i * bw + bw * 0.15f, py + ph * 0.1f - salto), Size(bw * 0.6f, bh * 0.2f))
                }
            }
            // Portiere
            val (spost, incl) = Piazzato.portiere(piano, tt)
            val gw = pw * 0.09f; val gh = ph * 0.55f
            val gx = w / 2f + spost * pw * 0.40f
            val gy = py + ph - gh - incl * ph * 0.1f
            drawRect(Color(0xFFFFD60A), Offset(gx - gw / 2f, gy), Size(gw, gh * 0.7f))
            drawRect(Color(0xFFE0B48B), Offset(gx - gw * 0.3f, gy - gh * 0.22f), Size(gw * 0.6f, gh * 0.22f))
            drawRect(Color(0xFFFFD60A), Offset(gx - gw * (0.9f + incl * 0.6f), gy + gh * 0.08f), Size(gw * 0.4f, gh * 0.18f))
            drawRect(Color(0xFFFFD60A), Offset(gx + gw * (0.5f + incl * 0.2f), gy + gh * 0.08f), Size(gw * 0.4f, gh * 0.18f))
            // Dischetto / punto del pallone
            val bx0 = w / 2f; val by0 = h * 0.74f
            drawRect(Color.White, Offset(bx0 - 6f, by0 + 14f), Size(12f, 3f))
            // Pallone: parte dal dischetto, vola verso la porta e rimpicciolisce
            val (palx, palq, palp) = Piazzato.palla(piano, tt)
            val bx = bx0 + (px(palx) - bx0) * palp.coerceIn(0f, 1.1f)
            val by = by0 + (py(palq.coerceAtMost(1.6f)) - by0) * palp.coerceIn(0f, 1.1f) - (if (palp in 0.01f..0.99f) palq * 0f else 0f)
            val br = (w * 0.032f) * (1f - 0.7f * palp.coerceIn(0f, 1f))
            drawCircle(Color(0x66000000), br * 0.9f, Offset(bx0 + (px(palx) - bx0) * palp, by0 + 14f + (py(0f) - by0 - 14f) * palp.coerceIn(0f, 1f)).let { it.copy(y = it.y + br * 0.4f) })
            drawCircle(Color.White, br, Offset(bx, by))
            drawCircle(Color(0xFF222222), br * 0.35f, Offset(bx, by))
            // Battitore visto da dietro: avanza verso il pallone
            val (av, piede) = Piazzato.rincorsa(tt)
            val kw = w * 0.14f; val kh = h * 0.30f
            val kx = w * 0.40f + (w * 0.10f) * av
            val ky = h - kh * (0.55f + 0.20f * av) + (if (tt < Piazzato.FINE_RINCORSA) 0f else kh * 0.02f)
            val testa = kw * 0.55f
            drawRect(Color(0xFF6B4423), Offset(kx + kw * 0.22f, ky), Size(testa, testa))                             // capelli/nuca
            drawRect(maglia, Offset(kx, ky + testa), Size(kw, kh * 0.38f))                                           // maglia
            drawRect(calzoncini, Offset(kx + kw * 0.05f, ky + testa + kh * 0.38f), Size(kw * 0.9f, kh * 0.16f))     // calzoncini
            val gamba = kh * 0.26f
            drawRect(Color(0xFFE0B48B), Offset(kx + kw * 0.10f, ky + testa + kh * 0.54f), Size(kw * 0.28f, gamba))   // gamba appoggio
            val alza = if (piede) gamba * 0.5f else 0f
            drawRect(Color(0xFFE0B48B), Offset(kx + kw * 0.62f + (if (piede) kw * 0.25f else 0f), ky + testa + kh * 0.54f - alza), Size(kw * 0.28f, gamba))
            drawRect(Color.Black, Offset(kx + kw * 0.08f, ky + testa + kh * 0.54f + gamba), Size(kw * 0.32f, kh * 0.05f))
        }
        // Numero sulla schiena e nome del battitore
        val num = battitore?.numero?.takeIf { it > 0 }
        Text(
            (if (num != null) "$num  " else "") + (battitore?.name ?: squadra.shortName),
            color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 14.dp)
        )
        Text(
            if (piano.tipo == Piazzato.Tipo.RIGORE) "RIGORE" else "PUNIZIONE",
            color = Color(0xFFFFD60A), fontSize = 12.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 38.dp)
        )
        if (t.value >= Piazzato.INIZIO_ESITO) {
            Text(
                Piazzato.scritta(piano.esito), color = if (piano.esito == Piazzato.Esito.GOL) Color(0xFFFFD60A) else Color.White,
                fontSize = 44.sp, fontWeight = FontWeight.Black,
                modifier = Modifier.align(Alignment.Center)
            )
        }
        Text("tocca per saltare", color = Color(0x88FFFFFF), fontSize = 11.sp, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp))
    }
}
