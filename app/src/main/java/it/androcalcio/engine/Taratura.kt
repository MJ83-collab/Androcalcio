package it.androcalcio.engine

/**
 * Lavoro 14: numeri del motore tarati sulle medie della Serie A 2024/25 (per partita, due squadre):
 * gol 2,56; casa 40% / pareggi 28% / trasferta 32%; gialli 3,8; rossi 0,21; tiri ~25; in porta ~8,5;
 * falli ~24; angoli ~9,5; fuorigioco ~3,5; passaggi ~470 a squadra con l'83% di precisione.
 * Il test `CalibrazioneSerieATest` simula 1000 partite e controlla di stare vicino a questi valori.
 */
object Taratura {
    const val FALLI_MINUTO = 0.108          // per squadra, prima di aggressività e pressing
    const val ANGOLI_AZIONE = 0.36          // calci d'angolo per azione d'attacco
    const val FUORIGIOCO_AZIONE = 0.14      // fuorigioco per azione d'attacco
    const val PASSAGGI_MINUTO = 10.5        // passaggi al minuto per tutto il possesso
    const val PASSAGGI_BASE = 0.66
    const val PASSAGGI_PA = 0.26
}
