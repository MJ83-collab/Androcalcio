package it.androcalcio.ui

import it.androcalcio.engine.Infortuni
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import it.androcalcio.data.Player
import it.androcalcio.engine.Ampiezza
import it.androcalcio.engine.Compiti
import it.androcalcio.engine.Contrasti
import it.androcalcio.engine.Creativita
import it.androcalcio.engine.CostruzionePortiere
import it.androcalcio.engine.DefLine
import it.androcalcio.engine.Fasce
import it.androcalcio.engine.Formation
import it.androcalcio.engine.ModuloAuto
import it.androcalcio.engine.ModuloEffettivo
import it.androcalcio.engine.MovimentiRuolo
import it.androcalcio.engine.FrequenzaPressing
import it.androcalcio.engine.IstrGiocatore
import it.androcalcio.engine.Istruzioni
import it.androcalcio.engine.Interpretazione
import it.androcalcio.engine.Intesa
import it.androcalcio.engine.PostoRuolo
import it.androcalcio.engine.Lineup
import it.androcalcio.engine.Passaggi
import it.androcalcio.engine.PianoTattico
import it.androcalcio.engine.Pressing
import it.androcalcio.engine.Ritmo
import it.androcalcio.engine.RuoliFm
import it.androcalcio.engine.SchemaPiazzati
import it.androcalcio.engine.StileTattico
import it.androcalcio.engine.TacticalRoles
import it.androcalcio.engine.Transizione
import it.androcalcio.ui.components.Pagine
import it.androcalcio.ui.components.Stelle
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex
import kotlin.math.hypot

/** Colori della schermata Tattica in stile Football Manager: sempre scura, a prescindere dal tema dell'app. */
private object Fm {
    val Sfondo = Color(0xFF0C161B)
    val Carta = Color(0xFF14242B)
    val CartaAlta = Color(0xFF1C3340)
    val Bordo = Color(0xFF2C4A57)
    val Testo = Color(0xFFE9F1F4)
    val Dim = Color(0xFF8CA3AD)
    val Verde = Color(0xFF38B26B)
    val Viola = Color(0xFF7A3FC4)
    val VerdeCampo = Color(0xFF17623A)
    val VerdeCampo2 = Color(0xFF1A6D40)
    val Portiere = Color(0xFFD9822B)
    val Difesa = Color(0xFF1D8C8A)
    val Centrocampo = Color(0xFF3E9E4F)
    val Attacco = Color(0xFF8E3BB5)
    val Rosso = Color(0xFFE5534B)
    val Oro = Color(0xFFFFC94A)
}

/** Fase della partita mostrata nel campo. */
private enum class FaseVista(val label: String) { COMBINATA("Combinata"), POSSESSO("In possesso"), SENZA("Non in possesso") }

private fun coloreLinea(codice: String): Color = when (codice) {
    "POR" -> Fm.Portiere
    "TD", "TS", "DC", "CS", "CD" -> Fm.Difesa
    "MED", "REG", "INT", "FD", "FS" -> Fm.Centrocampo
    else -> Fm.Attacco
}

private fun <T> List<T>.prossimo(corrente: T): T = this[(indexOf(corrente) + 1).mod(size)]

private fun coloreAttributo(v: Int): Color = when {
    v >= 75 -> Fm.Verde
    v >= 60 -> Color(0xFFB9D96B)
    v >= 45 -> Fm.Oro
    else -> Fm.Rosso
}

private fun mezzeStelle(p: Player, ruolo: String): Int = (RuoliFm.stelle(p, ruolo) * 2).toInt().coerceIn(1, 10)

/**
 * Tattica in stile Football Manager 27: stile in alto, campo con le fasi Combinata / In possesso / Non in possesso,
 * ruolo e compito per fase toccando un giocatore, istruzioni di squadra a due fasi.
 */
@Composable
fun TatticaFmScreen(
    players: List<Player>,
    formation: Formation, onFormation: (Formation) -> Unit,
    piano: PianoTattico, onPiano: (PianoTattico) -> Unit,
    onStile: (StileTattico) -> Unit,
    press: Pressing, onPress: (Pressing) -> Unit,
    line: DefLine, onLine: (DefLine) -> Unit,
    ampiezza: Ampiezza, onAmpiezza: (Ampiezza) -> Unit,
    fasce: Fasce, onFasce: (Fasce) -> Unit,
    schema: SchemaPiazzati, onSchema: (SchemaPiazzati) -> Unit,
    trappola: Boolean, onTrappola: (Boolean) -> Unit,
    onRoleConPalla: (Player, String) -> Unit,
    onRoleSenzaPalla: (Player, String) -> Unit,
    onCompito: (Player, String) -> Unit,
    onIstr: (Player, IstrGiocatore) -> Unit = { _, _ -> },
    onScambia: (List<Long>, Player, Player) -> Unit = { _, _, _ -> },
    onScambiaPosti: (Player, Player) -> Unit = { _, _ -> },
    intesa: Map<Pair<Long, Long>, Int> = emptyMap(),
    istruzioni: Istruzioni.Dati = Istruzioni.Dati(),
    avversari: List<Player> = emptyList(),
    onMarca: (Player, Long?) -> Unit = { _, _ -> },
    onLibera: (Player, Int, Int) -> Unit = { _, _, _ -> },
    onZona: (Player, Int, Int, String) -> Unit = { _, _, _, _ -> },
    onAllenaIntesa: () -> Unit = {},
    piazzati: it.androcalcio.engine.PiazzatiPersonali.Piano? = null,
    onPiazzati: (it.androcalcio.engine.PiazzatiPersonali.Piano?) -> Unit = {},
    posizioniFase: it.androcalcio.engine.PosizioniFase.Piano = it.androcalcio.engine.PosizioniFase.Piano(),
    onPosizioniFase: (it.androcalcio.engine.PosizioniFase.Piano) -> Unit = {},
    mie: List<it.androcalcio.engine.TattichePersonali.Tattica> = emptyList(),
    onSalvaMia: (String) -> Unit = {}, onCaricaMia: (String) -> Unit = {}, onEliminaMia: (String) -> Unit = {},
    onModuloAuto: (Formation) -> Unit = onFormation,
    /** Ultima pagina: rigoristi, capitano, premio, cambi programmati, formazioni salvate. */
    altro: (@Composable () -> Unit)? = null
) {
    val xi = orderedXI(Lineup.resolve(players, formation).xi, formation)
    var fase by remember { mutableStateOf(FaseVista.COMBINATA) }
    var sceltaStile by remember { mutableStateOf(false) }
    var mieAperte by remember { mutableStateOf(false) }
    if (mieAperte) DialogMieTattiche(mie, onSalvaMia, onCaricaMia, onEliminaMia) { mieAperte = false }
    var giocatoreId by remember { mutableStateOf<Long?>(null) }
    var lavagna by remember { mutableStateOf(false) }   // miglioria 6: lavagna tattica animata
    // Quello che i giocatori proveranno a fare in partita: lo stesso calcolo, senza errori
    val comeVuoleIlMister = remember(xi, formation, piano, press, line, ampiezza, fasce) {
        Interpretazione.squadra(piano, Interpretazione.idee(piano, press, line, ampiezza, fasce, piano.ritmo, it.androcalcio.engine.Mentality.EQUILIBRATA,
            piano.transizione == Transizione.CONTROPIEDE), xi, formation, emptyMap()).perfetta()
    }
    val postiMovimenti = remember(xi, formation, piano) { MovimentiRuolo.posti(piano, xi, formation) }
    var schemiPiazzati by remember { mutableStateOf(false) }   // miglioria 7: calci piazzati personalizzati
    if (schemiPiazzati) PiazzatiDialog(xi, piazzati, onPiazzati) { schemiPiazzati = false }
    if (lavagna) LavagnaDialog(formation, it.androcalcio.engine.Cervello.Tattica.di(press, line, ampiezza, it.androcalcio.engine.Mentality.EQUILIBRATA),
        xi.map { it.numero }, posizioniFase, onPosizioniFase, squadra = comeVuoleIlMister, onChiudi = { lavagna = false })

    if (sceltaStile) DialogStili(xi, formation, intesa, piano.stile, onChiudi = { sceltaStile = false }, onUsa = { onStile(it); sceltaStile = false })
    giocatoreId?.let { id ->
        players.firstOrNull { it.id == id }?.let { p ->
            DialogRuolo(
                p, piano, if (fase == FaseVista.SENZA) 1 else 0,
                onChiudi = { giocatoreId = null },
                onRoleConPalla = onRoleConPalla, onRoleSenzaPalla = onRoleSenzaPalla, onCompito = onCompito, onIstr = onIstr,
                istruzioni = istruzioni, avversari = avversari, onMarca = onMarca, onLibera = onLibera,
                alternative = players.filter { q -> q.id != p.id && Infortuni.convocabile(q) && xi.none { it.id == q.id } },
                onScambia = { entra -> onScambia(xi.map { it.id }, p, entra); giocatoreId = null }
            )
        }
    }

    // 26/12 (Marco): pagine da sfogliare a sinistra e a destra, non più tutto in una pagina che scorre in giù
    val titoli = listOf("Formazione", "Stile", "Movimenti", "Attacco", "Difesa", "Calci piazzati") + (if (altro != null) listOf("Capitano e altro") else emptyList())
    Pagine(titoli, linguetta = { t, scelta, tocco -> Scheda(t, scelta, onClick = tocco) }) { pagina ->
        when (pagina) {
        0 -> PaginaFm {
            item { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Formation.values().forEach { f -> Scheda(f.label, formation == f) { onFormation(f) } }
                }
                // Modulo vero in campo, dai ruoli dei titolari: cambia se sposti i giocatori fra le linee
                val inCampo = ModuloEffettivo.nome(xi.map { TacticalRoles.assigned(it) }, formation)
                Text("In campo: $inCampo", color = if (inCampo.startsWith("Personalizzata")) Fm.Oro else Fm.Dim,
                    fontSize = 11.sp, fontWeight = FontWeight.Bold)
            } }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FaseVista.values().forEach { f -> Scheda(f.label, fase == f, Modifier.weight(1f)) { fase = f } }
                }
            }
            item {
                val panchina = players.filter { q -> Infortuni.convocabile(q) && xi.none { it.id == q.id } }
                    .sortedWith(compareBy<Player>({ listOf("P", "D", "C", "A").indexOf(it.role) }, { -it.overall }))
                CampoFm(xi, formation, piano, line, fase, intesa, istruzioni, { giocatoreId = it.id }, onScambiaPosti, onZona, onModuloAuto,
                    panchina, postiMovimenti) { entra, esce -> onScambia(xi.map { it.id }, esce, entra) }
            }
            item {
                Text(
                    when (fase) {
                        FaseVista.COMBINATA -> "Il ruolo con la palla e, se diverso, quello senza palla. Tocca un giocatore per cambiarli, trascinalo sulla carta di un altro per scambiare le posizioni, o lascialo dove vuoi nel campo: prende il ruolo di quella zona."
                        FaseVista.POSSESSO -> "Ruoli con la palla: posizione e stelle dipendono da quanto il giocatore conosce il ruolo."
                        FaseVista.SENZA -> "Ruoli senza palla: la linea si abbassa con la linea difensiva bassa. Un ruolo più congeniale rende la difesa un po' più solida."
                    },
                    color = Fm.Dim, fontSize = 12.sp
                )
            }
        }
        1 -> PaginaFm {
        // Testata: stile, etichette, interpretazione
        item {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("STILE", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(piano.stile?.nome ?: "Nessuno stile scelto", color = Fm.Testo, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Pulsante("Cambia stile", viola = true) { sceltaStile = true }
                }
                Pulsante("Le mie tattiche (${mie.size}) · salva e carica", modifier = Modifier.fillMaxWidth()) { mieAperte = true }
                val st = piano.stile
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Etichetta(st?.intensita?.label ?: "Intensità —")
                    Etichetta(st?.complessita?.label ?: "Complessità —")
                    val gradi = remember(xi, formation, intesa, st) { Interpretazione.gradi(st, xi.ifEmpty { players.take(11) }, formation, intesa) }
                    val eff = if (gradi.isEmpty()) 50 else Math.round(gradi.map { it.second }.average() * 100).toInt()
                    Column(Modifier.weight(1f)) {
                        Text("INTERPRETAZIONE $eff%", color = Fm.Dim, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(Fm.Sfondo)) {
                            Box(Modifier.fillMaxWidth(eff / 100f).height(6.dp).background(if (eff >= 60) Fm.Verde else if (eff >= 45) Fm.Oro else Fm.Rosso))
                        }
                    }
                }
                val faticano = Interpretazione.gradi(st, xi, formation, intesa).filter { it.second < 0.42f }.sortedBy { it.second }.take(3)
                if (faticano.isNotEmpty()) Text("Fanno più fatica: " + faticano.joinToString(", ") { it.first.name.trim().substringAfterLast(' ') }, color = Fm.Oro, fontSize = 11.sp)
            }
        }
            piano.stile?.let { st ->
                if (st.pregi.isNotEmpty()) item { ValutazioneStaff(st) }
            }
        }
        2 -> PaginaFm {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FaseVista.values().forEach { f -> Scheda(f.label, fase == f, Modifier.weight(1f)) { fase = f } }
                }
            }
            item { ComeSiMuovono(postiMovimenti, fase == FaseVista.SENZA) { giocatoreId = it.id } }
            item { it.androcalcio.ui.components.PcAction(onClick = { lavagna = true }, modifier = Modifier.fillMaxWidth()) { Text("📋 Lavagna tattica: come si muove la squadra") } }
            item { it.androcalcio.ui.components.PcAction(onClick = onAllenaIntesa, modifier = Modifier.fillMaxWidth()) { Text("Allenamento di intesa (+${Intesa.PASSO_ALLENAMENTO} all'undici, ogni ${Intesa.GIORNI_ALLENAMENTO} giorni)") } }
            item { Text("Frecce: gialle con la palla, celesti senza palla. Terzino con la freccia: sale quando la palla è dalla sua parte.", color = Fm.Dim, fontSize = 11.sp) }
            item { Text("Linee di intesa: verde forte 70+, verde 50-69, giallo 30-49, tratteggiata sotto 30. Il numero è l'intesa tra i due. Cresce giocando insieme.", color = Fm.Dim, fontSize = 11.sp) }
            item { LegendaPallini() }
        }
        3 -> PaginaFm {
                val st = piano.stile
                item {
                    Griglia(listOf(
                        Istr("Stile dei passaggi", piano.passaggi.label, st != null && piano.passaggi != st.piano.passaggi) {
                            onPiano(piano.copy(passaggi = Passaggi.values().toList().prossimo(piano.passaggi)))
                        },
                        Istr("Ritmo di gioco", piano.ritmo.label, st != null && piano.ritmo != st.ritmo) {
                            onPiano(piano.copy(ritmo = Ritmo.values().toList().prossimo(piano.ritmo)))
                        },
                        Istr("Ampiezza in attacco", ampiezza.label, st != null && ampiezza != st.ampiezza) {
                            onAmpiezza(Ampiezza.values().toList().prossimo(ampiezza))
                        },
                        Istr("Transizione offensiva", piano.transizione.label, st != null && piano.transizione != st.piano.transizione) {
                            onPiano(piano.copy(transizione = Transizione.values().toList().prossimo(piano.transizione)))
                        },
                        Istr("Libertà di inventare", piano.creativita.label, st != null && piano.creativita != st.piano.creativita) {
                            onPiano(piano.copy(creativita = Creativita.values().toList().prossimo(piano.creativita)))
                        },
                        Istr("Costruzione portiere", piano.costruzione.label, st != null && piano.costruzione != st.piano.costruzione) {
                            onPiano(piano.copy(costruzione = CostruzionePortiere.values().toList().prossimo(piano.costruzione)))
                        },
                        Istr("Gioco sulle fasce", fasce.label, st != null && fasce != st.fasce) {
                            onFasce(Fasce.values().toList().prossimo(fasce))
                        }
                    ))
                }
                item { Text("Tocca una casella per cambiare il valore. Il punto giallo segna le modifiche rispetto allo stile.", color = Fm.Dim, fontSize = 11.sp) }
        }
        4 -> PaginaFm {
                val st = piano.stile
                item {
                    Griglia(listOf(
                        Istr("Linea difensiva", line.label, st != null && line != st.linea) {
                            onLine(DefLine.values().toList().prossimo(line))
                        },
                        Istr("Intensità del pressing", press.label, st != null && press != st.pressing) {
                            onPress(Pressing.values().toList().prossimo(press))
                        },
                        Istr("Primo pressing", piano.frequenza.label, st != null && piano.frequenza != st.piano.frequenza) {
                            onPiano(piano.copy(frequenza = FrequenzaPressing.values().toList().prossimo(piano.frequenza)))
                        },
                        Istr("Contrasti", piano.contrasti.label, st != null && piano.contrasti != st.piano.contrasti) {
                            onPiano(piano.copy(contrasti = Contrasti.values().toList().prossimo(piano.contrasti)))
                        },
                        Istr("Contropressing", if (piano.contropressing) "Sì" else "No", st != null && piano.contropressing != st.piano.contropressing) {
                            onPiano(piano.copy(contropressing = !piano.contropressing))
                        },
                        Istr("Portiere avversario", if (piano.bloccaPortiere) "Non costruisce" else "Libero", st != null && piano.bloccaPortiere != st.piano.bloccaPortiere) {
                            onPiano(piano.copy(bloccaPortiere = !piano.bloccaPortiere))
                        },
                        Istr("Trappola fuorigioco", if (trappola) "Sì" else "No", false) { onTrappola(!trappola) }
                    ))
                }
                item {
                    Text(
                        if (trappola && line != DefLine.ALTA) "La trappola del fuorigioco funziona solo con la linea alta."
                        else "Il pressing e la linea si cambiano anche in partita, dal comando Tattica.",
                        color = Fm.Dim, fontSize = 11.sp
                    )
                }
        }
        5 -> PaginaFm {
                val st = piano.stile
                item {
                    Griglia(listOf(
                        Istr("Schema calci piazzati", schema.label, st != null && schema != st.schema) {
                            onSchema(SchemaPiazzati.values().toList().prossimo(schema))
                        }
                    ))
                }
                item { Text(schema.descrizione, color = Fm.Dim, fontSize = 12.sp) }
            item { it.androcalcio.ui.components.PcAction(onClick = { schemiPiazzati = true }, modifier = Modifier.fillMaxWidth()) {
                Text(if (piazzati == null) "⚽ Calci piazzati: crea i tuoi schemi" else "⚽ Calci piazzati: ${piazzati.angolo.nome.lowercase()} · ${piazzati.punizione.nome.lowercase()}") } }
        }
        else -> altro?.invoke()
        }
    }
}

/** Una pagina della tattica: se non ci sta tutta scorre in giù. */
@Composable
private fun PaginaFm(contenuto: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
    LazyColumn(Modifier.fillMaxSize().background(Fm.Sfondo), contentPadding = PaddingValues(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = contenuto)
}

// ------------------------------------------------------------------ pezzi piccoli

/** Legenda dei pallini sulle carte dei giocatori: quanto bene sanno fare il ruolo in cui sono schierati (Marco 09/12). */
@Composable
private fun LegendaPallini() {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("PALLINI SULLE CARTE: quanto sa fare il ruolo", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        listOf(
            Color(0xFF43D17A) to "Verde: ruolo naturale o ottimo (affinità 80 o più).",
            Color(0xFFFFC928) to "Giallo: lo sa fare, ma non al meglio (affinità 50-79).",
            Color(0xFFFF4A3D) to "Rosso: fuori ruolo o ruolo sconosciuto (sotto 50): rende meno."
        ).forEach { (c, t) ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(Modifier.size(9.dp).clip(CircleShape).background(c).border(0.5.dp, Color.Black, CircleShape))
                Text(t, color = Fm.Testo, fontSize = 11.sp)
            }
        }
        Text("Tocca un giocatore e cambia il ruolo, oppure fagli imparare un ruolo nuovo con l'allenamento.", color = Fm.Dim, fontSize = 10.sp)
    }
}

@Composable
private fun Pulsante(testo: String, viola: Boolean = false, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).background(if (viola) Fm.Viola else Fm.CartaAlta)
            .border(1.dp, if (viola) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick).padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { Text(testo, color = Fm.Testo, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1) }
}

@Composable
private fun Etichetta(testo: String) {
    Text(
        testo, Modifier.clip(RoundedCornerShape(4.dp)).background(Fm.CartaAlta).border(1.dp, Fm.Bordo, RoundedCornerShape(4.dp))
            .padding(horizontal = 6.dp, vertical = 3.dp),
        color = Fm.Testo, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1
    )
}

@Composable
private fun Scheda(testo: String, scelta: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.clip(RoundedCornerShape(6.dp)).background(if (scelta) Fm.Viola else Fm.Carta)
            .border(1.dp, if (scelta) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) { Text(testo, color = Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, textAlign = TextAlign.Center) }
}

private class Istr(val titolo: String, val valore: String, val modificata: Boolean, val onClick: () -> Unit)

/** Caselle delle istruzioni, due per riga. */
@Composable
private fun Griglia(caselle: List<Istr>) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        caselle.chunked(2).forEach { riga ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                riga.forEach { c ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(8.dp)).background(Fm.Carta)
                            .border(1.dp, if (c.modificata) Fm.Oro else Fm.Bordo, RoundedCornerShape(8.dp))
                            .clickable(onClick = c.onClick).padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(c.titolo.uppercase(), Modifier.weight(1f), color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            if (c.modificata) Box(Modifier.size(7.dp).clip(RoundedCornerShape(4.dp)).background(Fm.Oro))
                        }
                        Text(c.valore, color = Fm.Testo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, maxLines = 2)
                    }
                }
                if (riga.size == 1) Box(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ValutazioneStaff(st: StileTattico) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text("VALUTAZIONE STAFF", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        st.pregi.forEach { Text("+  $it", color = Fm.Verde, fontSize = 13.sp) }
        st.rischi.forEach { Text("−  $it", color = Fm.Rosso, fontSize = 13.sp) }
    }
}

// ------------------------------------------------------------------ campo

@Composable
private fun CampoFm(xi: List<Player>, formation: Formation, piano: PianoTattico, line: DefLine, fase: FaseVista,
                    intesa: Map<Pair<Long, Long>, Int>, istruzioni: Istruzioni.Dati, onGiocatore: (Player) -> Unit, onScambiaPosti: (Player, Player) -> Unit,
                    onZona: (Player, Int, Int, String) -> Unit = { _, _, _, _ -> },
                    onModuloAuto: (Formation) -> Unit = {},
                    panchina: List<Player> = emptyList(), movimenti: List<MovimentiRuolo.Posto> = emptyList(), onEntra: (Player, Player) -> Unit = { _, _ -> }) {
    val coords = formation.coords()
    // Senza palla la squadra si abbassa: tanto più quanto più bassa è la linea difensiva
    val calo = when (line) { DefLine.BASSA -> 0.09f; DefLine.MEDIA -> 0.05f; DefLine.ALTA -> 0.02f }
    // Posizione di ogni giocatore nel campo: xf = fraction della larghezza, yf = fraction dell'altezza
    val punti = xi.mapIndexedNotNull { i, p ->
        val c = coords.getOrNull(i) ?: return@mapIndexedNotNull null
        var yf = 0.88f - (c.first - 0.05f) / 0.41f * 0.74f
        if (fase == FaseVista.SENZA && p.role != "P") yf = (yf + calo).coerceAtMost(0.80f)
        if (fase == FaseVista.POSSESSO && p.role != "P") yf = (yf - 0.02f).coerceAtLeast(0.06f)
        var xf = c.second
        val conPalla = TacticalRoles.assigned(p)
        val senza = piano.ruoliNonPoss[p.id] ?: conPalla
        if (fase == FaseVista.SENZA && senza != conPalla) {
            val (dd, dw) = PostoRuolo.spostamento(conPalla, senza)
            yf = (yf - dd * 0.8f).coerceIn(0.06f, 0.82f); xf = (xf + dw * 0.8f).coerceIn(0.08f, 0.92f)
        }
        // Posizione libera: il pallino si sposta di 0,08 in altezza e 0,12 in larghezza per passo
        istruzioni.libera[p.id]?.let { (dy, dx) ->
            yf = (yf - dy * 0.08f).coerceIn(0.06f, 0.86f); xf = (xf + dx * 0.12f).coerceIn(0.08f, 0.92f)
        }
        Triple(p, xf, yf)
    }
    // Trascinamento: solo con la palla e in possesso (senza palla i ruoli sono quelli dell'altra fase)
    val trascinabile = fase != FaseVista.SENZA
    var trascinato by remember { mutableStateOf<Long?>(null) }
    var spostamento by remember { mutableStateOf(Offset.Zero) }
    var misura by remember { mutableStateOf(IntSize.Zero) }
    // Panchina: chi è scelto col tocco, chi è trascinato e dove si trova il campo sullo schermo
    var scelto by remember { mutableStateOf<Long?>(null) }
    var dallaPanca by remember { mutableStateOf<Long?>(null) }
    var trascinoPanca by remember { mutableStateOf(Offset.Zero) }
    val origineCampo = remember { arrayOf(Offset.Zero) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(0.78f).onSizeChanged { misura = it }
        .onGloballyPositioned { origineCampo[0] = it.positionInRoot() }
        .clip(RoundedCornerShape(8.dp)).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp))) {
        val w = maxWidth; val h = maxHeight
        Canvas(Modifier.matchParentSize()) {
            val strisce = 10
            for (i in 0 until strisce) drawRect(if (i % 2 == 0) Fm.VerdeCampo else Fm.VerdeCampo2, Offset(0f, size.height * i / strisce), Size(size.width, size.height / strisce + 1f))
            val l = Color.White.copy(alpha = 0.55f); val st = Stroke(2.5f)
            drawRect(l, Offset(size.width * 0.04f, size.height * 0.02f), Size(size.width * 0.92f, size.height * 0.96f), style = st)
            drawLine(l, Offset(size.width * 0.04f, size.height * 0.5f), Offset(size.width * 0.96f, size.height * 0.5f), 2.5f)
            drawCircle(l, size.width * 0.12f, Offset(size.width / 2, size.height * 0.5f), style = st)
            drawRect(l, Offset(size.width * 0.27f, size.height * 0.02f), Size(size.width * 0.46f, size.height * 0.15f), style = st)
            drawRect(l, Offset(size.width * 0.27f, size.height * 0.83f), Size(size.width * 0.46f, size.height * 0.15f), style = st)
            // Linee di intesa sempre visibili: verdi se buona, gialle se media, tratteggiate grigie se manca
            val pos = punti.associate { it.first.id to Offset(size.width * it.second, size.height * it.third) }
            val pnt = punti.map { Intesa.Punto(it.first.id, it.first.role, it.second, it.third) }
            Intesa.collegamenti(pnt, intesa).sortedBy { it.third }.forEach { (a, b, v) ->
                val pa = pos[a] ?: return@forEach; val pb = pos[b] ?: return@forEach
                when {
                    v >= 70 -> drawLine(Color(0xFF1FA34A), pa, pb, 6f * density / 2f, cap = StrokeCap.Round)
                    v >= 50 -> drawLine(Color(0xFF9BE07A), pa, pb, 4f * density / 2f, cap = StrokeCap.Round)
                    v >= 30 -> drawLine(Color(0xFFFFD54F), pa, pb, 2.5f * density / 2f, cap = StrokeCap.Round)
                    else -> drawLine(Color.White.copy(alpha = 0.35f), pa, pb, 1.5f * density / 2f,
                        pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
                }
            }
            // Frecce dei movimenti (25/12): gialle con la palla, celesti senza
            movimenti.forEach { m -> pos[m.p.id]?.let { c -> frecciaMovimento(c, m.mossa, fase == FaseVista.SENZA) } }
        }
        // Valore dell'intesa a metà di ogni linea
        run {
            val pnt = punti.map { Intesa.Punto(it.first.id, it.first.role, it.second, it.third) }
            val xy = punti.associate { it.first.id to (it.second to it.third) }
            Intesa.collegamenti(pnt, intesa).forEach { (a, b, v) ->
                val pa = xy[a] ?: return@forEach; val pb = xy[b] ?: return@forEach
                Text("$v", Modifier.offset(x = w * (pa.first + pb.first) / 2 - 8.dp, y = h * (pa.second + pb.second) / 2 - 7.dp),
                    color = Color.White.copy(alpha = 0.85f), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }
        punti.forEach { (p, xf, yf) ->
            val conPalla = TacticalRoles.assigned(p)
            val senza = piano.ruoliNonPoss[p.id] ?: conPalla
            val conIstr = piano.istrGioc[p.id].orEmpty().isNotEmpty() || istruzioni.haIstruzioni(p.id)
            val segno = (if (p.id in istruzioni.marca) "M" else "") +
                when { (istruzioni.libera[p.id]?.first ?: 0) > 0 -> "▲"; (istruzioni.libera[p.id]?.first ?: 0) < 0 -> "▼"; else -> "" }
            val mostrato = if (fase == FaseVista.SENZA) senza else conPalla
            val etichetta = (if (fase == FaseVista.COMBINATA && senza != conPalla) "$conPalla/$senza" else mostrato) +
                if (segno.isNotEmpty()) " $segno" else ""
            val inTrascino = trascinato == p.id
            Box(
                Modifier.offset(x = w * xf - 31.dp, y = h * yf - 24.dp).width(62.dp).zIndex(if (inTrascino) 1f else 0f)
                    .graphicsLayer {
                        translationX = if (inTrascino) spostamento.x else 0f
                        translationY = if (inTrascino) spostamento.y else 0f
                    }
                    .then(
                        if (trascinabile) Modifier.pointerInput(p.id, xf, yf) {
                            detectDragGestures(
                                onDragStart = { trascinato = p.id; spostamento = Offset.Zero },
                                onDrag = { change, quanto -> change.consume(); spostamento += quanto },
                                onDragEnd = {
                                    val larg = misura.width.toFloat().coerceAtLeast(1f)
                                    val alt = misura.height.toFloat().coerceAtLeast(1f)
                                    val dx = xf + spostamento.x / larg
                                    val dy = yf + spostamento.y / alt
                                    // Lasciato vicino a un altro giocatore: i due si scambiano la posizione
                                    val vicino = punti.filter { it.first.id != p.id }
                                        .minByOrNull { hypot(it.second - dx, it.third - dy) }
                                    // Scambio solo se lo lasci proprio sopra la carta di un altro; altrimenti va dove lo lasci, ovunque nel campo
                                    if (vicino != null && kotlin.math.abs(vicino.second - dx) < 0.08f && kotlin.math.abs(vicino.third - dy) < 0.05f) {
                                        onScambiaPosti(p, vicino.first)
                                    } else if (p.role != "P") {
                                        // Lasciato in una zona libera: resta lì (posizione libera a passi) e prende il ruolo di quella zona
                                        val base = punti.firstOrNull { it.first.id == p.id }
                                        if (base != null) {
                                            val lib = istruzioni.libera[p.id] ?: (0 to 0)
                                            // posizione "di base" del pallino senza lo spostamento libero già applicato
                                            val bx0 = base.second - lib.second * 0.12f
                                            val by0 = base.third + lib.first * 0.08f
                                            val ndy = Math.round((by0 - dy) / 0.08f).coerceIn(-Istruzioni.DY_MAX, Istruzioni.DY_MAX)
                                            val ndx = Math.round((dx - bx0) / 0.12f).coerceIn(-Istruzioni.DX_MAX, Istruzioni.DX_MAX)
                                            // ruolo della zona: il più vicino alla posizione lasciata (profondità da yf, larghezza da xf)
                                            val prof = 0.05f + (0.88f - dy.coerceIn(0.14f, 0.88f)) / 0.74f * 0.67f
                                            val larg = dx.coerceIn(0.08f, 0.92f)
                                            val zona = listOf("TS", "TD", "DC", "MED", "REG", "INT", "FS", "FD", "MP", "ES", "AS", "AD", "CA")
                                                .minByOrNull { r -> PostoRuolo.punto(r).let { hypot(it.first - prof, (it.second - larg) * 0.8f) } }
                                            // Modulo automatico come FM: dalle nuove posizioni dei 10 di movimento
                                            val gioc = punti.filter { it.first.role != "P" }.map { (q, qx, qy) ->
                                                if (q.id == p.id) ModuloAuto.profondita(dy) to dx.coerceIn(0.05f, 0.95f)
                                                else ModuloAuto.profondita(qy) to qx }
                                            val nuovo = ModuloAuto.riconosci(gioc, formation)
                                            if (nuovo != formation) {
                                                onZona(p, 0, 0, zona ?: TacticalRoles.assigned(p))   // il posto nuovo lo dà il modulo
                                                onModuloAuto(nuovo)
                                            } else onZona(p, ndy, ndx, zona ?: TacticalRoles.assigned(p))
                                        }
                                    }
                                    trascinato = null; spostamento = Offset.Zero
                                },
                                onDragCancel = { trascinato = null; spostamento = Offset.Zero }
                            )
                        } else Modifier
                    )
            ) {
                ChipGiocatore(p, etichetta, mostrato, if (p.role == "P") coloreLinea("POR") else coloreLinea(mostrato), conIstr,
                    affinita = if (p.role == "P") 100 else (if (conPalla == p.pos) 100 else it.androcalcio.engine.RuoliExtra.affinita(p, conPalla) ?: 0)) {
                    val entra = panchina.firstOrNull { it.id == scelto }
                    if (entra != null) { scelto = null; onEntra(entra, p) } else onGiocatore(p)
                }
            }
        }
    }
    if (panchina.isNotEmpty()) {
        Text("PANCHINA · trascina sul campo, oppure tocca e poi tocca chi esce", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        panchina.chunked(5).forEach { fila ->
            Row(Modifier.fillMaxWidth().zIndex(if (fila.any { it.id == dallaPanca }) 1f else 0f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                fila.forEach { q ->
                    val origine = remember(q.id) { arrayOf(Offset.Zero, Offset.Zero) }   // posizione e metà misura
                    val inTrascino = dallaPanca == q.id
                    Box(Modifier.weight(1f).zIndex(if (inTrascino) 1f else 0f)
                        .onGloballyPositioned { origine[0] = it.positionInRoot(); origine[1] = Offset(it.size.width / 2f, it.size.height / 2f) }
                        .graphicsLayer {
                            translationX = if (inTrascino) trascinoPanca.x else 0f
                            translationY = if (inTrascino) trascinoPanca.y else 0f
                        }
                        .border(2.dp, if (scelto == q.id) Fm.Verde else Color.Transparent, RoundedCornerShape(4.dp))
                        .pointerInput(q.id, punti, misura) {
                            detectDragGestures(
                                onDragStart = { dallaPanca = q.id; trascinoPanca = Offset.Zero },
                                onDrag = { change, quanto -> change.consume(); trascinoPanca += quanto },
                                onDragEnd = {
                                    val rilascio = origine[0] + origine[1] + trascinoPanca - origineCampo[0]
                                    val dx = rilascio.x / misura.width.coerceAtLeast(1)
                                    val dy = rilascio.y / misura.height.coerceAtLeast(1)
                                    punti.minByOrNull { hypot(it.second - dx, it.third - dy) }
                                        ?.takeIf { kotlin.math.abs(it.second - dx) < 0.11f && kotlin.math.abs(it.third - dy) < 0.08f }
                                        ?.let { onEntra(q, it.first) }
                                    dallaPanca = null; scelto = null; trascinoPanca = Offset.Zero
                                },
                                onDragCancel = { dallaPanca = null; trascinoPanca = Offset.Zero }
                            )
                        }
                    ) {
                        ChipGiocatore(q, q.pos.ifEmpty { q.role }, q.pos, coloreLinea(if (q.role == "P") "POR" else q.pos), false) {
                            scelto = if (scelto == q.id) null else q.id
                        }
                    }
                }
                repeat(5 - fila.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
    }
}

/** Freccia che parte dal bordo della carta: su o giù quanto sale o scende, di lato se si allarga o si accentra, curva se taglia dentro. */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.frecciaMovimento(c: Offset, m: MovimentiRuolo.Mossa, senza: Boolean) {
    val su = if (senza) m.dx else m.ax; val fuori = if (senza) m.dy else m.ay; val taglio = if (senza) 0f else m.taglio
    if (kotlin.math.abs(su) < 0.03f && kotlin.math.abs(fuori) < 0.04f && taglio > -0.04f) return
    val lato = if (c.x >= size.width / 2) 1f else -1f
    val mezza = 26f * density
    val passo = (su * 0.95f).let { if (kotlin.math.abs(it) < 0.045f) 0.045f * (if (it < 0f) -1f else 1f) else it.coerceIn(-0.11f, 0.13f) }
    val inizio = Offset(c.x, if (passo >= 0f) c.y - mezza else c.y + mezza)
    val meta = Offset((c.x + lato * fuori * size.width * 0.9f).coerceIn(12f * density, size.width - 12f * density), inizio.y - passo * size.height * 0.6f)
    val fine = Offset((c.x + lato * (fuori + taglio) * size.width * 0.9f).coerceIn(10f * density, size.width - 10f * density), (inizio.y - passo * size.height).coerceIn(8f * density, size.height - 8f * density))
    val colore = if (senza) Color(0xFF7FD4FF) else Fm.Oro
    val via = androidx.compose.ui.graphics.Path().apply { moveTo(inizio.x, inizio.y); quadraticBezierTo(meta.x, meta.y, fine.x, fine.y) }
    drawPath(via, Color.Black.copy(alpha = 0.45f), style = Stroke(5f * density, cap = StrokeCap.Round))
    drawPath(via, colore, style = Stroke(3f * density, cap = StrokeCap.Round))
    // punta, nella direzione d'arrivo
    val da = if (hypot(fine.x - meta.x, fine.y - meta.y) > 4f) meta else inizio
    val l = hypot(fine.x - da.x, fine.y - da.y).coerceAtLeast(1f); val ux = (fine.x - da.x) / l; val uy = (fine.y - da.y) / l; val k = 8f * density
    drawPath(androidx.compose.ui.graphics.Path().apply {
        moveTo(fine.x + ux * k * 0.7f, fine.y + uy * k * 0.7f)
        lineTo(fine.x - ux * k * 0.5f - uy * k * 0.75f, fine.y - uy * k * 0.5f + ux * k * 0.75f)
        lineTo(fine.x - ux * k * 0.5f + uy * k * 0.75f, fine.y - uy * k * 0.5f - ux * k * 0.75f); close()
    }, colore)
}

/** Elenco di chi si muove e come: compito scelto da te o previsto dallo stile. */
@Composable
private fun ComeSiMuovono(posti: List<MovimentiRuolo.Posto>, senza: Boolean, onTocca: (Player) -> Unit) {
    val righe = posti.map { it to MovimentiRuolo.parole(it.mossa, !senza) }.filter { it.second.isNotEmpty() }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(if (senza) "COME SI MUOVONO SENZA PALLA" else "COME SI MUOVONO CON LA PALLA", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        if (righe.isEmpty()) Text("Nessun movimento particolare: scegli uno stile, oppure tocca un giocatore e dagli un compito.", color = Fm.Dim, fontSize = 12.sp)
        righe.forEach { (m, cosa) ->
            Row(Modifier.fillMaxWidth().clickable { onTocca(m.p) }, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(m.p.name.trim().substringAfterLast(' '), Modifier.width(84.dp), color = Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Column(Modifier.weight(1f)) {
                    Compiti.trova(m.compito)?.let { Text(it.nome, color = if (m.scelto) Fm.Verde else Fm.Oro, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    cosa.forEach { Text(it, color = Fm.Testo, fontSize = 11.sp) }
                }
            }
        }
        Text("In giallo i compiti previsti dallo stile, in verde quelli scelti da te. Più la squadra interpreta bene, più li segue.", color = Fm.Dim, fontSize = 10.sp)
    }
}

/** Domanda dopo un cambio di stile o modulo (25/12): i titolari cambiano solo se dici sì. */
@Composable
internal fun DomandaCambi(cambi: List<Lineup.Cambio>, modulo: Formation, onRisposta: (Boolean) -> Unit) {
    Dialog(onDismissRequest = { onRisposta(false) }) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Fm.Sfondo).border(1.dp, Fm.Bordo, RoundedCornerShape(10.dp))
            .padding(14.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Cambio i titolari?", color = Fm.Testo, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("Modulo: ${modulo.label}", color = Fm.Oro, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text("Qualcuno giocherebbe fuori ruolo, ma in panchina c'è chi sa farlo.", color = Fm.Dim, fontSize = 13.sp)
            cambi.forEach { c ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(Triple("Esce", c.esce, Fm.Rosso), Triple("Entra", c.entra, Fm.Verde)).forEach { (verbo, p, colore) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(verbo, Modifier.width(48.dp), color = colore, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                            Text(p.name, Modifier.weight(1f), color = Fm.Testo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text(TacticalRoles.label(p.pos.ifEmpty { p.role }), color = Fm.Dim, fontSize = 12.sp)
                        }
                    }
                }
            }
            Pulsante("Sì, cambia", viola = true, modifier = Modifier.fillMaxWidth()) { onRisposta(true) }
            Pulsante("No, lascia così", modifier = Modifier.fillMaxWidth()) { onRisposta(false) }
        }
    }
}

@Composable
private fun ChipGiocatore(p: Player, etichetta: String, ruoloStelle: String, colore: Color, conIstr: Boolean, affinita: Int = 100, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(Fm.Carta).border(1.dp, Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth().background(colore)) {
            Text(etichetta + if (conIstr) " •" else "", Modifier.fillMaxWidth().padding(vertical = 1.dp), color = Color.White, fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center, maxLines = 1)
            // Pallino dell'affinità con il ruolo in campo (Marco 09/12): verde naturale/ottimo, giallo lo sa fare, rosso fuori ruolo
            Box(Modifier.align(Alignment.CenterEnd).padding(end = 3.dp).size(7.dp).clip(CircleShape)
                .background(when { affinita >= 80 -> Color(0xFF43D17A); affinita >= 50 -> Color(0xFFFFC928); else -> Color(0xFFFF4A3D) })
                .border(0.5.dp, Color.Black, CircleShape))
        }
        Stelle(mezzeStelle(p, ruoloStelle), 8.sp, Fm.Oro)
        Text(p.name.substringAfterLast(' '), Modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 1.dp), color = Fm.Testo, fontSize = 9.sp,
            fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

// ------------------------------------------------------------------ scelta ruolo

/**
 * Ruolo di un giocatore, con la palla e senza: elenco dei ruoli che conosce con le stelle, ruoli che può imparare,
 * attributi chiave del ruolo scelto e compito (solo con la palla).
 */
@Composable
private fun DialogRuolo(
    p: Player, piano: PianoTattico, faseIniziale: Int,
    onChiudi: () -> Unit,
    onRoleConPalla: (Player, String) -> Unit,
    onRoleSenzaPalla: (Player, String) -> Unit,
    onCompito: (Player, String) -> Unit,
    onIstr: (Player, IstrGiocatore) -> Unit,
    istruzioni: Istruzioni.Dati = Istruzioni.Dati(),
    avversari: List<Player> = emptyList(),
    onMarca: (Player, Long?) -> Unit = { _, _ -> },
    onLibera: (Player, Int, Int) -> Unit = { _, _, _ -> },
    alternative: List<Player> = emptyList(),
    onScambia: (Player) -> Unit = {}
) {
    var fase by remember { mutableStateOf(faseIniziale) }
    val conPalla = TacticalRoles.assigned(p)
    val senza = piano.ruoliNonPoss[p.id] ?: conPalla
    val attivo = if (fase == 0) conPalla else senza
    val conosciuti = TacticalRoles.options(p)
    val noti = conosciuti.map { it.first }.toSet()
    val daImparare = (TacticalRoles.AFFINI[p.pos].orEmpty() + TacticalRoles.DA_IMPARARE[p.pos].orEmpty()).filter { it.first !in noti }

    Dialog(onDismissRequest = onChiudi) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Fm.Sfondo).border(1.dp, Fm.Bordo, RoundedCornerShape(10.dp))
                .padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(p.name + "  ⓘ", Modifier.apriScheda(p), color = Fm.Testo, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
            Text("${TacticalRoles.label(p.pos)} naturale · età ${p.age} · media ${p.overall}", color = Fm.Dim, fontSize = 12.sp)
            // Alternative dalla rosa per questo posto, ordinate per stelle nel ruolo (come in FM)
            val compatibili = alternative.map { it to mezzeStelle(it, conPalla) }
                .filter { (q, m) -> (q.role == "P") == (p.role == "P") && (m >= 4 || q.role == p.role) }.sortedByDescending { it.second }.take(6)
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("ALTERNATIVE COME ${TacticalRoles.label(conPalla).uppercase()} (tocca per farlo entrare)", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                if (compatibili.isEmpty()) Text("Nessun altro giocatore disponibile adatto a questo ruolo.", color = Fm.Dim, fontSize = 12.sp)
                Row(Modifier.fillMaxWidth().padding(bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ora: ${p.name}", Modifier.weight(1f), color = Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Stelle(mezzeStelle(p, conPalla), 12.sp, Fm.Oro)
                }
                compatibili.forEach { (q, m) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(if (m > mezzeStelle(p, conPalla)) Fm.Verde.copy(alpha = 0.18f) else Fm.CartaAlta)
                        .clickable { onScambia(q) }.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(q.name + " ⓘ", Modifier.apriScheda(q), color = Fm.Testo, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Text("${TacticalRoles.label(q.pos.ifEmpty { q.role })} · media ${q.overall} · forma ${q.condition}%", color = Fm.Dim, fontSize = 11.sp)
                        }
                        Stelle(m, 12.sp, Fm.Oro)
                        Text(" ⇄", color = Fm.Verde, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Scheda("Ruolo con la palla", fase == 0, Modifier.weight(1f)) { fase = 0 }
                Scheda("Ruolo senza palla", fase == 1, Modifier.weight(1f)) { fase = 1 }
            }
            conosciuti.forEach { (r, a) ->
                RigaRuolo(TacticalRoles.label(r), "$a%", mezzeStelle(p, r), r == attivo, noto = true) {
                    if (fase == 0) onRoleConPalla(p, if (r == p.pos) "" else r)
                    else onRoleSenzaPalla(p, if (r == conPalla) "" else r)
                }
            }
            if (daImparare.isNotEmpty()) {
                Text("RUOLI DA IMPARARE (allenamento)", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                daImparare.forEach { (r, a) ->
                    RigaRuolo(TacticalRoles.label(r), "fino al $a%", 1, false, noto = false) {}
                }
            }
            // Attributi chiave del ruolo scelto
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row {
                    Text("ATTRIBUTI CHIAVE", Modifier.weight(1f), color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(TacticalRoles.label(attivo).uppercase(), color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                RuoliFm.attributiChiave(attivo).forEach { (nome, f) ->
                    val v = f(p)
                    Row {
                        Text(nome, Modifier.weight(1f), color = Fm.Testo, fontSize = 13.sp)
                        Text("$v", color = coloreAttributo(v), fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            // Compito di ruolo: solo con la palla
            if (fase == 0) {
                val compiti = Compiti.perRuolo(conPalla)
                if (compiti.isNotEmpty()) {
                    Text("COMPITO (bonus del 3% nel ruolo)", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    compiti.forEach { c ->
                        val on = p.compito == c.codice
                        Text(
                            c.nome, Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(if (on) Fm.Viola else Fm.Carta)
                                .border(1.dp, if (on) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
                                .clickable { onCompito(p, if (on) "" else c.codice) }.padding(horizontal = 10.dp, vertical = 7.dp),
                            color = Fm.Testo, fontSize = 13.sp, fontWeight = FontWeight.Bold
                        )
                    }
                    Compiti.trova(p.compito)?.let { Text(it.descrizione, color = Fm.Dim, fontSize = 12.sp) }
                    if (p.compito.isEmpty()) Text("Senza un compito fa quello che prevede lo stile. In partita si muove come dice il compito.", color = Fm.Dim, fontSize = 12.sp)
                }
            } else {
                Text("Un ruolo senza palla più congeniale rende la difesa un po' più solida (al massimo +8%).", color = Fm.Dim, fontSize = 12.sp)
            }
            // Istruzioni per il singolo giocatore
            Text("ISTRUZIONI GIOCATORE", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            val mie = piano.istrGioc[p.id].orEmpty()
            IstrGiocatore.GRUPPI.forEach { g ->
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    IstrGiocatore.values().filter { it.gruppo == g }.forEach { i ->
                        val on = i in mie
                        Text(
                            i.label, Modifier.clip(RoundedCornerShape(6.dp)).background(if (on) Fm.Viola else Fm.Carta)
                                .border(1.dp, if (on) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
                                .clickable { onIstr(p, i) }.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                    }
                }
            }
            mie.forEach { Text("•  ${it.label}: ${it.descrizione}", color = Fm.Dim, fontSize = 11.sp) }
            if (p.role != "P") {
                // Marcatura a uomo: un avversario preciso (al massimo 2 marcatori)
                Text("MARCATURA A UOMO", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                val marcato = istruzioni.marca[p.id]
                if (avversari.isEmpty()) Text("Nessun avversario in vista: il prossimo incontro di campionato non è ancora noto.", color = Fm.Dim, fontSize = 12.sp)
                else {
                    val pieno = marcato == null && istruzioni.marca.size >= Istruzioni.MAX_MARCATORI
                    if (pieno) Text("Hai già ${Istruzioni.MAX_MARCATORI} marcatori: togline uno per sceglierne un altro.", color = Fm.Rosso, fontSize = 12.sp)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Nessuno", Modifier.clip(RoundedCornerShape(6.dp)).background(if (marcato == null) Fm.Viola else Fm.Carta)
                                .border(1.dp, if (marcato == null) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
                                .clickable { onMarca(p, null) }.padding(horizontal = 10.dp, vertical = 6.dp),
                            color = Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1
                        )
                        avversari.forEach { a ->
                            val on = marcato == a.id
                            Text(
                                "${a.role} ${a.name.substringAfterLast(' ')} ${a.overall}",
                                Modifier.clip(RoundedCornerShape(6.dp)).background(if (on) Fm.Viola else Fm.Carta)
                                    .border(1.dp, if (on) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
                                    .clickable(enabled = !pieno) { onMarca(p, a.id) }.padding(horizontal = 10.dp, vertical = 6.dp),
                                color = if (pieno) Fm.Dim else Fm.Testo, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1
                            )
                        }
                    }
                    if (marcato != null) Text("Segue ${avversari.firstOrNull { it.id == marcato }?.name ?: "l'avversario scelto"} per tutta la partita: lui rende un po' meno, tu meno in attacco.", color = Fm.Dim, fontSize = 11.sp)
                }
                // Posizione libera: griglia avanti/indietro e sinistra/destra
                Text("POSIZIONE LIBERA (tocca la casella; quella al centro = posizione del modulo)", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                val (cy, cx) = istruzioni.libera[p.id] ?: (0 to 0)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (dy in Istruzioni.DY_GRIGLIA downTo -Istruzioni.DY_GRIGLIA) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(when (dy) { Istruzioni.DY_GRIGLIA -> "Avanti"; -Istruzioni.DY_GRIGLIA -> "Indietro"; else -> "" }, Modifier.width(54.dp).align(Alignment.CenterVertically), color = Fm.Dim, fontSize = 10.sp)
                            for (dx in -Istruzioni.DX_GRIGLIA..Istruzioni.DX_GRIGLIA) {
                                val on = dy == cy && dx == cx
                                Text(
                                    when { dy == 0 && dx == 0 -> "●"; on -> "✔"; else -> "" },
                                    Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(if (on) Fm.Viola else Fm.Carta)
                                        .border(1.dp, if (on) Fm.Viola else Fm.Bordo, RoundedCornerShape(6.dp))
                                        .clickable { onLibera(p, dy, dx) }.padding(vertical = 8.dp),
                                    color = Fm.Testo, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    Row { Spacer(Modifier.width(54.dp)); Text("Sinistra", Modifier.weight(1f), color = Fm.Dim, fontSize = 10.sp); Text("Destra", Modifier.weight(1f), color = Fm.Dim, fontSize = 10.sp, textAlign = TextAlign.End) }
                }
            }
            Pulsante("Chiudi", viola = true, modifier = Modifier.fillMaxWidth(), onClick = onChiudi)
        }
    }
}

@Composable
private fun RigaRuolo(nome: String, dettaglio: String, mezze: Int, scelto: Boolean, noto: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(if (scelto) Fm.CartaAlta else Fm.Carta)
            .border(1.dp, if (scelto) Fm.Verde else Fm.Bordo, RoundedCornerShape(6.dp))
            .then(if (noto) Modifier.clickable(onClick = onClick) else Modifier).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(Modifier.size(14.dp).clip(RoundedCornerShape(7.dp)).border(2.dp, if (scelto) Fm.Verde else Fm.Dim, RoundedCornerShape(7.dp))
            .background(if (scelto) Fm.Verde else Color.Transparent))
        Column(Modifier.weight(1f)) {
            Text(nome, color = if (noto) Fm.Testo else Fm.Dim, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text(dettaglio, color = Fm.Dim, fontSize = 11.sp)
        }
        if (noto) Stelle(mezze, 12.sp, Fm.Oro)
    }
}

// ------------------------------------------------------------------ scelta stile

/** Gli stili: etichette, pregi e rischi dello staff, istruzioni con e senza palla. I tre che la squadra interpreta meglio sono consigliati. */
@Composable
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
private fun DialogStili(xi: List<Player>, formazione: Formation, intesa: Map<Pair<Long, Long>, Int>, attuale: StileTattico?, onChiudi: () -> Unit, onUsa: (StileTattico) -> Unit) {
    var scelto by remember { mutableStateOf(attuale ?: StileTattico.CONTROLLO_POSSESSO) }
    val punteggi = remember(xi, formazione, intesa) { StileTattico.values().filter { it != StileTattico.TABULA_RASA }.associateWith { Interpretazione.percento(it, xi, formazione, intesa) } }
    val consigliati = punteggi.entries.sortedByDescending { it.value }.take(3).map { it.key }.toSet()

    Dialog(onDismissRequest = onChiudi) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Fm.Sfondo).border(1.dp, Fm.Bordo, RoundedCornerShape(10.dp))
                .padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Crea nuova tattica: scegli uno stile", color = Fm.Testo, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("Lo stile imposta un pacchetto di istruzioni. Dopo puoi cambiare tutto.", color = Fm.Dim, fontSize = 12.sp)
            Text("Interpretazione: quanto la squadra sa giocarlo. Conta la bravura, l'intesa e il posto giusto.", color = Fm.Dim, fontSize = 12.sp)
            StileTattico.values().forEach { s ->
                val on = s == scelto
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(if (on) Fm.CartaAlta else Fm.Carta)
                        .border(1.dp, if (on) Fm.Viola else Fm.Bordo, RoundedCornerShape(8.dp))
                        .clickable { scelto = s }.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(s.nome, Modifier.weight(1f), color = Fm.Testo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                        if (s in consigliati) Text("CONSIGLIATO", color = Fm.Verde, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        if (s == attuale) Text("IN USO", color = Fm.Oro, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    androidx.compose.foundation.layout.FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        s.intensita?.let { Etichetta(it.label) }
                        s.complessita?.let { Etichetta(it.label) }
                        if (s != StileTattico.TABULA_RASA) Etichetta("Interpretazione ${punteggi[s] ?: 50}%")
                    }
                    Text(s.sintesi, color = Fm.Dim, fontSize = 12.sp)
                    if (on && s != StileTattico.TABULA_RASA) {
                        s.pregi.forEach { Text("+  $it", color = Fm.Verde, fontSize = 12.sp) }
                        s.rischi.forEach { Text("−  $it", color = Fm.Rosso, fontSize = 12.sp) }
                        Text("IN POSSESSO", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        s.istruzioniInPossesso().forEach { Text("•  $it", color = Fm.Testo, fontSize = 12.sp) }
                        Text("NON IN POSSESSO", color = Fm.Dim, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        s.istruzioniSenzaPalla().forEach { Text("•  $it", color = Fm.Testo, fontSize = 12.sp) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pulsante("Annulla", modifier = Modifier.weight(1f), onClick = onChiudi)
                Pulsante("Usa questo stile", viola = true, modifier = Modifier.weight(1f)) { onUsa(scelto) }
            }
        }
    }
}


// ------------------------------------------------------------------ le mie tattiche

/** Tattiche salvate con un nome: salva quella di adesso, carica o elimina le altre. */
@Composable
private fun DialogMieTattiche(
    mie: List<it.androcalcio.engine.TattichePersonali.Tattica>,
    onSalva: (String) -> Unit, onCarica: (String) -> Unit, onElimina: (String) -> Unit, onChiudi: () -> Unit
) {
    var nome by remember { mutableStateOf("") }
    var daEliminare by remember { mutableStateOf<String?>(null) }
    Dialog(onDismissRequest = onChiudi) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Fm.Sfondo).border(1.dp, Fm.Bordo, RoundedCornerShape(10.dp))
                .padding(12.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Le mie tattiche", color = Fm.Testo, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
            Text("Salva modulo, stile, istruzioni, ruoli, posizioni libere e titolari di adesso. Se usi un nome già presente, lo sostituisci.",
                color = Fm.Dim, fontSize = 12.sp)
            androidx.compose.material3.OutlinedTextField(
                value = nome, onValueChange = { v -> nome = v.take(it.androcalcio.engine.TattichePersonali.MAX_NOME) },
                label = { Text("Nome della tattica") }, singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Pulsante("Salva la tattica di adesso", viola = true, modifier = Modifier.fillMaxWidth()) { onSalva(nome); nome = "" }
            if (mie.isEmpty()) Text("Nessuna tattica salvata.", color = Fm.Dim, fontSize = 12.sp)
            mie.forEach { t ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Fm.Carta).border(1.dp, Fm.Bordo, RoundedCornerShape(8.dp)).padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(t.nome, color = Fm.Testo, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                    Text(Formation.values().getOrNull(t.modulo)?.label.orEmpty() + " · " +
                        (PianoTattico.decodifica(t.piano).stile?.nome ?: "stile libero"), color = Fm.Dim, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Pulsante("Carica", viola = true, modifier = Modifier.weight(1f)) { onCarica(t.nome); onChiudi() }
                        Pulsante(if (daEliminare == t.nome) "Conferma: elimina" else "Elimina", modifier = Modifier.weight(1f)) {
                            if (daEliminare == t.nome) { onElimina(t.nome); daEliminare = null } else daEliminare = t.nome
                        }
                    }
                }
            }
            Pulsante("Chiudi", modifier = Modifier.fillMaxWidth(), onClick = onChiudi)
        }
    }
}
