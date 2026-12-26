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
            for (i in 0 until 6) { vm.tifo.value.proposte.getOrNull(i * 7)?.let { log("propongo a ${it.squadra.name} ${it.probabilita}"); vm.proponiGemellaggio(it.squadra) }; delay(1500) }
            vm.sciogliGemellaggio("Potenza"); delay(1500)
            vm.requestFriendly(ts.first { it.name == "Venezia AN" }.id); delay(1500)
            vm.requestFriendly(vm.teams.value.first { AllStar.isAllStar(it) }.id); delay(1500)
            vm.requestFriendly(vm.teams.value.last { AllStar.isAllStar(it) }.id); delay(1500)
            val m = vm.friendlyMatches.value
            log("gioco dal vivo ${m.size}")
            m.getOrNull(1)?.let { vm.giocaAmichevoleLive(it.id) }; delay(9000)
            log("live ${vm.live.value?.m?.home?.name} ${vm.live.value?.m?.away?.name}")
            vm.liveSkip(); delay(6000); log("salvata ${vm.live.value?.saved}"); vm.closeLive(); delay(2500)
            m.getOrNull(0)?.let { vm.giocaAmichevoleLive(it.id) }; delay(9000); vm.liveSkip(); delay(6000); log("salvata ${vm.live.value?.saved}"); vm.closeLive(); delay(2000)
            log("FINE")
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
                8 -> VivaioScreen(team, teams, players, emptyList(), emptyList(), emptyList(), null, "2026/27", {}, {}, {}, { _, _ -> }, {}, {})
                9 -> CalendarioScreen(team, teams, vm.matches.collectAsState().value, {}, "2026/27", {}, friendlyMatches = vm.friendlyMatches.collectAsState().value)
                7 -> AllenamentoScreen(players, vm.staff.collectAsState().value, TrainingPlan(TrainFocus.values()[0], TrainIntensity.values()[0]), {}, emptyMap(), { _, _ -> }, {}, {})
            }
        } } } }
    }
}
