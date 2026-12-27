package it.androcalcio

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import it.androcalcio.engine.*
import it.androcalcio.ui.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Prova vera (26/12): carriera con la Valce, gemellaggi, amichevole dal vivo con le All Star, schermate a pagine. */
class ProvaSchermate : ComponentActivity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val n = intent.getIntExtra("n", 0)
        val vm = androidx.lifecycle.ViewModelProvider(this)[AndrocalcioViewModel::class.java]
        fun log(s: String) { Log.i("PROVA", s) }
        lifecycleScope.launch { vm.teams.collect {} }
        lifecycleScope.launch { vm.notice.collect { if (it != null) log("avviso: $it") } }
        lifecycleScope.launch { vm.tifo.collect { log("tifo: umore ${it.umore} amiche ${it.amiche} proposte ${it.proposte.size} rivale ${it.rivaleAttuale}") } }
        lifecycleScope.launch { vm.friendlyMatches.collect { l -> log("amichevoli: " + l.joinToString { "${it.homeTeamId}-${it.awayTeamId} ${it.homeGoals}:${it.awayGoals} ${it.played}" }) } }
        lifecycleScope.launch { vm.gemelleMie.collect { log("gemelle: $it") } }
        if (n == 0) lifecycleScope.launch {
            val ts = vm.teams.first { l -> l.any { it.name == "Valce" } }
            vm.startGame(ts.first { it.name == "Valce" }, "Marco", "Jannino", true); delay(9000)
            vm.caricaTifo(); delay(2500)
            log("valce: ${vm.tifo.value.amiche} nuove ${vm.tifo.value.nuoveAmiche}")
            // carriera vecchia finta: scala vecchia (+15), icone di 15 anni, idee attive in fondo ai rami, staff completo
            val c = AndrocalcioViewModel::class.java.getDeclaredField("dao"); c.isAccessible = true; val dao = c.get(vm) as it.androcalcio.data.AndrocalcioDao
            val e = AndrocalcioViewModel::class.java.getDeclaredField("db"); e.isAccessible = true; val db = e.get(vm) as androidx.room.RoomDatabase
            conta(dao, "nuova"); val tutti = dao.allPlayersRaw(); fun su(v: Int) = (v + 15).coerceAtMost(99)
            tutti.map { p -> if (Icone.di(p.name) != null) p.copy(age = 15, overall = 58) else if (Scala.intoccabile(p.name)) p else p.copy(overall = su(p.overall), potential = su(p.potential), ve = su(p.ve), re = su(p.re), ag = su(p.ag), qu = su(p.qu), en = su(p.en), pa = su(p.pa), dr = su(p.dr), fi = su(p.fi), ti = su(p.ti), ri = su(p.ri)) }
                .chunked(500).forEach { l -> dao.updatePlayers(l) }
            val mia = vm.selectedTeam.value!!.id
            dao.insertStaffs(listOf(Staffing.TUTTOFARE, Staffing.FISIOTERAPISTA, Staffing.ASSISTENTE, Staffing.GIOVANILI, Staffing.PREPARATORE, Staffing.ANALISTA, Staffing.PSICOLOGO, Staffing.TECNICO, Staffing.SCOUT).mapIndexed { k, r -> it.androcalcio.data.Staff(teamId = mia, role = r, name = "Prova $k", skill = 70, salary = 1000, contract = 2029) })
            dao.setStato(it.androcalcio.data.Stato(IdeeStaff.KEY_SERVIZI, IdeeStaff.encodeSet(setOf("VI10", "VI1")))); dao.setStato(it.androcalcio.data.Stato("marketing", "2"))
            db.openHelper.writableDatabase.execSQL("DELETE FROM stato WHERE chiave IN ('scala15', 'ini_provate')")
            conta(dao, "vecchia finta")
            log("FINE")
        }
        if (n == 20) lifecycleScope.launch {
            delay(5000)
            repeat(6) { k ->
                vm.playNextRoundLive(testo = true); var a = 0
                while (vm.live.value == null && a++ < 300) delay(100)
                delay(2500); val m = vm.live.value?.m; log("giornata $k: al ${m?.minute}' rigore ${m?.rigoreInAttesa != null}"); val t0 = System.currentTimeMillis(); vm.saltaAlRisultato(); a = 0
                while (m != null && !m.finished && a++ < 300) delay(100)
                log("giornata $k: fine ${m?.finished} ${m?.hg}-${m?.ag} in ${System.currentTimeMillis() - t0} ms, tiri ${m?.events?.size}"); delay(3000)
                vm.closeLive(); delay(1500)
            }
            log("FINE20")
        }
        if (n == 14) lifecycleScope.launch {
            delay(14000); val c = AndrocalcioViewModel::class.java.getDeclaredField("dao"); c.isAccessible = true; val dao = c.get(vm) as it.androcalcio.data.AndrocalcioDao
            conta(dao, "riaperta"); log("chiave ${dao.stato("scala15")} posta ${dao.stato("posta")?.takeLast(260)}"); log("slot ${it.androcalcio.data.SaveSlots.list(this@ProvaSchermate).map { x -> x.n }}")
            vm.caricaIniziative(); delay(1500); log("skill ${vm.iniziative.value.skill} servizi ${vm.iniziative.value.stato.servizi}")
            vm.setServizio("VI12", true); delay(1200); vm.setServizio("VI9", true); delay(1200); vm.setServizio("VI9", false); delay(1200)
            log("provate ${dao.stato(IdeeStaff.KEY_PROVATE)} servizi ${dao.stato(IdeeStaff.KEY_SERVIZI)}"); log("FINE14")
        }
        if (n == 15) lifecycleScope.launch {
            val ts = vm.teams.first { l -> l.any { it.name == "Valce" } }; delay(4000)
            it.androcalcio.ui.Vista3D.imposta(this@ProvaSchermate, false); it.androcalcio.ui.StilePartita.imposta(this@ProvaSchermate, false)
            vm.requestFriendly(ts.first { it.name == "Venezia AN" }.id); delay(2500)
            vm.friendlyMatches.value.lastOrNull { !it.played }?.let { vm.giocaAmichevoleLive(it.id) }; delay(6000); log("DAL VIVO ${vm.live.value != null}")
        }
        setContent { it.androcalcio.ui.theme.AndrocalcioTheme { AdattaSchermo { Box(Modifier.fillMaxSize().background(it.androcalcio.ui.theme.AC.Bg)) {
            val team by vm.selectedTeam.collectAsState(); val players by vm.players.collectAsState(); val teams by vm.teams.collectAsState()
            val piano by vm.piano.collectAsState(); val modulo by vm.formation.collectAsState()
            when (n) {
                1 -> TatticaFmScreen(players, modulo, {}, piano, {}, {}, Pressing.MEDIO, {}, DefLine.MEDIA, {}, Ampiezza.NORMALE, {}, Fasce.MISTO, {}, SchemaPiazzati.NORMALE, {}, false, {}, { _, _ -> }, { _, _ -> }, { _, _ -> },
                    altro = { TatticaScreen(players, modulo, {}, {}, Pressing.MEDIO, DefLine.MEDIA, {}, {}, { _, _ -> }, null, {}, {}, {}, soloExtra = true) })
                2 -> { androidx.compose.runtime.LaunchedEffect(team?.id) { vm.caricaTifo() }; TifoserieScreen(vm.tifo.collectAsState().value, { vm.proponiGemellaggio(it) }, { vm.sciogliGemellaggio(it) }) }
                3 -> team?.let { AmichevoliScreen(it, teams, vm.friendlyMatches.collectAsState().value, { vm.requestFriendly(it) }, {}, {}, onDalVivo = {}, gemelle = vm.gemelleMie.collectAsState().value) }
                4 -> StaffScreen(team, vm.staff.collectAsState().value, emptyList(), {}, {}, {}, emptyList(), { _, _ -> }, "Marco Jannino")
                5 -> DirigenzaScreen(team, vm.club.collectAsState().value, teams, { _, _ -> }, { _, _ -> })
                6 -> AndrocalcioApp()
                10 -> FinanzeScreen(team, players)
                11 -> OpzioniScreen(vm.opzioni.collectAsState().value, {}, {})
                12 -> EditorScreen(vm, team, players, null)
                13 -> GuidaScreen()
                14 -> androidx.compose.foundation.layout.Column { CercaContenuto(teams, vm.allPlayers.collectAsState().value) {} }
                20 -> vm.live.collectAsState().value?.let { SimulaTestoScreen(it, vm) }
                16 -> { androidx.compose.runtime.LaunchedEffect(team?.id) { vm.caricaIniziative() }
                    androidx.compose.foundation.layout.Column(Modifier.verticalScroll(rememberScrollState()).padding(10.dp)) { IdeeDelloStaff(vm.iniziative.collectAsState().value, players, azioniIniziative(vm)) } }
                17 -> { androidx.compose.runtime.LaunchedEffect(team?.id) { vm.caricaIniziative() }
                    androidx.compose.foundation.layout.Column(Modifier.verticalScroll(rememberScrollState()).padding(10.dp)) { SezioneIniziative(IdeeStaff.Ruolo.GIARDINIERE, vm.iniziative.collectAsState().value, players, azioniIniziative(vm)); SezioneIniziative(IdeeStaff.Ruolo.MARKETING, vm.iniziative.collectAsState().value, players, azioniIniziative(vm)) } }
                15 -> vm.live.collectAsState().value?.let { LiveMatchScreen(it, vm) {} }
                8 -> VivaioScreen(team, teams, players, emptyList(), emptyList(), emptyList(), null, "2026/27", {}, {}, {}, { _, _ -> }, {}, {})
                9 -> CalendarioScreen(team, teams, vm.matches.collectAsState().value, {}, "2026/27", {}, friendlyMatches = vm.friendlyMatches.collectAsState().value)
                7 -> AllenamentoScreen(players, vm.staff.collectAsState().value, TrainingPlan(TrainFocus.values()[0], TrainIntensity.values()[0]), {}, emptyMap(), { _, _ -> }, {}, {})
            }
        } } } }
    }
}

private suspend fun conta(dao: it.androcalcio.data.AndrocalcioDao, nome: String) {
    val l = dao.allPlayersRaw(); val ic = l.filter { p -> Icone.di(p.name) != null }; val n = l.filter { p -> !Scala.intoccabile(p.name) }
    Log.i("PROVA", "$nome: ${l.size} giocatori, normali media ${n.map { p -> p.overall }.average()} max ${n.maxOf { p -> p.overall }}, sopra 76: ${n.count { p -> p.overall > 76 }}, giovani pot>=70: ${n.count { p -> p.age <= 21 && p.potential >= 70 }}; icone ${ic.size} eta' ${ic.map { p -> p.age }.distinct()} media ${ic.map { p -> p.overall }.average()} pot min ${ic.minOf { p -> p.potential }}; Gabriele ${l.filter { p -> p.name == Scala.GABRIELE }.map { p -> p.overall to p.potential }}")
}
