package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Preferenze in stile FM (lavoro 12): per ogni giocatore una squadra, un allenatore e fino a 2 compagni preferiti.
 * Non si salva nulla: nascono dal nome e dalla nazionalità (sempre uguali), scelti tra club e allenatori esistenti
 * e tra i compagni attuali. Effetti (decisione 149): un po' di morale ogni partita, più intesa con i compagni preferiti,
 * più voglia di firmare per la squadra o l'allenatore preferito.
 */
object Preferenze {
    private fun h(p: Player, sale: Int): Int = Math.floorMod(p.name.hashCode() * 31 + p.nationality.hashCode() * 17 + sale * 7919, 100_003)

    /** Un giocatore su cinque non ha preferenze (indifferente). */
    private fun haPreferenze(p: Player, sale: Int) = h(p, sale + 99) % 5 != 0

    fun squadra(p: Player, club: List<String>): String? =
        if (club.isEmpty() || !haPreferenze(p, 1)) null else club.sorted()[h(p, 1) % club.size]

    fun allenatore(p: Player, allenatori: List<String>): String? =
        if (allenatori.isEmpty() || !haPreferenze(p, 2)) null else allenatori.sorted()[h(p, 2) % allenatori.size]

    /** Fino a 2 compagni di rosa (non se stesso), sempre gli stessi finché sono in rosa. */
    fun compagni(p: Player, rosa: List<Player>): List<Player> {
        val altri = rosa.filter { it.id != p.id }.sortedBy { it.id }
        if (altri.size < 2 || !haPreferenze(p, 3)) return emptyList()
        val a = h(p, 3) % altri.size
        val b = (a + 1 + h(p, 4) % (altri.size - 1)) % altri.size
        return listOf(altri[a], altri[b])
    }

    /** Morale in più (o in meno) a ogni partita: +1 se allena/gioca per i preferiti, +1 per ogni compagno preferito titolare (max +2). */
    fun bonusMorale(p: Player, mioClub: String, mioAllenatore: String?, club: List<String>, allenatori: List<String>, rosa: List<Player>): Int {
        var b = 0
        if (squadra(p, club) == mioClub) b += 1
        if (mioAllenatore != null && allenatore(p, allenatori) == mioAllenatore) b += 1
        b += compagni(p, rosa).count { it.starter }.coerceAtMost(2)
        return b
    }

    /** Punti percentuali in più di voglia di firmare (rinnovo o acquisto) per questo club e questo allenatore. */
    fun vogliaDiFirmare(p: Player, club: String, allenatore: String?, clubs: List<String>, allenatori: List<String>): Int =
        (if (squadra(p, clubs) == club) 15 else 0) + (if (allenatore != null && allenatore(p, allenatori) == allenatore) 10 else 0)

    /** Testo per la scheda. */
    fun testo(p: Player, club: List<String>, allenatori: List<String>, rosa: List<Player>): String {
        val sq = squadra(p, club); val al = allenatore(p, allenatori); val cp = compagni(p, rosa)
        if (sq == null && al == null && cp.isEmpty()) return "Nessuna preferenza particolare."
        return buildList {
            sq?.let { add("squadra: $it") }; al?.let { add("allenatore: $it") }
            if (cp.isNotEmpty()) add("compagni: " + cp.joinToString(", ") { it.name })
        }.joinToString(" · ").replaceFirstChar { it.uppercase() }
    }
}
