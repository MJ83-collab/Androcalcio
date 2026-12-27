package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.Youth
import kotlin.random.Random

/**
 * Scala delle abilità (27/12, richiesta di Marco): tutti i giocatori valgono 15 punti in meno, abilità e potenziale, e le gemme sono rare
 * come in Football Manager. Restano com'erano le icone, che devono essere i più forti, e Gabriele Jannino.
 *
 * - Le rose di partenza (rose_fisse.csv, [it.androcalcio.data.RoseFisse], All Star) sono ancora scritte sulla scala vecchia: le converte
 *   [giocatore], una volta sola, in carriera nuova, vecchia, caricata o importata. La chiave [CHIAVE] nello stato dice che è già fatto.
 * - Tutto ciò che nasce durante la partita (vivaio, osservatori, scuole, giovani nuovi) nasce già sulla scala nuova.
 * - Il motore della partita, i duelli e la fisica erano tarati sulla scala vecchia: leggono i valori con [piena] e [motore], così i gol restano quelli.
 */
object Scala {
    const val PUNTI = 15
    const val CHIAVE = "scala15"
    const val GABRIELE = "Gabriele Jannino"
    /** Il più forte dei giocatori normali: sopra ci sono solo le icone e Gabriele. */
    const val TETTO = 76
    /** Potenziale massimo di un ragazzo normale e di una gemma. */
    const val POT_NORMALE = 66
    const val POT_GEMMA = 78
    /** Una gemma ogni tante leve del vivaio. */
    const val GEMMA_SU_CENTO = 1

    /** Icone e Gabriele: la conversione non li tocca. */
    fun intoccabile(nome: String) = nome == GABRIELE || Icone.di(nome) != null

    /** Un parametro sulla scala piena (0..99), per le formule del motore tarate prima del 27/12. */
    fun piena(v: Int): Int = (v + PUNTI).coerceAtMost(99)
    /** Un valore del motore sulla scala piena; oltre 99 (icone adulte) cresce piano, così la partita resta una partita. */
    fun motore(v: Double): Double = (v + PUNTI).let { if (it <= 99.0) it else 99.0 + (it - 99.0) * 0.3 }

    /** Potenziale convertito: quello di prima meno 15; fra i giovani sopra [soglia] solo uno su otto resta una gemma vera. */
    fun potenziale(vecchio: Int, eta: Int, seme: Long, soglia: Int): Int {
        val n = (vecchio - PUNTI).coerceAtLeast(MINIMO)
        if (eta > 23 || n <= soglia || Random(seme * 31 + 27).nextInt(8) == 0) return n
        return soglia + (n - soglia) / 3
    }

    const val MINIMO = 15

    fun giocatore(p: Player): Player {
        if (intoccabile(p.name)) return p
        fun g(v: Int) = (v - PUNTI).coerceIn(10, 99)
        val ov = (p.overall - PUNTI).coerceIn(MINIMO, 99)
        return p.copy(overall = ov, potential = maxOf(ov, potenziale(p.potential, p.age, p.id + p.name.hashCode(), 66)),
            ve = g(p.ve), re = g(p.re), ag = g(p.ag), qu = g(p.qu), gm = if (p.role == "P") g(p.gm) else p.gm,
            en = g(p.en), pa = g(p.pa), dr = g(p.dr), fi = g(p.fi), ti = g(p.ti), ri = g(p.ri))
    }

    fun ragazzo(y: Youth): Youth {
        if (intoccabile(y.name)) return y
        val ov = (y.overall - PUNTI).coerceIn(MINIMO, 99)
        return y.copy(overall = ov, potential = maxOf(ov, potenziale(y.potential, y.age, y.id + y.name.hashCode(), 60)))
    }

    fun bambino(b: ScuoleCalcio.Bambino): ScuoleCalcio.Bambino {
        val ov = (b.livello - PUNTI).coerceIn(MINIMO, 99)
        return b.copy(livello = ov, potenziale = maxOf(ov, potenziale(b.potenziale, b.eta, b.id + b.nome.hashCode(), 60)))
    }

    /** Potenziale di un ragazzo nuovo: attorno a [base], quasi mai oltre [POT_NORMALE]; [gemme] su cento sono fuori dal comune. */
    fun nuovoPotenziale(base: Int, rng: Random, gemme: Int = GEMMA_SU_CENTO): Int {
        val n = (base + (rng.nextInt(-9, 10) + rng.nextInt(-9, 10)) / 2).coerceIn(25, POT_NORMALE)
        return if (rng.nextInt(100) < gemme) (n + rng.nextInt(9, 17)).coerceIn(62, POT_GEMMA) else n
    }

    /** Un'icona arrivata con la versione 0.9.193 a 15 anni: torna bambino di 10, come quelle nuove. Vale solo per chi non è nella squadra di Marco. */
    fun icona(p: Player, rng: Random): Player? {
        val v = Icone.di(p.name) ?: return null
        if (p.age != 15) return null
        return Icone.giovane(v, p.teamId, rng).copy(id = p.id, contract = p.contract, numero = p.numero, starter = p.starter)
    }
}
