package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class PubblicoTest {
    private fun e(t: EventType, testo: String = "", casa: Boolean = true, min: Int = 10) = MatchEvent(min, t, casa, testo, 0.5f, 0.5f)

    @Test
    fun coreografiaDalTestoDelloStorico() {
        assertEquals(Pubblico.Coreo.BANDIERE, Pubblico.daTesto("vs Roma: bandieroni (qualità 80)"))
        assertEquals(Pubblico.Coreo.FUMOGENI, Pubblico.daTesto("vs X: pirotecnica e striscione contro la rivale (qualità 70)"))
        assertEquals(Pubblico.Coreo.MOSAICO, Pubblico.daTesto("coreografia coi colori sociali"))
        assertEquals(Pubblico.Coreo.STRISCIONE, Pubblico.daTesto("striscione di sostegno"))
        assertEquals(Pubblico.Coreo.SALTI, Pubblico.daTesto("coro continuo"))
        assertNull(Pubblico.daTesto("niente di che")); assertNull(Pubblico.daTesto(null))
    }

    @Test
    fun curvaFreddaFaPocoSpettacolo() {
        val fredde = (1..200).map { Pubblico.scegli(10, false, Random(it)) }.toSet()
        assertTrue(Pubblico.Coreo.FUMOGENI !in fredde && Pubblico.Coreo.TORCE !in fredde)
        val calde = (1..400).map { Pubblico.scegli(90, false, Random(it)) }.toSet()
        assertTrue(Pubblico.Coreo.FUMOGENI in calde && Pubblico.Coreo.TORCE in calde)
        assertTrue((1..200).any { Pubblico.scegli(10, true, Random(it)) == Pubblico.Coreo.FUMOGENI })   // il derby accende anche una curva fredda
    }

    @Test
    fun finestreDiCoreografia() {
        assertEquals(Pubblico.Coreo.TORCE, Pubblico.inCorso(2, 7, 80, false, Pubblico.Coreo.TORCE))   // la preferita apre la partita
        assertEquals(Pubblico.Coreo.OLE, Pubblico.inCorso(5, 7, 80, false, null))                       // curva sempre attiva: olé
        assertEquals(Pubblico.Coreo.FIGURA, Pubblico.inCorso(13, 7, 80, false, null))                   // poi la figura generata
        assertEquals(Pubblico.inCorso(8, 7, 80, false, null), Pubblico.inCorso(11, 7, 80, false, null))   // stessa coreografia per 4 minuti
    }

    @Test
    fun reazioni() {
        assertEquals(Pubblico.Reazione.FESTA, Pubblico.reazione(listOf(e(EventType.GOAL, casa = true))))
        assertEquals(Pubblico.Reazione.FESTA_OSPITI, Pubblico.reazione(listOf(e(EventType.YELLOW), e(EventType.GOAL, casa = false))))
        assertEquals(Pubblico.Reazione.FISCHI, Pubblico.reazione(listOf(e(EventType.RED))))
        assertEquals(Pubblico.Reazione.OOOH, Pubblico.reazione(listOf(e(EventType.SAVE, "Rigore di Rossi, para il portiere"))))
        assertNull(Pubblico.reazione(listOf(e(EventType.COMMENTO, "Bel passaggio"), e(EventType.SAVE, "Para su tiro"))))
    }

    @Test
    fun atmosferaEDensita() {
        assertEquals(78, Pubblico.valoreAtmosfera("Infuocata (78%)"))
        assertEquals(60, Pubblico.valoreAtmosfera(""))
        assertTrue(Pubblico.densita(0, 0) >= 0.30f && Pubblico.densita(100, 100) <= 1f)
        assertTrue(Pubblico.densita(80, 80) > Pubblico.densita(20, 20))
        assertTrue(Pubblico.STRISCIONI.isNotEmpty() && Pubblico.striscione(-5).isNotEmpty())
    }

    @Test fun trentaCoreografieSecondoUmore() {
        assertEquals(33, Pubblico.Coreo.values().size)   // 31 a caso più DERBY e FINALE (22/12)
        val calde = (1..2000).map { Pubblico.scegli(90, false, Random(it)) }.toSet()
        assertTrue(calde.size >= 20)
        assertTrue(Pubblico.Coreo.CONTESTAZIONE !in calde)                 // una curva felice non contesta
        val fredde = (1..2000).map { Pubblico.scegli(15, false, Random(it)) }.toSet()
        assertTrue(Pubblico.Coreo.CONTESTAZIONE in fredde && Pubblico.Coreo.BANDIERA_GIGANTE !in fredde)
    }
}

