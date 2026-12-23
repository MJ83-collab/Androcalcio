package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Test

/** Livelli dei campionati: MLS Est e Ovest paralleli, catene normali invariate, Serie C a parte. */
class DivisioniTest {
    private val ordine = mapOf(
        ("Stati Uniti" to "MLS Est") to 10L, ("Stati Uniti" to "MLS Ovest") to 25L,
        ("Italia" to "Serie A") to 1L, ("Italia" to "Serie B") to 21L,
        ("Italia" to "Serie C - Girone A") to 41L, ("Italia" to "Serie C - Girone B") to 61L
    )

    @Test fun mlsParallela() {
        val keys = ordine.keys.filter { it.first == "Stati Uniti" }
        val catena = Divisioni.catena(keys) { ordine.getValue(it) }
        assertEquals(listOf("Stati Uniti" to "MLS Est"), catena)   // una sola: nessuna promozione
        assertEquals(0, Divisioni.livello("Stati Uniti" to "MLS Est", catena))
        assertEquals(0, Divisioni.livello("Stati Uniti" to "MLS Ovest", catena))
        assertEquals(Divisioni.gruppo("MLS Est"), Divisioni.gruppo("MLS Ovest"))
    }

    @Test fun italiaInvariata() {
        val keys = ordine.keys.filter { it.first == "Italia" }.reversed()
        val catena = Divisioni.catena(keys) { ordine.getValue(it) }
        assertEquals(listOf("Italia" to "Serie A", "Italia" to "Serie B"), catena)
        assertEquals(0, Divisioni.livello("Italia" to "Serie A", catena))
        assertEquals(1, Divisioni.livello("Italia" to "Serie B", catena))
        assertEquals(3, Divisioni.livello("Italia" to "Serie C - Girone A", catena))
        assertEquals("Serie B", Divisioni.gruppo("Serie B"))
    }
}
