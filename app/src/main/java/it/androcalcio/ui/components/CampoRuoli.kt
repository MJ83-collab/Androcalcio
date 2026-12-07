package it.androcalcio.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.Player
import it.androcalcio.engine.Attr
import it.androcalcio.engine.EditorRuoli
import it.androcalcio.engine.RuoliExtra
import it.androcalcio.ui.theme.AC

/** Campo dei ruoli in stile "Positional abilities" di Football Manager: un pallino per posizione, colorato per affinità. */
object CampoRuoli {
    /** Posizione di ogni ruolo sul campo verticale (x 0 = sinistra, y 0 = porta avversaria). */
    val POSTI: Map<String, Offset> = linkedMapOf(
        "CA" to Offset(0.50f, 0.08f), "ES" to Offset(0.50f, 0.20f),
        "AS" to Offset(0.13f, 0.16f), "AD" to Offset(0.87f, 0.16f),
        "MP" to Offset(0.50f, 0.33f),
        "FS" to Offset(0.13f, 0.45f), "INT" to Offset(0.30f, 0.45f), "REG" to Offset(0.70f, 0.47f), "FD" to Offset(0.87f, 0.45f),
        "MED" to Offset(0.50f, 0.59f),
        "TS" to Offset(0.13f, 0.72f), "TD" to Offset(0.87f, 0.72f),
        "CS" to Offset(0.31f, 0.79f), "DC" to Offset(0.50f, 0.79f), "CD" to Offset(0.69f, 0.79f),
        "POR" to Offset(0.50f, 0.93f)
    )

    /** Colore per affinità: verde (100), verde chiaro (80), giallo (70), arancio (50 e meno). */
    fun colore(aff: Int): Color = when {
        aff >= 95 -> Color(0xFF1B8A2E)
        aff >= 80 -> Color(0xFF7CC242)
        aff >= 65 -> Color(0xFFF2C500)
        else -> Color(0xFFF08A00)
    }

    /** Ruolo principale del giocatore (se manca, quello del reparto). */
    fun principale(p: Player): String = p.pos.ifEmpty {
        when (p.role) { "P" -> "POR"; "D" -> "DC"; "C" -> "MED"; else -> "CA" }
    }

    /** Tutti i ruoli del giocatore con l'affinità, dal più alto; il principale è sempre al 100%. */
    fun ruoli(p: Player): List<Pair<String, Int>> {
        val m = LinkedHashMap<String, Int>()
        fun metti(r: String, a: Int) { if (r.isNotEmpty()) m[r] = maxOf(m[r] ?: 0, a) }
        metti(principale(p), 100)
        metti(p.sec2, p.aff2); metti(p.sec3, p.aff3); metti(p.sec4, p.aff4)
        RuoliExtra.decode(p.ruoliExtra).forEach { (r, a) -> metti(r, a) }
        m[principale(p)] = 100
        return m.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }
}

/** Campo verde verticale con le linee bianche (sfondo dei campi ruoli). */
@Composable
private fun CampoVerde() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Color(0xFF2E7D32))
        val linea = Color.White.copy(alpha = 0.7f); val s = Stroke(1.5f)
        drawRect(linea, style = s)
        drawLine(linea, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.5f)
        drawCircle(linea, size.width * 0.14f, Offset(size.width / 2, size.height / 2), style = s)
        val aw = size.width * 0.5f; val ah = size.height * 0.13f
        drawRect(linea, Offset((size.width - aw) / 2, 0f), Size(aw, ah), style = s)
        drawRect(linea, Offset((size.width - aw) / 2, size.height - ah), Size(aw, ah), style = s)
    }
}

/** Campo verde con i pallini dei ruoli e, accanto, la lista dei ruoli (solo da vedere). */
@Composable
fun CampoRuoliScheda(p: Player) {
    val ruoli = CampoRuoli.ruoli(p)
    val aff = ruoli.toMap()
    val prin = CampoRuoli.principale(p)
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val w = 120.dp; val h = 165.dp; val d = 20.dp
        Box(Modifier.size(w, h)) {
            CampoVerde()
            CampoRuoli.POSTI.forEach { (r, o) ->
                val a = aff[r]
                val x = w * o.x - d / 2; val y = h * o.y - d / 2
                if (a == null) {
                    Box(Modifier.offset(x + d / 2 - 3.dp, y + d / 2 - 3.dp).size(6.dp).background(Color.White.copy(alpha = 0.35f), CircleShape))
                } else {
                    Box(Modifier.offset(x, y).size(d).background(CampoRuoli.colore(a), CircleShape)
                        .border(if (r == prin) 2.dp else 1.dp, if (r == prin) Color.White else Color.Black.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center) {
                        Text(r, fontSize = 7.sp, fontWeight = FontWeight.ExtraBold, color = Color.Black, maxLines = 1, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("PRINCIPALE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
            Text(Attr.POS_NAMES[prin] ?: prin, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
            if (ruoli.size > 1) Text("ALTRI RUOLI", Modifier.padding(top = 4.dp), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
            ruoli.filter { it.first != prin }.forEach { (r, a) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(CampoRuoli.colore(a), CircleShape))
                    Text(Attr.POS_NAMES[r] ?: r, Modifier.padding(start = 4.dp).width(78.dp), fontSize = 11.sp, color = AC.PaperText, maxLines = 1)
                    Text("$a%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AC.PaperText)
                }
            }
        }
    }
}

/**
 * Campo ruoli dell'editor: tutti i 16 pallini sono toccabili (tocco a giro 100 → 80 → 70 → 50 → vuoto, vedi [EditorRuoli]).
 * Ruolo vuoto = pallino grigio con la sigla. Il principale è bordato di bianco e non si tocca.
 * Accanto: ruolo principale e ruoli del campo con la %. I ruoli personalizzati (fuori campo) li mostra l'editor sotto.
 */
@Composable
fun CampoRuoliEditor(ruoli: EditorRuoli.Ruoli, principale: String, onTocca: (String) -> Unit) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val w = 150.dp; val h = 206.dp; val d = 26.dp
        Box(Modifier.size(w, h)) {
            CampoVerde()
            CampoRuoli.POSTI.forEach { (r, o) ->
                val a = if (r == principale) 100 else ruoli.affinita(r)
                val x = w * o.x - d / 2; val y = h * o.y - d / 2
                val fondo = if (a == null) Color.White.copy(alpha = 0.25f) else CampoRuoli.colore(a)
                Box(Modifier.offset(x, y).size(d).clip(CircleShape).background(fondo, CircleShape)
                    .border(if (r == principale) 2.dp else 1.dp,
                        if (r == principale) Color.White else Color.Black.copy(alpha = if (a == null) 0.25f else 0.5f), CircleShape)
                    .clickable(enabled = r != principale) { onTocca(r) },
                    contentAlignment = Alignment.Center) {
                    Text(r, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold,
                        color = if (a == null) Color.White.copy(alpha = 0.8f) else Color.Black, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("PRINCIPALE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AC.TextDim)
            Text(Attr.POS_NAMES[principale] ?: principale, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AC.Text)
            val altri = (ruoli.caselle + ruoli.extra).filter { it.first.isNotEmpty() && it.first != principale && it.first in CampoRuoli.POSTI }
                .sortedByDescending { it.second }
            if (altri.isNotEmpty()) Text("ALTRI RUOLI", Modifier.padding(top = 4.dp), fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = AC.TextDim)
            altri.forEach { (r, a) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(CampoRuoli.colore(a), CircleShape))
                    Text(Attr.POS_NAMES[r] ?: r, Modifier.padding(start = 4.dp).width(78.dp), fontSize = 11.sp, color = AC.Text, maxLines = 1)
                    Text("$a%", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AC.Text)
                }
            }
            Text("Tocca un pallino: 100, 80, 70, 50, vuoto.", Modifier.padding(top = 4.dp), fontSize = 9.sp, color = AC.TextDim)
        }
    }
}

/** Mini-campo orizzontale (come la colonna RUO di PC Calcio 7): pallino del ruolo principale, attacco a destra. */
@Composable
fun MiniCampoRuolo(p: Player, modifier: Modifier = Modifier) {
    val o = CampoRuoli.POSTI[CampoRuoli.principale(p)] ?: Offset(0.5f, 0.5f)
    Canvas(modifier.size(width = 30.dp, height = 18.dp)) {
        drawRect(Color(0xFF2E7D32))
        val linea = Color.White.copy(alpha = 0.7f)
        drawRect(linea, style = Stroke(1f))
        drawLine(linea, Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 1f)
        val c = Offset((1f - o.y) * size.width, o.x * size.height)
        drawCircle(Color(0xFFFFE23D), size.height * 0.2f, c)
        drawCircle(Color.Black, size.height * 0.2f, c, style = Stroke(1f))
    }
}
