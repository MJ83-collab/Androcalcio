package it.androcalcio.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Aggiornamento: confronto delle versioni e lettura della release. */
class AggiornamentoTest {
    @Test fun confrontoNumeroPerNumero() {
        assertTrue(Aggiornamento.piuNuova("0.9.0", "0.8.0"))
        assertTrue(Aggiornamento.piuNuova("v0.10.0", "0.9.0"))
        assertTrue(Aggiornamento.piuNuova("1.0", "0.9.9"))
        assertFalse(Aggiornamento.piuNuova("0.9.0", "0.9.0"))
        assertFalse(Aggiornamento.piuNuova("0.8.9", "0.9.0"))
        assertFalse(Aggiornamento.piuNuova("0.9", "0.9.0"))
    }

    @Test fun leggeLaRelease() {
        val j = """{"tag_name":"v0.9.0","name":"Androcalcio v0.9.0","body":"Novità:\n- presidente\n- \"giornale\"",
            "assets":[{"name":"Androcalcio-v0.9.0.apk","size":123,"browser_download_url":"https://github.com/MJ83-collab/androcalcio/releases/download/v0.9.0/Androcalcio-v0.9.0.apk"}]}"""
        val r = Aggiornamento.daJson(j)!!
        assertEquals("0.9.0", r.versione)
        assertTrue(r.url.endsWith("Androcalcio-v0.9.0.apk"))
        assertTrue(r.note.contains("\n- presidente"))
        assertTrue(r.note.contains("\"giornale\""))
    }

    @Test fun senzaApkOSenzaTagNonValeNulla() {
        assertNull(Aggiornamento.daJson("""{"tag_name":"v1.0.0","assets":[]}"""))
        assertNull(Aggiornamento.daJson("""{"assets":[{"browser_download_url":"https://x/y.apk"}]}"""))
        assertNull(Aggiornamento.daJson("non è json"))
    }
}
