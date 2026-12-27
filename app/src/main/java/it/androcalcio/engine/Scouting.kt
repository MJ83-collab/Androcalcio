package it.androcalcio.engine

import it.androcalcio.data.Player
import it.androcalcio.data.SeedData
import it.androcalcio.data.Team
import it.androcalcio.data.Youth
import kotlin.random.Random

object Scouting {
    /**
     * Costo di una missione. [scala] = categoria del club (vedi [scala]): nelle serie minori gli scout viaggiano con
     * alberghi, ristoranti e mezzi più economici, quindi costa meno. Massima serie = 1, nessuno sconto.
     */
    fun cost(skill: Int, scala: Double = 1.0): Long =
        ((150_000L - skill * 1_000L).coerceAtLeast(40_000L) * scala).toLong() / 1_000L * 1_000L
    const val FOLLOW_COST = 20_000L
    /** Costo di una osservazione in più, in proporzione alla categoria. */
    fun followCost(scala: Double = 1.0): Long = (FOLLOW_COST * scala).toLong() / 1_000L * 1_000L

    /** Scala di costo del club dalla forza media della rosa (la stessa degli stipendi dello staff): 0,3 .. 1. */
    fun scala(rosa: List<Player>): Double =
        Staffing.scalaCategoria(rosa.map { it.overall }.average().takeIf { !it.isNaN() } ?: 40.0)

    /** Stima del livello: più larga con scout scarso, si stringe a ogni osservazione. */
    fun range(p: Player, skill: Int, observations: Int): IntRange {
        val half = (14 - (skill + IdeeStaff.attuale.scout) / 10 - observations * 2).coerceAtLeast(2)
        val shift = Random(p.id * 31 + observations).nextInt(-half / 2, half / 2 + 1)
        val c = p.overall + shift
        return (c - half).coerceAtLeast(1)..(c + half).coerceAtMost(99)
    }

    /** Parere sull'adattamento alla rosa, in base al ruolo. */
    fun fit(estimate: Int, role: String, squad: List<Player>): String {
        val slots = when (role) { "P" -> 1; "D" -> 4; "C" -> 4; else -> 3 }
        val sorted = squad.filter { it.role == role }.map { it.overall }.sortedDescending()
        val threshold = sorted.getOrNull(slots - 1) ?: sorted.lastOrNull() ?: 0
        return when {
            estimate >= threshold + 2 -> "Migliorerebbe la rosa"
            estimate >= threshold - 3 -> "Valida alternativa"
            else -> "Non adatto alla rosa"
        }
    }
}

object Youths {
    fun generate(team: Team, season: String, rng: Random = Random.Default, bonusVivaio: Int = 0): List<Youth> {
        val q = (team.budget / 1_000_000).toInt().coerceIn(1, 45)
        val nat = team.nazione.ifEmpty { "Italia" }
        val spec = VivaioClub.specialita(team)
        val roles = (spec.ruoli + listOf("P", "D", "C", "A", "D", "C")).take(10)
        return roles.map { role ->
            // Allenatore delle giovanili: abilità alta = potenziale più alto (da -4 a +4 circa); più la qualità del vivaio
            val vivaio = (team.youthCoachSkill - Staffing.NEUTRAL) / 10 + VivaioClub.bonusPotenziale(team)
            val pot = Scala.nuovoPotenziale(38 + q * 2 / 5 + vivaio + bonusVivaio, rng)
            val ov = (pot - rng.nextInt(12, 30)).coerceIn(12, 65)
            val nazY = if (rng.nextInt(100) >= spec.estero) nat else SeedData.codes.keys.random(rng)
            Youth(
                teamId = team.id, season = season,
                name = Nomi.genera(rng, nazY),
                role = role, age = rng.nextInt(15, 19), overall = ov, potential = pot,
                nationality = nazY
            )
        }
    }

    fun judge(v: Int): String = when {
        v < 40 -> "Scarso"
        v < 50 -> "Discreto"
        v < 60 -> "Buono"
        v < 70 -> "Ottimo"
        else -> "Fuoriclasse"
    }

    /** Potenziale percepito: l'errore cala con l'abilità dell'allenatore delle giovanili. */
    fun perceived(y: Youth, coachSkill: Int): Int {
        val amp = (100 - (coachSkill + IdeeStaff.attuale.scout).coerceAtMost(100)) / 5
        val noise = Random(y.id * 17 + 3).nextInt(-amp, amp + 1)
        return (y.potential + noise).coerceIn(15, 99)
    }
}

/** Aree del mondo in cui gli osservatori possono essere mandati a cercare giocatori svincolati. */
object Missioni {
    /** Lavoro 114: in ScoutMission.giornate i giorni si salvano come BASE + giorni; sotto BASE sono giornate vecchie. */
    private const val BASE = 1000
    fun inGiorni(giorni: Int): Int = BASE + giorni
    fun giorniRimasti(salvato: Int): Int = if (salvato >= BASE) salvato - BASE else salvato * 7

    data class Area(val nome: String, val nazioni: List<String>, val min: Int, val max: Int, val giovani: Boolean = false)

    val AREE = listOf(
        Area("Europa occidentale", listOf("Francia", "Spagna", "Inghilterra", "Germania"), 47, 65),
        Area("Sud America", listOf("Brasile", "Argentina"), 45, 65),
        Area("Europa orientale", listOf("Polonia", "Serbia", "Croazia"), 40, 59),
        Area("Africa", listOf("Nigeria", "Senegal", "Marocco", "Egitto"), 37, 57),
        Area("Nord America", listOf("Stati Uniti", "Messico", "Canada"), 40, 57),
        Area("Asia e Oceania", listOf("Giappone", "Corea del Sud", "Australia"), 35, 55)
    ) + listOf("Brasile", "Argentina", "Francia", "Nigeria", "Giappone", "Polonia").map {
        Area("Promesse: $it", listOf(it), 30, 47, giovani = true)   // giovani 16-20 anni con potenziale alto
    }

    /** Giornate di missione: un osservatore bravo rientra prima. */
    fun durata(skill: Int): Int = (3 - skill / 45).coerceIn(1, 3)

    /** Giocatori svincolati trovati al rientro: più numerosi e migliori con uno scout bravo. */
    fun trova(area: String, skill: Int, rng: Random): List<Player> {
        val a = AREE.firstOrNull { it.nome == area } ?: return emptyList()
        val n = skill / 40 + rng.nextInt(0, 3)
        return List(n) {
            val ovr = (rng.nextInt(a.min, a.max + 1) + (skill - 50) / 10).coerceIn(25, 74)
            val pot = if (a.giovani) maxOf(ovr, Scala.nuovoPotenziale(56 + (skill - 50) / 8, rng, gemme = 4)) else (ovr + rng.nextInt(0, 9)).coerceAtMost(Scala.TETTO)
            val nazA = a.nazioni[rng.nextInt(a.nazioni.size)]
            Player(
                teamId = Market.SVINCOLATO_ID,
                name = Nomi.genera(rng, nazA),
                role = listOf("P", "D", "C", "A")[rng.nextInt(4)],
                age = if (a.giovani) rng.nextInt(16, 21) else rng.nextInt(18, 32),
                overall = ovr,
                morale = 60,
                salary = 0L,
                nationality = nazA,
                potential = pot,
                contract = 1
            )
        }
    }
}

/** Talenti precoci: bambini di 10 anni già nei professionisti, con potenziale altissimo e abilità ancora bassa. */
object Talenti {
    const val ETA = 10

    fun nuovo(teamId: Long, name: String, rng: Random): Player = Attr.fill(
        Player(
            teamId = teamId, name = name,
            role = listOf("P", "D", "C", "A")[rng.nextInt(4)],
            age = ETA, overall = rng.nextInt(38, 50), morale = 70,
            salary = 150_000L, nationality = "Italia",
            potential = rng.nextInt(85, 100), contract = 5
        ), rng
    )

    /** Ogni stagione: n talenti in club a caso, di cui il nome resta da scoprire. */
    fun genera(squadre: List<Team>, rng: Random, n: Int = 3): List<Player> =
        squadre.shuffled(rng).take(n).map { t ->
            nuovo(t.id, Nomi.genera(rng, t.nazione.ifEmpty { "Italia" }), rng)
        }
}

