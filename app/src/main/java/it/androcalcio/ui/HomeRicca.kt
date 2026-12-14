package it.androcalcio.ui

import it.androcalcio.engine.Infortuni
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import it.androcalcio.ui.components.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import it.androcalcio.data.MatchResult
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.engine.Cup
import it.androcalcio.engine.standings

/** Esito di una partita per la squadra [id]: 'V', 'N' o 'P'. */
internal fun esitoPer(m: MatchResult, id: Long): Char {
    val (f, s) = if (m.homeTeamId == id) m.homeGoals to m.awayGoals else m.awayGoals to m.homeGoals
    return if (f > s) 'V' else if (f == s) 'N' else 'P'
}

/** Partite di campionato giocate dalla squadra, dalla più vecchia alla più recente. */
internal fun giocateDi(matches: List<MatchResult>, id: Long): List<MatchResult> =
    matches.filter { it.played && !Cup.isCup(it.round) && (it.homeTeamId == id || it.awayTeamId == id) }.sortedBy { it.round }

/**
 * Parte più ricca della Home (lavoro 9, passo 3): forma delle ultime 5, ultimi risultati, classifica corta
 * (5 righe intorno alla tua) e centro medico. Solo lettura: nessun dato nuovo.
 */
@Composable
fun HomeRicca(team: Team, teams: List<Team>, matches: List<MatchResult>, players: List<Player>, go: (Screen) -> Unit) {
    val giocate = remember(matches, team.id) { giocateDi(matches, team.id) }
    val nomi = remember(teams) { teams.associate { it.id to it.shortName.ifBlank { it.name } } }
    val righe = remember(teams, matches, team.id) {
        standings(teams.filter { it.nazione == team.nazione && it.campionato == team.campionato }, matches.filter { !Cup.isCup(it.round) })
    }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Riquadro("FORMA E RISULTATI", Modifier.clickable { go(Screen.GIORNALE) }) {
            if (giocate.isEmpty()) Testo("Nessuna partita giocata.")
            else {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ultime 5", color = Color(0xFFB8C7F0), fontSize = 10.sp)
                    giocate.takeLast(5).forEach { m ->
                        val e = esitoPer(m, team.id)
                        val c = when (e) { 'V' -> Color(0xFF2F9E4F); 'N' -> Color(0xFFC9A227); else -> Color(0xFFC0392B) }
                        Box(Modifier.size(22.dp).clip(CircleShape).background(c), contentAlignment = Alignment.Center) {
                            Text(e.toString(), color = Color.White, fontWeight = FontWeight.Black, fontSize = 11.sp)
                        }
                    }
                }
                giocate.takeLast(3).reversed().forEach { m ->
                    Testo("${it.androcalcio.engine.DateGiornate.corta(it.androcalcio.engine.DateGiornate.anno(m.season), m.round)}  ${nomi[m.homeTeamId] ?: "?"} ${m.homeGoals}-${m.awayGoals} ${nomi[m.awayTeamId] ?: "?"}",
                        grassetto = m.homeTeamId == team.id || m.awayTeamId == team.id)
                }
            }
        }
        Riquadro("CLASSIFICA", Modifier.clickable { CalendarioApertura.tab = 1; go(Screen.CALENDARIO) }) {
            val i = righe.indexOfFirst { it.team.id == team.id }
            if (i < 0) Testo("Classifica non disponibile.")
            else {
                val da = (i - 2).coerceIn(0, maxOf(0, righe.size - 5))
                righe.drop(da).take(5).forEachIndexed { k, r ->
                    val mia = r.team.id == team.id
                    Row(Modifier.fillMaxWidth().then(if (mia) Modifier.background(Color(0x44FFD21F)) else Modifier).padding(horizontal = 2.dp)) {
                        Text("${da + k + 1}", Modifier.size(20.dp), color = Color.White, fontSize = 11.sp)
                        Text(r.team.name, Modifier.weight(1f), color = Color.White, fontSize = 11.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, fontWeight = if (mia) FontWeight.Black else FontWeight.Normal)
                        Text("${r.pts} pt", color = Color(0xFFFFD21F), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Riquadro("CENTRO MEDICO", Modifier.clickable { go(Screen.FISIO) }) {
            val ko = players.filter { it.teamId == team.id && it.injuredRounds > 0 }.sortedByDescending { it.injuredRounds }
            if (ko.isEmpty()) Testo("Nessun infortunato.")
            else {
                ko.take(5).forEach { p -> Testo("${p.name} · ${Infortuni.nomeBreve(p)} · " +
                    if (Infortuni.leggero(p)) "leggero, convocabile" else Infortuni.testoGiorni(p.injuredRounds)) }
                if (ko.size > 5) Testo("e altri ${ko.size - 5}")
            }
        }
    }
}

@Composable
private fun Riquadro(titolo: String, modifier: Modifier = Modifier, contenuto: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Color(0x33000000))
        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(4.dp))) {
        Text(titolo, Modifier.fillMaxWidth().background(Color(0xFF0E1A33)).padding(horizontal = 6.dp, vertical = 2.dp),
            color = Color.White, fontWeight = FontWeight.Black, fontSize = 10.sp)
        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) { contenuto() }
    }
}

@Composable
private fun Testo(t: String, grassetto: Boolean = false) {
    Text(t, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        fontWeight = if (grassetto) FontWeight.Bold else FontWeight.Normal)
}
