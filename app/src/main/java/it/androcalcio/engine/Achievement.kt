package it.androcalcio.engine

/** Obiettivi e trofei del giocatore (achievement): si sbloccano una volta sola e restano nel salvataggio. */
object Achievement {
    /** Fotografia della carriera usata per verificare gli sblocchi. */
    data class Snapshot(
        val stagioni: Int = 0, val titoliCampionato: Int = 0, val coppe: Int = 0, val promozioni: Int = 0,
        val vittorie: Int = 0, val golSegnati: Int = 0, val derbyVinti: Int = 0, val migliorieFatte: Int = 0,
        val sponsorAttivi: Int = 0, val budget: Long = 0, val fiducia: Int = 0, val tifosi: Int = 0,
        val obiettiviRaggiunti: Int = 0, val giovaniPromossi: Int = 0, val colloqui: Int = 0, val conferenze: Int = 0,
        val prestiti: Int = 0, val partiteGiocate: Int = 0
    )

    data class Trofeo(val id: String, val nome: String, val descrizione: String, val icona: String, val bonus: BonusObiettivi.Tipo, val ok: (Snapshot) -> Boolean)

    val TUTTI: List<Trofeo> = listOf(
        Trofeo("prima_vittoria", "Si comincia", "Vinci la prima partita", "🥇", BonusObiettivi.Tipo.FAMA) { it.vittorie >= 1 },
        Trofeo("10_vittorie", "Dieci e lode", "10 vittorie in carriera", "🔟", BonusObiettivi.Tipo.RECUPERO) { it.vittorie >= 10 },
        Trofeo("50_vittorie", "Mezzo secolo", "50 vittorie in carriera", "🏅", BonusObiettivi.Tipo.FAMA) { it.vittorie >= 50 },
        Trofeo("100_vittorie", "Cento e non sentirli", "100 vittorie in carriera", "💯", BonusObiettivi.Tipo.STAFF) { it.vittorie >= 100 },
        Trofeo("100_gol", "Pioggia di gol", "100 gol segnati in carriera", "⚽", BonusObiettivi.Tipo.CRESCITA) { it.golSegnati >= 100 },
        Trofeo("500_gol", "Cannoniere", "500 gol segnati in carriera", "🎯", BonusObiettivi.Tipo.FAMA) { it.golSegnati >= 500 },
        Trofeo("primo_titolo", "Campioni!", "Vinci un campionato", "🏆", BonusObiettivi.Tipo.STAFF) { it.titoliCampionato >= 1 },
        Trofeo("tre_titoli", "Dinastia", "Vinci 3 campionati", "👑", BonusObiettivi.Tipo.FAMA) { it.titoliCampionato >= 3 },
        Trofeo("coppa", "Coppa in bacheca", "Vinci una coppa nazionale", "🥈", BonusObiettivi.Tipo.STAFF) { it.coppe >= 1 },
        Trofeo("promozione", "Si sale", "Ottieni una promozione", "⬆", BonusObiettivi.Tipo.FAMA) { it.promozioni >= 1 },
        Trofeo("tre_promozioni", "Scalatore", "Ottieni 3 promozioni", "🧗", BonusObiettivi.Tipo.CRESCITA) { it.promozioni >= 3 },
        Trofeo("derby", "Re del derby", "Vinci un derby", "🔥", BonusObiettivi.Tipo.RECUPERO) { it.derbyVinti >= 1 },
        Trofeo("derby5", "Padroni della città", "Vinci 5 derby", "🏙", BonusObiettivi.Tipo.FAMA) { it.derbyVinti >= 5 },
        Trofeo("costruttore", "Cantiere aperto", "Completa 5 migliorie", "🏗", BonusObiettivi.Tipo.CANTIERI) { it.migliorieFatte >= 5 },
        Trofeo("architetto", "Architetto", "Completa 15 migliorie", "🏛", BonusObiettivi.Tipo.CANTIERI) { it.migliorieFatte >= 15 },
        Trofeo("sponsor5", "Maglia piena", "5 sponsor attivi insieme", "💼", BonusObiettivi.Tipo.FAMA) { it.sponsorAttivi >= 5 },
        Trofeo("sponsor10", "Maglia sold out", "10 sponsor attivi insieme", "💰", BonusObiettivi.Tipo.STAFF) { it.sponsorAttivi >= 10 },
        Trofeo("milionario", "Cassa piena", "Budget oltre 50 milioni", "🏦", BonusObiettivi.Tipo.CANTIERI) { it.budget >= 50_000_000L },
        Trofeo("fiducia", "Cocco del presidente", "Fiducia della dirigenza sopra 90", "🤝", BonusObiettivi.Tipo.STAFF) { it.fiducia >= 90 },
        Trofeo("tifosi", "Piazza in delirio", "Umore dei tifosi sopra 90", "📣", BonusObiettivi.Tipo.RECUPERO) { it.tifosi >= 90 },
        Trofeo("obiettivo", "Missione compiuta", "Raggiungi un obiettivo della dirigenza", "✅", BonusObiettivi.Tipo.CRESCITA) { it.obiettiviRaggiunti >= 1 },
        Trofeo("obiettivo3", "Affidabile", "Raggiungi 3 obiettivi", "🎖", BonusObiettivi.Tipo.STAFF) { it.obiettiviRaggiunti >= 3 },
        Trofeo("giovani", "Talent scout", "Promuovi 3 giovani dal vivaio", "🌱", BonusObiettivi.Tipo.CRESCITA) { it.giovaniPromossi >= 3 },
        Trofeo("colloqui", "Uomo spogliatoio", "Fai 20 colloqui individuali", "💬", BonusObiettivi.Tipo.RECUPERO) { it.colloqui >= 20 },
        Trofeo("stampa", "Volto noto", "Fai 10 conferenze stampa", "🎤", BonusObiettivi.Tipo.FAMA) { it.conferenze >= 10 },
        Trofeo("prestito", "Mercato creativo", "Fai un prestito", "🔁", BonusObiettivi.Tipo.CRESCITA) { it.prestiti >= 1 },
        Trofeo("stagioni5", "Veterano", "Allena per 5 stagioni", "📅", BonusObiettivi.Tipo.CANTIERI) { it.stagioni >= 5 },
        Trofeo("stagioni10", "Una vita in panchina", "Allena per 10 stagioni", "🪑", BonusObiettivi.Tipo.FAMA) { it.stagioni >= 10 },
        Trofeo("partite200", "Maratoneta", "200 partite giocate", "🏃", BonusObiettivi.Tipo.RECUPERO) { it.partiteGiocate >= 200 },
        Trofeo("25_vittorie", "Squadra che vince", "25 vittorie in carriera", "✌", BonusObiettivi.Tipo.RECUPERO) { it.vittorie >= 25 },
        Trofeo("200_vittorie", "Leggenda", "200 vittorie in carriera", "🌟", BonusObiettivi.Tipo.STAFF) { it.vittorie >= 200 },
        Trofeo("250_gol", "Attacco atomico", "250 gol segnati in carriera", "💥", BonusObiettivi.Tipo.CRESCITA) { it.golSegnati >= 250 },
        Trofeo("1000_gol", "Mille e una rete", "1000 gol segnati in carriera", "🚀", BonusObiettivi.Tipo.FAMA) { it.golSegnati >= 1000 },
        Trofeo("cinque_titoli", "Imbattibili", "Vinci 5 campionati", "🦁", BonusObiettivi.Tipo.STAFF) { it.titoliCampionato >= 5 },
        Trofeo("tre_coppe", "Specialista di coppe", "Vinci 3 coppe nazionali", "🍾", BonusObiettivi.Tipo.RECUPERO) { it.coppe >= 3 },
        Trofeo("derby10", "Incubo dei rivali", "Vinci 10 derby", "😈", BonusObiettivi.Tipo.FAMA) { it.derbyVinti >= 10 },
        Trofeo("primo_mattone", "Primo mattone", "Completa una miglioria", "🧱", BonusObiettivi.Tipo.CANTIERI) { it.migliorieFatte >= 1 },
        Trofeo("citta_sportiva", "Città dello sport", "Completa 30 migliorie", "🏟", BonusObiettivi.Tipo.CANTIERI) { it.migliorieFatte >= 30 },
        Trofeo("sponsor3", "Prime firme", "3 sponsor attivi insieme", "✍", BonusObiettivi.Tipo.CANTIERI) { it.sponsorAttivi >= 3 },
        Trofeo("cassa100", "Forziere", "Budget oltre 100 milioni", "💎", BonusObiettivi.Tipo.STAFF) { it.budget >= 100_000_000L },
        Trofeo("obiettivo10", "Una garanzia", "Raggiungi 10 obiettivi", "🛡", BonusObiettivi.Tipo.STAFF) { it.obiettiviRaggiunti >= 10 },
        Trofeo("primo_giovane", "Primo germoglio", "Promuovi un giovane dal vivaio", "🌿", BonusObiettivi.Tipo.CRESCITA) { it.giovaniPromossi >= 1 },
        Trofeo("giovani10", "Cantera d'oro", "Promuovi 10 giovani dal vivaio", "🌳", BonusObiettivi.Tipo.CRESCITA) { it.giovaniPromossi >= 10 },
        Trofeo("colloqui50", "Porta sempre aperta", "Fai 50 colloqui individuali", "🚪", BonusObiettivi.Tipo.RECUPERO) { it.colloqui >= 50 },
        Trofeo("stampa30", "Re dei microfoni", "Fai 30 conferenze stampa", "📺", BonusObiettivi.Tipo.FAMA) { it.conferenze >= 30 },
        Trofeo("partite50", "Rodaggio finito", "50 partite giocate", "👟", BonusObiettivi.Tipo.RECUPERO) { it.partiteGiocate >= 50 },
        Trofeo("partite500", "Instancabile", "500 partite giocate", "⏳", BonusObiettivi.Tipo.CANTIERI) { it.partiteGiocate >= 500 }
    )

    fun sbloccati(s: Snapshot): Set<String> = TUTTI.filter { it.ok(s) }.map { it.id }.toSet()

    fun nuovi(prima: Set<String>, s: Snapshot): List<Trofeo> = TUTTI.filter { it.id !in prima && it.ok(s) }

    fun encode(ids: Set<String>) = ids.sorted().joinToString(",")
    fun decode(s: String?): Set<String> = s.orEmpty().split(",").filter { it.isNotBlank() }.toSet()
}
