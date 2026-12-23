package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PallaFisicaTest {
    private val buono = PallaFisica.NORMALE
    private val ottimo = PallaFisica.terreno(Meteo.Tempo.SOLE, Meteo.Campo.OTTIMO)
    private val pesante = PallaFisica.terreno(Meteo.Tempo.SOLE, Meteo.Campo.PESANTE)
    private val neve = PallaFisica.terreno(Meteo.Tempo.NEVE, Meteo.Campo.BUONO)

    @Test fun parteEArrivaATerra() {
        for (te in listOf(buono, ottimo, pesante, neve)) {
            assertEquals(0f, PallaFisica.quota(0f, 1f, te), 1e-4f)
            assertEquals(0f, PallaFisica.quota(1f, 1f, te), 1e-3f)
            assertEquals(0f, PallaFisica.quota(PallaFisica.caduta(te), 1f, te), 1e-3f)
        }
    }

    @Test fun rimbalziSempreMenoAlti() {
        val te = buono; val tl = PallaFisica.caduta(te)
        val alto = (1..99).maxOf { PallaFisica.quota(it / 100f * tl, 1f, te) }
        val primo = (1..99).maxOf { PallaFisica.quota(tl + it / 100f * (1f - tl) * 0.6f, 1f, te) }
        val ultimo = PallaFisica.quota(0.99f, 1f, te)
        assertEquals(1f, alto, 0.01f)
        assertTrue("primo rimbalzo $primo", primo in 0.2f..0.5f)
        assertTrue(ultimo < primo)
    }

    @Test fun pratoPesanteFaMorireLaPalla() {
        assertTrue(PallaFisica.caduta(pesante) > PallaFisica.caduta(ottimo))
        val tlP = PallaFisica.caduta(pesante); val tlO = PallaFisica.caduta(ottimo)
        val rimbP = (1..50).maxOf { PallaFisica.quota(tlP + it / 200f, 1f, pesante) }
        val rimbO = (1..50).maxOf { PallaFisica.quota(tlO + it / 200f, 1f, ottimo) }
        assertTrue("pesante $rimbP, ottimo $rimbO", rimbP < rimbO)
    }

    @Test fun attritoFrenaIlRasoterra() {
        assertTrue(PallaFisica.ritmoRasoterra(0.9f, pesante) < PallaFisica.ritmoRasoterra(0.9f, ottimo))
        assertTrue(PallaFisica.ritmoRasoterra(0.9f, buono) < PallaFisica.ritmoRasoterra(0.1f, buono))
        assertTrue(PallaFisica.ritmoRasoterra(1f, PallaFisica.terreno(Meteo.Tempo.NEVE, Meteo.Campo.PESSIMO)) >= 0.4f)
    }

    @Test fun dopoIlRimbalzoCorreMeno() {
        val tl = PallaFisica.caduta(buono)
        assertTrue(PallaFisica.ritmoAlto(tl + 0.01f, buono) < PallaFisica.ritmoAlto(tl - 0.01f, buono))
        assertTrue(PallaFisica.ritmoAlto(0.99f, buono) < PallaFisica.ritmoAlto(tl + 0.01f, buono))
    }

    @Test fun pioggiaScivolaNeveSiPianta() {
        val pioggia = PallaFisica.terreno(Meteo.Tempo.PIOGGIA, Meteo.Campo.BUONO)
        assertTrue(pioggia.attrito < buono.attrito)
        assertTrue(neve.attrito > buono.attrito && neve.rimbalzo < buono.rimbalzo)
    }
}
