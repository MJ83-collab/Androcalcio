package it.androcalcio.ui

import it.androcalcio.engine.Fisico
import it.androcalcio.engine.Infortuni
import it.androcalcio.ui.components.Stelle
import it.androcalcio.engine.Forma

import it.androcalcio.ui.components.PcAction
import it.androcalcio.ui.components.PcChip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import it.androcalcio.ui.components.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import it.androcalcio.ui.components.GraficoStorico
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.Box
import it.androcalcio.data.Player
import it.androcalcio.data.Team
import it.androcalcio.data.DettaglioGiocatore
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import it.androcalcio.engine.Attr
import it.androcalcio.ui.components.money
import it.androcalcio.ui.theme.AC

/** Bandiera come emoji a partire dal nome della nazione del campionato. */
fun flagOf(nazione: String): String = when (nazione) {
    "Italia" -> "🇮🇹"; "Spagna" -> "🇪🇸"; "Inghilterra" -> "🏴󠁧󠁢󠁥󠁮󠁧󠁿"; "Germania" -> "🇩🇪"
    "Francia" -> "🇫🇷"; "Brasile" -> "🇧🇷"; "Argentina" -> "🇦🇷"; "Giappone" -> "🇯🇵"
    "Olanda" -> "🇳🇱"; "Portogallo" -> "🇵🇹"; "Belgio" -> "🇧🇪"; "Scozia" -> "🏴󠁧󠁢󠁳󠁣󠁴󠁿"; "Turchia" -> "🇹🇷"; "Grecia" -> "🇬🇷"
    // v0.9: campionati nuovi e tutte le 44 nazionalità
    "Croazia" -> "🇭🇷"; "Polonia" -> "🇵🇱"; "Serbia" -> "🇷🇸"; "Stati Uniti" -> "🇺🇸"; "Marocco" -> "🇲🇦"
    "Svizzera" -> "🇨🇭"; "Austria" -> "🇦🇹"; "Danimarca" -> "🇩🇰"; "Svezia" -> "🇸🇪"; "Norvegia" -> "🇳🇴"; "Rep. Ceca" -> "🇨🇿"; "Ucraina" -> "🇺🇦"
    "Uruguay" -> "🇺🇾"; "Cile" -> "🇨🇱"; "Colombia" -> "🇨🇴"; "Paraguay" -> "🇵🇾"; "Perù" -> "🇵🇪"; "Ecuador" -> "🇪🇨"; "Messico" -> "🇲🇽"
    "Senegal" -> "🇸🇳"; "Nigeria" -> "🇳🇬"; "Camerun" -> "🇨🇲"; "Costa d'Avorio" -> "🇨🇮"; "Ghana" -> "🇬🇭"; "Egitto" -> "🇪🇬"; "Algeria" -> "🇩🇿"
    "Corea del Sud" -> "🇰🇷"; "Australia" -> "🇦🇺"; "Cina" -> "🇨🇳"; "Russia" -> "🇷🇺"
    else -> "⚽"
}

/** Stelle 0..5 da un valore 1..99 (una stella ogni 20 punti). */

/** Apre la scheda di un giocatore da qualunque schermo: il root dell'app la mostra. */
val LocalApriGiocatore = compositionLocalOf<(Player) -> Unit> { {} }

/** Azioni sulla scheda: preferito, capitano, allenamento individuale. Null = nascoste. */
data class AzioniGiocatore(
    val mioClub: Long, val preferiti: Set<Long>, val capitano: Long, val allenamento: Map<Long, Int>,
    val onPreferito: (Player) -> Unit, val onCapitano: (Player?) -> Unit, val onAllenamento: (Player, Int?) -> Unit,
    val vice: Long = 0L, val onVice: (Player?) -> Unit = {},
    val onTutor: (Player, Long, String) -> Unit = { _, _, _ -> }, val onTogliTutor: (Player) -> Unit = {},
    val puoOffrire: (Player) -> Boolean = { false }, val onOfferta: (Player) -> Unit = {}
)
val LocalAzioni = compositionLocalOf<AzioniGiocatore?> { null }

/** Carica i dati completi di un giocatore (squadra, nazionale, convocazioni, stagioni). */
val LocalCaricaGiocatore = compositionLocalOf<(suspend (Player) -> DettaglioGiocatore)?> { null }

/** Rende cliccabile un nome: al tocco si apre la scheda completa. */
@Composable
fun Modifier.apriScheda(p: Player): Modifier {
    val apri = LocalApriGiocatore.current
    return this.clickable { apri(p) }
}

/** Scheda con i dati caricati dal database (nazionale, convocazioni, stagioni, clausola). */
@Composable
fun SchedaGiocatore(p: Player, team: Team?, onClose: () -> Unit, onRenew: (() -> Unit)? = null) {
    val carica = LocalCaricaGiocatore.current
    val dettaglio by produceState<DettaglioGiocatore?>(null, p.id) { value = carica?.invoke(p) }
    PlayerSheet(p, team, onClose, onRenew, dettaglio)
}

/** Scheda del giocatore come "Informazione del giocatore" del gioco originale: dati, parametri, abilità a stelle, contratto. */
@Composable
fun PlayerSheet(
    p: Player, team: Team?, onClose: () -> Unit, onRenew: (() -> Unit)? = null,
    dettaglio: DettaglioGiocatore? = null
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = AC.Paper,
        title = null,
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth().background(AC.ColBlue).padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.runtime.CompositionLocalProvider(it.androcalcio.ui.components.LocalMagliaSquadra provides
                        team?.takeIf { it.id == p.teamId }?.let { androidx.compose.ui.graphics.Color(it.colorPrimary) to androidx.compose.ui.graphics.Color(it.colorSecondary) }) {
                        it.androcalcio.ui.components.Avatar(p.name, 48.dp)
                    }
                    Text((if (p.numero > 0) "${p.numero}  " else "") + p.name.uppercase(), color = Color.White,
                        fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, modifier = Modifier.padding(start = 10.dp))
                }
                Text(Attr.posName(p).uppercase(), fontWeight = FontWeight.ExtraBold, color = AC.PaperText, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Tag("${p.age} anni", AC.ColGreen); Tag(p.nationality, AC.ColBlue, Modifier.apriNazione(p.nationality))
                    Tag(Attr.FOOT_NAMES[p.foot] ?: "Destro", AC.ColOrange)
                    if (it.androcalcio.engine.Tratti.cinico(p)) Tag("Cinico", AC.ColEn)
                    if (it.androcalcio.engine.Icone.di(p.name) != null) Tag("★ Icona", AC.ColOrange)
                }
                it.androcalcio.engine.StelleManga.di(p.name)?.let { st ->
                    Column(Modifier.fillMaxWidth().background(Color(0xFFFFC107)).padding(6.dp)) {
                        Text("★ ${st.titolo.uppercase()}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = Color(0xFF111111))
                        Text(st.storia, fontSize = 11.sp, color = Color(0xFF111111))
                    }
                }
                val squadra = dettaglio?.squadra ?: team?.name
                if (squadra != null) Text(squadra, Modifier.apriSquadraNome(squadra), fontSize = 12.sp, color = AC.ColBlue, fontWeight = FontWeight.Bold)
                Text(Infortuni.stato(p),
                    fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
                    color = when { p.injuredRounds == 0 -> AC.ColGreen; Infortuni.leggero(p) -> Color(0xFFFFA000); else -> AC.ColEn })
                run {
                    val fis = Fisico
                    Text("Altezza ${fis.altezza(p)} cm · Peso ${"%.1f".format(fis.peso(p)).replace('.', ',')} kg " +
                        "(forma ${"%.1f".format(fis.pesoForma(p)).replace('.', ',')} kg: ${fis.descrizionePeso(p)})",
                        fontSize = 11.sp, color = AC.PaperText)
                }
                Row(Modifier.fillMaxWidth().background(AC.PaperAlt).padding(6.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("ABILITÀ E POTENZIALE", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
                        it.androcalcio.ui.components.StelleGiocatore(p, 20.sp, Color(0xFFC27A00))
                        Text("Stelle piene: abilità attuale. Vuote: potenziale stimato dal tuo staff.", fontSize = 9.sp, color = AC.PaperDim)
                    }
                    Column(Modifier.padding(start = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("MEDIA", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
                        Text("${p.overall}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = AC.PaperText)
                        Text("pot. " + (dettaglio?.stima?.forbice?.let { "${it.first}–${it.last}" } ?: "?"), fontSize = 10.sp, color = AC.PaperText)
                        val ultimo = dettaglio?.votiStagioni?.maxByOrNull { it.key }
                        Text("VOTO MEDIO", Modifier.padding(top = 6.dp), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
                        Text(ultimo?.value?.let { "%.2f".format(it).replace('.', ',') } ?: "–", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold,
                            color = when { ultimo == null -> AC.PaperDim; ultimo.value >= 7.0 -> AC.ColGreen; ultimo.value >= 6.0 -> AC.PaperText; else -> AC.ColEn })
                        if (ultimo != null) Text(ultimo.key, fontSize = 9.sp, color = AC.PaperDim)
                    }
                }
                AttributiFm(p)
                Titolo("POSIZIONI")
                it.androcalcio.ui.components.CampoRuoliScheda(p)
                dettaglio?.stima?.let { st ->
                    Titolo("VALUTAZIONE DELLO STAFF")
                    Text("Fonte: ${st.chi} · conoscenza ${st.conoscenza}%", fontSize = 11.sp, color = AC.PaperDim)
                    Row(Modifier.fillMaxWidth().height(6.dp).background(AC.PaperAlt)) {
                        if (st.conoscenza > 0) Box(Modifier.weight(st.conoscenza.coerceIn(1, 100).toFloat()).fillMaxHeight().background(AC.ColBlue))
                        if (st.conoscenza < 100) Box(Modifier.weight((100 - st.conoscenza).coerceAtLeast(1).toFloat()).fillMaxHeight())
                    }
                    Text("Potenziale stimato: ${st.testo}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.PaperText)
                    if (dettaglio.parereRosa.isNotEmpty()) Text("Parere per la prima squadra: ${dettaglio.parereRosa}", fontSize = 12.sp, color = AC.PaperText)
                    Text("Carattere: " + (st.carattere?.let { c -> c + " · " + (it.androcalcio.engine.Personalita.Tipo.values().firstOrNull { t -> t.nome == c }?.descrizione ?: "") }
                        ?: "sconosciuto (serve conoscerlo almeno al ${it.androcalcio.engine.Conoscenza.MIN_CARATTERE}%)"), fontSize = 12.sp, color = AC.PaperText)
                    if (dettaglio.preferenze.isNotEmpty()) Text("Preferenze: ${dettaglio.preferenze}", fontSize = 12.sp, color = AC.PaperText)
                    dettaglio.affinita?.let { (liv, motivo) ->
                        Text("Affinità con la tua squadra: $liv · $motivo", fontSize = 12.sp, fontWeight = FontWeight.Bold,
                            color = when (liv) { "Alta" -> AC.ColGreen; "Media" -> AC.ColOrange; else -> AC.ColEn })
                    }
                    if (!dettaglio.mio && st.conoscenza < 100) Text("Per saperne di più: osservalo con gli scout (Vivaio → Scouting).", fontSize = 10.sp, color = AC.PaperDim)
                }
                ContrattoBlock(p)
                LocalAzioni.current?.let { az ->
                    Titolo("AZIONI")
                    if (az.puoOffrire(p)) it.androcalcio.ui.components.PcChip(false, { onClose(); az.onOfferta(p) }, { Text("Fai un'offerta") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        it.androcalcio.ui.components.PcChip(p.id in az.preferiti, { az.onPreferito(p) },
                            { Text(if (p.id in az.preferiti) "★ Seguito" else "☆ Segui") })
                        if (p.teamId == az.mioClub) it.androcalcio.ui.components.PcChip(p.id == az.capitano, { az.onCapitano(if (p.id == az.capitano) null else p) },
                            { Text(if (p.id == az.capitano) "© Capitano" else "Fai capitano") })
                        if (p.teamId == az.mioClub && p.id != az.capitano) it.androcalcio.ui.components.PcChip(p.id == az.vice, { az.onVice(if (p.id == az.vice) null else p) },
                            { Text(if (p.id == az.vice) "Vicecapitano" else "Fai vice") })
                    }
                    if (p.teamId == az.mioClub) {
                        Text("Allenamento individuale", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            val cur = az.allenamento[p.id]
                            it.androcalcio.ui.components.PcChip(cur == null, { az.onAllenamento(p, null) }, { Text("Come la squadra") })
                            it.androcalcio.engine.TrainFocus.values().forEachIndexed { i, f ->
                                it.androcalcio.ui.components.PcChip(cur == i, { az.onAllenamento(p, i) }, { Text(f.label) })
                            }
                        }
                    }
                }
                if (dettaglio?.mio == true && (dettaglio.tutorTesto != null || dettaglio.tutorOpzioni.isNotEmpty())) {
                    Titolo("TUTORAGGIO")
                    LocalAzioni.current?.let { az ->
                        dettaglio.tutorTesto?.let { t ->
                            Text(t, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.PaperText)
                            it.androcalcio.ui.components.PcChip(false, { az.onTogliTutor(p); onClose() }, { Text("Sospendi tutoraggio") })
                        }
                        if (dettaglio.tutorOpzioni.isNotEmpty()) {
                            Text("Scegli un compagno che gli insegni un ruolo (circa mezza stagione; si impara un solo ruolo in più):", fontSize = 11.sp, color = AC.PaperDim)
                            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                dettaglio.tutorOpzioni.forEach { (tid, ruolo, testo) ->
                                    it.androcalcio.ui.components.PcChip(p.tutorId == tid && p.tutorRuolo == ruolo, { az.onTutor(p, tid, ruolo); onClose() }, { Text(testo) })
                                }
                            }
                        }
                    }
                }
                Titolo("NAZIONALE")
                Text("Nazionale: ${flagOf(p.nationality)} ${p.nationality}", Modifier.apriNazione(p.nationality), fontSize = 12.sp, color = AC.ColBlue, fontWeight = FontWeight.Bold)
                if (dettaglio == null) {
                    Text("Caricamento…", fontSize = 11.sp, color = AC.PaperText)
                } else {
                    val presenzeNaz = dettaglio.nazionaleStagioni.sumOf { it.presenze }
                    val golNaz = dettaglio.nazionaleStagioni.sumOf { it.gol }
                    Text("Presenze in nazionale: $presenzeNaz · gol: $golNaz", fontSize = 12.sp, color = AC.PaperText)
                    if (dettaglio.convocazioni.isEmpty()) Text("Mai convocato.", fontSize = 11.sp, color = AC.PaperText)
                    dettaglio.convocazioni.take(8).forEach { c ->
                        Text("${c.season} · ${c.competizione}: ${c.risultato}", fontSize = 11.sp, color = AC.PaperText)
                    }
                    Titolo("STAGIONI")
                    if (dettaglio.stagioni.isEmpty()) Text("Nessuna partita registrata.", fontSize = 11.sp, color = AC.PaperText)
                    dettaglio.stagioni.forEach { st ->
                        val sq = dettaglio.squadreStagioni[st.teamId]?.let { " · $it" } ?: ""
                        val voto = dettaglio.votiStagioni[st.season]?.let { " · voto medio " + "%.2f".format(it).replace('.', ',') } ?: ""
                        Text("${st.season}$sq: presenze ${st.presenze} · gol ${st.gol}$voto", fontSize = 12.sp, color = AC.PaperText)
                    }
                    if (dettaglio.stagioni.size > 1) Text("Totale: presenze ${dettaglio.stagioni.sumOf { it.presenze }} · gol ${dettaglio.stagioni.sumOf { it.gol }}",
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AC.PaperText)
                    dettaglio.minutiPct?.let { Text("Minuti giocati in stagione: $it%", fontSize = 12.sp, color = AC.PaperText) }
                    Titolo("ANDAMENTO · ABILITÀ E POTENZIALE")
                    GraficoStorico(it.androcalcio.engine.StoricoValori.punti(dettaglio.storico, p, java.time.LocalDate.now().toEpochDay(), dettaglio.stima?.conoscenza))
                    Titolo("FORMA E PARAMETRI")
                    Text("Forma recente: ${Forma.simbolo(Forma.media(dettaglio.forma))}" +
                        (if (dettaglio.forma.isNotEmpty()) " · ultimi voti ${dettaglio.forma.joinToString(" ") { "%.1f".format(it).replace('.', ',') }}" else ""),
                        fontSize = 12.sp, color = AC.PaperText)
                    RadarGiocatore(p)
                    Text(if (dettaglio.mio) "Propensione agli infortuni: " + (dettaglio.testFisio ?: "sconosciuta — chiedi un test ai fisioterapisti")
                        else "Propensione agli infortuni: sconosciuta", fontSize = 12.sp, color = AC.PaperText)
                    Titolo("MENTALITÀ · PSICOLOGO")
                    dettaglio.mente?.let { v ->
                        it.androcalcio.engine.Mente.Attr.values().forEach { a ->
                            Text("${a.nome}: ${v[a.ordinal]} (${it.androcalcio.engine.Mente.giudizio(v[a.ordinal]).lowercase()})", fontSize = 12.sp,
                                color = coloreMente(v[a.ordinal]), fontWeight = FontWeight.Bold)
                        }
                    }
                    dettaglio.parerePsi.forEach { r -> Text(r, fontSize = 12.sp, color = AC.PaperText) }
                    Titolo("INFORTUNI")
                    if (dettaglio.infortuni.isEmpty()) Text("Nessun infortunio registrato.", fontSize = 11.sp, color = AC.PaperText)
                    dettaglio.infortuni.takeLast(8).reversed().forEach { (st, t) -> Text("$st: $t giorni di stop", fontSize = 12.sp, color = AC.PaperText) }
                    if (dettaglio.infortuni.size >= 3) Text("Giocatore fragile: si è fatto male spesso.", fontSize = 11.sp, color = AC.ColEn)
                    dettaglio.clausola?.let { c ->
                        Titolo("CLAUSOLE")
                        Text("30 presenze ${money(c.bonusPresenze)} · 20 gol ${money(c.bonusGol)} · " +
                            "campionato ${money(c.bonusCampionato)} · coppa ${money(c.bonusCoppa)}",
                            fontSize = 11.sp, color = AC.PaperText)
                    }
                }
            }
        },
        confirmButton = { if (onRenew != null) PcAction(onClick = onRenew) { Text("Rinnova") } },
        dismissButton = { PcAction(onClick = onClose) { Text("OK") } }
    )
}

@Composable
private fun Titolo(testo: String) {
    Text(testo, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = AC.ColBlue)
}

@Composable
private fun Tag(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(text, modifier.background(color).padding(horizontal = 6.dp, vertical = 2.dp), color = Color.White,
        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
}

@Composable
private fun Param(label: String, v: Int) {
    Row(Modifier.fillMaxWidth()) {
        Text(label, Modifier.weight(1f), fontSize = 11.sp, color = AC.ColBlue, fontWeight = FontWeight.ExtraBold)
        Text("$v", fontSize = 11.sp, color = if (v < 50) AC.ColEn else AC.PaperText, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun Bar(label: String, v: Int) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.width(104.dp), style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator(
            progress = { v / 99f }, modifier = Modifier.weight(1f).height(6.dp),
            color = if (v >= 75) AC.Accent else if (v >= 50) AC.Text else AC.Danger, trackColor = AC.SurfaceHi
        )
        Text("$v", Modifier.width(30.dp).padding(start = 6.dp), style = MaterialTheme.typography.bodySmall)
    }
}

/** Colore del valore di un attributo, come nelle schede di Football Manager: più alto = più verde. */
private fun coloreAttributo(v: Int): Color = when {
    v >= 80 -> Color(0xFF1FA84F); v >= 65 -> Color(0xFF7CC243); v >= 50 -> Color(0xFFE0B400)
    v >= 35 -> Color(0xFFE67E22); else -> Color(0xFFD64541)
}

/** Attributi in tre colonne (tecnici, fisici, mentali) con il valore in un riquadro colorato, come FM. */
@Composable
private fun AttributiFm(p: Player) {
    val tecnici = (if (p.role == "P") listOf("Parata" to it.androcalcio.engine.Portieri.parata(p), "Riflessi" to it.androcalcio.engine.Portieri.riflessi(p)) else listOf("Portiere" to p.gm)) + listOf("Passaggio" to p.pa, "Dribbling" to p.dr, "Finalizz." to p.fi,
        "Entrate" to p.en, "Tiro" to p.ti, "Rigori" to p.ri)
    val fisici = listOf("Velocità" to p.ve, "Resistenza" to p.re, "Aggressiv." to p.ag, "Forma" to p.fo)
    val mentali = listOf("Qualità" to p.qu, "Morale" to p.morale, "Carisma" to it.androcalcio.engine.Leadership.carisma(p))
    Row(Modifier.fillMaxWidth().background(Color(0xFF0B0B10)).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("TECNICI" to tecnici, "FISICI" to fisici, "MENTALI" to mentali).forEach { (titolo, voci) ->
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(titolo, color = Color(0xFFFFE23D), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                voci.forEach { (l, v) ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(l, Modifier.weight(1f), color = Color.White, fontSize = 10.sp, maxLines = 1)
                        Text("$v", Modifier.width(24.dp).background(coloreAttributo(v)).padding(vertical = 1.dp), color = Color.White, fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
    }
}
