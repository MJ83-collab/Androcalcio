package it.androcalcio.ui

import it.androcalcio.engine.CalendarioGiorni
import it.androcalcio.engine.PreparatoreCapo
import it.androcalcio.engine.Staffing
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import it.androcalcio.AndrocalcioViewModel
import it.androcalcio.engine.Avanzate
import it.androcalcio.engine.GestionalePro
import it.androcalcio.engine.GestionalePro.Carico
import it.androcalcio.engine.GestionalePro.Discorso
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.PcButton
import it.androcalcio.ui.components.PcChip
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Text
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

private enum class Scheda(val nome: String) {
    DATI("Dati"), FFP("Fair play"), CARICHI("Carichi"), GIOVANI("Giovani"), AVVERSARIO("Avversario"),
    CONTRATTI("Contratti"), STAMPA("Stampa"), SOCIAL("Social"), CARRIERA("Carriera"), STADIO("Eventi")
}

@Composable
private fun Riga(sx: String, dx: String, evidenza: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(sx, color = AC.Text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text(dx, color = if (evidenza) AC.Accent else AC.TextDim, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun Nota(t: String) = Text(t, color = AC.TextDim, fontSize = 12.sp)

/** Centro Pro: le funzioni da gestionale moderno, divise in schede. */
@Composable
fun CentroProScreen(vm: AndrocalcioViewModel, apri: (Screen) -> Unit) {
    val rosa by vm.players.collectAsStateWithLifecycle()
    val team by vm.selectedTeam.collectAsStateWithLifecycle()
    val stats by vm.playerStats.collectAsStateWithLifecycle()
    val pro by vm.pro.collectAsStateWithLifecycle()
    val ex by vm.extra.collectAsStateWithLifecycle()
    val stagione by vm.season.collectAsStateWithLifecycle()
    val club by vm.club.collectAsStateWithLifecycle()
    val advice by vm.assistantAdvice.collectAsStateWithLifecycle()
    val pos by vm.posizioneOggi.collectAsStateWithLifecycle()
    var scheda by remember { mutableStateOf(Scheda.DATI) }
    LaunchedEffect(team?.id) { vm.caricaPro(); vm.aggiornaExtra() }
    LaunchedEffect(ex.giornata, pos) { vm.proVerifica(ex.giornata, pos) }

    Column(Modifier.fillMaxSize()) {
        androidx.compose.foundation.lazy.LazyRow(
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(Scheda.values().toList()) { s ->
                PcChip(scheda == s, { scheda = s }, { Text(s.nome, fontSize = 12.sp) })
            }
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when (scheda) {
                Scheda.DATI -> {
                    SectionTitle("Dati avanzati (stime)")
                    Nota("Tiri, gol attesi (xG), passaggi chiave e recuperi, calcolati da parametri e presenze.")
                    val righe = rosa.mapNotNull { p ->
                        val st = stats.firstOrNull { it.playerId == p.id } ?: return@mapNotNull null
                        if (st.presenze == 0) null else Triple(p, st, GestionalePro.avanzati(p, st.presenze, st.gol))
                    }.sortedByDescending { it.third.xg }
                    if (righe.isEmpty()) Nota("Nessun dato: gioca qualche partita.")
                    righe.take(15).forEach { (p, st, a) ->
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(8.dp)) {
                                Riga("${p.name} (${p.role})", "${st.presenze} pres. · ${st.gol} gol", true)
                                Riga("Tiri ${a.tiri} · xG ${"%.1f".format(a.xg)}", "Differenza ${"%+.1f".format(a.differenza(st.gol))}")
                                Riga("Passaggi chiave ${a.passChiave}", "Recuperi ${a.recuperi}")
                            }
                        }
                    }
                    SectionTitle("Mappa dei tiri della squadra")
                    MappaZone(ex.avanzate.zone)
                }
                Scheda.FFP -> {
                    val f = GestionalePro.ffp(rosa, team?.wageBudget ?: 0L)
                    SectionTitle("Fair play finanziario")
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp)) {
                            Riga("Monte ingaggi", money(f.monte))
                            Riga("Tetto ingaggi", money(f.tetto))
                            Riga("Utilizzo del tetto", "${f.percento}%", true)
                            Riga("Stato", f.fascia.nome, true)
                            if (f.multa > 0) Riga("Multa prevista", money(f.multa), true)
                            if (f.daTagliare > 0) Riga("Da tagliare", money(f.daTagliare))
                        }
                    }
                    Nota(when (f.fascia) {
                        GestionalePro.Fascia.VERDE -> "Sei sotto il 90% del tetto. Hai margine per rinforzarti."
                        GestionalePro.Fascia.GIALLA -> "Sei vicino al tetto. Attento ai nuovi acquisti."
                        GestionalePro.Fascia.ROSSA -> "Sei sopra il tetto. Rischi una multa: cedi o taglia i contratti."
                    })
                    SectionTitle("Contratti meno convenienti")
                    GestionalePro.contrattiDaTagliare(rosa).forEach { Riga("${it.name} (${it.overall})", money(it.salary)) }
                }
                Scheda.CARICHI -> {
                    SectionTitle("Carico di allenamento")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Carico.values().forEach { c ->
                            PcChip(pro.carico == c.name, { vm.proCarico(c) }, { Text(c.nome, fontSize = 12.sp) })
                        }
                    }
                    val c = GestionalePro.carico(pro.carico)
                    Nota(when (c) {
                        Carico.LEGGERO -> "Carico leggero: meno rischio di infortunio, i giovani crescono meno."
                        Carico.MEDIO -> "Carico medio: equilibrio tra rischio di infortunio e crescita dei giovani."
                        Carico.INTENSO -> "Carico intenso: i giovani con un piano crescono di più, ma il rischio di infortunio sale."
                    })
                    // Recupero (Marco 10/12): condizione prima → dopo, giorni al 100% e come si recupera
                    val staff = vm.staff.collectAsStateWithLifecycle().value
                    val oggi = vm.giorno.collectAsStateWithLifecycle().value
                    val capo = if (!ex.prepAuto) null else staff.firstOrNull {
                        it.teamId == team?.id && it.role == Staffing.PREPARATORE && it.specialita == Staffing.GENERALE }
                    val partita = oggi?.prossima?.takeIf { !oggi.giornoPartita }
                    SectionTitle("Rischio e recupero")
                    Nota("La freccia mostra la condizione di oggi e quella di domani. Dopo una partita chi gioca perde condizione, chi resta fuori recupera.")
                    if (partita == null) Nota("Oggi nessun allenamento: giorno di partita o nessuna partita in calendario.")
                    rosa.sortedByDescending { GestionalePro.rischio(it, c) }.forEach { p ->
                        val r = GestionalePro.rischio(p, c)
                        Riga(p.name, "Rischio $r%", r >= 40)
                        BarraPercento(r / 100f, if (r >= 40) Color(0xFFD32F2F) else if (r >= 25) Color(0xFFE08A12) else Color(0xFF2F8F4E))
                        if (p.injuredRounds > 0) Nota("🩹 In infermeria: ancora ${p.injuredRounds} giorni, lo seguono i fisioterapisti.")
                        else {
                            if (oggi == null || partita == null) Nota("Condizione ${p.condition}%")
                            else {
                                val att = if (capo != null) PreparatoreCapo.attivitaGiocatore(p, oggi.oggi, partita, capo.skill)
                                    else CalendarioGiorni.automatica(oggi.oggi, partita)
                                val dopo = CalendarioGiorni.applica(p, att).condition
                                Text("${att.icona} Condizione ${p.condition}% → $dopo% · ${att.label}",
                                    color = if (dopo > p.condition) AC.Ok else AC.Text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Nota(if (capo != null) PreparatoreCapo.motivo(p, oggi.oggi, partita, capo.skill)
                                    else "Programma automatico: il preparatore capo non è attivo.")
                            }
                            val giorni = CalendarioGiorni.giorniAlPieno(p)
                            Nota(if (giorni == 0) "Già al massimo." else "Al 100% con solo riposo: $giorni giorni.")
                        }
                    }
                }
                Scheda.GIOVANI -> {
                    SectionTitle("Piani dei giovani")
                    Nota("Dopo ogni partita il giovane può migliorare di un punto. Il piano aiuta, il mentore accelera del 25%.")
                    val g = GestionalePro.giovani(rosa)
                    if (g.isEmpty()) Nota("Nessun giovane con margine di crescita in prima squadra.")
                    g.forEach { p ->
                        val m = GestionalePro.mentore(p, rosa)
                        val piano = GestionalePro.piano(pro.piani[p.id])
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Riga("${p.name} (${p.role}, ${p.age} anni)", "Abilità ${p.overall}", true)
                                Riga("Mentore", m?.name ?: "Nessun veterano disponibile")
                                Riga("Crescita per partita", "${GestionalePro.percento(GestionalePro.probCrescita(p, piano != null, m != null, GestionalePro.carico(pro.carico)) * it.androcalcio.engine.BonusObiettivi.fattoreCrescita(p.id))}%")
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    GestionalePro.Piano.values().forEach { pi ->
                                        PcChip(piano == pi, { vm.proPiano(p.id, if (piano == pi) null else pi) }, { Text(pi.nome, fontSize = 11.sp) })
                                    }
                                }
                                if (piano != null) Nota(piano.nota)
                            }
                        }
                    }
                }
                Scheda.AVVERSARIO -> {
                    SectionTitle("Punti deboli dell'avversario")
                    val a = advice
                    if (a == null || a.opponent == null) Nota("Nessuna prossima partita di campionato.")
                    else {
                        Text(a.opponent, color = AC.Accent, fontSize = 15.sp)
                        if (a.opponentXI.isEmpty()) Nota("Serve un allenatore in seconda per prevedere l'undici.")
                        else {
                            val d = GestionalePro.puntiDeboli(a.opponentXI)
                            if (d.isEmpty()) Nota("Nessun punto debole evidente.")
                            d.forEach { Text("• $it", color = AC.Text, fontSize = 13.sp) }
                            Nota(GestionalePro.consiglioVice(d))
                        }
                    }
                }
                Scheda.CONTRATTI -> {
                    SectionTitle("Clausola di recompra")
                    Nota("Se è attiva, ogni giocatore ceduto potrà tornare da te pagando il prezzo di vendita più il 25%.")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PcChip(pro.recompraOn, { vm.proRecompraOn(true) }, { Text("Attiva", fontSize = 12.sp) })
                        PcChip(!pro.recompraOn, { vm.proRecompraOn(false) }, { Text("Spenta", fontSize = 12.sp) })
                    }
                    SectionTitle("Giocatori riscattabili")
                    if (pro.recompra.isEmpty()) Nota("Nessuna clausola in corso.")
                    pro.recompra.forEach { r ->
                        GlassCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) { Text(r.nome, color = AC.Text); Nota("Ora al ${r.club}") }
                                PcButton("Riscatta ${money(r.prezzo)}", { vm.proRiacquista(r.playerId) }, compatto = true)
                            }
                        }
                    }
                    Nota("La rivendita (percentuale sulla rivendita) e i bonus di rendimento restano nel Mercato.")
                }
                Scheda.STAMPA -> {
                    SectionTitle("Promesse alla stampa")
                    Nota("Puoi avere due promesse aperte. Mantenerle dà fiducia, tradirle la toglie.")
                    GestionalePro.PROMESSE_POSSIBILI.forEach { (testo, posMax, giornate) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(testo, color = AC.Text, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            PcButton("Prometti", { vm.proPromessa(testo, posMax, giornate, ex.giornata) }, compatto = true)
                        }
                    }
                    SectionTitle("Le tue promesse")
                    if (pro.promesse.isEmpty()) Nota("Nessuna promessa fatta.")
                    pro.promesse.reversed().forEach { p ->
                        Riga(p.testo, when (p.stato) { 1 -> "Mantenuta"; 2 -> "Tradita"; else -> "Entro ${it.androcalcio.engine.DateGiornate.giorno(it.androcalcio.engine.DateGiornate.anno(stagione), p.scadenza)}" }, p.aperta)
                    }
                }
                Scheda.SOCIAL -> {
                    val um = GestionalePro.umore(club.tifosi, club.clima, club.fiducia)
                    SectionTitle("Social del club")
                    Riga("Umore dei tifosi", "$um/100", true)
                    BarraPercento(um / 100f, if (um >= 60) Color(0xFF2F8F4E) else if (um >= 35) Color(0xFFE08A12) else Color(0xFFD32F2F))
                    (GestionalePro.reazioni(um) + ex.social.take(4)).forEach {
                        GlassCard(Modifier.fillMaxWidth()) { Text(it, color = AC.Text, fontSize = 13.sp, modifier = Modifier.padding(8.dp)) }
                    }
                }
                Scheda.CARRIERA -> {
                    SectionTitle("La tua carriera di allenatore")
                    val c = ex.carriera
                    val titoli = c.getOrElse(1) { 0 }; val coppe = c.getOrElse(2) { 0 }
                    Riga("Stagioni", "${c.getOrElse(0) { 0 }}"); Riga("Titoli", "$titoli"); Riga("Coppe", "$coppe")
                    Riga("Reputazione", "${club.reputazione}", true)
                    SectionTitle("Offerte di altri club")
                    if (club.offerte.isEmpty()) Nota("Nessuna offerta ricevuta.") else Nota("Hai ${club.offerte.size} offerta/e in Dirigenza.")
                    PcButton("Apri Dirigenza", { apri(Screen.DIRIGENZA) }, compatto = true)
                    SectionTitle("Interesse delle nazionali")
                    val n = GestionalePro.interesseNazionali(club.reputazione, titoli, coppe)
                    if (n.isEmpty()) Nota("Nessuna nazionale si è fatta avanti. Vinci di più per farti notare.")
                    n.forEach { Riga(it.nazione, it.motivo) }
                    PcButton("Apri Nazionali", { apri(Screen.NAZIONALI) }, compatto = true)
                }
                Scheda.STADIO -> {
                    SectionTitle("Eventi allo stadio")
                    Nota("Ogni evento si può fare una volta a stagione. Servono fondi e uno stadio abbastanza grande.")
                    val cap = team?.stadiumCapacity ?: 0
                    GestionalePro.Evento.values().forEach { e ->
                        val fatto = e.name in pro.eventi
                        val utile = GestionalePro.utileEvento(e, cap, club.reputazione)
                        GlassCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(e.nome, color = AC.Text)
                                    Nota("Costo ${money(e.costo)} · utile stimato ${money(utile)}" +
                                        if (!GestionalePro.disponibile(e, cap)) " · stadio troppo piccolo" else "")
                                }
                                PcButton(if (fatto) "Fatto" else "Organizza", { vm.proEvento(e) }, compatto = true,
                                    enabled = !fatto && GestionalePro.disponibile(e, cap))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarraPercento(v: Float, colore: Color) {
    Canvas(Modifier.fillMaxWidth().height(6.dp)) {
        drawRect(Color.White.copy(alpha = 0.12f), Offset.Zero, size)
        drawRect(colore, Offset.Zero, Size(size.width * v.coerceIn(0f, 1f), size.height))
    }
}

/** Mappa 6 x 3 dei tiri: più scuro = più tiri da quella zona. */
@Composable
private fun MappaZone(zone: List<Int>) {
    val massimo = (zone.maxOrNull() ?: 1).coerceAtLeast(1)
    Canvas(Modifier.fillMaxWidth().height(110.dp)) {
        drawRect(Color(0xFF2E7D32), Offset.Zero, size)
        val cw = size.width / Avanzate.COLONNE; val ch = size.height / Avanzate.RIGHE
        for (r in 0 until Avanzate.RIGHE) for (c in 0 until Avanzate.COLONNE) {
            val v = zone.getOrElse(r * Avanzate.COLONNE + c) { 0 } / massimo.toFloat()
            drawRect(Color(0xFFE53935).copy(alpha = v * 0.8f), Offset(c * cw, r * ch), Size(cw, ch))
        }
        drawRect(Color.White.copy(alpha = 0.7f), Offset.Zero, size, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
    }
}

/** Mappa di calore della squadra in partita (griglia 8 x 5), si aggiorna a ogni minuto. */
@Composable
fun MappaCaloreSquadra(calori: List<IntArray>, casa: Boolean) {
    val somma = IntArray(40)
    calori.forEach { c -> for (i in 0 until 40) somma[i] += c.getOrElse(i) { 0 } }
    val massimo = (somma.maxOrNull() ?: 1).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("MAPPA DI CALORE · ${if (casa) "attacchi verso destra" else "attacchi verso sinistra"}", color = AC.NavyText, fontSize = 11.sp)
        Canvas(Modifier.fillMaxWidth().height(100.dp)) {
            drawRect(Color(0xFF2E7D32), Offset.Zero, size)
            val cw = size.width / 8; val ch = size.height / 5
            for (r in 0 until 5) for (c in 0 until 8) {
                val v = somma[r * 8 + c] / massimo.toFloat()
                drawRect(Color(0xFFFFEB3B).copy(alpha = v * 0.85f), Offset(c * cw, r * ch), Size(cw, ch))
            }
            drawLine(Color.White.copy(alpha = 0.7f), Offset(size.width / 2, 0f), Offset(size.width / 2, size.height), 2f)
            drawRect(Color.White.copy(alpha = 0.7f), Offset.Zero, size, style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
        }
    }
}

/** Finestra del discorso all'intervallo. */
@Composable
fun DiscorsoIntervalloDialog(golFatti: Int, golSubiti: Int, scelto: (Discorso) -> Unit) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = {},
        title = { Text("INTERVALLO · $golFatti-$golSubiti", fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(when {
                    golFatti < golSubiti -> "Stai perdendo. Cosa dici alla squadra?"
                    golFatti > golSubiti -> "Stai vincendo. Cosa dici alla squadra?"
                    else -> "È in parità. Cosa dici alla squadra?"
                }, color = AC.Text, fontSize = 13.sp)
                Discorso.values().forEach { d ->
                    PcButton("${d.nome} · ${d.nota}", { scelto(d) }, Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {}
    )
}
