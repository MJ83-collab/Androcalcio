package it.androcalcio.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.data.Team
import it.androcalcio.engine.Macchinari
import it.androcalcio.engine.EffettiMiglioria
import it.androcalcio.engine.Miglioria
import it.androcalcio.engine.Migliorie
import it.androcalcio.engine.Iniziative
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC
import it.androcalcio.ui.theme.PcTitle

/** Stadio e centro sportivo: disegno che cresce con i lavori, cantieri in corso e catalogo delle migliorie. */
@Composable
fun MigliorieScreen(team: Team?, st: AndrocalcioViewModel.MigliorieStato, onEvento: (String) -> Unit = {}, onCompra: (String) -> Unit = {},
                    testa: (@Composable () -> Unit)? = null, onAvvia: (String) -> Unit) {
    if (team == null) return
    var area by rememberSaveable { mutableStateOf(Migliorie.STADIO) }
    var vista3d by rememberSaveable { mutableStateOf(false) }   // 07/12: visuale 2D o 3D delle migliorie
    val tot = Migliorie.effetti(st.fatte)
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (testa != null) item { testa() }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                PcChip(selected = !vista3d, onClick = { vista3d = false }, label = { Text("Vista 2D") })
                PcChip(selected = vista3d, onClick = { vista3d = true }, label = { Text("Vista 3D") })
            }
        }
        item {
            when (area) {
                Migliorie.STADIO -> if (vista3d) Stadio3D(st.fatte, st.cantieri.keys, team) else StadioDisegno(st.fatte, st.cantieri.keys, team)
                Migliorie.CENTRO, Migliorie.GIOVANILI -> if (vista3d) Centro3D(st.fatte, st.cantieri.keys, team) else CentroDisegno(st.fatte, st.cantieri.keys, team)
            }
        }
        item { Riepilogo(team, tot, st.fatte.size) }
        if (st.cantieri.isNotEmpty()) {
            item { SectionTitle("Cantieri aperti (${st.cantieri.size}/${Macchinari.maxCantieri(st.macchinari)})") }
            items(st.cantieri.entries.toList()) { (id, gg) ->
                val m = Migliorie.trova(id) ?: return@items
                Cantiere(m, gg, st.oggi)
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (Migliorie.AREE + EVENTI + MACCHINARI).forEach { a ->
                    PcChip(selected = area == a, onClick = { area = a }, label = { Text(a) })
                }
            }
        }
        items(Migliorie.TUTTE.filter { it.area == area }) { m ->
            val motivo = Migliorie.avviabile(m, st.fatte, st.cantieri, team.budget, Macchinari.maxCantieri(st.macchinari))
            val ritorno = Migliorie.ritornoAnnuo(m, st.incassoStagione, st.incassoPerPosto)
            SchedaMiglioria(m, motivo, m.id in st.fatte, ritorno) { onAvvia(m.id) }
        }
        if (area == EVENTI) items(Iniziative.TUTTI) { e -> SchedaEvento(e, st.attesaEventi[e.categoria] ?: 0) { onEvento(e.id) } }
        if (area == MACCHINARI) {
            item {
                val rid = Macchinari.riduzione(st.macchinari)
                val prato = Macchinari.bonusPrato(st.macchinari)
                Text("Il giardiniere usa i macchinari che compri. Ora: prato +$prato dopo ogni partita in casa, cantieri più veloci del $rid%.",
                    color = AC.NavyText, fontSize = 12.sp)
            }
            items(Macchinari.TUTTI.filter { !it.squadra }) { mc -> SchedaMacchina(mc, mc.id in st.macchinari, team.budget >= mc.costo) { onCompra(mc.id) } }
            item { SectionTitle("Squadre di cantiere") }
            items(Macchinari.TUTTI.filter { it.squadra }) { mc -> SchedaMacchina(mc, mc.id in st.macchinari, team.budget >= mc.costo) { onCompra(mc.id) } }
        }
    }
}

/**
 * Stadio visto dall'alto: le tribune compaiono e si colorano man mano che le costruisci.
 * Cantieri (Marco 09/12): strisce gialle e nere, ruspa, camion e gru al lavoro. Sotto, la fascia esterna
 * con un lotto per ogni altra miglioria dello stadio (parcheggi, store, museo...): vuoto, cantiere o costruito.
 */
@Composable
private fun StadioDisegno(fatte: Set<String>, inCorso: Set<String>, team: Team) {
    val club = Color(team.colorPrimary)
    val t = if (inCorso.isEmpty()) 0f else tempoScena()
    fun colore(id: String) = when (id) { in fatte -> club; in inCorso -> AC.GoalBanner; else -> Color.White.copy(alpha = 0.10f) }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Brush.verticalGradient(listOf(AC.NightHi, AC.Night)))
        .border(1.5.dp, AC.Neon.copy(alpha = 0.5f), RoundedCornerShape(10.dp)).padding(10.dp)) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.5f)) {
            val w = size.width; val h = size.height * 0.78f
            val cr = CornerRadius(h * 0.25f)
            // anello superiore, tribune e curve
            drawRoundRect(colore("anello"), Offset(0f, 0f), Size(w, h), cr)
            drawRoundRect(AC.Night, Offset(w * 0.04f, h * 0.07f), Size(w * 0.92f, h * 0.86f), cr)
            drawRect(colore("tribuna"), Offset(w * 0.2f, h * 0.08f), Size(w * 0.6f, h * 0.14f))
            drawRect(colore("famiglie"), Offset(w * 0.2f, h * 0.78f), Size(w * 0.6f, h * 0.14f))
            drawRoundRect(colore("curva_n"), Offset(w * 0.05f, h * 0.12f), Size(w * 0.13f, h * 0.76f), CornerRadius(h * 0.2f))
            drawRoundRect(colore("curva_s"), Offset(w * 0.82f, h * 0.12f), Size(w * 0.13f, h * 0.76f), CornerRadius(h * 0.2f))
            if ("copertura" in fatte) drawRoundRect(Color.White.copy(alpha = 0.18f), Offset(w * 0.04f, h * 0.07f), Size(w * 0.92f, h * 0.86f), cr)
            // campo
            val campo = if ("ibrido" in fatte) AC.PitchA else AC.PitchB
            drawRect(campo, Offset(w * 0.21f, h * 0.25f), Size(w * 0.58f, h * 0.5f))
            drawRect(Color.White.copy(alpha = 0.7f), Offset(w * 0.21f, h * 0.25f), Size(w * 0.58f, h * 0.5f), style = Stroke(2f))
            drawLine(Color.White.copy(alpha = 0.7f), Offset(w * 0.5f, h * 0.25f), Offset(w * 0.5f, h * 0.75f), 2f)
            drawCircle(Color.White.copy(alpha = 0.7f), h * 0.08f, Offset(w * 0.5f, h * 0.5f), style = Stroke(2f))
            // maxischermo, luci, skybox
            drawRect(colore("maxischermo"), Offset(w * 0.42f, h * 0.0f), Size(w * 0.16f, h * 0.05f))
            listOf(Offset(w * 0.03f, h * 0.05f), Offset(w * 0.97f, h * 0.05f), Offset(w * 0.03f, h * 0.95f), Offset(w * 0.97f, h * 0.95f)).forEach {
                drawCircle(if ("led" in fatte) Color(0xFFFFF59D) else Color.White.copy(alpha = 0.15f), h * 0.035f, it)
            }
            drawRect(colore("skybox"), Offset(w * 0.35f, h * 0.22f), Size(w * 0.3f, h * 0.025f))
            // Cantieri sulle zone del disegno
            val zone = mapOf(
                "anello" to Rect(w * 0.1f, 0f, w * 0.4f, h * 0.07f),
                "tribuna" to Rect(w * 0.2f, h * 0.08f, w * 0.8f, h * 0.22f),
                "famiglie" to Rect(w * 0.2f, h * 0.78f, w * 0.8f, h * 0.92f),
                "curva_n" to Rect(w * 0.05f, h * 0.12f, w * 0.18f, h * 0.88f),
                "curva_s" to Rect(w * 0.82f, h * 0.12f, w * 0.95f, h * 0.88f),
                "maxischermo" to Rect(w * 0.42f, 0f, w * 0.58f, h * 0.05f),
                "skybox" to Rect(w * 0.35f, h * 0.22f, w * 0.65f, h * 0.245f),
                "ibrido" to Rect(w * 0.21f, h * 0.25f, w * 0.79f, h * 0.75f))
            with(Cantieri) {
                inCorso.forEachIndexed { i, id -> zone[id]?.let { cantiere(it, t, i) } }
                val altre = Migliorie.TUTTE.filter { it.area == Migliorie.STADIO && it.id !in zone }
                fasciaLotti(Rect(0f, size.height * 0.8f, w, size.height), altre, fatte, inCorso, club, t)
            }
        }
    }
}

@Composable
private fun Riepilogo(team: Team, e: EffettiMiglioria, n: Int) {
    val righe = listOf(
        "Posti" to "${team.stadiumCapacity}",
        "Migliorie costruite" to "$n / ${Migliorie.TUTTE.size}",
        "Incassi extra" to "+${e.incassoPct}%",
        "Store e servizi" to money(e.merchAnno) + " l'anno",
        "Crescita giocatori" to "+${e.crescitaPct}%",
        "Infortuni evitati" to "${e.infortuniPct}%",
        "Manutenzione" to money(e.manutenzione) + " l'anno"
    )
    PaperPanel(Modifier.fillMaxWidth()) {
        righe.forEachIndexed { i, (k, v) ->
            PaperRow(i) {
                Text(k, Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(v, color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun Cantiere(m: Miglioria, rimaste: Int, oggi: Long) {
    val fatto = 1f - rimaste.toFloat() / (m.giornate * 7)
    val t = tempoScena()
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(AC.NightHi).padding(8.dp)) {
        // Nastro a strisce gialle e nere con i mezzi al lavoro (Marco 09/12)
        Canvas(Modifier.fillMaxWidth().height(26.dp)) {
            with(Cantieri) {
                strisce(Rect(0f, 0f, size.width, size.height * 0.22f), size.height * 0.2f)
                strisce(Rect(0f, size.height * 0.88f, size.width, size.height), size.height * 0.2f)
                val y = size.height * 0.55f
                ruspa(Offset(size.width * fatto.coerceIn(0.08f, 0.92f), y), size.height * 0.5f, t)
                camion(Offset(size.width * 0.05f, y), Offset(size.width * 0.95f, y), size.height * 0.5f, t)
            }
        }
        Text("${m.icona} ${m.nome} · mancano $rimaste giorni · fine ${Migliorie.dataFine(oggi, rimaste)}", color = AC.GoalBanner, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
        Box(Modifier.fillMaxWidth().height(8.dp).padding(top = 2.dp).clip(RoundedCornerShape(4.dp)).background(Color.White.copy(alpha = 0.15f))) {
            Box(Modifier.fillMaxWidth(fatto.coerceIn(0.02f, 1f)).height(8.dp).background(AC.GoalBanner))
        }
    }
}

@Composable
private fun SchedaMiglioria(m: Miglioria, motivo: String?, fatta: Boolean, ritorno: Long, onAvvia: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.verticalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
            .border(1.5.dp, if (fatta) AC.Ok else AC.NavyBorder, shape).padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(m.icona, fontSize = 28.sp, modifier = Modifier.width(44.dp))
            Column(Modifier.weight(1f)) {
                Text(m.nome, color = Color.White, fontFamily = PcTitle, fontSize = 15.sp)
                Text("${money(m.costo)} · ${m.giornate * 7} giorni di lavori", color = AC.NavyText, fontSize = 12.sp)
            }
        }
        Text(effettiTesto(m.effetti), color = AC.Neon, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
        val rip = Migliorie.stagioniPerRipagare(m, ritorno)
        Text(
            if (m.id == "lcd") "Fino a 3 sponsor a rotazione per settore: li firmi nella schermata Stadio"
            else if (rip != null) "Ritorno stimato ${money(ritorno)} l'anno · si ripaga in ${"%.1f".format(rip)} stagioni"
            else "Investimento sportivo: rende in risultati, non in incassi",
            color = if (rip != null && rip <= 5) AC.Ok else AC.TextDim, fontSize = 11.sp
        )
        if (m.richiede.isNotEmpty()) Text("Richiede: " + m.richiede.joinToString { Migliorie.trova(it)?.nome ?: it },
            color = AC.TextDim, fontSize = 11.sp)
        if (fatta) Text("✔ COSTRUITA", color = AC.Ok, fontWeight = FontWeight.Black, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
        else Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            PcButton("Avvia lavori", onAvvia, main = true, enabled = motivo == null)
            if (motivo != null) Text(motivo, color = AC.Warn, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

private const val EVENTI = "Eventi"
private const val MACCHINARI = "Macchinari"

/** Un macchinario del giardiniere: prezzo, effetto e tasto Compra (o "Già tuo"). */
@Composable
private fun SchedaMacchina(mc: Macchinari.Macchina, tua: Boolean, soldi: Boolean, onCompra: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
            .border(1.5.dp, AC.NavyBorder, shape).padding(10.dp)
    ) {
        Text("${mc.icona} ${mc.nome}", color = Color.White, fontFamily = PcTitle, fontSize = 15.sp)
        Text(mc.descr + " · " + money(mc.costo), color = AC.NavyText, fontSize = 12.sp)
        Text(buildList {
            if (mc.prato > 0) add("prato +${mc.prato} a partita")
            if (mc.cantieriPct > 0) add("cantieri −${mc.cantieriPct}%")
            if (mc.postiCantiere > 0) add("+${mc.postiCantiere} cantiere insieme")
        }.joinToString(" · "), color = AC.Neon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (tua) Text("✔ Già tuo", color = AC.Neon, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            else PcButton("Compra", onCompra, main = true, enabled = soldi)
            if (!tua && !soldi) Text("budget insufficiente", color = AC.Warn, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

@Composable
private fun SchedaEvento(e: Iniziative.Evento, attesa: Int, onFai: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(Brush.verticalGradient(listOf(AC.NavyTop, AC.NavyBottom)))
            .border(1.5.dp, AC.NavyBorder, shape).padding(10.dp)
    ) {
        Text("${e.icona} ${e.nome}", color = Color.White, fontFamily = PcTitle, fontSize = 15.sp)
        Text(e.categoria.nome + " · " + if (e.soldi < 0) "costa ${money(-e.soldi)}" else "incasso da ${money(e.soldi)} (cresce con la fama)",
            color = AC.NavyText, fontSize = 12.sp)
        Text(buildList {
            if (e.tifosi != 0) add("tifosi ${segno(e.tifosi)}")
            if (e.morale != 0) add("morale ${segno(e.morale)}")
        }.joinToString(" · "), color = AC.Neon, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            PcButton("Organizza", onFai, main = true, enabled = attesa == 0)
            if (attesa > 0) Text("tra $attesa giornate", color = AC.Warn, fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

private fun segno(n: Int) = if (n > 0) "+$n" else "$n"

private fun effettiTesto(e: EffettiMiglioria): String = buildList {
    if (e.posti > 0) add("+${e.posti} posti")
    if (e.incassoPct > 0) add("incassi +${e.incassoPct}%")
    if (e.merchAnno > 0) add("+${money(e.merchAnno)} l'anno")
    if (e.tifosi > 0) add("tifosi +${e.tifosi}")
    if (e.morale > 0) add("morale +${e.morale}")
    if (e.crescitaPct > 0) add("crescita +${e.crescitaPct}%")
    if (e.infortuniPct > 0) add("infortuni −${e.infortuniPct}%")
    if (e.vivaio > 0) add("giovani +${e.vivaio} potenziale")
    if (e.manutenzione < 0) add("risparmio ${money(-e.manutenzione)} l'anno")
}.joinToString(" · ")

/** Centro sportivo visto dall'alto: campi di allenamento con coni e porte piccole, edifici che compaiono con i lavori. */
@Composable
private fun CentroDisegno(fatte: Set<String>, inCorso: Set<String>, team: Team) {
    val club = Color(team.colorPrimary)
    val t = if (inCorso.isEmpty()) 0f else tempoScena()
    fun colore(id: String) = when (id) { in fatte -> club; in inCorso -> AC.GoalBanner; else -> Color.White.copy(alpha = 0.10f) }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF2F5A34))
        .border(1.5.dp, AC.Neon.copy(alpha = 0.5f), RoundedCornerShape(10.dp)).padding(8.dp)) {
        Canvas(Modifier.fillMaxWidth().aspectRatio(1.6f)) {
            val w = size.width; val h = size.height * 0.84f
            // vialetto
            drawRect(Color(0xFFC8B98A), Offset(w * 0.36f, 0f), Size(w * 0.05f, h))
            drawRect(Color(0xFFC8B98A), Offset(0f, h * 0.46f), Size(w, h * 0.06f))
            // campo di allenamento principale (a strisce, porte piccole, coni)
            fun campo(x: Float, y: Float, cw: Float, ch: Float, attivo: Boolean) {
                val a = if (attivo) 1f else 0.35f
                for (i in 0 until 6) drawRect(if (i % 2 == 0) AC.PitchA.copy(alpha = a) else AC.PitchB.copy(alpha = a),
                    Offset(x + cw * i / 6f, y), Size(cw / 6f, ch))
                drawRect(Color.White.copy(alpha = 0.7f), Offset(x, y), Size(cw, ch), style = Stroke(2f))
                drawLine(Color.White.copy(alpha = 0.6f), Offset(x + cw / 2, y), Offset(x + cw / 2, y + ch), 2f)
                drawRect(Color.White, Offset(x - 3f, y + ch * 0.4f), Size(5f, ch * 0.2f))
                drawRect(Color.White, Offset(x + cw - 2f, y + ch * 0.4f), Size(5f, ch * 0.2f))
                listOf(0.2f, 0.4f, 0.6f, 0.8f).forEach { f -> drawCircle(Color(0xFFFF9800), 3f, Offset(x + cw * f, y + ch * 0.5f)) }
            }
            campo(w * 0.43f, h * 0.04f, w * 0.54f, h * 0.38f, true)
            campo(w * 0.43f, h * 0.56f, w * 0.54f, h * 0.38f, "campi" in fatte)
            if ("coperto" in fatte) drawRoundRect(Color.White.copy(alpha = 0.22f), Offset(w * 0.43f, h * 0.56f), Size(w * 0.54f, h * 0.38f), CornerRadius(14f))
            // edificio principale a sinistra: palestra, medico, video/gps, crio, mensa
            val zone = HashMap<String, Rect>()
            zone["campi"] = Rect(w * 0.43f, h * 0.56f, w * 0.97f, h * 0.94f)
            zone["coperto"] = zone["campi"]!!
            fun edificio(id: String, x: Float, y: Float, bw: Float, bh: Float) {
                zone[id] = Rect(x, y, x + bw, y + bh)
                drawRoundRect(colore(id), Offset(x, y), Size(bw, bh), CornerRadius(4f))
                drawRoundRect(Color.Black.copy(alpha = 0.45f), Offset(x, y), Size(bw, bh), CornerRadius(4f), style = Stroke(1.5f))
            }
            edificio("palestra", w * 0.02f, h * 0.05f, w * 0.15f, h * 0.18f)
            edificio("medico", w * 0.19f, h * 0.05f, w * 0.15f, h * 0.18f)
            edificio("video", w * 0.02f, h * 0.26f, w * 0.15f, h * 0.15f)
            edificio("gps", w * 0.19f, h * 0.26f, w * 0.15f, h * 0.15f)
            edificio("piscina", w * 0.02f, h * 0.56f, w * 0.15f, h * 0.16f)
            edificio("crio", w * 0.19f, h * 0.56f, w * 0.15f, h * 0.16f)
            edificio("mensa", w * 0.02f, h * 0.76f, w * 0.10f, h * 0.18f)
            edificio("relax", w * 0.14f, h * 0.76f, w * 0.08f, h * 0.18f)
            edificio("foresteria", w * 0.24f, h * 0.76f, w * 0.10f, h * 0.18f)
            if ("convitto" in fatte || "convitto" in inCorso) edificio("convitto", w * 0.36f, h * 0.76f, 0.0f + w * 0.05f, h * 0.18f)
            // alberi
            listOf(0.40f to 0.10f, 0.40f to 0.35f, 0.40f to 0.60f, 0.40f to 0.90f).forEach { (x, y) -> drawCircle(Color(0xFF1B4D24), h * 0.04f, Offset(w * x, h * y)) }
            zone["convitto"] = Rect(w * 0.36f, h * 0.76f, w * 0.41f, h * 0.94f)
            // Cantieri (Marco 09/12) e fascia con le migliorie che non hanno un posto nel disegno
            with(Cantieri) {
                inCorso.forEachIndexed { i, id -> zone[id]?.let { cantiere(it, t, i) } }
                val altre = Migliorie.TUTTE.filter { (it.area == Migliorie.CENTRO || it.area == Migliorie.GIOVANILI) && it.id !in zone }
                fasciaLotti(Rect(0f, size.height * 0.86f, w, size.height), altre, fatte, inCorso, club, t)
            }
        }
    }
}

/** Tempo che scorre per le scene 3D di questa pagina. */
@Composable
private fun tempoScena(): Float {
    var t by androidx.compose.runtime.remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        val zero = androidx.compose.runtime.withFrameNanos { it }
        while (true) androidx.compose.runtime.withFrameNanos { ns -> t = (ns - zero) / 1e9f }
    }
    return t
}

/** Stadio in 3D (07/12): la telecamera gira piano lungo il campo e mostra tribune, curve, tetto, maxischermo e cantieri. */
@Composable
private fun Stadio3D(fatte: Set<String>, inCorso: Set<String>, team: Team) {
    val t = tempoScena()
    val c = Color(team.colorPrimary.toInt())
    val omini = List(6) { i ->
        val a = t * 0.5f + i
        it.androcalcio.ui.components.Omino3D(0.5f + 0.18f * kotlin.math.cos(a), 0.5f + 0.25f * kotlin.math.sin(a * 1.3f), c, Color.White, Color(0xFF1A1A1A),
            Color(0xFFE8B98F), Color(0xFF3A2A1A), casa = true, id = 300L + i, num = i + 2)
    }
    val fx = 0.5f + 0.32f * kotlin.math.sin(t * 0.15f)
    it.androcalcio.ui.components.Campo3D(omini, Offset(0.5f, 0.4f), 0.5f + 0.18f * kotlin.math.cos(t * 0.5f), 0.5f, 0f,
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)), focus = Offset(fx, 0.75f), zoom = 0.42f,
        strutture = fatte, cantieri = inCorso)
}

/** Centro di allenamento in 3D (07/12): giocatori che corrono tra i coni, torello e portieri; campo sintetico se costruito. */
@Composable
private fun Centro3D(fatte: Set<String>, inCorso: Set<String>, team: Team) {
    val t = tempoScena()
    val c = Color(team.colorPrimary.toInt())
    val coni = List(8) { i -> Offset(0.3f + i * 0.03f, 0.3f) } + List(5) { i -> Offset(0.62f + 0.05f * kotlin.math.cos(i * 1.26f), 0.6f + 0.08f * kotlin.math.sin(i * 1.26f)) }
    val omini = ArrayList<it.androcalcio.ui.components.Omino3D>()
    // Slalom tra i coni
    for (i in 0 until 3) {
        val k = ((t * 0.12f + i * 0.33f) % 1f)
        omini += it.androcalcio.ui.components.Omino3D(0.3f + k * 0.21f, 0.3f + 0.012f * kotlin.math.sin(k * 40f), c, Color.White, Color(0xFF1A1A1A),
            Color(0xFFE8B98F), Color(0xFF3A2A1A), casa = true, id = 400L + i, num = 4 + i)
    }
    // Torello: 5 in cerchio e 2 in mezzo
    for (i in 0 until 5) omini += it.androcalcio.ui.components.Omino3D(0.62f + 0.05f * kotlin.math.cos(i * 1.26f), 0.6f + 0.08f * kotlin.math.sin(i * 1.26f),
        c, Color.White, Color(0xFF1A1A1A), Color(0xFFC68B5E), Color(0xFF111111), casa = true, id = 410L + i, num = 10 + i)
    for (i in 0 until 2) omini += it.androcalcio.ui.components.Omino3D(0.62f + 0.015f * kotlin.math.cos(t * 2f + i * 3f), 0.6f + 0.03f * kotlin.math.sin(t * 2f + i * 3f),
        Color(0xFFFFD21F), Color.Black, Color(0xFF1A1A1A), Color(0xFFF1C9A0), Color(0xFF5A3A1A), casa = false, id = 420L + i, num = 20 + i)
    if ("portieri" in fatte) omini += it.androcalcio.ui.components.Omino3D(0.985f, 0.5f + 0.04f * kotlin.math.sin(t * 1.5f), Color(0xFF2E7D32), Color.White,
        Color(0xFF1A1A1A), Color(0xFFE8B98F), Color(0xFF3A2A1A), casa = true, id = 430L, ruolo = "P", num = 1)
    // Palla del torello: da uno all'altro del cerchio
    val n = (t * 1.2f).toInt() % 5; val f = (t * 1.2f) % 1f
    val a = n * 1.26f; val b = ((n + 2) % 5) * 1.26f
    val bx = 0.62f + 0.05f * (kotlin.math.cos(a) + (kotlin.math.cos(b) - kotlin.math.cos(a)) * f)
    val by = 0.6f + 0.08f * (kotlin.math.sin(a) + (kotlin.math.sin(b) - kotlin.math.sin(a)) * f)
    it.androcalcio.ui.components.Campo3D(omini, Offset(0.5f, 0.2f), bx, by, 0f, Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)),
        focus = Offset(0.55f, 0.5f), zoom = 0.6f, allenamento = true, coni = coni,
        prato = if ("sintetico" in fatte) it.androcalcio.engine.Meteo.Campo.OTTIMO else null, cantieri = inCorso, strutture = fatte)
}
