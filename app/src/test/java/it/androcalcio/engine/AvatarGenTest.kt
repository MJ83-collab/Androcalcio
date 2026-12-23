package it.androcalcio.engine

import org.junit.Assert.*
import org.junit.Test

class AvatarGenTest {
    @Test fun stessoNomeStessoVolto() = assertEquals(AvatarGen.daNome("Mario Rossi"), AvatarGen.daNome("Mario Rossi"))

    @Test fun indiciSempreValidi() {
        for (i in 0 until 500) {
            val s = AvatarGen.daNome("Giocatore $i")
            assertEquals(AvatarGen.CAMPI.size, s.v.size)
            s.v.forEachIndexed { k, x -> assertTrue(x in 0 until AvatarGen.CAMPI[k].n) }
        }
    }

    @Test fun molteVarieta() {
        val volti = (0 until 1000).map { AvatarGen.daNome("Nome $it").encode() }.toSet()
        assertTrue("volti diversi: ${volti.size}", volti.size > 990)
    }

    @Test fun barbaERara() {
        val senza = (0 until 1000).count { AvatarGen.daNome("N$it")[AvatarGen.BARBA] == 0 }
        assertTrue(senza in 500..750)
    }

    @Test fun encodeDecodeEMappa() {
        val s = AvatarGen.daNome("Luca").con(AvatarGen.TAGLIO, 13).con(AvatarGen.BARBA, -1)
        assertEquals(s, AvatarGen.decode(s.encode()))
        assertEquals(AvatarGen.CAMPI[AvatarGen.BARBA].n - 1, s[AvatarGen.BARBA])
        val m = mapOf("Luca" to s, "Anna Maria" to AvatarGen.daNome("x"))
        assertEquals(m, AvatarGen.decodeMappa(AvatarGen.encodeMappa(m)))
        assertNull(AvatarGen.decode("1.2.3")); assertNull(AvatarGen.decode(null))
        assertEquals(s, AvatarGen.specDi("Luca", m)); assertEquals(AvatarGen.daNome("Z"), AvatarGen.specDi("Z", m))
    }

    @Test
    fun voltoVecchioRestaUguale() {
        val s = AvatarGen.decode("1.2.3.4.1.2.3.4.5.1.2.3.4")!!
        assertEquals(listOf(1, 2, 3, 4, 1, 2, 3, 4, 5, 1, 2, 3, 4, 0, 0, 0, 0, 0), s.v)
    }

    @Test
    fun orecchinoEFasciaVecchiPassanoNeiCampiNuovi() {
        val orecchino = AvatarGen.decode("0.0.0.0.0.0.0.0.0.0.3.0.0")!!
        assertEquals(1, orecchino[AvatarGen.ORECCHINO]); assertEquals(0, orecchino[AvatarGen.EXTRA])
        val fascia = AvatarGen.decode("0.0.0.0.0.0.0.0.0.0.4.0.0")!!
        assertEquals(1, fascia[AvatarGen.FASCIA]); assertEquals(0, fascia[AvatarGen.EXTRA])
    }

    @Test
    fun voltoNuovoSiSalvaESiRilegge() {
        val s = AvatarGen.daNome("Mario Rossi")
        assertEquals(s, AvatarGen.decode(s.encode()))
    }

    @Test
    fun conteggiDelleVarianti() {
        assertEquals(31, AvatarGen.CAMPI[AvatarGen.TAGLIO].n)
        assertEquals(TagliVolto.PRIMO + TagliVolto.FORME.size, AvatarGen.CAMPI[AvatarGen.TAGLIO].n)
        assertEquals(10, AvatarGen.CAMPI[AvatarGen.BARBA].n)
        assertEquals(12, AvatarGen.CAMPI[AvatarGen.PELLE].n)
        assertEquals(16, AvatarGen.CAMPI[AvatarGen.COL_CAPELLI].n)
        assertEquals(AvatarGen.CAMPI.indices.toList(), AvatarGen.ORDINE.sorted())
    }

    @Test
    fun capelliColoratiRari() {
        val strani = (1..2000).count { AvatarGen.daNome("Giocatore $it")[AvatarGen.COL_CAPELLI] in AvatarGen.CAPELLI_STRANI }
        assertTrue("$strani", strani < 120)
    }
}
