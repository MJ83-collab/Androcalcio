package it.androcalcio.ui

import it.androcalcio.ui.components.sfoglia
import it.androcalcio.ui.components.Stelle
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import it.androcalcio.engine.Agenti
import it.androcalcio.engine.MercatoMondo
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.engine.FiltroMercato
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import it.androcalcio.ui.components.HeadCell
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PaperPanel
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.layout.width
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Market
import it.androcalcio.engine.OfferResult
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.StatChip
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

private val roleFilters = listOf("%" to "Tutti", "P" to "P", "D" to "D", "C" to "C", "A" to "A")

private fun roleCol(role: String): Color = when (role) {
    "P" -> AC.Warn
    "D" -> AC.Accent2
    "C" -> AC.Ok
    else -> AC.Danger
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MercatoScreen(
    team: Team?,
    teams: List<Team>,
    mySquad: List<Player>,
    market: List<Player>,
    role: String,
    result: OfferResult?,
    onRole: (String) -> Unit,
    onOffer: (Player, Long, Long, Int) -> Unit,
    wageAsk: (Player, Int) -> Long = { _, _ -> 0L },
    wageRoom: Long = 0L,
    clubAccepted: Set<Long> = emptySet(),
    advice: (Player, Int) -> String = { _, _ -> "" },
    onDismiss: () -> Unit,
    preContratto: (Player) -> Boolean = { false },
    mm: AndrocalcioViewModel.MercatoMondoStato = AndrocalcioViewModel.MercatoMondoStato(),
    onVendi: (Player, Long) -> Unit = { _, _ -> },
    onTogli: (Player) -> Unit = {},
    onAccetta: (Long) -> Unit = {},
    onRifiuta: (Long) -> Unit = {},
    onChiedi: (Long, Long) -> Unit = { _, _ -> },
    onOfferContro: ((Player, Long, List<Player>, Int) -> Unit)? = null
) {
    if (team == null) return
    val byId = teams.associateBy { it.id }
    var tab by rememberSaveable { mutableStateOf(0) }
    var affordable by rememberSaveable { mutableStateOf(true) }
    var showFilters by rememberSaveable { mutableStateOf(false) }
    // Filtri liberi: intervalli scelti da te (età, media, contratto), ruolo preciso, prezzo massimo
    var eta by remember { mutableStateOf(10f..45f) }
    var media by remember { mutableStateOf(1f..99f) }
    var contr by remember { mutableStateOf(0f..5f) }
    var posFiltro by rememberSaveable { mutableStateOf("") }
    var prezzoMaxM by remember { mutableStateOf(0f) }        // milioni, 0 = nessun limite
    var onlyFree by rememberSaveable { mutableStateOf(false) }  // solo svincolati
    var caratt by rememberSaveable { mutableStateOf("") }      // caratteristica (Caratteristica.name)
    var target by remember { mutableStateOf<Player?>(null) }
    var sellTarget by remember { mutableStateOf<Player?>(null) }

    Column(Modifier.fillMaxSize().sfoglia(listOf(0, 1, 3, 2), tab) { tab = it }.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Mercato", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatChip("Budget", money(team.budget), Modifier.weight(1f))
            StatChip("Rosa", "${mySquad.size} / ${Market.MAX_SQUAD}", Modifier.weight(1f))
        }
        // Marco 20/12: le schede non vanno più a capo ("Tratt/ative") e non arrivano al bordo del menu laterale
        Row(Modifier.fillMaxWidth().horizontalScroll(androidx.compose.foundation.rememberScrollState()).padding(end = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PcChip(selected = tab == 0, onClick = { tab = 0 }, label = { Text("Acquisti") })
            PcChip(selected = tab == 1, onClick = { tab = 1 }, label = { Text("Vendite") })
            val nuove = mm.offerte.count { it.o.fase == MercatoMondo.Fase.NUOVA }
            PcChip(selected = tab == 3, onClick = { tab = 3 }, label = { Text(if (nuove > 0) "Offerte ($nuove)" else "Offerte") })
            PcChip(selected = tab == 2, onClick = { tab = 2 }, label = { Text("Trattative", maxLines = 1, softWrap = false) })
        }

        if (tab == 3) {
            OfferteRicevute(mm, Modifier.weight(1f), onAccetta, onRifiuta, onChiedi)
        } else if (tab == 2) {
            // Trattative: giocatori per cui il club ha già detto sì; si chiude l'accordo con il giocatore
            val inTrattativa = market.filter { it.id in clubAccepted }
            if (inTrattativa.isEmpty()) {
                Text("Nessuna trattativa aperta. Un club deve prima accettare la tua offerta.", color = AC.TextDim)
            } else {
                MarketTable(inTrattativa, { byId[it.teamId]?.name ?: "" }, { Market.value(it) }, Modifier.weight(1f)) {
                    target = it; tab = 0
                }
            }
        } else if (tab == 0) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(roleFilters) { (code, label) ->
                    PcChip(selected = role == code, onClick = { onRole(code) }, label = { Text(label) })
                }
                item {
                    PcChip(
                        selected = affordable, onClick = { affordable = !affordable },
                        label = { Text("Alla mia portata") }
                    )
                }
                item {
                    PcChip(selected = showFilters, onClick = { showFilters = !showFilters },
                        label = { Text(if (showFilters) "Filtri ▲" else "Filtri ▼") })
                }
            }
            if (showFilters) {
                Column(Modifier.heightIn(max = 150.dp).verticalScroll(rememberScrollState())) {
                    Text("Età ${eta.start.toInt()}–${eta.endInclusive.toInt()} anni", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    RangeSlider(value = eta, onValueChange = { eta = it }, valueRange = 10f..45f, steps = 34)
                    Text("Media ${media.start.toInt()}–${media.endInclusive.toInt()}", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    RangeSlider(value = media, onValueChange = { media = it }, valueRange = 1f..99f, steps = 97)
                    Text("Contratto ${contr.start.toInt()}–${contr.endInclusive.toInt()} anni", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    RangeSlider(value = contr, onValueChange = { contr = it }, valueRange = 0f..5f, steps = 4)
                    Text(if (prezzoMaxM <= 0f) "Prezzo massimo: nessun limite" else "Prezzo massimo ${prezzoMaxM.toInt()} M",
                        color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Slider(value = prezzoMaxM, onValueChange = { prezzoMaxM = it }, valueRange = 0f..100f, steps = 99)
                    Text("Ruolo preciso", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { PcChip(selected = posFiltro.isEmpty(), onClick = { posFiltro = "" }, label = { Text("Tutti") }) }
                        items(TacticalRoles.NAMES.keys.toList()) { k ->
                            PcChip(selected = posFiltro == k, onClick = { posFiltro = if (posFiltro == k) "" else k }, label = { Text(k) })
                        }
                        item { PcChip(selected = onlyFree, onClick = { onlyFree = !onlyFree }, label = { Text("Svincolati") }) }
                    }
                    Text("Caratteristica (almeno ${it.androcalcio.engine.Caratteristica.SOGLIA})", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item { PcChip(selected = caratt.isEmpty(), onClick = { caratt = "" }, label = { Text("Qualsiasi") }) }
                        items(it.androcalcio.engine.Caratteristica.values().toList()) { c ->
                            PcChip(selected = caratt == c.name, onClick = { caratt = if (caratt == c.name) "" else c.name }, label = { Text(c.etichetta) })
                        }
                    }
                }
            }
            val filtro = FiltroMercato(
                eta.start.toInt(), eta.endInclusive.toInt(), media.start.toInt(), media.endInclusive.toInt(),
                contr.start.toInt(), contr.endInclusive.toInt(), posFiltro, (prezzoMaxM * 1_000_000).toLong(), onlyFree, caratt
            )
            val filtrati = market.filter { p -> filtro.accetta(p, Market.value(p), p.teamId == Market.SVINCOLATO_ID) }
            val shown = (if (affordable) filtrati.filter { Market.value(it) <= team.budget } else filtrati)
            MarketTable(shown, { byId[it.teamId]?.name ?: if (it.teamId == Market.SVINCOLATO_ID) "SVINCOLATO" else "" },
                { Market.value(it) }, Modifier.weight(1f)) {
                target = it
            }
        } else {
            Text("Tocca un giocatore per metterlo in vendita: le offerte arrivano da tutto il mondo a mercato aperto (anche per chi non è in vendita).",
                color = AC.TextDim, fontSize = 11.sp)
            MarketTable(mySquad.sortedByDescending { it.id in mm.lista },
                { if (it.id in mm.lista) "IN VENDITA" else team.name }, { mm.lista[it.id] ?: Market.value(it) }, Modifier.weight(1f)) { sellTarget = it }
        }
    }

    target?.let { p ->
        TrattativaDialog(p, team, byId, mySquad, clubAccepted, wageAsk, wageRoom, advice, preContratto, onOffer, onOfferContro) { target = null }
    }

    sellTarget?.let { p ->
        val inLista = mm.lista[p.id]
        var prezzo by remember(p.id) { mutableStateOf(inLista ?: MercatoMondo.prezzoSuggerito(p)) }
        val passo = maxOf(10_000L, Market.value(p) / 20)
        AlertDialog(
            onDismissRequest = { sellTarget = null },
            title = { Text(if (inLista != null) "${p.name} è in vendita" else "Mettere in vendita ${p.name}?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Valore di mercato ${money(Market.value(p))}. Prezzo chiesto:", color = AC.Text, fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PcAction(onClick = { prezzo = (prezzo - passo).coerceAtLeast(passo) }) { Text("−") }
                        Text(money(prezzo), fontWeight = FontWeight.Bold, color = AC.Accent)
                        PcAction(onClick = { prezzo += passo }) { Text("+") }
                    }
                    Text("Più alto è il prezzo, meno offerte arrivano e più basse in proporzione. Le offerte valgono 3 giorni; " +
                        "prima rispondi tu (accetti, chiedi di più o rifiuti), poi il club tratta con il giocatore e infine le visite mediche.",
                        color = AC.TextDim, fontSize = 11.sp)
                }
            },
            confirmButton = { PcAction(onClick = { onVendi(p, prezzo); sellTarget = null }) { Text(if (inLista != null) "Cambia prezzo" else "Metti in vendita") } },
            dismissButton = {
                Row {
                    if (inLista != null) TextButton(onClick = { onTogli(p); sellTarget = null }) { Text("Togli dalla vendita") }
                    TextButton(onClick = { sellTarget = null }) { Text("Chiudi") }
                }
            }
        )
    }

    RisultatoOfferta(result, onOffer, onDismiss)
}

/** Tabella su carta bianca: ruolo, giocatore con squadra, età, media e prezzo. */
@Composable
internal fun MarketTable(
    ps: List<Player>, club: (Player) -> String, price: (Player) -> Long,
    modifier: Modifier = Modifier, onClick: (Player) -> Unit
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
            HeadCell("DEM", AC.Text, Modifier.width(34.dp))
            HeadCell("GIOCATORE", AC.Text, Modifier.weight(1f), TextAlign.Start)
            HeadCell("ETÀ", AC.Text, Modifier.width(30.dp))
            HeadCell("ME", AC.ColOrange, Modifier.width(30.dp))
            HeadCell("PREZZO", AC.Text, Modifier.width(66.dp), TextAlign.End)
        }
        LazyColumn(Modifier.fillMaxWidth()) {
            itemsIndexed(ps, key = { _, p -> p.id }) { _, p ->
                Column(
                    Modifier.fillMaxWidth().padding(vertical = 3.dp, horizontal = 4.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(Color(0xFFF2F5FF), Color(0xFFB9C6E8))))
                        .border(1.dp, Color(0xFF5A6A9A), RoundedCornerShape(10.dp))
                        .clickable { onClick(p) }.padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        it.androcalcio.ui.components.Avatar(p.name, 26.dp, Modifier.padding(end = 6.dp))
                        Text(p.name, Modifier.weight(1f).apriScheda(p), maxLines = 1, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                        it.androcalcio.ui.components.StelleGiocatore(p, 12.sp, Color(0xFFE0A800))
                        Text("${p.overall}", Modifier.width(30.dp), textAlign = TextAlign.End, fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold, color = AC.ColOrange)
                        it.androcalcio.ui.components.MiniCampoRuolo(p, Modifier.padding(start = 6.dp))
                        Text(when (p.role) { "P" -> "POR"; "D" -> "DIF"; "C" -> "CEN"; else -> "ATT" }, Modifier.width(36.dp),
                            textAlign = TextAlign.End, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(club(p).uppercase(), Modifier.weight(1f), maxLines = 1, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, color = AC.ColBlue)
                        Text("${p.age} anni · ", fontSize = 10.sp, color = AC.PaperText)
                        Text(money(price(p)), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColGreen)
                    }
                }
            }
        }
    }
}

/** Passaggi della trattativa: club, giocatore, firma. Quello in corso è evidenziato, quelli fatti barrati. */
@Composable
private fun PassiTrattativa(libero: Boolean, clubOk: Boolean, corrente: Int) {
    val passi = if (libero) listOf("Giocatore", "Firma") else listOf("Club", "Giocatore", "Firma")
    val attuale = if (libero) corrente.coerceAtMost(1) else corrente
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        passi.forEachIndexed { i, nome ->
            val fatto = i < attuale || (!libero && i == 0 && clubOk)
            val ora = i == attuale
            Text(
                (if (fatto) "✓ " else "${i + 1}. ") + nome,
                color = if (ora) AC.Accent else if (fatto) AC.Text else AC.TextDim,
                fontSize = 12.sp, fontWeight = if (ora) FontWeight.ExtraBold else FontWeight.Normal
            )
        }
    }
    Text(
        when {
            libero -> "Svincolato: parli direttamente col giocatore."
            !clubOk -> "Passo 1: prima il club deve accettare il prezzo (risposta il giorno dopo)."
            else -> "Il club ha accettato: ora trattate con il giocatore sull'ingaggio."
        },
        color = AC.TextDim, fontSize = 11.sp
    )
}

/** Riepilogo unico dei costi: prezzo al club, commissione dell'agente, ingaggio del primo anno e budget che resta. */
@Composable
private fun RiepilogoCosti(prezzo: Long, commissione: Long, ingaggio: Long, anni: Int, budget: Long) {
    val primoAnno = prezzo + commissione + ingaggio
    val resta = budget - primoAnno
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("RIEPILOGO", color = AC.NavyText, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
        Text("Prezzo al club: ${money(prezzo)}", color = AC.Text, fontSize = 12.sp)
        Text("Commissione agente: ${money(commissione)}", color = AC.Text, fontSize = 12.sp)
        Text("Ingaggio: ${money(ingaggio)} l'anno per $anni ${if (anni == 1) "anno" else "anni"}", color = AC.Text, fontSize = 12.sp)
        Text("Totale primo anno: ${money(primoAnno)}", color = AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Text(
            if (resta >= 0) "Ti resta in cassa: ${money(resta)}" else "Budget insufficiente: mancano ${money(-resta)}",
            color = if (resta >= 0) AC.Accent else AC.Danger, fontSize = 12.sp, fontWeight = FontWeight.Bold
        )
    }
}

/** Finestra di trattativa per un giocatore (club poi giocatore). Usata da Mercato e dalla scheda squadra. */
@Composable
fun TrattativaDialog(
    p: Player, team: Team, byId: Map<Long, Team>, mySquad: List<Player>,
    clubAccepted: Set<Long>, wageAsk: (Player, Int) -> Long, wageRoom: Long,
    advice: (Player, Int) -> String, preContratto: (Player) -> Boolean,
    onOffer: (Player, Long, Long, Int) -> Unit,
    onOfferContro: ((Player, Long, List<Player>, Int) -> Unit)? = null,
    onClose: () -> Unit
) {
    var amount by remember(p.id) { mutableStateOf(Market.value(p)) }
    var scelti by remember(p.id) { mutableStateOf(listOf<Player>()) }
    var years by remember(p.id) { mutableStateOf(3) }
    var wageOffer by remember(p.id) { mutableStateOf(wageAsk(p, 3)) }
    run {
        val step = maxOf(10_000L, Market.value(p) / 20)
        val pre = preContratto(p)
        val libero = p.teamId == Market.SVINCOLATO_ID || pre
        val clubOk = p.id in clubAccepted
        AlertDialog(
            onDismissRequest = onClose,
            title = { Text(p.name + "  ⓘ", Modifier.apriScheda(p)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PassiTrattativa(libero, clubOk, if (libero || clubOk) 1 else 0)
                    Text("${byId[p.teamId]?.name ?: if (libero) "Svincolato" else ""} · ${p.age} anni · valore ${p.overall}")
                    // Confronto con il tuo titolare nel ruolo
                    val titolare = mySquad.filter { it.role == p.role }.maxByOrNull { it.overall }
                    Text(
                        if (titolare == null) "Non hai nessun ${TacticalRoles.label(p.pos.ifEmpty { p.role })} in rosa."
                        else "Il tuo migliore nel ruolo: ${titolare.name} (${titolare.overall}). " +
                            (if (p.overall > titolare.overall) "Questo giocatore è più forte di ${p.overall - titolare.overall}."
                             else "Questo giocatore non supera il titolare."),
                        color = AC.Text, fontSize = 12.sp
                    )
                    Text("Valore di mercato ${money(Market.value(p))}", color = AC.TextDim)
                    if (pre) Text("Pre-contratto: l'ultimo anno di contratto. Firmi senza pagare il club.",
                        color = AC.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (!libero && !clubOk) {
                        Text("Prezzo al club (risposta il giorno dopo)", color = AC.TextDim, fontSize = 11.sp)
                        Row(verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PcAction(onClick = { amount = (amount - step).coerceAtLeast(step) }) { Text("−") }
                            Text(money(amount), fontWeight = FontWeight.Bold, color = AC.Accent)
                            PcAction(onClick = { amount += step }) { Text("+") }
                        }
                        if (onOfferContro != null) {
                            // Lavoro 5: fino a 2 tuoi giocatori nell'offerta, valgono come soldi per il club
                            Text("Aggiungi giocatori (massimo ${MercatoMondo.MAX_CONTROPARTITE}): il club li conta circa al 90% del valore",
                                color = AC.TextDim, fontSize = 11.sp)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(mySquad.filter { it.injuredRounds == 0 }.sortedByDescending { it.overall }, key = { it.id }) { c ->
                                    val sel = scelti.any { it.id == c.id }
                                    PcChip(selected = sel, onClick = {
                                        scelti = if (sel) scelti.filter { it.id != c.id }
                                            else if (scelti.size < MercatoMondo.MAX_CONTROPARTITE) scelti + c else scelti
                                    }, label = { Text("${c.name} ${c.overall}", fontSize = 11.sp) })
                                }
                            }
                            if (scelti.isNotEmpty()) Text(
                                "Valore per il club: ${money(MercatoMondo.valoreTotale(amount, scelti))} (soldi ${money(amount)} + giocatori ${money(MercatoMondo.valoreTotale(0L, scelti))})",
                                color = AC.Accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Text(if (libero) "Svincolato: trattativa diretta col giocatore."
                             else "Il club ha accettato: ora trattate con il giocatore.",
                            color = AC.Accent, fontSize = 12.sp)
                    }
                    Text("Consiglio del vice: ${advice(p, years)}", color = AC.TextDim, fontSize = 11.sp)
                    RiepilogoCosti(
                        prezzo = if (libero) 0L else amount,
                        commissione = Agenti.commissione(p, wageOffer, years),
                        ingaggio = wageOffer, anni = years, budget = team.budget
                    )
                    val wStep = maxOf(10_000L, wageAsk(p, years) / 20)
                    Text("Ingaggio annuo (richiesta ~${money(wageAsk(p, years))}, margine ${money(wageRoom.coerceAtLeast(0))})",
                        color = AC.TextDim, fontSize = 11.sp)
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PcAction(onClick = { wageOffer = (wageOffer - wStep).coerceAtLeast(wStep) }) { Text("−") }
                        Text(money(wageOffer), fontWeight = FontWeight.Bold, color = AC.Accent)
                        PcAction(onClick = { wageOffer += wStep }) { Text("+") }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PcAction(onClick = { years = (years - 1).coerceAtLeast(1) }) { Text("−") }
                        Text("$years ${if (years == 1) "anno" else "anni"}", fontWeight = FontWeight.Bold, color = AC.Accent)
                        PcAction(onClick = { years = (years + 1).coerceAtMost(5) }) { Text("+") }
                    }
                }
            },
            confirmButton = {
                PcAction(
                    onClick = {
                        if (onOfferContro != null && !libero && !clubOk) onOfferContro(p, amount, scelti, years)
                        else onOffer(p, amount, wageOffer, years)
                        onClose()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AC.Accent, contentColor = AC.Bg)
                ) { Text("Offri") }
            },
            dismissButton = {
                val apri = LocalApriGiocatore.current
                Row { TextButton(onClick = { apri(p) }) { Text("Scheda") }; TextButton(onClick = onClose) { Text("Annulla") } }
            }
        )
        }
}

/** Risposta del club o del giocatore a un'offerta. */
@Composable
fun RisultatoOfferta(result: OfferResult?, onOffer: (Player, Long, Long, Int) -> Unit, onDismiss: () -> Unit) {
    result?.let { r ->
        when (r) {
            is OfferResult.Counter -> AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Controfferta") },
                text = { Text("Il club chiede ${money(r.price)} per ${r.player.name}.") },
                confirmButton = { PcAction(onClick = { onOffer(r.player, r.price, r.wage, r.years) }) { Text("Accetta") } },
                dismissButton = { TextButton(onClick = onDismiss) { Text("Rifiuta") } }
            )
            is OfferResult.WageCounter -> AlertDialog(
                onDismissRequest = onDismiss,
                title = { Text("Il giocatore chiede di più") },
                text = { Text("${r.player.name} accetta per ${money(r.wage)} l'anno (${r.years} anni).") },
                confirmButton = { PcAction(onClick = { onOffer(r.player, r.price, r.wage, r.years) }) { Text("Accetta") } },
                dismissButton = { TextButton(onClick = onDismiss) { Text("Rifiuta") } }
            )
            is OfferResult.Pending -> AlertDialog(
                onDismissRequest = onDismiss, title = { Text("In attesa del club") }, text = { Text(r.msg) },
                confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } }
            )
            is OfferResult.Accepted -> AlertDialog(
                onDismissRequest = onDismiss, title = { Text("Fatto") }, text = { Text(r.msg) },
                confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } }
            )
            is OfferResult.Rejected -> AlertDialog(
                onDismissRequest = onDismiss, title = { Text("Rifiutata") }, text = { Text(r.msg) },
                confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } }
            )
        }
    }
}


/** Lavoro 5: offerte ricevute dai club di tutto il mondo. Prima decidi tu, poi il club tratta con il giocatore. */
@Composable
private fun OfferteRicevute(
    mm: AndrocalcioViewModel.MercatoMondoStato, modifier: Modifier,
    onAccetta: (Long) -> Unit, onRifiuta: (Long) -> Unit, onChiedi: (Long, Long) -> Unit
) {
    var chiedi by remember { mutableStateOf<AndrocalcioViewModel.OffertaVista?>(null) }
    if (mm.offerte.isEmpty()) {
        Text("Nessuna offerta. Arrivano solo a mercato aperto (circa 1-2 a settimana, di più se metti giocatori in vendita).",
            color = AC.TextDim, fontSize = 12.sp)
        return
    }
    LazyColumn(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items(mm.offerte, key = { it.o.id }) { v ->
            val o = v.o
            val aperta = o.fase == MercatoMondo.Fase.NUOVA
            PaperPanel(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("${v.club?.name ?: "Club"} (${v.club?.nazione.orEmpty()}) vuole ${v.giocatore?.name ?: "?"}",
                        color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    Text("Offerta: ${money(o.soldi)}" + if (v.contro.isNotEmpty()) " + " + v.contro.joinToString(" e ") { "${it.name} (${it.overall}, ${it.age} anni)" } else "",
                        color = AC.ColGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    // Marco 20/12: tocca un nome per aprire la scheda del giocatore
                    Row(Modifier.horizontalScroll(androidx.compose.foundation.rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        (listOfNotNull(v.giocatore) + v.contro).forEach { g ->
                            Text("ⓘ ${g.name}", Modifier.apriScheda(g).padding(vertical = 4.dp), color = AC.ColBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (v.contro.isNotEmpty()) Text("Valore totale ${money(MercatoMondo.valoreTotale(o.soldi, v.contro))}", color = AC.PaperText, fontSize = 11.sp)
                    if (!o.inVendita && aperta) Text("Non era in vendita: puoi rifiutare senza conseguenze.", color = AC.ColBlue, fontSize = 11.sp)
                    Text(if (o.fase == MercatoMondo.Fase.CHIUSA) "Chiusa: ${o.nota}" else o.fase.testo +
                        (if (aperta) " · scade il ${java.time.LocalDate.ofEpochDay(o.scade).let { "${it.dayOfMonth}/${it.monthValue}" }}" else ""),
                        color = if (aperta) AC.ColOrange else AC.PaperText, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    if (aperta) Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PcAction(onClick = { onAccetta(o.id) }) { Text("Accetta", fontSize = 12.sp) }
                        if (o.rilanci < 2) PcAction(onClick = { chiedi = v }) { Text("Chiedi di più", fontSize = 12.sp) }
                        TextButton(onClick = { onRifiuta(o.id) }) { Text("Rifiuta") }
                    }
                }
            }
        }
    }
    chiedi?.let { v ->
        val passo = maxOf(10_000L, v.o.soldi / 20)
        var richiesta by remember(v.o.id) { mutableStateOf(MercatoMondo.arrotonda(v.o.soldi * 115 / 100)) }
        AlertDialog(
            onDismissRequest = { chiedi = null },
            title = { Text("Chiedi di più") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Offerta attuale ${money(v.o.soldi)}. Il club risponde domani: accetta, fa un'ultima offerta o si ritira.", fontSize = 12.sp)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        PcAction(onClick = { richiesta = (richiesta - passo).coerceAtLeast(v.o.soldi + passo) }) { Text("−") }
                        Text(money(richiesta), fontWeight = FontWeight.Bold, color = AC.Accent)
                        PcAction(onClick = { richiesta += passo }) { Text("+") }
                    }
                }
            },
            confirmButton = { PcAction(onClick = { onChiedi(v.o.id, richiesta); chiedi = null }) { Text("Chiedi") } },
            dismissButton = { TextButton(onClick = { chiedi = null }) { Text("Annulla") } }
        )
    }
}
