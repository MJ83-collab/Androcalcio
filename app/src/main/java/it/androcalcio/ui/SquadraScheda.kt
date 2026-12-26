package it.androcalcio.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import it.androcalcio.engine.Market
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import it.androcalcio.data.Team
import it.androcalcio.engine.InfoSquadra
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Scheda di consultazione di una squadra: si apre toccando la squadra in lista. */
@Composable
fun SquadraSchedaDialog(t: Team, carica: suspend (Team) -> InfoSquadra, onClose: () -> Unit) {
    val info by produceState<InfoSquadra?>(null, t) { value = carica(t) }
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text(t.name) },
        text = {
            val i = info
            if (i == null) {
                Text("Caricamento…")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${flagOf(t.nazione)} ${i.campionato} · ${t.nazione}", Modifier.apriNazione(t.nazione), color = AC.TextDim)
                    Text("Aspettative: ${i.posizioneAttesa}", color = AC.Accent)
                    Text("Sponsor: ${i.sponsor} · Stadio ${i.stadio}")
                    Text("Finanze", style = MaterialTheme.typography.titleSmall)
                    Text("Budget mercato ${money(i.budget)} · Budget ingaggi ${money(i.budgetIngaggi)}")
                    Text("Monte ingaggi ${money(i.monteIngaggi)} l'anno")
                    Text("Rosa", style = MaterialTheme.typography.titleSmall)
                    Text("${i.rosa} giocatori · media ${"%.1f".format(i.media)}")
                    Text(if (i.ruoliCarenti.isEmpty()) "Nessun ruolo carente"
                         else "Ruoli carenti: ${i.ruoliCarenti.joinToString(", ")}")
                    Text("Capitano: ${i.capitano?.let { "${it.name} (${it.overall})" } ?: "—"}", i.capitano?.let { cap -> Modifier.apriScheda(cap) } ?: Modifier)
                    Text("👔 Scheda dell'allenatore ⓘ", Modifier.apriAllenatore(t.id), color = AC.Accent)
                    i.rivale?.let { Text("Derby con $it", color = AC.Danger) }
                    if (i.gemelle.isNotEmpty()) Text("🤝 Gemellata con: ${i.gemelle.joinToString(", ")}", color = AC.Ok)
                }
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Chiudi") } }
    )
}

/** Rosa di una squadra: si apre toccando la squadra in lista. Toccando un giocatore si apre la trattativa d'acquisto. */
@Composable
fun SquadraRosaScreen(
    t: Team, mia: Team?, rosa: List<it.androcalcio.data.Player>, teams: List<Team>, mySquad: List<it.androcalcio.data.Player>,
    clubAccepted: Set<Long>, wageAsk: (it.androcalcio.data.Player, Int) -> Long, wageRoom: Long,
    advice: (it.androcalcio.data.Player, Int) -> String, preContratto: (it.androcalcio.data.Player) -> Boolean,
    result: it.androcalcio.engine.OfferResult?, onOffer: (it.androcalcio.data.Player, Long, Long, Int) -> Unit,
    onDismiss: () -> Unit, onInfo: () -> Unit, onBack: () -> Unit,
    onOfferContro: ((it.androcalcio.data.Player, Long, List<it.androcalcio.data.Player>, Int) -> Unit)? = null
) {
    var target by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<it.androcalcio.data.Player?>(null) }
    val byId = androidx.compose.runtime.remember(teams) { teams.associateBy { it.id } }
    val mio = mia?.id == t.id
    val apri = LocalApriGiocatore.current
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onBack) { Text("◀ Squadre") }
            TextButton(onClick = onInfo) { Text("Scheda club") }
        }
        Text(t.name, style = MaterialTheme.typography.headlineSmall)
        Text(
            if (mio) "È la tua squadra: ${rosa.size} giocatori."
            else "${rosa.size} giocatori. Tocca un giocatore per fare un'offerta" +
                (if (mia != null) " (budget ${money(mia.budget)})." else "."),
            color = AC.TextDim
        )
        // Toccare il nome apre la trattativa (non la scheda): così l'offerta parte da qualunque punto della riga
        androidx.compose.runtime.CompositionLocalProvider(LocalApriGiocatore provides { p: it.androcalcio.data.Player -> if (!mio) target = p else apri(p) }) {
            MarketTable(rosa.sortedByDescending { it.overall }, { t.name }, { Market.value(it) },
                Modifier.weight(1f)) { if (!mio) target = it }
        }
    }
    if (mia != null) target?.let { p ->
        TrattativaDialog(p, mia, byId, mySquad, clubAccepted, wageAsk, wageRoom, advice, preContratto, onOffer, onOfferContro) { target = null }
    }
    RisultatoOfferta(result, onOffer, onDismiss)
}
