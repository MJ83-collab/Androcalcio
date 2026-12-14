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
            FotoPartita(mia)
            Text(g.sommario, color = Inchiostro, fontSize = 13.sp, fontFamily = FontFamily.Serif)
            if (g.editoriale.isNotBlank()) Column(Modifier.fillMaxWidth().border(1.dp, Inchiostro).padding(6.dp)) {
                Text("L'EDITORIALE", color = RossoTestata, fontSize = 11.sp, fontWeight = FontWeight.Black)
                Text(g.editoriale, color = Inchiostro, fontSize = 12.sp, fontFamily = FontFamily.Serif, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
                if (g.firma.isNotBlank()) Text("— ${g.firma}", Modifier.fillMaxWidth(), color = Inchiostro, fontSize = 11.sp, textAlign = TextAlign.End)
            }
            if (conferenza.isNotBlank()) Text("Il mister in conferenza: «$conferenza»", color = Inchiostro, fontSize = 12.sp,
                fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("LE PAGELLE", color = RossoTestata, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    g.pagelle.take(8).forEach {
                        Text("${it.nome} ${"%.1f".format(it.voto)} · ${it.commento}", color = Inchiostro, fontSize = 11.sp, maxLines = 1)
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
