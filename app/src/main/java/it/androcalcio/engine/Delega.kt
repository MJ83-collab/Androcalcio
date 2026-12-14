package it.androcalcio.engine

/** Compiti delegati allo staff (richiesta di Marco 04/12): chi è delegato agisce da solo finché c'è budget. */
object Delega {
    const val KEY = "delega_staff"
    /** Figure che hanno compiti da svolgere, con quello che fanno quando sono delegate. */
    val FIGURE: List<Triple<String, String, String>> = listOf(
        Triple(Staffing.PSICOLOGO, "Psicologo", "sedute sui problemi, un lavoro mentale a settimana"),
        Triple(Staffing.FISIOTERAPISTA, "Fisioterapisti", "test fisici ai titolari, operazioni per stop di 4 settimane o più"),
        Triple(Staffing.PREPARATORE, "Preparatori", "piano mensile e riposo ai titolari stanchi"),
        Triple(Staffing.ASSISTENTE, "Allenatore in seconda", "amichevoli e allenamento di intesa"),
        Triple(Staffing.TUTTOFARE, "Giardiniere", "sceglie la cura del prato"),
        Triple(Staffing.SCOUT, "Osservatori", "partono in missione appena sono liberi"),
        Triple(Staffing.TECNICO, "Allenatori dei fondamentali", "scelgono i giocatori da seguire")
    )
    /** Stop minimo (giorni, lavoro 111) per cui il fisio delegato opera da solo: 4 settimane. */
    const val TURNI_OPERAZIONE = 28
    fun decode(s: String?): Set<String> = s.orEmpty().split(",").filter { c -> FIGURE.any { it.first == c } }.toSet()
    fun encode(r: Set<String>): String = r.joinToString(",")
    /** Cura del prato adatta allo stato del manto (0 ordinaria, 1 curata, 2 professionale). */
    fun curaPrato(prato: Int): Int = if (prato < 50) 2 else if (prato < 80) 1 else 0
}
