package it.androcalcio.ui

import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Spacer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import it.androcalcio.ui.components.Avatar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.androcalcio.data.ScoutMission
import it.androcalcio.data.Staff
import it.androcalcio.data.Team
import it.androcalcio.engine.Annunci
import it.androcalcio.engine.ArchivioScout
import it.androcalcio.engine.Missioni
import it.androcalcio.engine.Staffing
import it.androcalcio.engine.Stile
import it.androcalcio.ui.components.GlassCard
import it.androcalcio.ui.components.SectionTitle
import it.androcalcio.ui.components.Stelle
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC
import java.util.Locale

private fun punteggio(skill: Int): String = String.format(Locale.ITALY, "%.1f/10", skill / 10.0)

@Composable
fun StaffScreen(
    team: Team?,
    staff: List<Staff>,
    candidates: List<Staff>,
    onHire: (Staff) -> Unit,
    onFire: (Staff) -> Unit,
    onRefresh: () -> Unit,
    missioni: List<ScoutMission>,
    onInvia: (Staff, String) -> Unit,
    allenatore: String? = null,
    annunci: List<Annunci.Annuncio> = emptyList(),
    risposte: List<Staff> = emptyList(),
    onPubblica: (String, String) -> Unit = { _, _ -> },
    onCorsiTutti: () -> Unit = {},
    rinnovoAuto: Boolean = false,
    onRinnovoAuto: (Boolean) -> Unit = {},
    delegati: Set<String> = emptySet(),
    onDelega: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onRitira: (Annunci.Annuncio) -> Unit = {},
    onRinnova: (Staff, Int) -> Unit = { _, _ -> },
    focus: Staffing.Posto? = null,
    onFocusUsato: () -> Unit = {},
    scala: Double = 1.0,
    onCorso: (Staff) -> Unit = {},
    onArchivio: () -> Unit = {},
    onAltri: (String, String) -> Unit = { _, _ -> },
    idee: @androidx.compose.runtime.Composable () -> Unit = {}
) {
    if (team == null) return
    // 08/12: posto di cui si sta guardando la lista dei candidati, subito sotto il suo riquadro
    var espanso by remember { mutableStateOf<String?>(null) }
    var legenda by remember { mutableStateOf(false) }
    if (legenda) LegendaStaffDialog { legenda = false }
    var aperto by remember { mutableStateOf<Staff?>(null) }
    var rinnovo by remember { mutableStateOf<Staff?>(null) }
    focus?.let { f ->
        val gia = annunci.any { it.role == f.role && it.specialita == f.specialita }
        AlertDialog(
            onDismissRequest = onFocusUsato,
            title = { Text("Cerca: ${Staffing.roleName(f.role, f.specialita)}") },
            text = { Text(if (gia) "Hai già un annuncio attivo: le risposte sono nella pagina Annunci."
                else "Pubblica un annuncio (${money(Annunci.COSTO)}): i professionisti interessati rispondono subito. Le risposte cambiano ogni mese.") },
            confirmButton = { if (!gia) PcAction(onClick = { onPubblica(f.role, f.specialita); onFocusUsato() }) { Text("Pubblica annuncio") }
                else TextButton(onClick = onFocusUsato) { Text("Ok") } },
            dismissButton = { if (!gia) TextButton(onClick = onFocusUsato) { Text("Non ora") } }
        )
    }
    rinnovo?.let { s ->
        AlertDialog(
            onDismissRequest = { rinnovo = null },
            title = { Text("Rinnovo di ${s.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Contratto attuale: ${s.contract} ${if (s.contract == 1) "anno" else "anni"}, ${money(s.salary)} l'anno.", color = AC.TextDim)
                    Text("Più anni firmi, meno chiede all'anno:", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                    (1..3).forEach { a ->
                        PcAction(onClick = { onRinnova(s, a); rinnovo = null }, modifier = Modifier.fillMaxWidth()) {
                            Text("$a ${if (a == 1) "anno" else "anni"} · ${money(Annunci.nuovoIngaggio(s, a, scala))}")
                        }
                    }
                }
            },
            confirmButton = {}, dismissButton = { TextButton(onClick = { rinnovo = null }) { Text("Annulla") } }
        )
    }
    var licenzia by remember { mutableStateOf<Staff?>(null) }
    licenzia?.let { s ->
        AlertDialog(
            onDismissRequest = { licenzia = null },
            title = { Text("Licenziare ${s.name}?") },
            text = { Text(Staffing.roleName(s.role, s.specialita) + ". Il posto resterà vacante.") },
            confirmButton = { PcAction(onClick = { onFire(s); licenzia = null }) { Text("Licenzia") } },
            dismissButton = { TextButton(onClick = { licenzia = null }) { Text("Annulla") } }
        )
    }
    aperto?.let { s ->
        DettaglioStaff(
            s, candidato = s.teamId == 0L,
            onHire = { onHire(s); aperto = null },
            onFire = { licenzia = s; aperto = null },
            onRinnova = { rinnovo = s; aperto = null },
            scala = scala, onCorso = { onCorso(s); aperto = null },
            onClose = { aperto = null },
            missione = missioni.firstOrNull { it.staffId == s.id },
            onInvia = { area -> onInvia(s, area); aperto = null }
        )
    }

    val gruppi = listOf(
        "Staff tecnico" to Staffing.POSTI.filter { it.role in listOf(Staffing.ALLENATORE, Staffing.ASSISTENTE, Staffing.GIOVANILI) },
        "Preparatori atletici (6)" to Staffing.POSTI.filter { it.role == Staffing.PREPARATORE },
        "Fisioterapisti (2)" to Staffing.POSTI.filter { it.role == Staffing.FISIOTERAPISTA },
        "Manutenzione" to Staffing.POSTI.filter { it.role == Staffing.TUTTOFARE },
        "Analisi" to Staffing.POSTI.filter { it.role == Staffing.ANALISTA },
        "Psicologia" to Staffing.POSTI.filter { it.role == Staffing.PSICOLOGO },
        "Allenatori dei fondamentali (6)" to Staffing.POSTI_FONDAMENTALI
    )

    // 26/12 (Marco): pagine da sfogliare a sinistra e a destra
    it.androcalcio.ui.components.Pagine(listOf("Tecnici", "Preparatori e medici", "Fondamentali", "Osservatori", "Idee", "Annunci", "Deleghe e corsi"), iniziale = if (focus != null) 5 else 0) { pagina ->
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val osservatori = staff.filter { it.role == Staffing.SCOUT }
        if (pagina == 6) {
        item {
            PcAction(onClick = { legenda = true }, modifier = Modifier.fillMaxWidth()) { Text(LegendaStaff.TITOLO_PULSANTE, fontWeight = FontWeight.Bold) }
        }
        item {
            PcAction(onClick = onCorsiTutti, modifier = Modifier.fillMaxWidth()) {
                Text("🎓 Corso di formazione a tutto lo staff", fontWeight = FontWeight.Bold)
            }
        }
        item {
            PcChip(rinnovoAuto, { onRinnovoAuto(!rinnovoAuto) }, { Text(if (rinnovoAuto) "Rinnovo automatico: ATTIVO (3 anni)" else "Rinnovo automatico: spento") }, Modifier.fillMaxWidth())
        }
        item {
            val tutte = it.androcalcio.engine.Delega.FIGURE.map { f -> f.first }.toSet()
            val on = delegati.containsAll(tutte)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SectionTitle("Delega")
                Text("Chi è delegato fa da solo i suoi compiti e spende finché c'è budget. Il riassunto arriva nella posta.",
                    style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
                PcChip(on, { onDelega(tutte, !on) }, { Text(if (on) "Tutto lo staff: DELEGATO" else "Delega tutto lo staff") }, Modifier.fillMaxWidth())
                it.androcalcio.engine.Delega.FIGURE.forEach { (ruolo, nome, cosa) ->
                    val acceso = ruolo in delegati
                    PcChip(acceso, { onDelega(setOf(ruolo), !acceso) }, { Text("$nome: ${if (acceso) "delegato" else "faccio io"} · $cosa") }, Modifier.fillMaxWidth())
                }
            }
        }
        item {
            Text(
                "Tocca una figura per vedere bonus e malus. Lo stipendio si paga a fine stagione, " +
                    "insieme agli ingaggi. Assumere una figura sostituisce quella in carica dello stesso posto.",
                style = MaterialTheme.typography.bodySmall, color = AC.TextDim
            )
        }
        }
        val quali = when (pagina) { 0 -> listOf(0, 3, 4, 5); 1 -> listOf(1, 2); 2 -> listOf(6); else -> emptyList() }
        quali.map { gruppi[it] }.forEach { (titolo, posti) ->
            item { SectionTitle(titolo) }
            if (posti.firstOrNull()?.role == Staffing.TECNICO) item {
                Text("Ognuno segue un giocatore per stella, che cresce il 50% in più in quel fondamentale. " +
                    "I giocatori si assegnano nella schermata Allenamento.",
                    style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
            }
            items(posti.chunked(2)) { coppia ->
              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    coppia.forEach { posto ->
                        val s = staff.firstOrNull { Staffing.stessoPosto(it, posto) }
                        val tu = posto.role == Staffing.ALLENATORE && allenatore != null
                        RiquadroStaff(
                            Modifier.weight(1f), Staffing.roleName(posto.role, posto.specialita),
                            nome = if (tu) allenatore else s?.name, s = if (tu) null else s, tu = tu,
                            onApri = { if (s != null) aperto = s },
                            onAssumi = {
                                val k = Annunci.Annuncio(posto.role, posto.specialita).chiave
                                if (annunci.none { it.chiave == k }) onPubblica(posto.role, posto.specialita)
                                espanso = if (espanso == k && annunci.any { it.chiave == k }) null else k
                            },
                            onRinnova = { if (s != null) rinnovo = s },
                            onLicenzia = { if (s != null) licenzia = s }
                        )
                    }
                    if (coppia.size == 1) Spacer(Modifier.weight(1f))
                }
                coppia.forEach { posto ->
                    val k = Annunci.Annuncio(posto.role, posto.specialita).chiave
                    val vacante = staff.none { Staffing.stessoPosto(it, posto) } && !(posto.role == Staffing.ALLENATORE && allenatore != null)
                    if (espanso == k && vacante) ListaCandidati(
                        Staffing.roleName(posto.role, posto.specialita),
                        risposte.filter { it.role == posto.role && it.specialita == posto.specialita }
                            .sortedByDescending { it.skill },
                        onApri = { aperto = it }, onAltri = { onAltri(posto.role, posto.specialita) }, onChiudi = { espanso = null }
                    )
                }
              }
            }
        }

        if (pagina == 3) {
        item { SectionTitle("Osservatori (${osservatori.size}/${Staffing.MAX_OSSERVATORI})") }
        item {
            Text(
                "Mandali in un'area del mondo: al rientro portano giocatori svincolati, disponibili nel Mercato.",
                style = MaterialTheme.typography.bodySmall, color = AC.TextDim
            )
        }
        item {
            it.androcalcio.ui.components.PcAction(onClick = onArchivio) { Text("Archivio osservatori") }
        }
        if (osservatori.isEmpty()) item { Text("Nessun osservatore: assumine dai candidati.", color = AC.TextDim) }
        items(osservatori) { s ->
            val m = missioni.firstOrNull { it.staffId == s.id }
            GlassCard(Modifier.fillMaxWidth().clickable { aperto = s }) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(s.name, 44.dp)
                Column(Modifier.padding(start = 12.dp)) {
                    Text("Osservatore · ${s.name}", style = MaterialTheme.typography.titleSmall)
                    Stelle(Staffing.mezzeStelle(s.skill), 14.sp)
                    Text(
                        if (m == null) "Disponibile" else "In missione in ${ArchivioScout.nomeArea(m.area)}: rientro tra ${Missioni.giorniRimasti(m.giornate)} giorni",
                        color = if (m == null) AC.Ok else AC.TextDim, style = MaterialTheme.typography.bodySmall
                    )
                }
                }
            }
        }

        }
        if (pagina == 4) item { idee() }
        if (pagina == 5) {
        item { SectionTitle("Annunci e candidati") }
        item {
            Text("Pubblica un annuncio (${money(Annunci.COSTO)}) per un posto: rispondono i professionisti interessati, " +
                "più numerosi e bravi se il club è forte. Le risposte cambiano ogni mese.",
                style = MaterialTheme.typography.bodySmall, color = AC.TextDim)
        }
        val posti = Staffing.POSTI + Staffing.POSTI_FONDAMENTALI + Staffing.Posto(Staffing.SCOUT)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Pubblica un nuovo annuncio", style = MaterialTheme.typography.titleSmall)
                posti.filter { p -> annunci.none { it.role == p.role && it.specialita == p.specialita } }.chunked(2).forEach { riga ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        riga.forEach { p ->
                            PcAction(onClick = { onPubblica(p.role, p.specialita) }, modifier = Modifier.weight(1f)) {
                                Text(Staffing.roleName(p.role, p.specialita).replace("Preparatore atletico", "Prep.").replace("Fisioterapista", "Fisio"),
                                    style = MaterialTheme.typography.bodySmall, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
        if (annunci.isEmpty()) item { Text("Nessun annuncio attivo.", color = AC.TextDim) }
        annunci.forEach { a ->
            val r = risposte.filter { it.role == a.role && it.specialita == a.specialita }
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📢 ${a.nome}", Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                            TextButton(onClick = { onRitira(a) }) { Text("Ritira") }
                        }
                        if (r.isEmpty()) Text("Nessuna risposta questo mese.", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                        r.forEach { c ->
                            Row(Modifier.fillMaxWidth().clickable { aperto = c }, verticalAlignment = Alignment.CenterVertically) {
                                Avatar(c.name, 36.dp)
                                Column(Modifier.padding(start = 10.dp)) {
                                    Text(c.name, style = MaterialTheme.typography.bodyMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Stelle(Staffing.mezzeStelle(c.skill), 13.sp)
                                        Text(" · ${money(c.salary)} l'anno · ${c.contract} anni",
                                            color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }
    }
    }
}

@Composable
private fun DettaglioStaff(
    s: Staff, candidato: Boolean, onHire: () -> Unit, onFire: () -> Unit, onRinnova: () -> Unit = {}, onClose: () -> Unit,
    scala: Double = 1.0, onCorso: () -> Unit = {},
    missione: ScoutMission?, onInvia: (String) -> Unit
) {
    val (bonus, malus) = Staffing.effetti(s)
    val stile = Stile.values().firstOrNull { it.name == s.stile } ?: Stile.DIFESA
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(Staffing.roleName(s.role, s.specialita)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${s.name} · ")
                    Stelle(Staffing.mezzeStelle(s.skill), 14.sp)
                    Text(" · ${punteggio(s.skill)}")
                }
                Text("${money(s.salary)} l'anno · contratto ${s.contract} anni", color = AC.TextDim)
                if (s.role == Staffing.ALLENATORE) Text(stile.descrizione(), color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                Text("Bonus", style = MaterialTheme.typography.titleSmall)
                if (bonus.isEmpty()) Text("Nessun bonus", color = AC.TextDim)
                bonus.forEach { Text("+ $it", color = AC.Ok) }
                Text("Malus", style = MaterialTheme.typography.titleSmall)
                if (malus.isEmpty()) Text("Nessun malus", color = AC.TextDim)
                malus.forEach { Text("− $it", color = AC.Danger) }
                if (!candidato) {
                    PcAction(onClick = onCorso, modifier = Modifier.fillMaxWidth()) {
                        Text("🎓 Corso di formazione · ${money(Staffing.costoCorso(s.skill, scala))} (+${Staffing.guadagnoCorso(s.skill)} abilità)")
                    }
                }
                if (s.role == Staffing.SCOUT && !candidato) {
                    Text("Missione", style = MaterialTheme.typography.titleSmall)
                    if (missione != null) {
                        Text("In missione in ${ArchivioScout.nomeArea(missione.area)}: rientro tra ${Missioni.giorniRimasti(missione.giornate)} giorni", color = AC.Accent)
                    } else {
                        Text("Scegli un'area del mondo:", color = AC.TextDim, style = MaterialTheme.typography.bodySmall)
                        Missioni.AREE.forEach { area ->
                            PcAction(onClick = { onInvia(area.nome) }, modifier = Modifier.fillMaxWidth()) { Text(area.nome) }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (candidato) PcAction(onClick = onHire) { Text("Ingaggia") }
            else Row { PcAction(onClick = onRinnova) { Text("Rinnova") }; TextButton(onClick = onFire) { Text("Licenzia") } }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Chiudi") } }
    )
}

/** Candidati di un posto, subito sotto il suo riquadro: i più bravi in cima, tocca per i dettagli e per ingaggiare. */
@Composable
private fun ListaCandidati(ruolo: String, lista: List<Staff>, onApri: (Staff) -> Unit, onAltri: () -> Unit, onChiudi: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF0B1A45))
            .border(1.dp, Color(0xFFFFE23D), RoundedCornerShape(12.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text("Candidati: $ruolo (${lista.size})", color = Color(0xFFFFE23D), fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
        if (lista.isEmpty()) Text("Nessuna risposta: premi \"Altri\".", color = Color(0xFFB9C6E8), fontSize = 12.sp)
        lista.forEach { c ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1C3A8A)).clickable { onApri(c) }.padding(6.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Avatar(c.name, 34.dp)
                Column(Modifier.padding(start = 8.dp).weight(1f)) {
                    Text(c.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    Stelle(Staffing.mezzeStelle(c.skill), 12.sp, Color(0xFFFFE23D))
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(money(c.salary), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${c.contract} ${if (c.contract == 1) "anno" else "anni"}", color = Color(0xFFB9C6E8), fontSize = 10.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BottoneStaff("ALTRI ${Annunci.PER_VOLTA} (${money(Annunci.COSTO)})", Color(0xFFFFE23D), Modifier.weight(1f), onAltri)
            BottoneStaff("CHIUDI", Color.White, Modifier.weight(1f), onChiudi)
        }
    }
}

/** Riquadro di un posto dello staff in stile PC Calcio 7: fascia blu col ruolo, avatar, nome, stelle, ingaggio e pulsanti. */
@Composable
private fun RiquadroStaff(
    modifier: Modifier, ruolo: String, nome: String?, s: Staff?, tu: Boolean,
    onApri: () -> Unit, onAssumi: () -> Unit, onRinnova: () -> Unit, onLicenzia: () -> Unit
) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp))
            .background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF1C3A8A), Color(0xFF0B1A45))))
            .border(1.dp, Color(0xFF4F74D9), RoundedCornerShape(12.dp))
            .clickable(enabled = s != null) { onApri() }
    ) {
        Text(ruolo.uppercase(), Modifier.fillMaxWidth().background(Color(0xFF2B57C9)).padding(horizontal = 8.dp, vertical = 4.dp),
            color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
        Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (nome != null) Avatar(nome, 40.dp)
            else Box(Modifier.size(40.dp).background(Color(0x33FFFFFF), CircleShape), contentAlignment = Alignment.Center) {
                Text("?", color = Color.White, fontWeight = FontWeight.Black)
            }
            Column(Modifier.padding(start = 8.dp)) {
                Text(nome ?: "Vacante", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                when {
                    tu -> Text("Tu", color = Color(0xFFFFE23D), fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    s != null -> {
                        Stelle(Staffing.mezzeStelle(s.skill), 12.sp, Color(0xFFFFE23D))
                        Text("Ingaggio ${money(s.salary)}", color = Color(0xFFB9C6E8), fontSize = 10.sp, maxLines = 1)
                        Text(if (s.contract <= 1) "⚠ in scadenza" else "${s.contract} anni",
                            color = if (s.contract <= 1) Color(0xFFFFB74D) else Color(0xFFB9C6E8), fontSize = 10.sp)
                    }
                }
            }
        }
        if (!tu) Row(Modifier.fillMaxWidth().padding(start = 6.dp, end = 6.dp, bottom = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (s == null) BottoneStaff("ASSUMERE", Color(0xFFFFE23D), Modifier.weight(1f), onAssumi)
            else {
                BottoneStaff("RINNOVA", Color.White, Modifier.weight(1f), onRinnova)
                BottoneStaff("LICENZIA", Color(0xFFFF8A80), Modifier.weight(1f), onLicenzia)
            }
        }
    }
}

@Composable
private fun BottoneStaff(testo: String, colore: Color, modifier: Modifier, onClick: () -> Unit) {
    Text(testo, modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF3A63D6)).clickable { onClick() }.padding(vertical = 5.dp),
        color = colore, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
}
