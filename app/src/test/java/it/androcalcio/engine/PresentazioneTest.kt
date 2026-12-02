package it.androcalcio.engine

import it.androcalcio.data.MatchResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PresentazioneTest {
    private fun m(round: Int, league: String) = MatchResult(season = "2026/27", round = round, homeTeamId = 1, awayTeamId = 2, homeGoals = 0, awayGoals = 0, league = league)

    @Test
    fun campionatoENonFinaliNiente() {
        assertNull(Presentazione.info(m(7, "Italia|Serie A"), 10))
        assertNull(Presentazione.info(m(Cup.BASE + 3 * 10, "COPPA|Italia"), 4))                       // quarti: 4 partite
        assertNull(Presentazione.info(m(CoppeEuropee.round(CoppeEuropee.STAGE_SEMI), CoppeEuropee.key(CoppeEuropee.Coppa.CAMPIONI)), 4))
        assertNull(Presentazione.info(m(CoppeEuropee.round(CoppeEuropee.STAGE_GIRONI), CoppeEuropee.key(CoppeEuropee.Coppa.CAMPIONI)), 16))
    }

    @Test
    fun finaliESupercoppa() {
        assertEquals(Presentazione.Info("Coppa Italia", "Finale"), Presentazione.info(m(Cup.BASE + 5 * 10, "COPPA|Italia"), 1))
        assertEquals(Presentazione.Info("Coppa dei Campioni d'Europa", "Finale"),
            Presentazione.info(m(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE), CoppeEuropee.key(CoppeEuropee.Coppa.CAMPIONI)), 1))
        assertEquals(Presentazione.Info("Coppa dei Campioni del Sud America", "Finale"),
            Presentazione.info(m(CoppeEuropee.round(CoppeEuropee.STAGE_FINALE), CoppeEuropee.key(CoppeEuropee.Coppa.SUD)), 1))
        assertEquals("Finale", Presentazione.info(m(Cup.SUPER_FINAL_ROUND, Cup.superKey("Italia")), 1)!!.turno)
        assertEquals("Semifinale", Presentazione.info(m(Cup.SUPER_ROUND, Cup.superKey("Spagna")), 2)!!.turno)
        assertEquals("Finale", Presentazione.info(m(Cup.SUPER_ROUND, Cup.superKey("Italia")), 1)!!.turno)   // Supercoppa secca
    }

    @Test
    fun innoPerNazione() {
        assertEquals("inno_inghilterra", Presentazione.innoDi("Inghilterra"))
        assertEquals("inno_francia", Presentazione.innoDi(" francia "))
        assertEquals("inno_generico", Presentazione.innoDi("Brasile"))
        assertEquals("inno_generico", Presentazione.innoDi(""))
    }
}
