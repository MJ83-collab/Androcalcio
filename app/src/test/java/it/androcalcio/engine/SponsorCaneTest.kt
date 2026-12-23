package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class SponsorCaneTest {
    @Test fun nomiValidi() {
        assertEquals(12, SponsorCane.NOMI.toSet().size)
        SponsorCane.MARCHE.forEach {
            assertTrue(it.nome, it.nome.length <= 14)                       // sulla maglia ci stanno 14 lettere
            assertTrue(it.nome, it.nome.none { c -> c in "|;·#§" })         // segni usati nei salvataggi
        }
    }

    @Test fun arrivanoNeiContrattiENeiCartelloni() {
        val contratti = (1..60).flatMap { Sponsors.offers(emptyList(), 75, 1.0, Random(it), 1) }.map { it.name }.toSet()
        val vuoto = Cartelloni.Dati(emptyList(), emptyList())
        val cartelli = (1..60).flatMap { Cartelloni.nuoveOfferte(vuoto, 2026, 2_000_000L, Random(it)).offerte }.map { it.societa }.toSet()
        assertTrue(contratti.containsAll(SponsorCane.NOMI)); assertTrue(cartelli.containsAll(SponsorCane.NOMI))
        assertTrue("restano anche gli altri", contratti.size > 20 && cartelli.size > 30)
    }

    @Test fun ognunoHaIlSuoSlogan() {
        SponsorCane.MARCHE.forEach { assertEquals(it.slogan, Spettacolo.slogan(it.nome)) }
        // gli altri sponsor tengono lo slogan di prima (scelto fra i primi 10)
        assertEquals(Math.floorMod("Pizzeria Vesuvio".hashCode(), 10), SpotMarketing.predefinita("Pizzeria Vesuvio").slogan)
    }
}
