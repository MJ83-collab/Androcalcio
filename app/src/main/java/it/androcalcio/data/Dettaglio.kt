package it.androcalcio.data

/** Tutto ciò che la scheda di un giocatore mostra oltre ai suoi parametri. */
data class DettaglioGiocatore(
    val player: Player,
    val squadra: String,
    val clausola: Clausola?,
    val stagioni: List<PlayerStat>,
    val nazionaleStagioni: List<NazionaleStat>,
    val convocazioni: List<Convocazione>,
    val squadreStagioni: Map<Long, String> = emptyMap(),
    val votiStagioni: Map<String, Double> = emptyMap(),   // stagione -> voto medio (solo con la tua squadra)
    val infortuni: List<Pair<String, Int>> = emptyList(), // stagione, giorni di stop (lavoro 111)
    val minutiPct: Int? = null,
    val storico: List<StoricoGiocatore> = emptyList(),   // abilità e potenziale nel tempo
    val forma: List<Double> = emptyList(),   // ultimi voti, dal più vecchio
    val stima: it.androcalcio.engine.Conoscenza.Stima? = null,   // potenziale stimato da chi lo conosce
    val parereRosa: String = "",                                  // parere del vice per la prima squadra (solo i tuoi)
    val affinita: Pair<String, String>? = null,                   // affinità di carattere con la tua squadra
    val mio: Boolean = false,
    val testFisio: String? = null,                                // esito del test del fisioterapista, se fatto
    val mente: IntArray? = null,                                  // valori mentali (solo tuoi, con lo psicologo)
    val parerePsi: List<String> = emptyList(),                    // parere dello psicologo
    val preferenze: String = "",                                // squadra, allenatore e compagni preferiti (solo tuoi)
    val tutorTesto: String? = null,                               // stato del tutoraggio in corso (solo tuoi)
    val tutorOpzioni: List<Triple<Long, String, String>> = emptyList()   // (id tutor, ruolo, testo) possibili (solo tuoi)
)
