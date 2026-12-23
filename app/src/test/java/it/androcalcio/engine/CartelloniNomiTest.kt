package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

class CartelloniNomiTest {
    private val d = Cartelloni.Dati(listOf(
        Cartelloni.Voce(true, "N", "Ottica Lince", 10_000, 1, 2026),
        Cartelloni.Voce(true, "N", "Libreria Faro", 10_000, 1, 2026),
        Cartelloni.Voce(true, "S", "Vecchio", 10_000, 1, 2025)
    ), emptyList())

    @Test fun sulCampoContrattiValidiPiuSponsorDelClub() =
        assertEquals(listOf("Ottica Lince", "Libreria Faro", "Maglia"),
            Cartelloni.nomiCampo(d, 2026, listOf("Maglia", "Ottica Lince")))

    @Test fun sullaPiantaUnaScrittaPerSettore() =
        assertEquals(mapOf("N" to "Ottica Lince · Libreria Faro"), Cartelloni.scritteSettori(d, 2026))
}
