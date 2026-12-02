package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Giocatori-simbolo in stile manga della squadra "Hoshizora Ryu" (J2 League giapponese, al posto della più debole).
 * Nomi, volti e storie inventati: nessun personaggio o nome di opere esistenti.
 * Sono giovani con abilità ancora bassa ma potenziale altissimo: crescono nel tempo se li fai giocare.
 */
object StelleManga {
    const val SQUADRA = "Hoshizora Ryu"

    data class Stella(val nome: String, val ruolo: String, val titolo: String, val storia: String,
                      val eta: Int, val abilita: Int, val potenziale: Int)

    val ELENCO = listOf(
        Stella("R. Kaminari", "A", "Il bomber dal tiro-tuono",
            "Cresciuto sui campi di terra di un paesino di montagna, calcia a occhi chiusi e la palla esplode in porta. Il suo tiro è già potentissimo, ma sbaglia ancora le scelte.",
            18, 62, 94),
        Stella("S. Tetsukabe", "P", "Il portiere prodigio",
            "Alto e silenzioso, para tutto ciò che vede. A 17 anni ha già riflessi da campione, ma esce male sui cross.",
            17, 60, 93),
        Stella("K. Mikazuki", "C", "Il capitano geniale",
            "Legge la partita tre passaggi prima degli altri e tiene unita la squadra. Fisicamente è ancora fragile.",
            19, 63, 92)
    )

    fun di(nome: String): Stella? = ELENCO.firstOrNull { it.nome == nome }

    /** Trasforma nella rosa di [SQUADRA] i tre giocatori migliori dei ruoli A, P e C nelle stelle manga; gli altri restano uguali. */
    fun applica(rosa: List<Player>): List<Player> {
        val indici = mutableMapOf<String, Int>()
        for (s in ELENCO) {
            val i = rosa.indices.filter { rosa[it].role == s.ruolo }.maxByOrNull { rosa[it].overall } ?: continue
            indici[s.ruolo] = i
        }
        return rosa.mapIndexed { i, p ->
            val s = ELENCO.firstOrNull { indici[it.ruolo] == i } ?: return@mapIndexed p
            when (s.ruolo) {
                "A" -> p.copy(name = s.nome, age = s.eta, overall = s.abilita, potential = s.potenziale, contract = 4, fi = 84, ti = 92, ve = 78, pos = "CA", morale = 90)
                "P" -> p.copy(name = s.nome, age = s.eta, overall = s.abilita, potential = s.potenziale, contract = 4, gm = 88, ri = 86, morale = 90, pos = "POR")
                else -> p.copy(name = s.nome, age = s.eta, overall = s.abilita, potential = s.potenziale, contract = 4, pa = 90, qu = 86, dr = 80, morale = 90, pos = "MP")
            }
        }
    }
}
