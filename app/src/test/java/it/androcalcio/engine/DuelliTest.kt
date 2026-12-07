package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DuelliTest {
    private val medio = Duelli.Atleta()
    private val stopper = Duelli.Atleta(en = 90, ag = 85, altezza = 192, peso = 88.0, qu = 70)
    private val fantasista = Duelli.Atleta(dr = 92, ve = 85, altezza = 170, peso = 64.0, qu = 85)

    @Test fun ilDifensoreBravoVinceDiPiu() {
        for (t in Duelli.Tipo.values()) assertTrue(t.name,
            Duelli.pDifensore(t, stopper, medio) > Duelli.pDifensore(t, medio, medio))
    }

    @Test fun ilDribblatoreSiSalvaDiPiu() {
        assertTrue(Duelli.pDifensore(Duelli.Tipo.PIEDE, medio, fantasista) < Duelli.pDifensore(Duelli.Tipo.PIEDE, medio, medio))
    }

    @Test fun ilPiuAltoVinceDiTesta() {
        assertTrue(Duelli.pDifensore(Duelli.Tipo.AEREO, stopper, fantasista) > 0.7f)
        assertTrue(Duelli.pDifensore(Duelli.Tipo.AEREO, fantasista, stopper) < 0.3f)
    }

    @Test fun traPariIlDifensoreVinceMenoDellaMeta() {
        val p = Duelli.pDifensore(Duelli.Tipo.PIEDE, medio, medio)
        assertTrue(p in 0.35f..0.5f)
    }

    @Test fun esitiCoerenti() {
        assertEquals(Duelli.Esito.RUBATA, Duelli.esito(Duelli.Tipo.PIEDE, medio, medio, 0f))
        assertEquals(Duelli.Esito.SALTATO, Duelli.esito(Duelli.Tipo.PIEDE, medio, medio, 0.999f))
        // nel duello aereo la palla non è mai contesa
        for (i in 0..99) assertTrue(Duelli.esito(Duelli.Tipo.AEREO, medio, medio, i / 100f) != Duelli.Esito.CONTESA)
    }

    @Test fun daDietroSpessoScivolata() {
        val n = (0..99).count { Duelli.tipo(stopper, daDietro = true, affiancati = false, r = it / 100f) == Duelli.Tipo.SCIVOLATA }
        assertTrue(n > 50)
    }
}
