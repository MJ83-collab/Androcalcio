package it.androcalcio.engine

import it.androcalcio.data.Player
import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class NottiBraveTest {
    private fun gioc(id: Long, nome: String, eta: Int = 25) = Player(id = id, teamId = 1, name = nome, role = "C", age = eta,
        overall = 70, morale = 50, salary = 1_200_000, nationality = "Italia")
    private val sbandato: Player = (1L..400L).map { gioc(it, "Mario Rossi$it") }.first { Mente.base(it)[Mente.Attr.PRO.ordinal] < 40 }

    @Test fun soloChiHaPocaProfessionalita() {
        val rosa = (1L..40L).map { gioc(it, "Gino Verdi$it") }
        val p = NottiBrave.candidato(rosa, emptyMap(), Random(1))
        if (p != null) assertTrue(Mente.valore(p, emptyMap(), Mente.Attr.PRO) < NottiBrave.PR_MAX)
        val tutti = rosa.filter { Mente.base(it)[Mente.Attr.PRO.ordinal] >= NottiBrave.PR_MAX }
        assertNull(NottiBrave.candidato(tutti, emptyMap(), Random(2)))
    }

    @Test fun effettiImmediati() {
        val n = NottiBrave.genera(sbandato, emptyMap(), 0, gioc(900, "Capo Leader"), Random(3))
        assertEquals(5, n.effetto.pesoDecimi)
        assertTrue(n.effetto.condizione == -10 || n.effetto.condizione == -20)
        assertEquals(1, n.recidive)
        assertTrue(n.evento.scelte.any { it.multaPct == 10 }); assertTrue(n.evento.scelte.any { it.multaPct == 25 })
        assertTrue(n.evento.scelte.any { it.fuoriRosa }); assertTrue(n.evento.scelte.any { it.label.contains("capitano") })
    }

    @Test fun alTerzoGuaioSiChiedeLaCessione() {
        val n = NottiBrave.genera(sbandato, emptyMap(), 2, null, Random(4))
        assertTrue(n.evento.titolo.startsWith("Si chiede la cessione"))
        assertEquals(0, n.recidive)
    }

    @Test fun veteraniReagisconoMenoDeiGiovani() {
        val v = gioc(1, "Vecchio Saggio", 34); val g = gioc(2, "Giovane Tipo", 19)
        val tab = mapOf(Personalita.Tipo.PROFESSIONISTA to -8, Personalita.Tipo.LEADER to -8, Personalita.Tipo.AMBIZIOSO to -8,
            Personalita.Tipo.MERCENARIO to -8, Personalita.Tipo.SENSIBILE to -8, Personalita.Tipo.FEDELE to -8)
        assertEquals(-4, NottiBrave.reazione(v, tab)); assertEquals(-12, NottiBrave.reazione(g, tab))
    }

    @Test fun multaESalvataggioRecidive() {
        assertEquals(10_000L, NottiBrave.multa(1_200_000, 10))
        val m = mapOf(5L to 2, 9L to 1)
        assertEquals(m, NottiBrave.decodeRecidive(NottiBrave.encodeRecidive(m)))
        assertTrue(NottiBrave.decodeRecidive("rotto").isEmpty())
    }
}
