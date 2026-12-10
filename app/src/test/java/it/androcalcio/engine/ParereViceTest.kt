package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.assertTrue
import org.junit.Test

class ParereViceTest {
    private fun g(id: Long, role: String, cond: Int = 90, ov: Int = 70, age: Int = 25) =
        Player(id = id, teamId = 1, name = "G$id", role = role, age = age, overall = ov, morale = 70, salary = 1000, nationality = "IT", condition = cond)

    @Test fun senzaViceDiceDiAssumerlo() {
        val p = ParereVice.formazione(emptyList(), null)
        assertTrue(p.punti.size == 1 && p.punti[0].testo.contains("Staff"))
    }

    @Test fun rosaSegnalaStanchiEReparti() {
        val rosa = listOf(g(1, "P", cond = 50), g(2, "D"), g(3, "C"), g(4, "A"))
        val p = ParereVice.rosa(rosa)
        assertTrue(p.punti.size in 1..ParereVice.MAX_PUNTI)
        assertTrue(p.punti.any { it.testo.contains("G1") })
        assertTrue(p.punti.any { it.testo.contains("scoperto") })
    }

    @Test fun mercatoNonSuperaIlMassimo() {
        val rosa = (1L..8L).map { g(it, "C", age = 34) }
        val p = ParereVice.mercato(rosa, 5_000_000L, 30)
        assertTrue(p.punti.size in 1..ParereVice.MAX_PUNTI)
    }

    @Test fun allenamentoConSquadraStancaConsigliaRiposo() {
        val rosa = (1L..11L).map { g(it, "C", cond = 55) }
        val p = ParereVice.allenamento(rosa, TrainingPlan(TrainFocus.FISICO, TrainIntensity.ALTA))
        assertTrue(p.punti.any { it.testo.contains("abbassa") || it.testo.contains("riposo") })
    }

    @Test fun inPartitaIConsigliConAzioneHannoIlTastoApplica() {
        val c = AssistenteLive.Consiglio("avanti", "Siamo avanti: proteggiamo il risultato, mentalità difensiva.", 2,
            AssistenteLive.Azione.Mentalita(Mentality.DIFENSIVA))
        val s = AssistenteLive.Consiglio("info", "Solo un'informazione.", 1)
        val p = ParereVice.partita(listOf(c, s), 70, 1, 0)
        assertTrue(p.punti[0].live is AssistenteLive.Azione.Mentalita)
        assertTrue(p.punti[1].live == null)
    }
}

class ParereViceMercatoPrecisoTest {
    private var n = 0L
    private fun g(role: String, pos: String, ov: Int = 70, age: Int = 25) =
        Player(id = ++n, teamId = 1, name = "G$n", role = role, age = age, overall = ov, morale = 70, salary = 0, nationality = "IT", pos = pos, contract = 3)

    @Test fun segnalaIlTerzinoCheManca() {
        val rosa = List(2) { g("P", "POR") } + List(6) { g("D", "DC") } + List(6) { g("C", "INT") } + List(4) { g("A", "CA") }
        val p = ParereVice.mercato(rosa, 1_000_000, 30, ).punti
        assertTrue(p.any { it.testo.contains("terzino") })
    }

    @Test fun segnalaGliEsuberi() {
        val rosa = List(2) { g("P", "POR") } + List(10) { g("D", "DC") } + List(6) { g("C", "INT") } + List(4) { g("A", "CA") }
        assertTrue(ParereVice.mercato(rosa, 0, 40).punti.any { it.testo.startsWith("Troppi difensori") })
    }
}
