package it.androcalcio.engine

import it.androcalcio.data.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TurniTest {

    private fun m(round: Int, league: String) =
        MatchResult(season = "2026/27", round = round, homeTeamId = 1, awayTeamId = 2, homeGoals = 0, awayGoals = 0, league = league)

    private val naz = "COPPA|Italia"
    private val camp = CoppeEuropee.key(CoppeEuropee.Coppa.CAMPIONI)
    private val eur = CoppeEuropee.key(CoppeEuropee.Coppa.EUROPA)

    @Test
    fun campionatoNonHaSlot() {
        assertEquals(null, Turni.slot(7, "Serie A"))
        assertEquals(14, Turni.chiave(7, "Serie A"))
    }

    @Test
    fun coppaNazionaleSempreDopoGiornatePariEEuropeaDopoDispari() {
        for (stage in 0..9) for (gamba in 0..1) {
            val s = Turni.slot(Cup.BASE + stage * 10 + gamba, naz)!!
            assertEquals("nazionale stadio $stage gamba $gamba: giornata $s", 0, s % 2)
        }
        val europei = listOf(
            CoppeEuropee.STAGE_GIRONI to 0, CoppeEuropee.STAGE_GIRONI + 1 to 0, CoppeEuropee.STAGE_GIRONI + 2 to 0,
            CoppeEuropee.STAGE_GIRONI + 3 to 0, CoppeEuropee.STAGE_GIRONI + 4 to 0, CoppeEuropee.STAGE_GIRONI + 5 to 0,
            CoppeEuropee.STAGE_OTTAVI to 0, CoppeEuropee.STAGE_OTTAVI to 1, CoppeEuropee.STAGE_QUARTI to 0, CoppeEuropee.STAGE_QUARTI to 1,
            CoppeEuropee.STAGE_SEMI to 0, CoppeEuropee.STAGE_SEMI to 1, CoppeEuropee.STAGE_FINALE to 0
        )
        europei.forEach { (stage, gamba) ->
            val s = Turni.slot(CoppeEuropee.round(stage, gamba), camp)!!
            assertEquals("europeo stadio $stage gamba $gamba: giornata $s", 1, s % 2)
        }
    }

    @Test
    fun nessunaCoppaDopoLeGiornateDelleNazionali() {
        val tutti = mutableListOf<Int>()
        for (stage in 0..9) for (gamba in 0..1) tutti += Turni.slot(Cup.BASE + stage * 10 + gamba, naz)!!
        for (stage in listOf(200, 201, 202, 203, 204, 205, 210, 211, 212, 213)) for (gamba in 0..1) tutti += Turni.slot(CoppeEuropee.round(stage, gamba), eur)!!
        // Con le soste (miglioria 18) la coppa dopo la giornata k si gioca a metà settimana: non deve cadere nella sosta prima di k+1
        tutti.forEach { assertFalse("la coppa dopo la giornata $it cade nella sosta", it + 1 in Nazionali.DATE) }
    }

    @Test
    fun ordineDeiTurniDiUnaCoppaCresce() {
        val nazionale = (0..8).flatMap { s -> listOf(0, 1).map { g -> Turni.slot(Cup.BASE + s * 10 + g, naz)!! } }
        // andata e ritorno dello stesso stadio sono turni diversi, e lo stadio dopo viene dopo
        for (s in 0..7) assertTrue(Turni.slot(Cup.BASE + (s + 1) * 10, naz)!! > Turni.slot(Cup.BASE + s * 10 + 1, naz)!!)
        assertTrue(nazionale.isNotEmpty())
        val stadi = listOf(200, 201, 202, 203, 204, 205, 210, 211, 212, 213)
        val eu = stadi.map { Turni.slot(CoppeEuropee.round(it, 0), camp)!! }
        for (i in 1 until eu.size) assertTrue("europeo: ${eu[i]} dopo ${eu[i - 1]}", eu[i] > eu[i - 1])
        assertTrue(Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_OTTAVI, 1), camp)!! < Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_QUARTI, 0), camp)!!)
        assertTrue(Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_SEMI, 1), camp)!! < Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE, 0), camp)!!)
    }

    @Test
    fun coppaInSettimanaStaTraDueGiornate() {
        val coppa = Turni.chiave(Cup.BASE + 10, naz)       // stadio 1: dopo la giornata 8
        assertTrue(coppa > Turni.chiave(8, "Serie A"))
        assertTrue(coppa < Turni.chiave(9, "Serie A"))
        assertFalse(Turni.eCampionato(coppa))
        assertEquals(8, Turni.giornata(coppa))
    }

    @Test
    fun supercoppaDopoTuttoIlResto() {
        val super1 = Turni.chiave(Cup.SUPER_ROUND, "SUPERCOPPA|Italia")
        assertTrue(super1 > Turni.chiave(38, "Serie A"))
        assertTrue(super1 > Turni.chiave(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE), eur))
        assertTrue(Turni.chiave(Cup.SUPER_FINAL_ROUND, "SUPERCOPPA|Italia") > super1)
    }

    @Test
    fun dateDomenicaPerCampionatoMercolediPerCoppa() {
        val domenica = Turni.data(2026, Turni.chiave(8, "Serie A"))
        val mercoledi = Turni.data(2026, Turni.chiave(Cup.BASE + 10, naz))
        assertEquals(java.time.DayOfWeek.SUNDAY, domenica.dayOfWeek)
        assertEquals(java.time.DayOfWeek.WEDNESDAY, mercoledi.dayOfWeek)
        assertEquals(domenica, mercoledi.minusDays(3))
        // la Supercoppa non finisce anni dopo
        assertTrue(Turni.data(2026, Turni.chiave(Cup.SUPER_ROUND, "SUPERCOPPA|Italia")).year <= 2027)
    }

    @Test
    fun etichetteLeggibili() {
        m(5, "Serie A").let { assertEquals("campionato di " + DateGiornate.giorno(DateGiornate.anno(it.season), 5), Turni.etichetta(it)) }
        assertTrue(Turni.etichetta(m(CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI + 1), camp)).contains("Coppa dei Campioni"))
        assertEquals("Europa" to "Girone 2", Turni.banner(m(CoppeEuropee.round(201), camp)))
        m(5, "Serie A").let { assertEquals("Campionato" to DateGiornate.corta(DateGiornate.anno(it.season), 5), Turni.banner(it)) }
    }

    @Test
    fun sedicesimiNelleGiornateDeiGironiPrimaDegliOttavi() {
        val coppe = CoppeEuropee.key(CoppeEuropee.Coppa.COPPE)
        val andata = Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_SEDICESIMI, 0), eur)!!
        val ritorno = Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_SEDICESIMI, 1), coppe)!!
        assertEquals(15, andata)
        assertEquals(17, ritorno)
        assertEquals(1, andata % 2)
        assertFalse(andata + 1 in Nazionali.DATE || ritorno + 1 in Nazionali.DATE)
        assertTrue(ritorno < Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_OTTAVI, 0), eur)!!)
        assertEquals("Europa" to "Sedicesimi", Turni.banner(m(CoppeEuropee.round(CoppeEuropee.STAGE_SEDICESIMI, 0), eur)))
    }

    @Test
    fun coppaSudamericanaTabellaFissa() {
        val sud = CoppeEuropee.key(CoppeEuropee.Coppa.SUD)
        val gironi = (0..5).map { Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI + it), sud)!! }
        assertEquals(listOf(31, 32, 33, 34, 37, 38), gironi)
        fun sl(stage: Int, g: Int) = Turni.slot(CoppeEuropee.round(stage, g), sud)!!
        assertEquals(listOf(39, 40, 41, 42, 43, 44, 45), listOf(
            sl(CoppeEuropee.STAGE_OTTAVI, 0), sl(CoppeEuropee.STAGE_OTTAVI, 1), sl(CoppeEuropee.STAGE_QUARTI, 0),
            sl(CoppeEuropee.STAGE_QUARTI, 1), sl(CoppeEuropee.STAGE_SEMI, 0), sl(CoppeEuropee.STAGE_SEMI, 1),
            sl(CoppeEuropee.STAGE_FINALE, 0)))
        val tutte = gironi + (39..45)
        // nessuna data delle nazionali
        assertTrue(tutte.none { it + 1 in Nazionali.DATE })
        // date tutte diverse e crescenti: una partita per mercoledì
        assertEquals(tutte.sorted(), tutte); assertEquals(tutte.size, tutte.toSet().size)
        // le coppe europee non cambiano
        assertEquals(37, Turni.slot(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE), camp))
        // banner e date: mercoledì; la finale (28 luglio, con le soste per le nazionali) prima della Supercoppa
        assertEquals("Sud America" to "Girone 1", Turni.banner(m(CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI), sud)))
        val finale = Turni.data(2026, Turni.chiave(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE), sud))
        assertEquals(java.time.DayOfWeek.WEDNESDAY, finale.dayOfWeek)
        assertEquals(java.time.LocalDate.of(2027, 7, 28), finale)
        val supercoppa = Turni.data(2026, Turni.chiave(Cup.BASE + Cup.SUPER_STAGE * 10, "SUPERCOPPA|Brasile"))
        assertTrue(supercoppa.isAfter(finale))
        assertEquals(java.time.LocalDate.of(2027, 4, 21), Turni.data(2026, Turni.chiave(CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI), sud)))
    }

    @Test
    fun coppeNazionaliSudamericaneNonToccanoLaCoppaSud() {
        val sud = CoppeEuropee.key(CoppeEuropee.Coppa.SUD)
        val dateSud = ((0..5).map { CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI + it) } +
            listOf(CoppeEuropee.STAGE_OTTAVI, CoppeEuropee.STAGE_QUARTI, CoppeEuropee.STAGE_SEMI).flatMap {
                listOf(CoppeEuropee.round(it, 0), CoppeEuropee.round(it, 1)) } +
            CoppeEuropee.round(CoppeEuropee.STAGE_FINALE)).map { Turni.slot(it, sud)!! }.toSet()
        // Brasile e Argentina: 40 squadre (Serie A + Serie B); paesi nuovi: da 12 a 20; tutti i turni con andata e ritorno
        for (nazione in CoppaSudamericana.PRIME.keys) for (n in listOf(12, 16, 18, 20, 40)) {
            val target = Integer.highestOneBit(n)
            // come Cup.firstStage: turno preliminare (stadio 0) solo se le squadre non sono una potenza di 2
            var squadre = if (n > target) 2 * (n - target) else n
            var stage = if (n > target) 0 else 1
            while (squadre >= 2) {
                val legs = if (Cup.twoLegs(nazione, stage, squadre)) 2 else 1
                for (g in 0 until legs) {
                    val s = Turni.slot(Cup.BASE + stage * 10 + g, "COPPA|$nazione")!!
                    assertFalse("$nazione $n squadre, turno $stage: giornata $s", s in dateSud)
                }
                squadre = if (stage == 0 && n > target) target else squadre / 2
                stage++
            }
        }
    }
}
