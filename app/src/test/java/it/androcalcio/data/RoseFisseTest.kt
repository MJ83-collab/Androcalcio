package it.androcalcio.data

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoseFisseTest {

    /** Squadre nell'ordine di assets/squadre.json (ogni oggetto ha nazione, campionato e squadra in quest'ordine). */
    private val squadre: List<RoseFisse.Squadra> by lazy {
        val testo = File("src/main/assets/squadre.json").readText()
        val regex = Regex("\"nazione\": \"([^\"]*)\",\\s*\"campionato\": \"([^\"]*)\",\\s*\"squadra\": \"([^\"]*)\"")
        val trovate = regex.findAll(testo).map {
            RoseFisse.Squadra(it.groupValues[1], it.groupValues[2], it.groupValues[3])
        }.toList()
        assertEquals("Il regex deve leggere tutte le squadre del file", testo.split("\"squadra\":").size - 1, trovate.size)
        trovate
    }

    @Test
    fun generazioneEDeterministica() {
        val prima = RoseFisse.toCsv(RoseFisse.genera(squadre))
        val seconda = RoseFisse.toCsv(RoseFisse.genera(squadre))
        assertEquals(prima, seconda)
    }

    @Test
    fun csvSiRileggeUguale() {
        val csv = RoseFisse.toCsv(RoseFisse.genera(squadre))
        assertEquals(csv, RoseFisse.toCsv(RoseFisse.fromCsv(csv)))
    }

    /**
     * Scrive il CSV in app/build/rose_fisse.csv (la CI lo carica come artifact).
     * Se assets/rose_fisse.csv esiste, le rose devono coincidere: così un cambio al generatore
     * non altera le rose congelate per sbaglio.
     */
    @Test
    fun rosaCoincideConIlFileCongelato() {
        val csv = RoseFisse.toCsv(RoseFisse.genera(squadre))
        File("build/rose_fisse.csv").apply { parentFile.mkdirs(); writeText(csv) }
        val congelato = File("src/main/assets/rose_fisse.csv")
        if (congelato.exists()) {
            // Gli overall e i parametri del file sono stati adattati alla forza reale dei club (strumenti/forza_squadre.py):
            // si confrontano solo squadra, ruolo, età, nazionalità e nome di ogni giocatore.
            fun chiave(t: String) = t.lines().filter { it.isNotBlank() }.map { r -> r.split("|").let { c -> listOf(c[0], c[1], c[2], c[6], c.getOrElse(9) { "" }) } }
            assertEquals(
                "Le rose generate non coincidono con assets/rose_fisse.csv (squadre, ruoli o nomi): rigenera il file dall'artifact",
                chiave(congelato.readText()), chiave(csv)
            )
        } else {
            // Primo congelamento: il CSV finisce nel log della CI tra i due marcatori
            println("ROSE_FISSE_INIZIO")
            print(csv)
            println("ROSE_FISSE_FINE")
        }
        assertTrue(csv.lines().size > 500)
    }

    /** Bilanciamento alla FM: pochi fenomeni, pochissimi con potenziale 90+, nessun "tutti fortissimi". */
    @Test
    fun talentiEStelleSonoRari() {
        val righe = RoseFisse.genera(squadre)
        val g = righe.map { it.giocatore }
        val n = g.size.toDouble()
        val pot90 = g.count { it.potential >= 90 }
        val ov88 = g.count { it.overall >= 88 }
        val ov90 = g.count { it.overall >= 90 }
        val pot85 = g.count { it.potential >= 85 && it.age < 22 }
        println("BILANCIO giocatori=${g.size} ov>=88:$ov88 ov>=90:$ov90 pot>=90:$pot90 giovani pot>=85:$pot85")
        assertTrue("pot>=90: $pot90", pot90 / n < 0.01)
        assertTrue("ov>=90: $ov90", ov90 <= 8)
        assertTrue("ov>=88: $ov88", ov88 <= 40)
        assertTrue("giovani pot>=85: $pot85", pot85 / n < 0.02)
        assertTrue("nessuno sopra 87 che non sia una stella", g.none { it.overall > 87 && it.age < 23 })
    }
}
