package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.sin

/**
 * Apertura in stile Virtua Striker 2 (lavoro 13): stadio di notte, riflettori, tribune piene con i flash,
 * il giocatore di spalle con il pallone ai piedi; la telecamera si avvicina, tiro, la palla vola in porta.
 * [t] in secondi (stessi tempi di engine/Intro: gol a 4.9 s).
 */
@Composable
fun StadioIntro(t: Float, maglia: Color, calzoncini: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        val zoom = 1f + 0.35f * (t / 4.9f).coerceIn(0f, 1f)           // la telecamera si avvicina
        val orizz = h * 0.40f
        // Cielo notturno
        drawRect(Brush.verticalGradient(listOf(Color(0xFF050B24), Color(0xFF1B2A5C)), 0f, orizz), Offset.Zero, Size(w, orizz))
        // Tribune: file di spettatori a puntini, con flash che scattano
        val file = 9; val colonne = 70
        for (r in 0 until file) for (c in 0 until colonne) {
            val y = orizz * (0.12f + 0.09f * r)
            val x = (c + 0.5f) * w / colonne
            val k = (c * 11 + r * 17) % 7
            val col = when (k) { 0 -> Color(0xFFE63946); 1 -> Color(0xFFF1FAEE); 2 -> Color(0xFFFFB703); 3 -> Color(0xFF3A86FF); 4 -> Color(0xFF2A9D8F); 5 -> Color(0xFF8338EC); else -> Color(0xFFADB5BD) }
            val lato = w / colonne * 0.7f
            val flash = (sin(t * 9f + c * 3.1f + r * 1.7f) > 0.985f)
            drawRect(if (flash) Color.White else col.copy(alpha = 0.75f), Offset(x - lato / 2, y), Size(lato, lato * 1.2f))
        }
        // Riflettori ai quattro angoli con alone
        for (px in listOf(w * 0.08f, w * 0.30f, w * 0.70f, w * 0.92f)) {
            drawCircle(Brush.radialGradient(listOf(Color(0xCCFFFFFF), Color(0x00FFFFFF)), Offset(px, orizz * 0.12f), w * 0.12f), w * 0.12f, Offset(px, orizz * 0.12f))
            drawRect(Color.White, Offset(px - w * 0.02f, orizz * 0.08f), Size(w * 0.04f, orizz * 0.05f))
        }
        // Prato: strisce che si allargano in prospettiva
        val strisce = 10
        for (i in 0 until strisce) {
            val y0 = orizz + (h - orizz) * i / strisce; val y1 = orizz + (h - orizz) * (i + 1) / strisce
            drawRect(if (i % 2 == 0) Color(0xFF1B5E20) else Color(0xFF2E7D32), Offset(0f, y0), Size(w, y1 - y0 + 1f))
        }
        // Porta lontana
        val pw = w * 0.30f; val ph = h * 0.10f; val pxx = (w - pw) / 2f; val pyy = orizz - ph * 0.2f
        drawRect(Color(0xFF0B1320), Offset(pxx, pyy), Size(pw, ph))
        drawRect(Color.White, Offset(pxx - 4f, pyy - 4f), Size(pw + 8f, 4f))
        drawRect(Color.White, Offset(pxx - 4f, pyy - 4f), Size(4f, ph + 4f))
        drawRect(Color.White, Offset(pxx + pw, pyy - 4f), Size(4f, ph + 4f))
        // Giocatore di spalle (si ingrandisce con lo zoom) e pallone
        val cx = w / 2f; val base = h * 0.97f
        val kh = h * 0.42f * zoom; val kw = kh * 0.40f
        val tiro = (t - 3.6f).coerceIn(0f, 1f)                          // il tiro parte a 3.6 s
        val corsa = (t / 3.6f).coerceIn(0f, 1f)
        val ky = base - kh + (if (t < 3.6f) 4f * abs(sin(t * 7f)) else 0f)
        val kx = cx - kw / 2f - w * 0.12f * (1f - corsa) 
        val testa = kw * 0.5f
        drawRect(Color(0xFF3A2A1A), Offset(kx + kw * 0.25f, ky), Size(testa, testa))
        drawRect(maglia, Offset(kx, ky + testa), Size(kw, kh * 0.36f))
        drawRect(Color.White, Offset(kx + kw * 0.30f, ky + testa + kh * 0.05f), Size(kw * 0.40f, kh * 0.08f))   // numero (barra)
        drawRect(calzoncini, Offset(kx + kw * 0.05f, ky + testa + kh * 0.36f), Size(kw * 0.9f, kh * 0.15f))
        val gamba = kh * 0.25f
        val alza = if (tiro in 0.02f..0.25f) gamba * 0.45f else 0f
        drawRect(Color(0xFFE0B48B), Offset(kx + kw * 0.10f, ky + testa + kh * 0.51f), Size(kw * 0.30f, gamba))
        drawRect(Color(0xFFE0B48B), Offset(kx + kw * 0.60f, ky + testa + kh * 0.51f - alza), Size(kw * 0.30f, gamba))
        drawRect(Color.Black, Offset(kx + kw * 0.08f, ky + testa + kh * 0.51f + gamba), Size(kw * 0.34f, kh * 0.05f))
        drawRect(Color.Black, Offset(kx + kw * 0.58f, ky + testa + kh * 0.51f + gamba - alza), Size(kw * 0.34f, kh * 0.05f))
        // Pallone: ai piedi, poi vola verso la porta
        val bx0 = cx + kw * 0.5f; val by0 = base - h * 0.01f
        val u = (tiro / 0.8f).coerceIn(0f, 1f)
        val bx = bx0 + (cx - bx0) * u; val by = by0 + (pyy + ph * 0.4f - by0) * u - sin(u * 3.1416f) * h * 0.08f
        val br = h * 0.035f * zoom * (1f - 0.85f * u)
        drawCircle(Color.White, br, Offset(bx, by)); drawCircle(Color(0xFF222222), br * 0.35f, Offset(bx, by))
        // Lampo bianco al gol
        if (t in 4.9f..5.2f) drawRect(Color.White.copy(alpha = 0.6f * (1f - (t - 4.9f) / 0.3f)), Offset.Zero, Size(w, h))
    }
}
