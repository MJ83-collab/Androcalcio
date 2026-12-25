package it.androcalcio.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ButtonDefaults
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import it.androcalcio.data.Player
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.engine.EventType
import it.androcalcio.engine.MatchReport
import it.androcalcio.ui.components.PaperPanel
import it.androcalcio.ui.components.PaperRow
import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.theme.AC

private val Verde = Color(0xFF2E7D32)
private val Rosso = Color(0xFFC62828)

/**
 * Schermata dopo il fischio finale: risultato, statistiche, pagelle di ogni giocatore (la tua squadra con
 * gol, minuti, morale, infortuni e crescita; l'avversario con voti, gol e minuti). Solo da qui si passa avanti.
 */
@Composable
fun FinePartitaScreen(info: AndrocalcioViewModel.LiveInfo, vm: AndrocalcioViewModel, onProssima: () -> Unit) {
    val m = info.m
    val rep = remember(info.m) { m.report() }
    val mia = if (info.userHome) m.home else m.away
    val altra = if (info.userHome) m.away else m.home
    val pronta = info.saved
    info.rigori?.let { RigoriDialog(it, m.home.shortName, m.away.shortName, info.tick, { l -> vm.scegliRigore(l) }, { vm.chiudiRigori() }) }

    Column(Modifier.fillMaxSize().fondoApp(Brush.verticalGradient(listOf(AC.Night, AC.NightHi)))) {
        LazyColumn(
            Modifier.weight(1f), contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { EsitoPanel(rep, info.userHome, m.tiriCasa, m.tiriOspiti, m.possessoCasa, vm, pronta) }
            item { Scoreboard(m.home, m.away, m.hg, m.ag, "Finale") }
            item { Titolo("Resoconto") }
            item { ResocontoPanel(rep, info.userHome, m.tiriCasa, m.tiriOspiti, m.possessoCasa,
                if (info.userHome) m.extraH else m.extraA, info.esito, pronta) }
            item { StatPanel(m.tiriCasa, m.tiriOspiti, m.possessoCasa, m.extraH, m.extraA) }
            item { Titolo("Analisi e statistiche") }
            item { AnalisiPartita(rep, info.userHome) }
            item { Titolo("Chi ha seguito la tattica") }
            item { TatticaSeguita(m, info.userHome) }
            item { Titolo("Le tue pagelle · ${mia.shortName}") }
            item { Tabella(rep, info.userHome, m::minutiGiocati, { id -> m.calore[id] }, info.esito, mie = true, pronta = pronta) }
            item { Titolo("Avversario · ${altra.shortName}") }
            item { Tabella(rep, !info.userHome, m::minutiGiocati, { id -> m.calore[id] }, info.esito, mie = false, pronta = pronta) }
            item { Titolo("Top 11 della partita") }
            item { Top11(rep) }
            item { Titolo("Cronaca") }
            item { CronacaPanel(rep.events.reversed()) }
        }
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PcAction(
                onClick = { vm.closeLive(); onProssima() }, modifier = Modifier.fillMaxWidth(), enabled = pronta,
                colors = ButtonDefaults.buttonColors(containerColor = AC.Accent, contentColor = AC.Bg)
            ) { Text(if (pronta) "Prossima partita" else "Salvataggio in corso...") }
            TextButton(onClick = { vm.closeLive() }, enabled = pronta, modifier = Modifier.fillMaxWidth()) {
                Text("Torna al calendario")
            }
        }
    }
}

/** Quanto ognuno ha seguito la tattica (25/12): bravura, intesa, posto giusto e, se l'hai vista dal vivo, le giocate fatte come chiesto. */
@Composable
private fun TatticaSeguita(m: it.androcalcio.engine.LiveMatch, casa: Boolean) {
    val righe = remember(m) { m.tatticaSeguita(casa) }
    PaperPanel(Modifier.fillMaxWidth()) {
        righe.forEachIndexed { i, (p, v) ->
            PaperRow(i) {
                Column(Modifier.weight(1f)) {
                    Text(p.name, color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    m.giocate[p.id]?.takeIf { it[1] >= 4 }?.let { Text("Giocate come chieste: ${it[0]} su ${it[1]}", color = AC.PaperText.copy(alpha = 0.7f), fontSize = 11.sp) }
                }
                Text(if (v >= 65) "Ha seguito" else if (v >= 45) "A tratti" else "Di testa sua", color = if (v >= 65) Verde else if (v >= 45) AC.ColBlue else Rosso, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("$v%", Modifier.width(44.dp), textAlign = TextAlign.End, color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Pro, contro e crescita della tua squadra, come il resoconto di Football Manager. */
@Composable
private fun ResocontoPanel(rep: MatchReport, userHome: Boolean, tiriCasa: Int, tiriOspiti: Int, possessoCasa: Int,
                           extra: it.androcalcio.engine.StatExtra, esito: Map<Long, AndrocalcioViewModel.EsitoGiocatore>, pronta: Boolean) {
    val ids = if (userHome) rep.homePlayed else rep.awayPlayed
    val miei = rep.playedPlayers.filter { it.id in ids }
    val voti = miei.map { it.name to (rep.playerRatings[it.id] ?: 6.0) }
    val r = it.androcalcio.engine.Resoconto.di(it.androcalcio.engine.Resoconto.Numeri(
        gf = if (userHome) rep.homeGoals else rep.awayGoals, gs = if (userHome) rep.awayGoals else rep.homeGoals,
        tiri = if (userHome) tiriCasa else tiriOspiti, tiriSubiti = if (userHome) tiriOspiti else tiriCasa,
        possesso = if (userHome) possessoCasa else 100 - possessoCasa,
        precisione = extra.precisione, duelli = extra.duelli, duelliVinti = extra.duelliVinti,
        migliore = voti.maxByOrNull { it.second }, peggiore = voti.minByOrNull { it.second },
        cartellini = rep.events.count { e -> e.type == EventType.YELLOW && e.playerId in ids },
        espulsi = rep.espulsi.count { it in ids }, infortunati = rep.infortunati.count { it in ids }))
    PaperPanel(Modifier.fillMaxWidth()) {
        var i = 0
        @Composable fun riga(testo: String, colore: Color) {
            PaperRow(i++) { Text(testo, Modifier.weight(1f), color = colore, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
        riga("PRO", Verde)
        if (r.pro.isEmpty()) riga("Niente da segnalare.", AC.PaperText)
        r.pro.forEach { riga("✔ $it", AC.PaperText) }
        riga("CONTRO", Rosso)
        if (r.contro.isEmpty()) riga("Niente da segnalare.", AC.PaperText)
        r.contro.forEach { riga("✘ $it", AC.PaperText) }
        // 21/12: centro post-partita come in FM: xG stimati e la citazione della stampa
        fun xgDi(casa: Boolean, tiri: Int) = it.androcalcio.engine.ProfiloAllenatore.xg(
            rep.events.count { e -> e.type == EventType.GOAL && e.home == casa }, rep.events.count { e -> e.type == EventType.SAVE && e.home == casa },
            rep.events.count { e -> e.type == EventType.MISS && e.home == casa }, tiri)
        val xgMio = xgDi(userHome, if (userHome) tiriCasa else tiriOspiti)
        val xgLoro = xgDi(!userHome, if (userHome) tiriOspiti else tiriCasa)
        riga("xG (stima)", AC.ColBlue)
        riga("Noi %.2f · Loro %.2f".format(xgMio, xgLoro) + when {
            xgMio > xgLoro + 0.5 -> " — abbiamo creato di più"
            xgLoro > xgMio + 0.5 -> " — hanno creato di più"
            else -> " — partita equilibrata" }, AC.PaperText)
        riga("STAMPA", AC.ColBlue)
        val gfS = if (userHome) rep.homeGoals else rep.awayGoals; val gsS = if (userHome) rep.awayGoals else rep.homeGoals
        riga(it.androcalcio.engine.ProfiloAllenatore.citazione(gfS, gsS, (if (userHome) rep.home else rep.away).name,
            rep.events.size * 31 + gfS * 7 + gsS), AC.PaperText)
        riga("CRESCITA", AC.ColBlue)
        val cresciuti = miei.mapNotNull { p -> esito[p.id]?.miglioramenti?.takeIf { it.isNotEmpty() }?.let { p.name to it } }
        if (!pronta) riga("Salvataggio in corso...", AC.PaperText)
        else if (cresciuti.isEmpty()) riga("Nessun miglioramento in questa partita.", AC.PaperText)
        else cresciuti.forEach { (nome, m) -> riga("$nome: ${m.joinToString(" · ")}", AC.PaperText) }
    }
}

/** Le undici pagelle più alte della partita, tra le due squadre: squadra e voto. */
@Composable
private fun Top11(rep: MatchReport) {
    val top = rep.playedPlayers.sortedByDescending { rep.playerRatings[it.id] ?: 6.0 }.take(11)
    PaperPanel(Modifier.fillMaxWidth()) {
        top.forEachIndexed { i, p ->
            val casa = p.id in rep.homePlayed
            PaperRow(i) {
                Text("${i + 1}. ${p.name}", Modifier.weight(1f), color = AC.PaperText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text((if (casa) rep.home.shortName else rep.away.shortName), color = AC.PaperLine, fontSize = 11.sp)
                Text("%.1f".format(rep.playerRatings[p.id] ?: 6.0), Modifier.width(44.dp), textAlign = TextAlign.End,
                    color = AC.ColBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
private fun Titolo(testo: String) {
    Text(testo.uppercase(), color = AC.Neon, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
}

/** Pagelle di una squadra: chi è sceso in campo, dal voto più alto; sotto il nome le statistiche personali. */
@Composable
private fun Tabella(
    rep: MatchReport, casa: Boolean, minuti: (Long) -> Int, calore: (Long) -> IntArray?,
    esito: Map<Long, AndrocalcioViewModel.EsitoGiocatore>, mie: Boolean, pronta: Boolean
) {
    val giocati = if (casa) rep.homePlayed else rep.awayPlayed
    val ps = rep.playedPlayers.filter { it.id in giocati }.sortedByDescending { rep.playerRatings[it.id] ?: 6.0 }
    var scelto by remember { mutableStateOf<Player?>(null) }
    scelto?.let { p -> MappaCalore(p.name, calore(p.id), casa) { scelto = null } }
    PaperPanel(Modifier.fillMaxWidth()) {
        ps.forEachIndexed { i, p ->
            val voto = rep.playerRatings[p.id] ?: 6.0
            val gol = rep.events.count { it.type == EventType.GOAL && it.playerId == p.id }
            val amm = rep.events.any { it.type == EventType.YELLOW && it.playerId == p.id }
            val ass = rep.events.count { it.type == EventType.GOAL && it.assistId == p.id }
            val esp = p.id in rep.espulsi
            val inf = p.id in rep.infortunati
            val e = if (mie) esito[p.id] else null
            PaperRow(i) {
                Column(Modifier.weight(1f).clickable { scelto = p }) {
                    Text("${p.pos.ifEmpty { p.role }}  ${p.name}  🔥", color = AC.PaperText, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text(dettagli(gol, ass, amm, esp, inf, minuti(p.id), e, mie && pronta), color = AC.PaperText.copy(alpha = 0.7f), fontSize = 11.sp)
                    e?.miglioramenti?.takeIf { it.isNotEmpty() }?.let {
                        Text("Crescita: " + it.joinToString(" · "), color = Verde, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    "%.1f".format(voto), Modifier.width(44.dp), textAlign = TextAlign.End, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                    color = if (voto >= 7.0) Verde else if (voto < 5.5) Rosso else AC.ColBlue
                )
            }
        }
    }
}

private fun dettagli(gol: Int, assist: Int, ammonito: Boolean, espulso: Boolean, infortunato: Boolean, minuti: Int,
                     e: AndrocalcioViewModel.EsitoGiocatore?, conEsito: Boolean): String {
    val v = mutableListOf("$minuti'")
    if (gol > 0) v += if (gol == 1) "1 gol" else "$gol gol"
    if (assist > 0) v += if (assist == 1) "1 assist" else "$assist assist"
    if (ammonito) v += "ammonito"
    if (espulso) v += "ESPULSO"
    if (infortunato) v += "uscito per infortunio"
    if (e != null && conEsito) {
        if (e.moraleDelta != 0) v += "morale ${if (e.moraleDelta > 0) "+" else ""}${e.moraleDelta}"
        if (e.infortunioTurni > 0) v += "INFORTUNIO ${e.infortunioTurni} giorni"
        v += "condizione ${e.condizione}%"
    }
    return v.joinToString(" · ")
}

/**
 * Lavoro 9b: in alto VITTORIA / PAREGGIO / SCONFITTA con il titolo del giornale, il migliore in campo,
 * il giudizio dei tifosi, il consiglio del vice e il pulsante della conferenza stampa (una volta per partita).
 */
@Composable
private fun EsitoPanel(rep: MatchReport, userHome: Boolean, tiriCasa: Int, tiriOspiti: Int, possessoCasa: Int, vm: AndrocalcioViewModel, pronta: Boolean) {
    val mia = if (userHome) rep.home else rep.away
    val altra = if (userHome) rep.away else rep.home
    val gf = if (userHome) rep.homeGoals else rep.awayGoals
    val gs = if (userHome) rep.awayGoals else rep.homeGoals
    val derby = remember(mia.name, altra.name) { it.androcalcio.engine.Rivalita.isDerby(mia.name, altra.name) }
    val umore = vm.extra.collectAsState().value.ultras
    val esito = it.androcalcio.engine.FinePartita.esito(gf, gs)
    val miei = if (userHome) rep.homePlayed else rep.awayPlayed
    val mvp = rep.playedPlayers.maxByOrNull { rep.playerRatings[it.id] ?: 6.0 }
    val mioMigliore = rep.playedPlayers.filter { it.id in miei }.maxByOrNull { rep.playerRatings[it.id] ?: 6.0 }
    val reparto = it.androcalcio.engine.FinePartita.repartoPeggiore(
        rep.playedPlayers.filter { it.id in miei }.map { it.role to (rep.playerRatings[it.id] ?: 6.0) })
    val tiriF = if (userHome) tiriCasa else tiriOspiti
    val tiriS = if (userHome) tiriOspiti else tiriCasa
    val poss = if (userHome) possessoCasa else 100 - possessoCasa
    val colore = when (esito) {
        it.androcalcio.engine.FinePartita.Esito.VITTORIA -> Verde
        it.androcalcio.engine.FinePartita.Esito.PAREGGIO -> AC.ColBlue
        else -> Rosso
    }
    var conferenza by remember { mutableStateOf(false) }
    var fatta by remember(rep) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(Color(0xEE0B1530)).padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(esito.scritta, Modifier.fillMaxWidth().background(colore).padding(vertical = 6.dp), color = Color.White,
            fontSize = 30.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center, letterSpacing = 4.sp)
        Text(it.androcalcio.engine.Giornale.titolo(mia.name, altra.name, gf, gs, derby), color = Color.White,
            fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        mvp?.let { p ->
            val squadra = if (p.id in rep.homePlayed) rep.home.shortName else rep.away.shortName
            Text("⭐ Migliore in campo: ${p.name} ($squadra) · ${"%.1f".format(rep.playerRatings[p.id] ?: 6.0)}",
                color = Color(0xFFFFD54F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text("📣 Tifosi: " + it.androcalcio.engine.FinePartita.giudizioTifosi(gf, gs, derby, umore), color = Color.White, fontSize = 12.sp)
        Text("💬 Il vice: " + it.androcalcio.engine.FinePartita.consiglio(gf, gs, tiriF, tiriS, poss, reparto), color = Color.White, fontSize = 12.sp)
        PcAction(onClick = { conferenza = true }, modifier = Modifier.fillMaxWidth(), enabled = !fatta && pronta,   // dopo il salvataggio, così la frase resta nel giornale
            colors = ButtonDefaults.buttonColors(containerColor = AC.Accent, contentColor = AC.Bg)) {
            Text(if (fatta) "Conferenza stampa fatta" else "🎤 Conferenza stampa")
        }
    }
    if (conferenza) ConferenzaDialog(
        it.androcalcio.engine.FinePartita.domande(mia.name, altra.name, gf, gs, derby, mioMigliore?.name),
        onFine = { scelte -> conferenza = false; fatta = true; vm.applicaConferenza(scelte) },
        onSalta = { conferenza = false })
}

/** Lavoro 9c: una domanda alla volta, tre risposte; alla fine si applica l'effetto. */
@Composable
private fun ConferenzaDialog(
    domande: List<it.androcalcio.engine.FinePartita.Domanda>,
    onFine: (List<it.androcalcio.engine.FinePartita.Risposta>) -> Unit, onSalta: () -> Unit
) {
    var i by remember { mutableStateOf(0) }
    val scelte = remember { mutableListOf<it.androcalcio.engine.FinePartita.Risposta>() }
    val d = domande[i]
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onSalta,
        title = { Text("🎤 ${d.giornalista} · domanda ${i + 1} di ${domande.size}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(d.testo, fontWeight = FontWeight.Bold)
                d.risposte.forEach { r ->
                    PcAction(onClick = {
                        scelte += r
                        if (i + 1 < domande.size) i++ else onFine(scelte.toList())
                    }, modifier = Modifier.fillMaxWidth()) { Text(r.testo, textAlign = TextAlign.Center) }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onSalta) { Text("Salta") } }
    )
}
