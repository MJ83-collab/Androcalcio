package it.androcalcio.engine

/**
 * Le tattiche di Marco, salvate con un nome (10/12): modulo, mentalità, pressing, linea, ampiezza, fasce,
 * schema dei piazzati, piano tattico, istruzioni (marcature e posizioni libere), titolari e ruolo/compito di ognuno.
 * Si salvano e si ricaricano quando vuoi, anche a stagioni di distanza (chi non è più in rosa viene saltato).
 */
object TattichePersonali {
    const val KEY = "tattiche_mie"
    const val MAX = 12
    const val MAX_NOME = 24
    private const val REC = "§"
    private const val CAMPO = "¦"

    data class Tattica(
        val nome: String, val modulo: Int, val mentalita: Int, val pressing: Int, val linea: Int, val ampiezza: Int,
        val fasce: Int, val schema: Int, val piano: String, val istruzioni: String,
        val titolari: List<Long>, val ruoli: Map<Long, Pair<String, String>>   // id -> (ruoloPartita, compito)
    )

    fun pulisciNome(n: String): String =
        n.replace(REC, " ").replace(CAMPO, " ").replace(Regex("\\s+"), " ").trim().take(MAX_NOME)

    fun encode(l: List<Tattica>): String = l.joinToString(REC) { t ->
        listOf(
            pulisciNome(t.nome), t.modulo, t.mentalita, t.pressing, t.linea, t.ampiezza, t.fasce, t.schema,
            t.piano.replace(REC, "").replace(CAMPO, ""), t.istruzioni.replace(REC, "").replace(CAMPO, ""),
            t.titolari.joinToString(","),
            t.ruoli.entries.joinToString(",") { "${it.key}=${it.value.first}/${it.value.second}" }
        ).joinToString(CAMPO)
    }

    fun decode(s: String?): List<Tattica> {
        if (s.isNullOrBlank()) return emptyList()
        return s.split(REC).mapNotNull { r ->
            val c = r.split(CAMPO)
            if (c.size < 12 || c[0].isBlank()) return@mapNotNull null
            val n = c.subList(1, 8).map { it.toIntOrNull() ?: return@mapNotNull null }
            Tattica(
                c[0], n[0], n[1], n[2], n[3], n[4], n[5], n[6], c[8], c[9],
                c[10].split(",").mapNotNull { it.toLongOrNull() },
                c[11].split(",").mapNotNull { x ->
                    val a = x.split("=", limit = 2); val id = a.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                    val b = a.getOrNull(1)?.split("/", limit = 2) ?: return@mapNotNull null
                    id to (b.getOrElse(0) { "" } to b.getOrElse(1) { "" })
                }.toMap()
            )
        }
    }

    /** Aggiunge o sostituisce (stesso nome, senza badare alle maiuscole). Al massimo [MAX]: se è piena, null. */
    fun salva(l: List<Tattica>, t: Tattica): List<Tattica>? {
        val nome = pulisciNome(t.nome)
        if (nome.isEmpty()) return null
        val nuova = t.copy(nome = nome)
        val i = l.indexOfFirst { it.nome.equals(nome, ignoreCase = true) }
        return if (i >= 0) l.toMutableList().also { it[i] = nuova } else if (l.size >= MAX) null else l + nuova
    }

    fun elimina(l: List<Tattica>, nome: String): List<Tattica> = l.filterNot { it.nome.equals(nome, ignoreCase = true) }
}
