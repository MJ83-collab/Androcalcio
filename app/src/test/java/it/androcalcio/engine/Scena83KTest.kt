package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class Scena83KTest {
    private val cartella = listOf(File("src/main/assets/k83"), File("app/src/main/assets/k83")).first { it.exists() }

    @Test fun mosseUgualiAlFile() {
        val nomi = Regex("\"n\":\"([a-zA-Z_0-9]+)\"").findAll(File(cartella, "pose.json").readText()).map { it.groupValues[1] }.toList()
        assertEquals(Scena83K.MOSSE, nomi)
        val quante = Regex("\"q\":(\\d+)").findAll(File(cartella, "pose.json").readText()).sumOf { it.groupValues[1].toInt() }
        assertEquals(quante * 204L * 4L, File(cartella, "pose.bin").length())
    }

    /** 23/12: il motore era pronto ma il gioco non lo sapeva (const non sta in window) e dopo 20 secondi tornava a retroHD. */
    @Test fun ilMotoreRispondeAlGioco() {
        val js = File(cartella, "partita.js").readText()
        assertTrue(Scena83K.DOMANDA.startsWith("window.K83") && "window.K83=K83" in js)
        for (f in listOf("motore.js", "scena.js", "partita.js")) assertTrue(f, "??=" !in File(cartella, f).readText())   // WebView vecchie
    }

    @Test fun ogniGestoHaLaSuaMossa() {
        for (g in Animazioni.Gesto.values()) for (t in listOf(0f, 0.3f, 0.99f)) {
            val m = Scena83K.gesto(g, t, true, 1f, 0f)
            if (g == Animazioni.Gesto.NESSUNO) assertNull(m) else assertTrue("$g", m!!.nome in Scena83K.MOSSE && m.k in 0f..1f)
        }
        for (e in Esultanza.Gesto.values()) FigureHD.mossa(Esultanza.pose(e, 1.2f), 0f, 0f, 1f, 5L, false)?.let { assertTrue(it.nome, it.nome in Scena83K.MOSSE) }
    }

    @Test fun tuffoDallaParteGiusta() {
        // portiere della porta di sinistra: guarda a destra, la sua sinistra è verso y più grandi
        assertEquals("tuffoS", Scena83K.gesto(Animazioni.Gesto.TUFFO, 0.3f, true, 1f, 0f)!!.nome)
        assertEquals("tuffoD", Scena83K.gesto(Animazioni.Gesto.TUFFO, 0.3f, true, 1f, Math.PI.toFloat())!!.nome)
        assertNull(Scena83K.gesto(Animazioni.Gesto.TUFFO, 2.8f, true, 1f, 0f))   // si è rialzato
        var prima = -1f; for (i in 0..16) { val k = Scena83K.puntoTuffo(i / 10f)!!; assertTrue(k >= prima); prima = k }
    }

    @Test fun testiSicuri() {
        assertEquals("\"Dell'Orto \\\"9\\\" \\\\ \\u003c/script>\"", Scena83K.testo("Dell'Orto \"9\" \\ </script>\n"))
    }

    /** I messaggi veri del gioco: strumenti/partita_3d/prova_app.py li passa al motore grafico. */
    @Test fun messaggi() {
        val stili = Maglie.Stile.values()
        val uomini = (0 until 22).map { i -> Scena83K.Aspetto(if (i < 11) 0xC4182C else 0x1F6FD0, 0xF5F5F5, 0xFFD821, stili[(i * 3 + 1) % stili.size], 0xFFFFFF, 0x14215C, i % 11 + 1,
            "D'Amico $i", if (i < 11) "Osso Duro" else "Paletta Civile", 0xE6B594, 0x1A1310, i % 5, 0.3f, 0xF01858) }
        val f = Scena83K.formazione(uomini, SponsorCane.NOMI, 0xC4182C to 0xF5F5F5, false)
        val s = Scena83K.stato(0.5f, 0.5f, 0.3f, 4, false, 0.5f to 0.5f, true, 3,
            (0 until 22).map { Scena83K.Uomo(0.44f + 0.012f * (it % 11), if (it < 11) 0.52f else 0.46f, 0f, -1.57f, "fermo", 0.2f) }, Scena83K.Cane(0.5f, 1.02f, 1f, "galoppa", 0.3f, Triple(0.51f, 1.02f, 0.4f)))
        assertEquals(10 + 22 * 6 + 6 + 4 + 2 + 4 + 5, s.split(",").size)   // in fondo: chi tiene la palla, come, occhi, barella, pazzie
        assertEquals(1, s.split(",").count { it.toIntOrNull() == null })   // solo il fumetto è testo
        val b = File(cartella.parentFile.parentFile.parentFile.parentFile, "build").apply { mkdirs() }
        File(b, "k83_messaggi.json").writeText("{\"f\":$f,\"s\":[$s]}")
    }

    @Test fun kitInCampo() {
        fun k(c: Long) = Maglie.Kit(Maglie.Stile.STRISCE, c, 0xFFFFFFFFL, 0xFF000000L, Maglie.Colletto.V, false)
        val casa = Maglie.Divisa("Korvo", k(0xFFC62828L), k(0xFFF5F5F5L), k(0xFF1A1A1AL)); val osp = Maglie.Divisa("Korvo", k(0xFFC62830L), k(0xFF14215CL), k(0xFFF9D71CL))
        val (h, a) = Maglie.kitInCampo(casa, osp, 0L)
        assertEquals(casa.casa, h); assertEquals(osp.trasferta, a)   // rosso contro rosso: gli ospiti cambiano
        val (ch, ca) = Maglie.coloriInCampo(casa, osp, 0L)
        assertEquals(h!!.c1 to h.c2, ch); assertEquals(a!!.c1 to a.c2, ca)
    }
}
