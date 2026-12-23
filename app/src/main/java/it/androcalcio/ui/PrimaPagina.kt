package it.androcalcio.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Team
import it.androcalcio.engine.Giornale
import it.androcalcio.engine.StandingRow
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.theme.AC
import kotlinx.coroutines.launch
import java.io.File

private val Carta = Color(0xFFF4EEDC)
private val Inchiostro = Color(0xFF1B1B1B)
private val RossoTestata = Color(0xFFC62828)

/**
 * Lavoro 9a: prima pagina del giornale dopo ogni tua partita. Testata inventata, titolo grosso,
 * foto disegnata (stadio con i colori della tua squadra), sommario, frase della conferenza stampa,
 * mini classifica (prime 5 e la tua posizione), pagelle. Condividi = immagine della pagina.
 */
@Composable
fun PrimaPagina(g: Giornale.Edizione, conferenza: String, classifica: List<StandingRow>, mia: Team?) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val layer = rememberGraphicsLayer()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(
            Modifier.fillMaxWidth()
                .drawWithContent { layer.record { this@drawWithContent.drawContent() }; drawLayer(layer) }
                .background(Carta).border(2.dp, Inchiostro).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Lavoro 109: quattro testate con il loro tono (classica, feroce, satirica, dei tifosi)
            Text(g.testata, Modifier.fillMaxWidth(), color = RossoTestata, fontSize = 22.sp,
                fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
            Text(it.androcalcio.engine.Giornale.sottotitolo(g.testata), Modifier.fillMaxWidth().background(Inchiostro).padding(2.dp),
                color = Carta, fontSize = 10.sp, textAlign = TextAlign.Center)
            if (g.occhiello.isNotBlank()) Text(g.occhiello, color = RossoTestata, fontSize = 11.sp, fontWeight = FontWeight.Black)
            Text(g.titolo.uppercase(), color = Inchiostro, fontSize = 24.sp, lineHeight = 26.sp,
                fontWeight = FontWeight.Black, fontFamily = FontFamily.Serif)
            val scena = runCatching { Giornale.Scena.valueOf(g.scena) }.getOrDefault(Giornale.Scena.ESULTANZA)
            if (scena == Giornale.Scena.ESULTANZA) FotoPartita(mia) else FotoScena(mia, scena)
            Text(didascalia(scena), Modifier.fillMaxWidth(), color = Inchiostro, fontSize = 10.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, textAlign = TextAlign.End)
            Text(g.sommario, color = Inchiostro, fontSize = 13.sp, fontFamily = FontFamily.Serif)
            if (g.editoriale.isNotBlank()) Column(Modifier.fillMaxWidth().border(1.dp, Inchiostro).padding(6.dp)) {
                Text("L'EDITORIALE", color = RossoTestata, fontSize = 11.sp, fontWeight = FontWeight.Black)
                Text(g.editoriale, color = Inchiostro, fontSize = 12.sp, fontFamily = FontFamily.Serif, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                if (g.firma.isNotBlank()) Text("— ${g.firma}", Modifier.fillMaxWidth(), color = Inchiostro, fontSize = 11.sp, textAlign = TextAlign.End)
            }
            if (g.spalla.isNotBlank()) Column(Modifier.fillMaxWidth().background(Color(0xFFE9DFC3)).border(1.dp, Inchiostro).padding(6.dp)) {
                Text(g.spalla.substringBefore("|"), color = RossoTestata, fontSize = 11.sp, fontWeight = FontWeight.Black)
                Text(g.spalla.substringAfter("|"), color = Inchiostro, fontSize = 12.sp, fontFamily = FontFamily.Serif)
            }
            if (conferenza.isNotBlank()) Text("Il mister in conferenza: «$conferenza»", color = Inchiostro, fontSize = 12.sp,
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("LE PAGELLE", color = RossoTestata, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    g.pagelle.take(8).forEach {
                        Text("${it.nome} ${"%.1f".format(it.voto)} · ${it.commento}", color = Inchiostro, fontSize = 11.sp, maxLines = 2, lineHeight = 13.sp)
                    }
                }
                if (classifica.isNotEmpty()) Column(Modifier.width(140.dp).border(1.dp, Inchiostro).padding(4.dp)) {
                    Text("CLASSIFICA", color = RossoTestata, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    val mioPosto = classifica.indexOfFirst { it.team.id == mia?.id }
                    classifica.withIndex().filter { it.index < 5 || it.index == mioPosto }.forEach { (i, r) ->
                        val mio = r.team.id == mia?.id
                        Text("${i + 1}. ${r.team.shortName}  ${r.pts}", color = if (mio) RossoTestata else Inchiostro,
                            fontSize = 11.sp, fontWeight = if (mio) FontWeight.Black else FontWeight.Normal, maxLines = 1)
                    }
                }
            }
        }
        PcAction(onClick = {
            scope.launch { runCatching { condividi(ctx, layer.toImageBitmap().asAndroidBitmap()) } }
        }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = AC.Accent, contentColor = AC.Bg)) {
            Text("📤 Condividi la prima pagina")
        }
    }
}

/** "Foto" disegnata: stadio di sera con spalti nei colori della squadra, porta con la rete e la palla in rete. */
@Composable
private fun FotoPartita(mia: Team?) {
    val c1 = mia?.let { Color(it.colorPrimary.toInt()) } ?: Color(0xFF1565C0)
    val c2 = mia?.let { Color(it.colorSecondary.toInt()) } ?: Color.White
    Canvas(Modifier.fillMaxWidth().height(140.dp).border(1.dp, Inchiostro)) {
        val w = size.width; val h = size.height
        drawRect(Color(0xFF0D1B3A))                                         // cielo di sera
        for (i in 0 until 4) drawCircle(Color(0x55FFF59D), 26f, Offset(w * (0.12f + i * 0.25f), h * 0.08f))   // fari
        for (r in 0 until 6) for (k in 0 until 40) {                        // spalti a puntini
            val col = if ((r + k) % 3 == 0) c2 else c1
            drawRect(col.copy(alpha = 0.85f), Offset(k * w / 40f + 1f, h * 0.18f + r * h * 0.05f), Size(w / 40f - 2f, h * 0.035f))
        }
        drawRect(Color(0xFF2E7D32), Offset(0f, h * 0.5f), Size(w, h * 0.5f))   // prato
        for (s in 0 until 6) if (s % 2 == 0) drawRect(Color(0xFF388E3C), Offset(0f, h * 0.5f + s * h / 12f), Size(w, h / 12f))
        val px = w * 0.62f; val py = h * 0.48f; val pw = w * 0.3f; val ph = h * 0.3f   // porta con rete
        for (i in 0..10) drawLine(Color(0x88FFFFFF), Offset(px + i * pw / 10f, py), Offset(px + i * pw / 10f, py + ph), 1f)
        for (i in 0..5) drawLine(Color(0x88FFFFFF), Offset(px, py + i * ph / 5f), Offset(px + pw, py + i * ph / 5f), 1f)
        drawRect(Color.White, Offset(px, py), Size(pw, ph), style = Stroke(5f))
        drawCircle(Color.White, h * 0.06f, Offset(px + pw * 0.7f, py + ph * 0.55f))   // palla in rete
        drawCircle(Inchiostro, h * 0.06f, Offset(px + pw * 0.7f, py + ph * 0.55f), style = Stroke(2f))
        // Giocatore che esulta: pixel HD 24x34 nei colori della squadra (passo 6c)
        val d = it.androcalcio.engine.DisegniHd.GIOCATORE
        val lato = h * 0.52f / d.size * 1.0f * 1.35f
        val gx = w * 0.12f; val gy = h * 0.98f - lato * d.size
        d.forEachIndexed { y, riga ->
            riga.forEachIndexed { x, ch ->
                val col = when (ch) {
                    'H' -> Color(0xFF3A2A1A); 'S' -> Color(0xFFE8B98F); 's' -> Color(0xFFC99A70); 'E' -> Color(0xFF111111); 'O' -> Color(0xFF7A1F1F)
                    'M' -> c1; 'm' -> Color(c1.red * 0.74f, c1.green * 0.74f, c1.blue * 0.74f); 'N' -> c2
                    'C' -> c2; 'c' -> Color(c2.red * 0.74f, c2.green * 0.74f, c2.blue * 0.74f)
                    'L' -> c1; 'B' -> Inchiostro; else -> null
                }
                if (col != null) drawRect(col, Offset(gx + x * lato, gy + y * lato), Size(lato + 0.5f, lato + 0.5f))
            }
        }
    }
}

private fun didascalia(s: Giornale.Scena) = when (s) {
    Giornale.Scena.ESULTANZA -> "Foto: l'esultanza sotto la curva"
    Giornale.Scena.TIRO -> "Foto: il tiro decisivo"
    Giornale.Scena.PARATA -> "Foto: il portiere vola, il pallone pure"
    Giornale.Scena.DISPERAZIONE -> "Foto: a fine gara, solo silenzio"
    Giornale.Scena.STRETTA -> "Foto: stretta di mano e un punto a testa"
    Giornale.Scena.CARTELLINO -> "Foto: il rosso che cambia la partita"
    Giornale.Scena.ACQUISTO -> "Foto: la presentazione del nuovo acquisto"
    Giornale.Scena.CESSIONE -> "Foto: l'ultimo saluto prima della partenza"
    Giornale.Scena.ABBRACCIO -> "Foto: l'abbraccio dopo il gol"
    Giornale.Scena.PANCHINA -> "Foto: la panchina in apprensione"
}

/** 21/12: foto disegnate a seconda della notizia (tiro, parata, cartellino, mercato...). */
@Composable
private fun FotoScena(mia: Team?, scena: Giornale.Scena) {
    val c1 = mia?.let { Color(it.colorPrimary.toInt()) } ?: Color(0xFF1565C0)
    val c2 = mia?.let { Color(it.colorSecondary.toInt()) } ?: Color.White
    val avv = Color(0xFFB0BEC5)
    Canvas(Modifier.fillMaxWidth().height(140.dp).border(1.dp, Inchiostro)) {
        val w = size.width; val h = size.height
        val interno = scena == Giornale.Scena.ACQUISTO || scena == Giornale.Scena.CESSIONE
        if (interno) {
            // sala stampa / aeroporto: parete con sponsor
            drawRect(if (scena == Giornale.Scena.ACQUISTO) Color(0xFF263238) else Color(0xFF90A4AE))
            for (r in 0 until 3) for (k in 0 until 6) drawRect(if ((r + k) % 2 == 0) c1.copy(alpha = 0.6f) else c2.copy(alpha = 0.4f),
                Offset(k * w / 6f + 4f, r * h * 0.22f + 6f), Size(w / 6f - 8f, h * 0.18f))
            drawRect(Color(0xFF5D4037), Offset(0f, h * 0.78f), Size(w, h * 0.22f))
        } else {
            drawRect(Color(0xFF0D1B3A))
            for (r in 0 until 4) for (k in 0 until 40) drawRect((if ((r + k) % 3 == 0) c2 else c1).copy(alpha = 0.7f),
                Offset(k * w / 40f + 1f, h * 0.08f + r * h * 0.06f), Size(w / 40f - 2f, h * 0.04f))
            drawRect(Color(0xFF2E7D32), Offset(0f, h * 0.36f), Size(w, h * 0.64f))
            for (i in 0 until 8) if (i % 2 == 0) drawRect(Color(0xFF388E3C), Offset(0f, h * 0.36f + i * h * 0.08f), Size(w, h * 0.08f))
        }
        val base = h * 0.95f; val alto = h * 0.62f
        fun porta(x: Float, y: Float, pw: Float, ph: Float) {
            for (i in 0..8) drawLine(Color(0x88FFFFFF), Offset(x + i * pw / 8f, y), Offset(x + i * pw / 8f, y + ph), 1f)
            for (i in 0..4) drawLine(Color(0x88FFFFFF), Offset(x, y + i * ph / 4f), Offset(x + pw, y + i * ph / 4f), 1f)
            drawRect(Color.White, Offset(x, y), Size(pw, ph), style = Stroke(4f))
        }
        fun palla(x: Float, y: Float, r: Float = h * 0.05f) { drawCircle(Color.White, r, Offset(x, y)); drawCircle(Inchiostro, r, Offset(x, y), style = Stroke(2f)) }
        when (scena) {
            Giornale.Scena.TIRO -> {
                porta(w * 0.68f, h * 0.38f, w * 0.26f, h * 0.3f)
                omino(w * 0.2f, base, alto, c1, c2, Posa.TIRO)
                val path = 9; for (i in 0 until path) if (i % 2 == 0) drawLine(Color(0xFF64B5F6), Offset(w * (0.3f + i * 0.045f), h * (0.82f - i * 0.04f)), Offset(w * (0.3f + (i + 1) * 0.045f), h * (0.82f - (i + 1) * 0.04f)), 4f)
                palla(w * 0.74f, h * 0.48f)
            }
            Giornale.Scena.PARATA -> {
                porta(w * 0.3f, h * 0.3f, w * 0.4f, h * 0.42f)
                omino(w * 0.5f, h * 0.62f, alto * 0.9f, Color(0xFFFFC107), Inchiostro, Posa.TUFFO)
                palla(w * 0.67f, h * 0.36f)
            }
            Giornale.Scena.DISPERAZIONE -> {
                omino(w * 0.35f, base, alto, c1, c2, Posa.INGINOCCHIATO)
                omino(w * 0.7f, base, alto, avv, Inchiostro, Posa.BRACCIA)
            }
            Giornale.Scena.STRETTA -> {
                omino(w * 0.38f, base, alto, c1, c2, Posa.MANO_DX)
                omino(w * 0.62f, base, alto, avv, Inchiostro, Posa.MANO_SX)
            }
            Giornale.Scena.CARTELLINO -> {
                omino(w * 0.35f, base, alto, c1, c2, Posa.MANI_TESTA)
                omino(w * 0.65f, base, alto, Inchiostro, Inchiostro, Posa.CARTELLINO)
            }
            Giornale.Scena.ACQUISTO -> {
                omino(w * 0.5f, base, alto, c1, c2, Posa.SCIARPA)
                drawRect(c1, Offset(w * 0.33f, h * 0.24f), Size(w * 0.34f, h * 0.06f)); drawRect(c2, Offset(w * 0.33f, h * 0.30f), Size(w * 0.34f, h * 0.02f))
                for (k in 0 until 6) drawCircle(Color(0xCCFFFFFF), 6f, Offset(w * (0.08f + k * 0.17f), h * 0.12f))   // flash dei fotografi
            }
            Giornale.Scena.CESSIONE -> {
                omino(w * 0.55f, base, alto, c1, c2, Posa.VALIGIA)
                drawRect(Color(0xFF37474F), Offset(w * 0.06f, h * 0.06f), Size(w * 0.3f, h * 0.14f))
                drawRect(Color(0xFFFFC107), Offset(w * 0.08f, h * 0.09f), Size(w * 0.26f, h * 0.03f))   // tabellone partenze
                drawRect(Color(0xFFFFC107), Offset(w * 0.08f, h * 0.14f), Size(w * 0.18f, h * 0.03f))
            }
            Giornale.Scena.ABBRACCIO -> {
                omino(w * 0.42f, base, alto, c1, c2, Posa.MANO_DX)
                omino(w * 0.55f, base, alto, c1, c2, Posa.MANO_SX)
                omino(w * 0.7f, base, alto * 0.95f, c1, c2, Posa.BRACCIA)
            }
            Giornale.Scena.PANCHINA -> {
                drawRect(Color(0xFF455A64), Offset(w * 0.1f, h * 0.55f), Size(w * 0.8f, h * 0.08f))   // panchina
                drawRect(Color(0x66B3E5FC), Offset(w * 0.1f, h * 0.3f), Size(w * 0.8f, h * 0.06f))
                for (k in 0 until 4) omino(w * (0.22f + k * 0.18f), base, alto * 0.85f, c1, c2, if (k == 1) Posa.MANI_TESTA else Posa.FERMO)
            }
            Giornale.Scena.ESULTANZA -> omino(w * 0.3f, base, alto, c1, c2, Posa.BRACCIA)
        }
    }
}

private enum class Posa { FERMO, BRACCIA, TIRO, TUFFO, INGINOCCHIATO, MANO_DX, MANO_SX, MANI_TESTA, CARTELLINO, SCIARPA, VALIGIA }

/** Omino squadrato in stile pixel: testa, maglia, pantaloncini, braccia e gambe secondo la posa. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.omino(cx: Float, piedi: Float, alto: Float, maglia: Color, calzon: Color, posa: Posa) {
    val pelle = Color(0xFFE8B98F); val u = alto / 10f
    if (posa == Posa.TUFFO) {   // corpo orizzontale in volo
        drawRect(maglia, Offset(cx - 3 * u, piedi - u), Size(5 * u, 2 * u))
        drawCircle(pelle, u, Offset(cx + 3f * u, piedi))
        drawLine(pelle, Offset(cx + 2 * u, piedi - u), Offset(cx + 5 * u, piedi - 3 * u), u * 0.7f)
        drawRect(calzon, Offset(cx - 5 * u, piedi - u), Size(2 * u, 2 * u))
        drawLine(pelle, Offset(cx - 5 * u, piedi), Offset(cx - 7 * u, piedi + u), u * 0.7f)
        return
    }
    val inginocchiato = posa == Posa.INGINOCCHIATO
    val anca = if (inginocchiato) piedi - 1.5f * u else piedi - 4 * u
    // gambe
    if (inginocchiato) {
        drawLine(pelle, Offset(cx - 0.6f * u, anca), Offset(cx - 0.6f * u, piedi), u * 0.8f)
        drawLine(pelle, Offset(cx + 0.6f * u, anca), Offset(cx + 2f * u, piedi), u * 0.8f)
    } else if (posa == Posa.TIRO) {
        drawLine(pelle, Offset(cx - 0.6f * u, anca), Offset(cx - 1.2f * u, piedi), u * 0.8f)
        drawLine(pelle, Offset(cx + 0.6f * u, anca), Offset(cx + 3.5f * u, anca + 1.5f * u), u * 0.8f)
    } else {
        drawLine(pelle, Offset(cx - 0.7f * u, anca), Offset(cx - 0.9f * u, piedi), u * 0.8f)
        drawLine(pelle, Offset(cx + 0.7f * u, anca), Offset(cx + 0.9f * u, piedi), u * 0.8f)
    }
    drawRect(calzon, Offset(cx - 1.5f * u, anca - 1.2f * u), Size(3 * u, 1.6f * u))
    val spalla = anca - 4.5f * u
    drawRect(maglia, Offset(cx - 1.6f * u, spalla), Size(3.2f * u, 3.4f * u))
    val chinato = inginocchiato
    drawCircle(pelle, 1.1f * u, Offset(cx + (if (chinato) 0.4f * u else 0f), spalla - (if (chinato) 0.6f * u else 1.3f * u)))
    drawRect(Color(0xFF3A2A1A), Offset(cx - 1.1f * u, spalla - 2.5f * u), Size(2.2f * u, 0.6f * u))
    fun braccio(dx: Float, ex: Float, ey: Float) = drawLine(pelle, Offset(cx + dx * u, spalla + 0.4f * u), Offset(cx + ex * u, spalla + ey * u), u * 0.6f)
    when (posa) {
        Posa.BRACCIA -> { braccio(-1.6f, -2.8f, -2.6f); braccio(1.6f, 2.8f, -2.6f) }
        Posa.MANI_TESTA, Posa.INGINOCCHIATO -> { braccio(-1.6f, -0.6f, -1.6f); braccio(1.6f, 0.6f, -1.6f) }
        Posa.MANO_DX -> { braccio(-1.6f, -2f, 3f); braccio(1.6f, 3.2f, 1.2f) }
        Posa.MANO_SX -> { braccio(-1.6f, -3.2f, 1.2f); braccio(1.6f, 2f, 3f) }
        Posa.CARTELLINO -> { braccio(-1.6f, -2f, 3f); braccio(1.6f, 2.2f, -2.8f)
            drawRect(Color(0xFFD50000), Offset(cx + 1.8f * u, spalla - 4.4f * u), Size(1.1f * u, 1.6f * u)) }
        Posa.SCIARPA -> { braccio(-1.6f, -2.6f, -2.2f); braccio(1.6f, 2.6f, -2.2f)
            drawLine(maglia, Offset(cx - 2.6f * u, spalla - 2.4f * u), Offset(cx + 2.6f * u, spalla - 2.4f * u), u * 0.7f)
            drawLine(calzon, Offset(cx - 2.6f * u, spalla - 2.4f * u), Offset(cx + 2.6f * u, spalla - 2.4f * u), u * 0.2f) }
        Posa.VALIGIA -> { braccio(-1.6f, -2f, 3f); braccio(1.6f, 2.2f, 3.2f)
            drawRect(Color(0xFF6D4C41), Offset(cx + 1.6f * u, spalla + 3.2f * u), Size(2.4f * u, 1.8f * u)) }
        Posa.TIRO -> { braccio(-1.6f, -3f, -0.5f); braccio(1.6f, 2.6f, 1.5f) }
        else -> { braccio(-1.6f, -1.9f, 3f); braccio(1.6f, 1.9f, 3f) }
    }
}

/** Salva l'immagine nella cache e apre la scelta dell'app (WhatsApp, e-mail...). */
private fun condividi(ctx: Context, bmp: android.graphics.Bitmap) {
    val dir = File(ctx.cacheDir, "condivisi").apply { mkdirs() }
    val f = File(dir, "prima_pagina.png")
    f.outputStream().use { bmp.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    val uri = androidx.core.content.FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
    val i = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    ctx.startActivity(Intent.createChooser(i, "Condividi la prima pagina").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}
