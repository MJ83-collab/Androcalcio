package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel.CartelloniStato
import it.androcalcio.AndrocalcioViewModel.StadioStato
import it.androcalcio.engine.Cartelloni
import it.androcalcio.engine.Abbonamenti
import it.androcalcio.engine.Atmosfera
import it.androcalcio.engine.Migliorie
import it.androcalcio.engine.StadioPersonale
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/**
 * Stadio personale: nome, colore dei seggiolini, settori con prezzi, atmosfera e strutture.
 * Le migliorie si costruiscono dalla schermata "Stadio e centro".
 */
@Composable
fun StadioScreen(
    st: StadioStato,
    onNome: (String) -> Unit,
    onColore: (Int) -> Unit,
    onPrezzo: (String, Int) -> Unit,
    onMigliorie: () -> Unit,
    cart: CartelloniStato = CartelloniStato(),
    onAccetta: (Cartelloni.Voce) -> Unit = {}
) {
    var sel by rememberSaveable { mutableStateOf<String?>(null) }
    val attivi = Cartelloni.attivi(cart.dati, cart.anno)
    val (nomeColore, argb) = StadioPersonale.colore(st.colore)
    val seggiolini = Color(argb)
    // 26/12 (Marco): pagine da sfogliare a sinistra e a destra
    it.androcalcio.ui.components.Pagine(listOf("Stadio e cartelloni", "Prezzi", "Nome e colori", "Atmosfera e strutture")) { pagina -> it.androcalcio.ui.components.PaginaScorrevole {
        if (pagina == 0) {

        // Intestazione con la pianta dello stadio
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(st.nome, color = AC.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                Text("${"%,d".format(st.capienza).replace(',', '.')} posti · biglietto medio ${st.prezzoBase} €",
                    color = AC.TextDim, fontSize = 12.sp)
                Pianta(st, seggiolini, sel, Cartelloni.scritteSettori(cart.dati, cart.anno), { sel = it }, Modifier.fillMaxWidth().height(170.dp))
                Text("Tocca un settore per i cartelloni pubblicitari.", color = AC.TextDim, fontSize = 11.sp)
                if (cart.sponsor.isNotEmpty()) Text("Sponsor del club a bordo campo: ${cart.sponsor.joinToString()}", color = AC.Text, fontSize = 11.sp)
            }
        }

        // Cartelloni pubblicitari (stile PC Calcio 7)
        SectionTitle("Cartelloni pubblicitari")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Cartelloni.SETTORI.forEach { se ->
                    val cc = attivi.filter { it.settore == se.id }
                    val c = cc.firstOrNull()
                    val n = cart.dati.offerte.count { it.settore == se.id }
                    Row(Modifier.fillMaxWidth().clickable { sel = se.id }, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${se.nome} · ${se.zona}", color = if (sel == se.id) AC.Accent else AC.Text,
                            fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(if (c != null) "${money(cc.sumOf { it.annuo })} l'anno" + (if (cart.lcd) " · ${cc.size}/3" else "") else if (n > 0) "libero · $n offert${if (n == 1) "a" else "e"}" else "libero",
                            color = if (c != null) AC.Accent else AC.TextDim, fontSize = 12.sp)
                    }
                }
                Text("Totale: ${money(attivi.sumOf { it.annuo })} l'anno, incassati a ogni partita di campionato in casa.",
                    color = AC.TextDim, fontSize = 11.sp)
            }
        }
        Cartelloni.settore(sel ?: "")?.let { se ->
            val cc = attivi.filter { it.settore == se.id }
            val max = if (cart.lcd) Cartelloni.MAX_LCD else 1
            SectionTitle("Settore ${se.nome} (${se.zona})" + if (cart.lcd) " · LCD ${cc.size}/$max" else "")
            cc.forEach { c ->
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        LogoInventato(c.societa, 38.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(c.societa, color = AC.Accent, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Text("${money(c.annuo)} l'anno · fino alla stagione ${stagione(c.anno)}", color = AC.Text, fontSize = 13.sp)
                        }
                    }
                }
            }
            if (cc.size < max) {
                val off = cart.dati.offerte.filter { it.settore == se.id }
                if (off.isEmpty()) Text("Nessuna offerta: ne arriveranno di nuove la prossima stagione.", color = AC.TextDim, fontSize = 12.sp)
                off.forEach { o ->
                    GlassCard(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            LogoInventato(o.societa, 34.dp)
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(o.societa, color = AC.Text, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                it.androcalcio.engine.SponsorCane.di(o.societa)?.let { m -> Text(m.vende, color = AC.Accent, fontSize = 11.sp) }
                                Text("${money(o.annuo)} l'anno · ${o.anni} ${if (o.anni == 1) "anno" else "anni"}", color = AC.TextDim, fontSize = 12.sp)
                            }
                            PcButton("Accetta", { onAccetta(o) }, compatto = true, main = true)
                        }
                    }
                }
            }
        }

        }
        if (pagina == 2) {
        // Nome
        SectionTitle("Nome dello stadio")
        GlassCard(Modifier.fillMaxWidth()) {
            var testo by remember(st.nome) { mutableStateOf(st.nome) }
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(testo, { if (it.length <= StadioPersonale.NOME_MAX) testo = it },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                PcButton("Rinomina", { onNome(testo) }, compatto = true, main = true,
                    enabled = testo.trim() != st.nome && StadioPersonale.nomeValido(testo) != null)
            }
        }

        // Colore dei seggiolini
        SectionTitle("Colore dei seggiolini: $nomeColore")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StadioPersonale.COLORI.indices.chunked(6).forEach { riga ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        riga.forEach { i ->
                            val scelto = i == st.colore
                            Box(
                                Modifier.size(36.dp).clip(CircleShape).background(Color(StadioPersonale.COLORI[i].second))
                                    .border(if (scelto) 3.dp else 1.dp, if (scelto) AC.Accent else Color.Gray, CircleShape)
                                    .clickable { onColore(i) }
                            )
                        }
                    }
                }
            }
        }

        }
        if (pagina == 1) {
        // Settori e prezzi
        SectionTitle("Settori e prezzi")
        Text("Prezzo in % del biglietto standard. La curva è sensibile al prezzo, il VIP poco. Stime a partita, a metà classifica. Abbonati stimati: ${st.abbonatiPct}% dei posti.",
            color = AC.TextDim, fontSize = 12.sp)
        st.stime.forEach { s ->
            var v by remember(s.prezzoPct) { mutableStateOf(s.prezzoPct.toFloat()) }
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(s.settore.nome, color = AC.Text, fontWeight = FontWeight.Bold)
                        Text("${v.toInt()}% · ${s.prezzoEuro} €", color = AC.Accent, fontSize = 13.sp)
                    }
                    Text("${"%,d".format(s.posti).replace(',', '.')} posti · pieno al ${(s.riempimento * 100).toInt()}% · incasso ${money(s.incassoPartita)} a partita",
                        color = AC.TextDim, fontSize = 11.sp)
                    Slider(value = v, onValueChange = { v = (Math.round(it / 5f) * 5).toFloat() },
                        valueRange = Abbonamenti.PREZZO_MIN.toFloat()..Abbonamenti.PREZZO_MAX.toFloat(),
                        onValueChangeFinished = { onPrezzo(s.settore.id, v.toInt()) })
                }
            }
        }
        Text("Totale stimato a partita: ${money(st.stime.sumOf { it.incassoPartita })}. L'effetto dei prezzi si somma agli incassi a fine stagione.",
            color = AC.TextDim, fontSize = 11.sp)

        }
        if (pagina == 3) {
        // Atmosfera
        SectionTitle("Atmosfera")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("${st.atmosfera}/100 · ${Atmosfera.etichetta(st.atmosfera)}", color = AC.Accent,
                    fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                Text("Strutture: ${segno(st.bonusStrutture)} · Curva: ${segno(st.bonusCurva)}", color = AC.Text, fontSize = 13.sp)
                val eff = ((Atmosfera.fattore(st.atmosfera) - 1.0) * 100).toInt()
                Text("Nelle partite dal vivo in casa: possesso ${segno(eff)}% (da -5% a +5%).", color = AC.TextDim, fontSize = 12.sp)
                Text("Alzano l'atmosfera: copertura, tribuna coperta, illuminazione, maxischermo, anello, curva piena e tifosi contenti.",
                    color = AC.TextDim, fontSize = 11.sp)
            }
        }

        // Strutture
        SectionTitle("Strutture dello stadio")
        GlassCard(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val stadio = Migliorie.TUTTE.filter { it.area == Migliorie.STADIO }
                val fatte = stadio.filter { it.id in st.fatte }
                val inCorso = stadio.filter { it.id in st.cantieri }
                Text("Costruite: ${fatte.size} su ${stadio.size}", color = AC.Text, fontWeight = FontWeight.Bold)
                if (fatte.isNotEmpty()) Text(fatte.joinToString(" · ") { "${it.icona} ${it.nome}" }, color = AC.TextDim, fontSize = 12.sp)
                inCorso.forEach { Text("🚧 ${it.nome}: ${st.cantieri[it.id]} giorni · fine ${Migliorie.dataFine(st.oggi, st.cantieri[it.id] ?: 0)}", color = AC.Text, fontSize = 12.sp) }
                Text("Manutenzione: ${money(st.manutenzioneAnno)} l'anno", color = AC.TextDim, fontSize = 12.sp)
                Text("Negozi del club: ${StadioPersonale.negozi(st.fatte)} · sito web livello ${StadioPersonale.livelloSito(st.fatte)}/3",
                    color = AC.TextDim, fontSize = 12.sp)
                PcButton("Migliorie e cantieri", onMigliorie, compatto = true, main = true)
            }
        }
        }
    } }
}

private fun segno(v: Int) = if (v > 0) "+$v" else "$v"
private fun stagione(y: Int) = "$y/${((y + 1) % 100).toString().padStart(2, '0')}"

/**
 * Pianta vista dall'alto: campo al centro, quattro settori con il colore dei seggiolini; più pieni, più accesi.
 * Nord a sinistra, Sud a destra (curve), Est in alto (distinti), Ovest in basso (tribuna).
 * Tocco su un settore = [onSettore]; i settori con un cartellone hanno il nome dello sponsor su fondo giallo, lato campo.
 */
@Composable
private fun Pianta(st: StadioStato, seggiolini: Color, sel: String?, scritte: Map<String, String>,
                   onSettore: (String) -> Unit, modifier: Modifier) {
    val pieno = st.stime.associate { it.settore.id to it.riempimento.toFloat() }
    val coperto = "copertura" in st.fatte
    val m = 0.17f
    Box(modifier) {
    Canvas(Modifier.fillMaxSize().pointerInput(Unit) {
        detectTapGestures { p ->
            val w = size.width; val h = size.height
            when {
                p.x < w * m -> onSettore("N")
                p.x > w * (1 - m) -> onSettore("S")
                p.y < h * m -> onSettore("E")
                p.y > h * (1 - m) -> onSettore("O")
            }
        }
    }) {
        val w = size.width; val h = size.height
        fun settore(id: String) = seggiolini.copy(alpha = 0.35f + 0.65f * (pieno[id] ?: 0.6f))
        // Tribune: curve ai lati corti, tribuna e distinti ai lati lunghi, VIP al centro della tribuna
        drawRect(settore("curva"), Offset(0f, h * m), Size(w * m, h * (1 - 2 * m)))
        drawRect(settore("curva"), Offset(w * (1 - m), h * m), Size(w * m, h * (1 - 2 * m)))
        drawRect(settore("distinti"), Offset(w * m, 0f), Size(w * (1 - 2 * m), h * m))
        drawRect(settore("tribuna"), Offset(w * m, h * (1 - m)), Size(w * (1 - 2 * m), h * m))
        drawRect(settore("vip"), Offset(w * 0.4f, h * (1 - m)), Size(w * 0.2f, h * m))
        // Campo
        val f0 = Offset(w * m + 6f, h * m + 6f); val fs = Size(w * (1 - 2 * m) - 12f, h * (1 - 2 * m) - 12f)
        drawRect(Color(0xFF2E7D32), f0, fs)
        drawRect(Color.White, f0, fs, style = Stroke(2f))
        drawLine(Color.White, Offset(w / 2, f0.y), Offset(w / 2, f0.y + fs.height), 2f)
        drawCircle(Color.White, fs.height * 0.18f, Offset(w / 2, h / 2), style = Stroke(2f))
        if (coperto) drawRect(Color.White.copy(alpha = 0.6f), Offset(2f, 2f), Size(w - 4f, h - 4f), style = Stroke(3f))
        if ("faretti" in st.fatte || "led" in st.fatte) {
            listOf(Offset(4f, 4f), Offset(w - 4f, 4f), Offset(4f, h - 4f), Offset(w - 4f, h - 4f))
                .forEach { drawCircle(Color(0xFFFFF59D), 6f, it) }
        }
        // Settori della pianta: rettangolo, striscia del cartellone (lato campo)
        val rett = mapOf(
            "N" to (Offset(0f, h * m) to Size(w * m, h * (1 - 2 * m))),
            "S" to (Offset(w * (1 - m), h * m) to Size(w * m, h * (1 - 2 * m))),
            "E" to (Offset(w * m, 0f) to Size(w * (1 - 2 * m), h * m)),
            "O" to (Offset(w * m, h * (1 - m)) to Size(w * (1 - 2 * m), h * m))
        )
        val giallo = Color(0xFFFFD54F)
        val alto = 15.dp.toPx()
        val penna = android.graphics.Paint().apply {
            isAntiAlias = true; textAlign = android.graphics.Paint.Align.CENTER; isFakeBoldText = true
            color = android.graphics.Color.BLACK
        }
        scritte.forEach { (id, nome) ->
            val (o, sz) = rett[id] ?: return@forEach
            val inPiedi = id == "N" || id == "S"
            val lungo = if (inPiedi) sz.height else sz.width
            val centro = when (id) {
                "N" -> Offset(o.x + sz.width - alto / 2, o.y + sz.height / 2)
                "S" -> Offset(o.x + alto / 2, o.y + sz.height / 2)
                "E" -> Offset(o.x + sz.width / 2, o.y + sz.height - alto / 2)
                else -> Offset(o.x + sz.width / 2, o.y + alto / 2)
            }
            val misura = if (inPiedi) Size(alto, lungo) else Size(lungo, alto)
            drawRect(giallo, Offset(centro.x - misura.width / 2, centro.y - misura.height / 2), misura)
            val testo = nome.uppercase()
            penna.textSize = alto * 0.72f
            val lato = alto * 0.92f
            val util = lungo * 0.94f - lato * 1.15f
            val largo = penna.measureText(testo)
            if (largo > util) penna.textSize *= util / largo
            val tela = drawContext.canvas.nativeCanvas
            tela.save()
            if (inPiedi) tela.rotate(if (id == "N") -90f else 90f, centro.x, centro.y)
            // logo inventato del primo sponsor del settore, a sinistra della scritta (nel riferimento ruotato)
            val tot = lato * 1.15f + penna.measureText(testo)
            val sinistra = centro.x - tot / 2f
            disegnaLogo(nome.substringBefore(" · "), sinistra, centro.y - lato / 2f, lato)
            tela.drawText(testo, sinistra + lato * 1.15f + penna.measureText(testo) / 2f, centro.y + penna.textSize * 0.36f, penna)
            tela.restore()
        }
        sel?.let { rett[it] }?.let { (o, sz) -> drawRect(Color.White, o, sz, style = Stroke(4f)) }
    }
    // Sigle dei settori
    listOf("N" to Alignment.CenterStart, "S" to Alignment.CenterEnd, "E" to Alignment.TopCenter, "O" to Alignment.BottomCenter)
        .forEach { (id, al) ->
            Text(id, color = if (sel == id) AC.Accent else Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp,
                modifier = Modifier.align(al).padding(horizontal = 8.dp, vertical = 2.dp))
        }
    }
}
