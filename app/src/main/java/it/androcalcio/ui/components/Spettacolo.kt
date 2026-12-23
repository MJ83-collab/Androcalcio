package it.androcalcio.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import it.androcalcio.engine.Falso3D
import it.androcalcio.engine.Prospettiva
import it.androcalcio.engine.Pubblico
import it.androcalcio.engine.Pubblico.Coreo
import it.androcalcio.engine.Spettacolo
import it.androcalcio.ui.disegnaLogo
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Spettacolo sugli spalti del campo 3D (22/12, richiesta di Marco): fumogeni, bandieroni, coreografie e megaschermi con spot.
 * I tempi e i testi sono in engine/Spettacolo (provati dai test); qui solo il disegno.
 */
data class SpettacoloVista(
    val coreo: Coreo?, val figura: Long, val striscione: String,
    val nomeCasa: String, val siglaCasa: String, val siglaOspiti: String,
    val golCasa: Int, val golOspiti: Int, val minuto: Int,
    val spot: List<String>,
    /** System.nanoTime() dell'ultimo gol (0 = nessuno) e chi l'ha segnato. */
    val golNs: Long = 0L, val golDiCasa: Boolean = true,
    val inglese: Boolean = false,
    /** Slogan e animazione scelti in Marketing, per sponsor. */
    val scelte: Map<String, it.androcalcio.engine.SpotMarketing.Scelta> = emptyMap()
) {
    fun secondiDalGol(ora: Long): Float = if (golNs == 0L) 999f else ((ora - golNs) / 1e9f).coerceAtLeast(0f)
    fun fumo(ora: Long): Float = Spettacolo.fumo(coreo, minuto, secondiDalGol(ora), golDiCasa)
    fun bandiere(ora: Long): Int = Spettacolo.bandiere(coreo, secondiDalGol(ora), golDiCasa)
}

/** Un lato dello stadio: k = metri lungo il lato (0 = metà), d = metri oltre la linea del campo, z = altezza. */
internal class Fianco(val cam: Prospettiva, val cx: Float, val cy: Float, val ux: Float, val uy: Float, val nx: Float, val ny: Float, val mezzo: Float) {
    fun p(k: Float, d: Float, z: Float): Prospettiva.Schermo = cam.metri(cx + ux * k + nx * d, cy + uy * k + ny * d, z)
    fun mondoX(k: Float) = cx + ux * k
}

private fun Color.piu(k: Float) = Color((red * k).coerceAtMost(1f), (green * k).coerceAtMost(1f), (blue * k).coerceAtMost(1f), alpha)

/** Cartoncino della coreografia al posto (metri [mx] lungo lo stadio, fila [r] da 0 in basso); null = tifoso normale. */
internal fun SpettacoloVista.cartoncino(mx: Float, r: Int, file: Int, passo: Float, ora: Long, colori: Pair<Color, Color>,
                                         da: Float = -Falso3D.LUNGHEZZA / 2 - 12f, a: Float = TifoVista.OSPITI_DA_METRI): Color? {
    val c = coreo ?: return null
    if (mx > a - 2f || mx < da) return null
    val doppio = if ((a - da) / passo > 74f) 2f else 1.4f        // curva dietro la porta più corta: disegno più fitto
    val colonne = ((a - da) / passo / doppio).toInt()
    val col = ((mx - da) / passo / doppio).toInt()
    if (c == Coreo.SCIARPE) return if ((col + r / 2) % 2 == 0) colori.first else colori.second
    val riga = ((file - 1 - r) * 5 / file).coerceIn(0, 4)
    val t = ((ora / 1_000_000L) % 2400L) / 2400f
    val pieno = it.androcalcio.ui.mosaico(c, col, riga, colonne, 5, t, figura) ?: return null
    return if (pieno) colori.first else colori.second
}

/** Tutto lo spettacolo di un lato, sopra i tifosi già disegnati. [livello] = qualità della grafica (0 = spento). */
internal fun DrawScope.spettacolo(f: Fianco, sp: SpettacoloVista, tifo: TifoVista, ora: Long, livello: Int, schermi: Boolean) {
    if (livello <= 0) return
    val t = (ora / 1_000_000L % 3_600_000L) / 1000f
    if (sp.coreo == Coreo.BANDIERA_GIGANTE) telone(f, tifo.coloriCasa, t)
    if (schermi) { megaschermo(f, -27f, sp, tifo, ora, 0); megaschermo(f, 27f, sp, tifo, ora, 1) }
    // Bandieroni: quelli della curva di casa e uno degli ospiti
    val n = sp.bandiere(ora).let { if (livello == 1) (it + 1) / 2 else it }
    for (i in 0 until n) {
        val k = Spettacolo.postoBandiera(i)
        if (abs(k) < f.mezzo + 4f) bandierone(f, k, 7.5f + (i % 3) * 3.4f, 2.6f + (i % 3) * 2.4f, tifo.coloriCasa, i, t)
    }
    if (f.mezzo > 45f) bandierone(f, 47f, 9f, 3.4f, tifo.coloriOspiti, 1, t)
    when (sp.coreo) {
        Coreo.STRISCIONE -> striscione(f, sp.striscione, Color.White, Color(0xFF141414))
        Coreo.SOSTEGNO, Coreo.ONORATE -> striscione(f, sp.coreo.testo, tifo.coloriCasa.first, null)
        Coreo.CONTESTAZIONE -> striscione(f, sp.coreo.testo, Color(0xFF141414), null)
        Coreo.TORCE, Coreo.FUMO_E_TORCE -> torce(f, t)
        Coreo.CORIANDOLI -> coriandoli(f, tifo.coloriCasa, t, 60)
        else -> {}
    }
    val s = sp.secondiDalGol(ora)
    if (s < 7f) coriandoli(f, if (sp.golDiCasa) tifo.coloriCasa else tifo.coloriOspiti, t, if (livello >= 2) 70 else 30)
    val fumo = sp.fumo(ora)
    if (fumo > 0.02f) for (i in 0 until if (livello >= 2) 5 else 3) {
        val c = when (i % 3) { 0 -> tifo.coloriCasa.first; 1 -> tifo.coloriCasa.second; else -> Color(0xFFFF6A3C) }
        fumogeno(f, Spettacolo.postoFumogeno(i), c, t + i * 1.7f, fumo, if (livello >= 2) 9 else 6)
    }
}

/** Bandierone che sventola: griglia di riquadri con le pieghe in luce e in ombra. */
private fun DrawScope.bandierone(f: Fianco, k: Float, d: Float, z: Float, colori: Pair<Color, Color>, tipo: Int, t: Float) {
    val piede = f.p(k, d, z)
    if (!piede.davanti || piede.x < -size.width * 0.4f || piede.x > size.width * 1.4f) return
    val dondola = sin(t * 1.5f + tipo * 1.9f) * 1.5f
    val alto = 6.2f; val largo = 5.2f; val h = 3.3f
    val cima = f.p(k + dondola, d, z + alto)
    if (cima.y > size.height || piede.y < -piede.pxMetro * 4f) return
    drawLine(Color(0xFF4A3B2A), Offset(piede.x, piede.y), Offset(cima.x, cima.y), (piede.pxMetro * 0.16f).coerceAtLeast(1f))
    val nx = 8; val ny = 4
    val verso = if (tipo % 2 == 0) 1f else -1f
    val g = Array(nx + 1) { i -> Array(ny + 1) { j ->
        val u = i / nx.toFloat(); val v = j / ny.toFloat()
        val onda = sin(t * 5.2f - u * 5.5f + tipo) * 0.42f * u
        val inc = dondola * (1f - v * h / alto)
        val p = f.p(k + inc + verso * u * largo * 0.95f, d, z + alto - v * h + onda - u * 0.35f)
        Offset(p.x, p.y)
    } }
    // Quattro tracciati soli (due colori, luce e ombra): molto più leggero di un disegno per riquadro
    val pr = Array(4) { Path() }
    for (i in 0 until nx) {
        val luce = if (kotlin.math.cos(t * 5.2f - (i + 0.5f) / nx * 5.5f + tipo) > -0.1f) 0 else 2
        for (j in 0 until ny) {
            val primo = when (tipo % 5) {
                0 -> j < ny / 2                                         // due fasce
                1 -> (i / 2 + j / 2) % 2 == 0                            // scacchi
                2 -> !(i in 3..4 || j in 1..2)                           // croce
                3 -> i / 2 % 2 == 0                                      // strisce
                else -> i - j * 2 in -8..0 || i - j * 2 > 4              // banda diagonale
            }
            pr[luce + if (primo) 0 else 1].apply {
                moveTo(g[i][j].x, g[i][j].y); lineTo(g[i + 1][j].x, g[i + 1][j].y)
                lineTo(g[i + 1][j + 1].x, g[i + 1][j + 1].y); lineTo(g[i][j + 1].x, g[i][j + 1].y); close()
            }
        }
    }
    drawPath(pr[0], colori.first); drawPath(pr[1], colori.second)
    drawPath(pr[2], colori.first.piu(0.72f)); drawPath(pr[3], colori.second.piu(0.72f))
}

/** Fumogeno: torcia accesa e nuvole che salgono, si allargano e piegano col vento. */
private fun DrawScope.fumogeno(f: Fianco, k: Float, colore: Color, t: Float, forza: Float, nuvole: Int) {
    if (abs(k) > f.mezzo + 6f) return
    val base = f.p(k, 8.5f, 3.2f)
    if (!base.davanti || base.x < -size.width * 0.5f || base.x > size.width * 1.5f) return
    for (i in nuvole - 1 downTo 0) {
        val v = ((t * 0.16f + i / nuvole.toFloat()) % 1f)
        val p = f.p(k + v * 5f + sin(t * 0.9f + i * 2.1f) * 0.9f * v, 8.5f + v * 2f, 3.2f + v * 9f)
        val r = p.pxMetro * (0.7f + v * 2.7f)
        val a = forza * 0.5f * (1f - v) * (v * 9f).coerceAtMost(1f)
        drawCircle(colore.piu(0.68f).copy(alpha = a), r, Offset(p.x + r * 0.12f, p.y + r * 0.14f))
        drawCircle(colore.copy(alpha = a), r * 0.82f, Offset(p.x, p.y))
        drawCircle(Color(0.5f + colore.red / 2, 0.5f + colore.green / 2, 0.5f + colore.blue / 2, a * 0.7f), r * 0.42f, Offset(p.x - r * 0.26f, p.y - r * 0.28f))
    }
    val lampo = 0.75f + 0.25f * sin(t * 31f)
    drawCircle(colore.copy(alpha = 0.35f * forza), base.pxMetro * 1.3f * lampo, Offset(base.x, base.y))
    drawCircle(Color(0xFFFFF4D0).copy(alpha = forza), base.pxMetro * 0.32f * lampo, Offset(base.x, base.y))
}

/** Fumo dei fumogeni che scende piano sul campo dopo un gol (sopra i giocatori, molto trasparente). */
internal fun DrawScope.fumoInCampo(cam: Prospettiva, sp: SpettacoloVista, tifo: TifoVista, ora: Long, livello: Int) {
    if (livello < 2) return
    val s = sp.secondiDalGol(ora)
    val forza = Spettacolo.fumoInCampo(s)
    if (forza <= 0.01f) return
    val col = (if (sp.golDiCasa) tifo.coloriCasa else tifo.coloriOspiti).first
    val W = Falso3D.LARGHEZZA / 2
    for (i in 0 until 9) {
        val p = cam.metri(cam.tx - 24f + i * 6f + s * 0.8f, W + 2f - s * 1.1f - (i * 7 % 4), 2.2f + sin(s + i) * 0.5f)
        if (!p.davanti) continue
        val r = p.pxMetro * (3.4f + (i % 3) * 1.1f + s * 0.15f)
        val c = Offset(p.x, p.y)
        drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(col.copy(alpha = 0.34f * forza), col.copy(alpha = 0f)), c, r), r, c)   // bordi morbidi
    }
}

/** Telone dei colori sociali steso su tutta la curva, con le onde e il pallone in mezzo. */
private fun DrawScope.telone(f: Fianco, colori: Pair<Color, Color>, t: Float) {
    val nx = 18; val ny = 5; val mezzo = minOf(22f, f.mezzo - 2f)
    fun q(i: Int, j: Int): Offset {
        val u = i / nx.toFloat(); val v = j / ny.toFloat()
        val p = f.p(-mezzo + 2 * mezzo * u, 7f + v * 13f, 2.6f + v * 9f + sin(t * 2.4f + u * 9f + v * 3f) * 0.35f)
        return Offset(p.x, p.y)
    }
    for (i in 0 until nx) {
        val pr = Path()
        for (j in 0..ny) q(i, j).let { if (j == 0) pr.moveTo(it.x, it.y) else pr.lineTo(it.x, it.y) }
        for (j in ny downTo 0) q(i + 1, j).let { pr.lineTo(it.x, it.y) }
        pr.close()
        val luce = if (kotlin.math.cos(t * 2.4f + i / nx.toFloat() * 9f) > 0f) 1f else 0.8f
        drawPath(pr, (if (i / 3 % 2 == 0) colori.first else colori.second).piu(luce))
    }
    val c = f.p(0f, 13.5f, 7.4f)
    drawCircle(Color.White, c.pxMetro * 2.7f, Offset(c.x, c.y))
    drawCircle(Color(0xFF1A1A1A), c.pxMetro * 0.9f, Offset(c.x, c.y))
    for (i in 0 until 5) {
        val a = (i / 5f * 2 * PI - PI / 2).toFloat()
        drawCircle(Color(0xFF1A1A1A), c.pxMetro * 0.6f, Offset(c.x + kotlin.math.cos(a) * c.pxMetro * 2f, c.y + sin(a) * c.pxMetro * 2f))
    }
}

/** Torce accese sparse nella curva. */
private fun DrawScope.torce(f: Fianco, t: Float) {
    for (i in 0 until 26) {
        val p = f.p(-46f + (i * 37 % 83), 7f + (i * 5 % 14), 2.8f + (i * 5 % 14) * 0.69f)
        if (!p.davanti || p.x < 0f || p.x > size.width) continue
        val lum = 0.6f + 0.4f * sin(t * 9f + i * 2.3f)
        drawCircle(Color(0xFFFF5A2A).copy(alpha = 0.30f * lum), p.pxMetro * 1.1f, Offset(p.x, p.y))
        drawCircle(Color(0xFFFFF0B8).copy(alpha = lum), p.pxMetro * 0.26f, Offset(p.x, p.y))
    }
}

private fun DrawScope.coriandoli(f: Fianco, colori: Pair<Color, Color>, t: Float, quanti: Int) {
    for (i in 0 until quanti) {
        val v = ((t * 0.32f + i * 0.137f) % 1f)
        val p = f.p(f.cam.tx * f.ux + f.cam.ty * f.uy - 22f + (i * 29 % 45) + sin(t * 2f + i) * 0.8f, 3f + (i * 7 % 13), 13f * (1f - v))
        if (!p.davanti) continue
        val l = (p.pxMetro * 0.26f).coerceAtLeast(1f)
        drawRect(when (i % 4) { 0 -> colori.first; 1 -> colori.second; 2 -> Color.White; else -> Color(0xFFFFE23D) },
            Offset(p.x, p.y), Size(l, l * (0.4f + 0.6f * abs(sin(t * 6f + i)))))
    }
}

// --- Scritte su superfici inclinate: un solo pennello riusato, niente oggetti nuovi a ogni fotogramma ---
private val pennello = android.graphics.Paint().apply {
    isAntiAlias = false; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
    typeface = android.graphics.Typeface.MONOSPACE
}
private val matrice = android.graphics.Matrix()
private val da = FloatArray(8); private val verso = FloatArray(8)

private fun argb(c: Color) = android.graphics.Color.argb((c.alpha * 255).toInt(), (c.red * 255).toInt(), (c.green * 255).toInt(), (c.blue * 255).toInt())

private fun DrawScope.scritta(testo: String, x: Float, y: Float, alta: Float, largaMax: Float, colore: Color) {
    pennello.textSize = alta; pennello.color = argb(colore)
    val l = pennello.measureText(testo)
    if (l > largaMax) pennello.textSize = alta * largaMax / l
    drawContext.canvas.nativeCanvas.drawText(testo, x, y + pennello.textSize * 0.36f, pennello)
}

/** Disegna [dentro] in un riquadro largo [w] e alto [h] steso sui punti del lato: da [k0] a [k1], tra le quote [z0] e [z1]. */
private inline fun DrawScope.pannello(f: Fianco, k0: Float, k1: Float, d: Float, z0: Float, z1: Float, w: Float, h: Float, dentro: DrawScope.() -> Unit) {
    var a = f.p(k0, d, z0); var b = f.p(k1, d, z0); var c = f.p(k1, d, z1); var e = f.p(k0, d, z1)
    if (a.x > b.x) { val s = a; a = b; b = s; val s2 = c; c = e; e = s2 }   // sempre leggibile da sinistra a destra
    if (!a.davanti || !b.davanti || !c.davanti || !e.davanti) return
    if (b.x < 0f || a.x > size.width || a.y < 0f || c.y > size.height || b.x - a.x < 12f || b.x - a.x > size.width * 4f) return
    da[0] = 0f; da[1] = h; da[2] = w; da[3] = h; da[4] = w; da[5] = 0f; da[6] = 0f; da[7] = 0f
    verso[0] = a.x; verso[1] = a.y; verso[2] = b.x; verso[3] = b.y; verso[4] = c.x; verso[5] = c.y; verso[6] = e.x; verso[7] = e.y
    if (!matrice.setPolyToPoly(da, 0, verso, 0, 4)) return
    val tela = drawContext.canvas.nativeCanvas
    tela.save(); tela.concat(matrice)
    dentro()
    tela.restore()
}

private fun DrawScope.striscione(f: Fianco, testo: String, fondo: Color, inchiostro: Color?) {
    val mezzo = minOf(21f, f.mezzo - 3f)
    pannello(f, -mezzo, mezzo, 6.4f, 1.6f, 4.2f, 420f, 34f) {
        drawRect(Color(0xFF101010), Offset(-2f, -2f), Size(424f, 38f)); drawRect(fondo, Offset.Zero, Size(420f, 34f))
        val chiaro = 0.299f * fondo.red + 0.587f * fondo.green + 0.114f * fondo.blue > 0.6f
        scritta(testo, 210f, 17f, 27f, 404f, inchiostro ?: if (chiaro) Color(0xFF141414) else Color.White)
    }
}

/** Megaschermo: risultato, spot degli sponsor e scritta GOL. Ogni scena dura [Spettacolo.SECONDI_SPOT] secondi. */
private fun DrawScope.megaschermo(f: Fianco, k: Float, sp: SpettacoloVista, tifo: TifoVista, ora: Long, quale: Int) {
    if (abs(k) + 7f > f.mezzo + 6f) return
    val piede = f.p(k, 4.4f, 0f); val sotto = f.p(k, 4.4f, 1.9f)
    if (piede.davanti && sotto.davanti && piede.y > 0f) for (s in intArrayOf(-1, 1)) {   // due piloni
        val a = f.p(k + s * 5f, 4.4f, 0f); val b = f.p(k + s * 5f, 4.4f, 2.1f)
        drawLine(Color(0xFF59616E), Offset(a.x, a.y), Offset(b.x, b.y), (a.pxMetro * 0.45f).coerceAtLeast(1f))
    }
    pannello(f, k - 6.4f, k + 6.4f, 4.4f, 1.9f, 8.5f, 280f, 144f) {
        drawRect(Color(0xFF2B313B), Offset(-9f, -9f), Size(298f, 162f)); drawRect(Color(0xFF07090F), Offset(-3f, -3f), Size(286f, 150f))
        val sec = ora / 1e9
        val s = sp.secondiDalGol(ora)
        val scena = Spettacolo.scena(sec.toLong(), quale, sp.spot.size, s)
        val u = Spettacolo.dentro(sec)   // 0..1 dentro la scena
        // Durante l'esultanza lo schermo di destra fa rivedere l'azione del gol (22/12)
        val festa = RegistroAzione.festa
        if (festa != null && festa > 1.5f && (quale == 1 || festa > 5f) && replaySchermo(tifo, festa - 1.5f)) {
            drawRect(Color(0xCC101010), Offset(0f, 0f), Size(96f, 24f))
            scritta("REPLAY", 48f, 12f, 19f, 90f, if ((festa * 2f).toInt() % 2 == 0) Color(0xFFFF5040) else Color.White)
        } else when (scena) {
            is Spettacolo.Scena.Gol -> {
                val (c1, c2) = if (sp.golDiCasa) tifo.coloriCasa else tifo.coloriOspiti
                val giro = (s * 6f).toInt()
                for (i in 0 until 14) drawRect(if ((i + giro) % 2 == 0) c1 else c2, Offset(i * 20f, 0f), Size(20.5f, 144f))
                drawRect(Color(0xE6101010), Offset(0f, 30f), Size(280f, 84f))
                scritta(if (sp.inglese) "GOAL!" else "GOOOL!", 140f, 62f, if (giro % 2 == 0) 62f else 54f, 270f, Color(0xFFFFE23D))
                scritta("${sp.siglaCasa} ${sp.golCasa}-${sp.golOspiti} ${sp.siglaOspiti}", 140f, 98f, 22f, 260f, Color.White)
            }
            Spettacolo.Scena.Risultato -> {
                drawRect(Color(0xFF0B2A5C), Offset.Zero, Size(280f, 144f))
                drawRect(tifo.coloriCasa.first, Offset(0f, 0f), Size(88f, 30f)); drawRect(tifo.coloriOspiti.first, Offset(192f, 0f), Size(88f, 30f))
                drawRect(Color(0x99000000), Offset(0f, 30f), Size(280f, 24f))
                scritta(sp.siglaCasa, 44f, 42f, 20f, 82f, Color.White); scritta(sp.siglaOspiti, 236f, 42f, 20f, 82f, Color.White)
                scritta("${sp.minuto}'", 140f, 42f, 20f, 60f, Color(0xFFFFE23D))
                scritta("${sp.golCasa} - ${sp.golOspiti}", 140f, 98f, 74f, 260f, Color(0xFFFFF3C0))
            }
            Spettacolo.Scena.Forza -> {
                for (i in -8 until 15) drawRect(if (i % 2 == 0) tifo.coloriCasa.first else tifo.coloriCasa.first.piu(0.7f),
                    Offset((i * 20f + u * 40f).coerceIn(0f, 280f), 0f), Size(20f.coerceAtMost((280f - (i * 20f + u * 40f)).coerceIn(0f, 20f)), 144f))
                drawRect(Color(0xCC101010), Offset(0f, 40f), Size(280f, 64f))
                scritta((if (sp.inglese) "GO " else "FORZA ") + sp.nomeCasa.uppercase(), 140f, 72f, 40f, 266f, Color.White)
            }
            is Spettacolo.Scena.Spot -> sp.spot[scena.n].let { nome -> spotSchermo(nome, it.androcalcio.engine.SpotMarketing.di(sp.scelte, nome), u, sp.inglese) }
        }
        // Righe dei LED e riflesso
        for (i in 0 until 24) drawRect(Color(0x26000000), Offset(0f, i * 6f), Size(280f, 2f))
        drawRect(Color(0x1FFFFFFF), Offset(0f, 0f), Size(280f, 10f))
    }
}

/** Uno spot da 5 secondi (riquadro 280×144): usato dai megaschermi e dall'anteprima in Marketing. [u] = avanzamento 0..1. */
internal fun DrawScope.spotSchermo(nome: String, scelta: it.androcalcio.engine.SpotMarketing.Scelta, u: Float, inglese: Boolean) {
    val sl = Spettacolo.SLOGAN[scelta.slogan.coerceIn(Spettacolo.SLOGAN.indices)]
    val testo = if (inglese) it.androcalcio.ui.Traduzioni.en(sl) else sl
    val fondo = SfondiSpot[Math.floorMod(nome.hashCode(), SfondiSpot.size)]
    drawRect(fondo, Offset.Zero, Size(280f, 144f)); drawRect(fondo.piu(0.72f), Offset(0f, 96f), Size(280f, 48f))
    val entra = (u * 5f).coerceAtMost(1f)
    when (scelta.stile) {
        it.androcalcio.engine.SpotMarketing.Stile.SALTELLO -> {   // il logo entra saltellando, poi arrivano nome e slogan
            val salto = abs(sin(u * 19f)) * 14f * (1f - u)
            drawCircle(Color.White, 40f, Offset(52f, 52f - salto), alpha = entra)
            disegnaLogo(nome, 22f, 22f - salto, 60f)
            if (u > 0.14f) scritta(nome.uppercase(), 188f, 52f, 32f, 172f, Color.White)
            if (u > 0.32f) scritta(testo, 140f, 120f, 19f, 268f, Color(0xFFFFF3C0))
        }
        it.androcalcio.engine.SpotMarketing.Stile.SCORRE -> {     // il nome resta, lo slogan scorre in basso lettera per lettera
            drawRect(Color.White, Offset(0f, 0f), Size(280f, 8f)); drawRect(Color.White, Offset(0f, 88f), Size(280f, 8f))
            disegnaLogo(nome, 14f, 20f, 58f)
            scritta(nome.uppercase(), 178f, 50f, 34f, 188f, Color.White)
            scritta(testo.take((testo.length * (u * 1.9f).coerceAtMost(1f)).toInt().coerceAtLeast(1)), 140f, 120f, 19f, 268f, Color(0xFFFFE23D))
        }
        it.androcalcio.engine.SpotMarketing.Stile.ZOOM -> {       // il logo cresce al centro, raggi e colori che lampeggiano
            val giro = (u * 20f).toInt() % 2 == 0
            if (giro) drawRect(fondo.piu(1.35f), Offset.Zero, Size(280f, 96f))
            val l = 40f + 26f * abs(sin(u * 9.4f))
            drawCircle(Color.White, l * 0.66f, Offset(140f, 40f)); disegnaLogo(nome, 140f - l / 2f, 40f - l / 2f, l)
            scritta(nome.uppercase(), 140f, 84f, 24f, 264f, Color.White)
            if (u > 0.2f) scritta(testo, 140f, 120f, 19f, 268f, if (giro) Color.White else Color(0xFFFFE23D))
        }
    }
}

private val SfondiSpot = listOf(Color(0xFFC62828), Color(0xFF1565C0), Color(0xFF00796B), Color(0xFF6A1B9A), Color(0xFFEF6C00), Color(0xFF2E7D32))
