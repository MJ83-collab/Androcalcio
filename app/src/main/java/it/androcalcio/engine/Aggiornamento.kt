package it.androcalcio.engine

/**
 * Aggiornamento dell'app dalle release di GitHub: confronto tra versioni e lettura della risposta dell'API.
 * Parte senza rete e senza Android, così si prova con i test. La rete e l'installazione stanno in `ui/Aggiornamento.kt`.
 */
object Aggiornamento {
    const val API = "https://api.github.com/repos/MJ83-collab/androcalcio/releases/latest"

    data class Release(val versione: String, val url: String, val note: String)

    /** "v0.9.1" o "0.9.1-beta" → [0, 9, 1]. */
    fun numeri(v: String): List<Int> =
        v.trim().removePrefix("v").removePrefix("V").split('.').map { it.takeWhile { c -> c.isDigit() }.toIntOrNull() ?: 0 }

    /** Vero se [remota] è più nuova di [attuale] (confronto numero per numero: 0.10.0 > 0.9.0). */
    fun piuNuova(remota: String, attuale: String): Boolean {
        val r = numeri(remota); val a = numeri(attuale)
        for (i in 0 until maxOf(r.size, a.size)) {
            val x = r.getOrElse(i) { 0 }; val y = a.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun testoJson(s: String) = s.replace("\\n", "\n").replace("\\r", "").replace("\\\"", "\"").replace("\\\\", "\\")

    /** Legge tag, file APK e note dalla risposta di `releases/latest`; null se manca il tag o l'APK. */
    fun daJson(json: String): Release? {
        val tag = Regex("\"tag_name\"\\s*:\\s*\"([^\"]+)\"").find(json)?.groupValues?.get(1) ?: return null
        val apk = Regex("\"browser_download_url\"\\s*:\\s*\"([^\"]+\\.apk)\"").find(json)?.groupValues?.get(1) ?: return null
        val note = Regex("\"body\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").find(json)?.groupValues?.get(1)?.let(::testoJson).orEmpty()
        return Release(tag.removePrefix("v"), apk.replace("\\/", "/"), note.trim())
    }
}
