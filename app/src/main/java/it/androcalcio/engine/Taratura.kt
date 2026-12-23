package it.androcalcio.engine

/**
 * Lavoro 14: numeri del motore tarati sulle medie della Serie A 2024/25 (per partita, due squadre):
 * gol 2,56; casa 40% / pareggi 28% / trasferta 32%; gialli 3,8; rossi 0,21; tiri ~25; in porta ~8,5;
 * falli ~24; angoli ~9,5; fuorigioco ~3,5; passaggi ~470 a squadra con l'83% di precisione.
 * Il test `CalibrazioneSerieATest` simula 1000 partite e controlla di stare vicino a questi valori.
 */
object Taratura {
    // Seconda prova: gol 2,43, tiri 25,9, in porta 8,9, falli 23,6, angoli 9,5, fuorigioco 3,6, gialli 3,76, rossi 0,40, passaggi 490 (83%)
    // Prima prova (1000 partite): gol 2,92, tiri 12, in porta 6,6, gialli 1,66, angoli 8,7, fuorigioco 3,3, passaggi 579 (85%)
    const val AZIONI_MINUTO = 0.59          // azioni d'attacco al minuto (era 0,26): più tiri, come in Serie A
    const val GOL_TIRO = 0.093              // probabilità base di gol di un tiro su azione (era 0,089: con meno bonus casa i gol erano scesi a 2,41)
    const val GOL_TIRO_MIN = 0.03
    const val GOL_TIRO_MAX = 0.20
    const val PARATE = 0.265                // tiri non a segno che finiscono in porta (parati); gli altri fuori
    const val GIALLI_MINUTO = 0.042         // era 0,018
    const val ROSSO_DIRETTO_MINUTO = 0.0002 // era 0,0005
    const val AMMONITO_PRUDENTE = 0.5       // chi ha già un giallo evita il secondo una volta su due
    const val FALLI_MINUTO = 0.091          // per squadra, prima di aggressività e pressing
    const val ANGOLI_AZIONE = 0.175          // calci d'angolo per azione d'attacco
    const val FUORIGIOCO_AZIONE = 0.066      // fuorigioco per azione d'attacco
    const val PASSAGGI_MINUTO = 8.5        // passaggi al minuto per tutto il possesso
    const val PASSAGGI_BASE = 0.64
    const val PASSAGGI_PA = 0.26
}
