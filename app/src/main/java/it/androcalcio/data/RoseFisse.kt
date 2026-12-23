package it.androcalcio.data

import it.androcalcio.engine.Attr
import it.androcalcio.engine.Market
import it.androcalcio.engine.Talenti
import kotlin.random.Random

/**
 * Rose fisse: i giocatori di partenza sono sempre gli stessi (semi fissi) e vengono
 * congelati in assets/rose_fisse.csv. Questo file non usa Android: può girare nei test.
 */
object RoseFisse {

    /** Squadra come in assets/squadre.json, nell'ordine del file. */
    data class Squadra(val nazione: String, val campionato: String, val nome: String)

    /** Giocatore con la squadra di appartenenza ("" = svincolato). */
    data class Riga(val squadra: String, val giocatore: Player)

    /** Colonne del CSV, nell'ordine usato da [toCsv] e [fromCsv]. */
    const val INTESTAZIONE = "squadra|ruolo|eta|overall|morale|salario|nazionalita|potenziale|contratto|" +
        "nome|ve|re|ag|qu|fo|gm|en|pa|dr|fi|ti|ri|piede|pos|sec2|aff2|sec3|aff3|sec4|aff4"

    private const val COLONNE = 30
    private const val SEME_SVINCOLATI = 20_260_101
    private const val SEME_TALENTI = 20_260_102

    val initials = "ABCDEFGILMNPRSTV"
    val surnames = listOf(
        "Rossi", "Bianchi", "Verdi", "Neri", "Costa", "Ferri", "Greco", "Russo", "Conti", "Moretti",
        "Galli", "Fontana", "Serra", "Pace", "Leone", "Sala", "Longo", "Rinaldi", "Barone", "Mariani",
        "Silva", "Souza", "Lima", "Pires", "Duarte", "Navarro", "Ortega", "Molina", "Vega", "Castro",
        "Keller", "Brandt", "Vogel", "Hahn", "Lang", "Dubois", "Moreau", "Laurent", "Roche", "Perrin",
        "Hughes", "Walker", "Bennett", "Cooper", "Wells", "Gomez", "Rojas", "Acosta", "Diaz", "Sosa"
    )
    val codes = mapOf(
        "Italia" to "ITA", "Spagna" to "ESP", "Inghilterra" to "ENG", "Germania" to "GER",
        "Francia" to "FRA", "Brasile" to "BRA", "Argentina" to "ARG",
        "Portogallo" to "POR", "Olanda" to "OLA", "Belgio" to "BEL", "Croazia" to "CRO",
        "Polonia" to "POL", "Serbia" to "SRB", "Stati Uniti" to "USA", "Giappone" to "GIA", "Marocco" to "MAR",
        // v0.9: nazioni dei campionati nuovi e nazioni extra
        "Turchia" to "TUR", "Grecia" to "GRE", "Scozia" to "SCO", "Svizzera" to "SUI", "Austria" to "AUT", "Danimarca" to "DEN",
        "Svezia" to "SVE", "Norvegia" to "NOR", "Rep. Ceca" to "CZE", "Ucraina" to "UKR", "Uruguay" to "URU", "Cile" to "CIL",
        "Colombia" to "COL", "Paraguay" to "PAR", "Perù" to "PER", "Ecuador" to "ECU", "Messico" to "MEX", "Senegal" to "SEN",
        "Nigeria" to "NGA", "Camerun" to "CMR", "Costa d'Avorio" to "CIV", "Ghana" to "GHA", "Egitto" to "EGY", "Algeria" to "ALG",
        "Corea del Sud" to "KOR", "Australia" to "AUS",
        // v0.9: Cina e Russia (44 in tutto)
        "Cina" to "CHN", "Russia" to "RUS"
    )
    /** Le 16 nazioni di prima: il generatore le usa ancora, così le rose restano uguali al file congelato. */
    private val CODES_GENERATORE = codes.entries.take(16).associate { it.key to it.value }
    private val roles = List(2) { "P" } + List(6) { "D" } + List(6) { "C" } + List(4) { "A" }

    /** Titolari: 1 portiere, 4 difensori, 4 centrocampisti, 2 attaccanti (indici in [roles]). */
    private val STARTERS = listOf(0, 2, 3, 4, 5, 8, 9, 10, 11, 14, 15)
    /** Posti in rosa dove può comparire un wonderkid (riserve di centrocampo e attacco). */
    private val WK_SLOTS = listOf(12, 13, 16, 17)

    /** Tetti alla FM: chi non è una stella o un wonderkid non supera 87 di valore né 88 di potenziale. */
    internal const val OV_MAX_NORMALE = 87
    internal const val POT_MAX_NORMALE = 88

    /** Forza (scala FC) della prima e dell'ultima squadra di ogni campionato. */
    internal fun leagueRange(nazione: String, tier: Int): Pair<Int, Int> = when (nazione) {
        // lavoro 13: le grandi dei 5 campionati maggiori salgono (con il bonus delle "grandi" in testa: 85-87)
        "Inghilterra" -> if (tier == 0) 84 to 72 else 69 to 62
        "Spagna" -> if (tier == 0) 84 to 70 else 67 to 59
        "Italia" -> when (tier) { 0 -> 83 to 70; 1 -> 67 to 59; else -> 60 to 50 }   // Serie C (tier 2+) più debole
        "Germania" -> if (tier == 0) 83 to 69 else 67 to 59
        "Francia" -> if (tier == 0) 82 to 67 else 66 to 58
        "Brasile", "Argentina" -> if (tier == 0) 74 to 63 else 64 to 55
        // v0.7: campionati nuovi (solo massima serie): forza dalla prima all'ultima squadra
        "Olanda" -> 77 to 64
        "Portogallo" -> 76 to 63
        "Belgio" -> 74 to 62
        "Turchia" -> 74 to 62
        "Grecia" -> 71 to 61
        "Scozia" -> 67 to 57   // v0.9: ranking UEFA di novembre 2026 (era 70 to 60), solo carriere nuove
        // v0.9: dieci campionati europei nuovi, forza secondo il ranking UEFA di novembre 2026
        "Rep. Ceca" -> 71 to 59
        "Polonia" -> 70 to 59
        "Norvegia", "Danimarca" -> 70 to 58
        "Svizzera", "Austria" -> 69 to 58
        "Croazia" -> 68 to 56
        "Svezia" -> 67 to 57
        "Ucraina" -> 67 to 56
        "Serbia" -> 66 to 55
        // v0.9: Sud America e MLS, forza secondo gli Opta Power Rankings di novembre 2026
        "Stati Uniti", "Colombia" -> 70 to 58   // MLS (Est e Ovest)
        "Ecuador" -> 69 to 57
        "Paraguay" -> 68 to 56
        "Cile" -> 66 to 55
        "Perù", "Uruguay" -> 65 to 54
        else -> if (tier == 0) 72 to 62 else 62 to 54
    }

    /**
     * Ricchezza della proprietà (lavoro 6, stagione 2026/27): moltiplica budget di mercato e budget ingaggi.
     * Scala 0,6 (club poverissimo) .. 2,0 (proprietà ricchissima, "tipo Como"); chi non è in elenco = 1,0.
     */
    internal val RICCHEZZA: Map<String, Double> = mapOf(
        // Italia
        "Como" to 2.0, "Inter NA" to 1.4, "Piemonte BN" to 1.4, "Milano RN" to 1.4, "Roma GR" to 1.2, "Partenope AZ" to 1.2,
        "Bergamo DA" to 1.1, "Firenze VI" to 1.1, "Lazio BC" to 0.9, "Bologna RB" to 0.9, "Sassuolo NV" to 0.9, "Torino GT" to 0.9,
        "Genova GF" to 0.9, "Udine ZB" to 0.9, "Parma CR" to 0.9, "Cagliari IS" to 0.9,
        "Venezia AN" to 0.7, "Frosinone CI" to 0.7, "Monza BR" to 0.7, "Lecce SA" to 0.6, "Palermo RN2" to 1.4,
        // Altri paesi (da rifinire nel passo 2)
        "Parigi SG" to 1.9, "Manchester Citt SB" to 1.8, "Royal Madril" to 1.7, "Chelsfield BL" to 1.6, "Newcastel MG" to 1.6,
        "Baviera MO" to 1.6, "Aston Villan VL" to 1.3, "Lipsia RB2" to 1.2, "Flamengo MG" to 1.5, "Botafogo FG" to 1.3,
        "Barcelos BG" to 1.4, "Atletic Madril" to 1.2, "Villareal AM" to 0.9, "Betis VB" to 1.0, "Sivilla NB" to 0.9,
        "Liverpoole RD2" to 1.6, "Arsenale GN" to 1.7, "Manchester Unity RD" to 1.5, "Tottenam SP" to 1.4, "Brighten SG" to 1.1,
        "Leverkus BA" to 1.2, "Dortmuno GS" to 1.2, "Marsiglia OM2" to 1.0, "Lionese OL2" to 0.9, "Monaco AS2" to 1.0, "Lilla LOS" to 0.9,
        "Malago AZ7" to 0.6, "Santandro VB2" to 0.6, "Hullsity TG" to 0.6, "Coventr SB2" to 0.7, "Sunderlnd BC2" to 0.8
    )

    fun ricchezza(squadra: String): Double = RICCHEZZA[squadra] ?: 1.0

    /** "Grandi" in testa al campionato (v0.9): le prime N squadre di ogni paese hanno +[BONUS_GRANDI] sulla scala. */
    internal val GRANDI = mapOf("Turchia" to 3, "Grecia" to 4, "Croazia" to 2, "Serbia" to 2, "Scozia" to 2,
        "Paraguay" to 2, "Cile" to 2, "Perù" to 3, "Uruguay" to 2,
        "Inghilterra" to 3, "Spagna" to 3, "Italia" to 3, "Germania" to 2, "Francia" to 2)

    /** Squadre con un bonus di forza tutto loro (lavoro 13: l'Inter Miami di Messi, qui "Miami Fenicottero"). */
    internal val BONUS_CLUB = mapOf("Miami Fenicottero" to 5)

    /** Paesi con le regole sudamericane: titolare da esportazione, più talenti, nessuna stella europea. */
    internal val SUDAMERICA = setOf("Brasile", "Argentina", "Uruguay", "Cile", "Colombia", "Paraguay", "Perù", "Ecuador")

    /** Paesi con nazionalità miste: nessuna quota di giocatori di casa (v0.9: la MLS). */
    internal val NAZIONALITA_MISTE = setOf("Stati Uniti")
    internal const val BONUS_GRANDI = 3

    /**
     * Forza di base (scala FC) della squadra in posizione [pos] (0 = prima) di un campionato da [n] squadre:
     * scala lineare da [leagueRange], più il bonus delle "grandi" in testa (solo massima serie).
     */
    internal fun forzaBase(nazione: String, tier: Int, pos: Int, n: Int, squadra: String = ""): Int {
        val (top, bottom) = leagueRange(nazione, tier)
        val grande = tier == 0 && pos < (GRANDI[nazione] ?: 0)
        return top - (top - bottom) * pos / (n - 1).coerceAtLeast(1) + (if (grande) BONUS_GRANDI else 0) + (BONUS_CLUB[squadra] ?: 0)
    }

    /**
     * Livello di ogni campionato (chiave "nazione|campionato"): ordine di prima comparsa dentro la nazione,
     * 0 = massima serie. I gironi della stessa serie ("Serie C Girone A/B/C") hanno lo stesso livello:
     * prima ogni girone contava come una divisione a sé, con stadi e prezzi sempre più piccoli.
     */
    fun livelli(squadre: List<Squadra>): Map<String, Int> {
        val tierOf = mutableMapOf<String, Int>()
        val serieLivello = mutableMapOf<String, Int>()    // "nazione|serie" -> livello
        val perNation = mutableMapOf<String, Int>()
        for (s in squadre) {
            val serie = when {
                s.campionato.startsWith("Serie C") -> "Serie C"
                s.campionato.startsWith("MLS") -> "MLS"            // MLS Est e MLS Ovest: stesso livello
                else -> s.campionato
            }
            val serieKey = s.nazione + "|" + serie
            val livello = serieLivello.getOrPut(serieKey) {
                perNation.getOrDefault(s.nazione, 0).also { perNation[s.nazione] = it + 1 }
            }
            tierOf[s.nazione + "|" + s.campionato] = livello
        }
        return tierOf
    }

    /**
     * Genera tutti i giocatori di partenza: rose delle squadre, talento precoce e svincolati.
     * [stranieri] = nazioni da cui arrivano gli stranieri (circa 1 su 4). Di default le 16 nazioni di prima,
     * così le rose di assets/squadre.json restano uguali al file congelato; i campionati generati passano tutte le 42.
     */
    fun genera(squadre: List<Squadra>, stranieri: Collection<String> = CODES_GENERATORE.keys): List<Riga> {
        val poolStranieri = stranieri.toList()
        val tierOf = livelli(squadre)
        val leagueKey = squadre.map { it.nazione + "|" + it.campionato }
        val tiers = leagueKey.map { tierOf[it] ?: 0 }
        // Posizione di ogni squadra nel suo campionato (la lista è in ordine di forza) e numero di squadre
        val leagueSize = leagueKey.groupingBy { it }.eachCount()
        val seen = mutableMapOf<String, Int>()
        val rank = leagueKey.map { k -> seen.getOrDefault(k, 0).also { seen[k] = it + 1 } }

        val righe = mutableListOf<Riga>()
        squadre.forEachIndexed { idx, team ->
            val rng = Random((if (team.nome == "Valce") "Valceresio" else team.nome).hashCode() + 7)   // Valce: stesso seme del vecchio nome (rose congelate)
            val southAm = team.nazione in SUDAMERICA
            val mista = team.nazione in NAZIONALITA_MISTE
            val n = leagueSize.getValue(leagueKey[idx])
            // forza della squadra (scala FC): prima del campionato = top, ultima = bottom, "grandi" in testa +3
            val strength = forzaBase(team.nazione, tiers[idx], rank[idx], n, team.nome) + rng.nextInt(-1, 2)
            val nat = team.nazione.ifEmpty { "Italia" }

            // stelle 86-91: poche, solo nelle europee di vertice
            val starSlots = mutableSetOf<Int>()
            if (!southAm && tiers[idx] == 0) {
                val stars = when {                  // al massimo una stella per squadra (alla FM sono rare)
                    strength >= 85 -> 1                 // le grandissime hanno sempre una stella
                    strength >= 83 -> if (rng.nextInt(100) < 70) 1 else 0
                    strength >= 81 -> if (rng.nextInt(100) < 35) 1 else 0
                    strength >= 79 -> if (rng.nextInt(100) < 10) 1 else 0
                    else -> 0
                }
                repeat(stars) { starSlots += STARTERS.random(rng) }
            }
            // Il fuoriclasse anziano dell'Inter Miami: un attaccante di 36 anni, nome inventato
            val slotMiami = if (team.nome in BONUS_CLUB) STARTERS.firstOrNull { roles[it] == "A" } ?: -1 else -1
            if (slotMiami >= 0) starSlots += slotMiami
            // Sudamerica: ogni tanto un titolare da esportazione (78-84)
            val exportSlot = if (southAm && tiers[idx] == 0 && rng.nextInt(100) < 30) STARTERS.random(rng) else -1
            // wonderkid alla FM: giovane con potenziale altissimo, più frequente in Sudamerica
            val wkSlot = if (rng.nextInt(100) < (if (southAm) 20 else 10)) WK_SLOTS.random(rng) else -1

            roles.forEachIndexed { slot, role ->
                var age = rng.nextInt(17, 37)
                val starter = slot in STARTERS
                var ov = strength + (if (starter) rng.nextInt(-3, 4) else rng.nextInt(-9, -1)) -
                    (if (age < 21) rng.nextInt(6, 11) else 0)
                var pot: Int
                when (slot) {
                    in starSlots -> {
                        age = if (slot == slotMiami) 36 else rng.nextInt(23, 33)
                        ov = when (rng.nextInt(100)) {   // scala FC: 91 è il massimo, 90+ quasi mai
                            in 0..59 -> rng.nextInt(85, 88)
                            in 60..91 -> rng.nextInt(88, 90)
                            in 92..98 -> 90
                            else -> 91
                        }
                        pot = ov + rng.nextInt(0, 3)
                    }
                    exportSlot -> { age = rng.nextInt(21, 30); ov = rng.nextInt(78, 85); pot = ov + rng.nextInt(0, 5) }
                    wkSlot -> {   // wonderkid alla FM: potenziale quasi sempre 82-88, oltre è eccezionale
                        age = rng.nextInt(17, 21); ov = rng.nextInt(62, 74)
                        pot = when (rng.nextInt(100)) { in 0..69 -> rng.nextInt(82, 86); in 70..94 -> rng.nextInt(86, 89); else -> rng.nextInt(89, 92) }
                    }
                    else -> pot = ov + when {               // potenziale alla FM (PA rispetto alla CA)
                        age < 21 -> rng.nextInt(5, 13)
                        age < 24 -> rng.nextInt(3, 9)
                        else -> rng.nextInt(0, 4)
                    }.let { it.coerceAtMost((POT_MAX_NORMALE - ov).coerceAtLeast(0)) }
                }
                ov = ov.coerceIn(40, if (slot in starSlots) 91 else OV_MAX_NORMALE)
                val nome = "${initials[rng.nextInt(initials.length)]}. ${surnames[rng.nextInt(surnames.size)]}"
                val giocatore = Attr.fill(Player(
                    teamId = 0L,
                    name = nome,
                    role = role,
                    age = age,
                    overall = ov,
                    morale = rng.nextInt(50, 91),
                    salary = Market.wageAt(ov, age),
                    nationality = if (rng.nextInt(100) < 75 && !mista) nat else poolStranieri.random(rng),
                    potential = pot.coerceIn(ov, 99),
                    contract = rng.nextInt(1, 5)
                ), rng)
                righe += Riga(team.nome, giocatore)
            }
        }

        // Talento precoce di partenza: nella Valce
        squadre.indexOfFirst { it.nome == "Valce" }.takeIf { it >= 0 }?.let { idx ->
            // Centrocampista (mediano) che gioca anche centrale, terzino sinistro e destro
            val g = Talenti.nuovo(0L, "Gabriele Jannino", Random(SEME_TALENTI))
                .copy(role = "C", pos = "MED", sec2 = "DC", aff2 = 90, sec3 = "TS", aff3 = 85, sec4 = "TD", aff4 = 85)
            righe += Riga(squadre[idx].nome, g)
        }

        // Svincolati di partenza: ruoli e livelli vari, stipendio da firmare
        val rngSvincolati = Random(SEME_SVINCOLATI)
        repeat(40) { i ->
            val ovr = rngSvincolati.nextInt(55, 80)
            val nome = "${initials[rngSvincolati.nextInt(initials.length)]}. ${surnames[rngSvincolati.nextInt(surnames.size)]}"
            val giocatore = Player(
                teamId = 0L,
                name = nome,
                role = listOf("P", "D", "C", "A")[i % 4],
                age = rngSvincolati.nextInt(21, 34),
                overall = ovr,
                morale = 60,
                salary = 0L,
                nationality = "Italia",
                potential = ovr + rngSvincolati.nextInt(0, 8),
                contract = 1
            )
            righe += Riga("", giocatore)
        }
        // Nomi più vari e coerenti con la nazionalità: sostituisce i nomi generici "X. Cognome" con un calcolo fisso
        // sull'indice della riga (lo stesso fatto da strumenti/nomi_rose.py sul CSV congelato)
        val vecchi = surnames.toSet()
        return righe.mapIndexed { i, r ->
            val n = r.giocatore.name
            if (n.length > 3 && n[1] == '.' && n.substring(3) in vecchi)
                r.copy(giocatore = r.giocatore.copy(name = it.androcalcio.engine.Nomi.fisso(r.giocatore.nationality, i)))
            else r
        }
    }

    /** Testo CSV con intestazione: una riga per giocatore, campi separati da "|". */
    fun toCsv(righe: List<Riga>): String = buildString {
        append(INTESTAZIONE).append('\n')
        for (r in righe) {
            val p = r.giocatore
            val campi = listOf(
                r.squadra, p.role, p.age, p.overall, p.morale, p.salary, p.nationality, p.potential, p.contract,
                p.name, p.ve, p.re, p.ag, p.qu, p.fo, p.gm, p.en, p.pa, p.dr, p.fi, p.ti, p.ri,
                p.foot, p.pos, p.sec2, p.aff2, p.sec3, p.aff3, p.sec4, p.aff4
            )
            append(campi.joinToString("|")).append('\n')
        }
    }

    /** Legge il CSV prodotto da [toCsv]. La squadra "" indica uno svincolato. */
    fun fromCsv(testo: String): List<Riga> =
        testo.lines().drop(1).filter { it.isNotBlank() }.map { riga ->
            val c = riga.split("|")
            require(c.size == COLONNE) { "Riga delle rose non valida: $riga" }
            Riga(
                squadra = c[0],
                giocatore = Player(
                    teamId = 0L,
                    role = c[1], age = c[2].toInt(), overall = c[3].toInt(), morale = c[4].toInt(),
                    salary = c[5].toLong(), nationality = c[6], potential = c[7].toInt(), contract = c[8].toInt(),
                    name = c[9],
                    ve = c[10].toInt(), re = c[11].toInt(), ag = c[12].toInt(), qu = c[13].toInt(),
                    fo = c[14].toInt(), gm = c[15].toInt(), en = c[16].toInt(), pa = c[17].toInt(),
                    dr = c[18].toInt(), fi = c[19].toInt(), ti = c[20].toInt(), ri = c[21].toInt(),
                    foot = c[22], pos = c[23],
                    sec2 = c[24], aff2 = c[25].toInt(), sec3 = c[26], aff3 = c[27].toInt(), sec4 = c[28], aff4 = c[29].toInt()
                )
            )
        }
}
