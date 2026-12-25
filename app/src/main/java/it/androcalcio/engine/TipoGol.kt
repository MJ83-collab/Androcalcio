package it.androcalcio.engine

import kotlin.random.Random

/**
 * Tipo di conclusione (07/12, video di ISS Deluxe mandato da Marco): rovesciata, testa, al volo, pallonetto, ecc.
 * Solo racconto e scena: il motore decide gol, parata o fuori; qui si sceglie COME, sempre uguale per lo stesso
 * evento (scena dal vivo, replay, telecronaca a voce, telecronisti scritti e scritta GOAL dicono la stessa cosa).
 * Non usa i generatori casuali del motore: i risultati non cambiano.
 */
object TipoGol {
    enum class Tipo(val nome: String, val nomeEn: String, val aereo: Boolean = false) {
        RASOTERRA("Rasoterra", "Low shot"),
        A_GIRO("Tiro a giro", "Curled shot"),
        DA_FUORI("Da fuori area", "From distance"),
        PALLONETTO("Pallonetto", "Lob"),
        TESTA("Colpo di testa", "Header", true),
        TUFFO_TESTA("In tuffo di testa", "Diving header", true),
        ROVESCIATA("Rovesciata", "Bicycle kick", true),
        SFORBICIATA("Sforbiciata", "Scissor kick", true),
        VOLEE("Al volo", "Volley", true),
        TACCO("Di tacco", "Backheel"),
        RIBATTUTA("Sulla ribattuta", "Rebound"),
        TAP_IN("A porta vuota", "Tap-in"),
        DRIBBLING("Dribbling sul portiere", "Rounds the keeper"),
        PUNIZIONE("Punizione a giro", "Free kick"),
        OLIMPICO("Gol olimpico", "Straight from the corner"),
        RIGORE("Rigore", "Penalty"),
        CUCCHIAIO("Rigore a cucchiaio", "Panenka penalty"),
        DA_CENTROCAMPO("Da centrocampo", "From the halfway line");

        /** Tipi da raccontare (gli altri sono un gol "normale"). */
        val speciale get() = this != RASOTERRA && this != RIGORE
    }

    fun seme(e: MatchEvent): Int =
        e.minute * 7919 + (e.playerId % 100_000).toInt() * 31 + (e.x * 1000).toInt() * 17 + (e.y * 1000).toInt() + e.type.ordinal

    /** Distanza dalla porta attaccata (0 = sulla linea di porta, 1 = sulla linea opposta). */
    fun distanza(e: MatchEvent): Float = if (e.home) 1f - e.x else e.x

    /** Distanza dalla porta del penultimo punto (dove arriva l'ultimo passaggio prima del tiro). */
    fun distanzaUltimoAppoggio(e: MatchEvent): Float {
        val p = e.percorso.getOrNull(e.percorso.size - 2) ?: return 0f
        return if (e.home) 1f - p.first else p.first
    }

    /** Tra il primo e il secondo punto c'è solo un tocco corto (schema a due tocchi o angolo corto). */
    fun appoggioCorto(e: MatchEvent): Boolean {
        val a = e.percorso.getOrNull(0) ?: return false; val b = e.percorso.getOrNull(1) ?: return false
        return kotlin.math.hypot(a.first - b.first, (a.second - b.second) * 0.65f) < 0.1f
    }

    /** Il penultimo punto dell'azione è sulla fascia vicino al fondo: l'ultimo pallone è un cross. */
    fun daCross(e: MatchEvent): Boolean {
        val p = e.percorso.getOrNull(e.percorso.size - 2) ?: return false
        val d = if (e.home) 1f - p.first else p.first
        return d < 0.3f && (p.second < 0.27f || p.second > 0.73f)
    }

    /** I pesi cambiano con la tecnica di chi calcia (engine/Tecnica), se è in campo. */
    private var tecnicaOra: Int? = null
    private fun Random.pesca(pesi0: List<Pair<Tipo, Int>>): Tipo {
        val pesi = tecnicaOra?.let { t -> pesi0.map { (k, w) -> k to Tecnica.peso(k, w, t) }.filter { it.second > 0 }.ifEmpty { pesi0 } } ?: pesi0
        var r = nextInt(pesi.sumOf { it.second })
        for ((t, w) in pesi) { if (r < w) return t; r -= w }
        return pesi.last().first
    }

    /** Il tipo di conclusione per un tiro (gol, parata o fuori); null per gli altri eventi. */
    fun di(e: MatchEvent): Tipo? {
        if (e.type != EventType.GOAL && e.type != EventType.SAVE && e.type != EventType.MISS) return null
        val gol = e.type == EventType.GOAL
        val r = Random(seme(e))
        tecnicaOra = Tecnica.inCampo[e.playerId]
        return when {
            e.text.contains("Rigore") -> if (gol && r.nextInt(100) < 8) Tipo.CUCCHIAIO else Tipo.RIGORE
            // Schemi personali (miglioria 7): l'ultimo appoggio decide il colpo (al limite = al volo o da fuori; cross = di testa)
            (e.text.contains("Punizione") || e.text.contains("Calcio d'angolo")) && e.percorso.size >= 3 && distanzaUltimoAppoggio(e) > 0.14f ->
                r.pesca(listOf(Tipo.VOLEE to 45, Tipo.DA_FUORI to 40, Tipo.A_GIRO to 15))
            e.text.contains("Punizione") && e.percorso.size >= 3 && !appoggioCorto(e) ->
                r.pesca(listOf(Tipo.TESTA to 60, Tipo.TUFFO_TESTA to 12, Tipo.VOLEE to 18, Tipo.TAP_IN to 10))
            e.text.contains("Punizione") && e.percorso.size >= 3 -> r.pesca(listOf(Tipo.DA_FUORI to 55, Tipo.A_GIRO to 45))
            e.text.contains("Punizione") -> Tipo.PUNIZIONE
            e.text.contains("Calcio d'angolo") -> if (gol && e.percorso.size < 4 && r.nextInt(100) < 12) Tipo.OLIMPICO else r.pesca(
                listOf(Tipo.TESTA to 55, Tipo.TUFFO_TESTA to 10, Tipo.VOLEE to 18, Tipo.ROVESCIATA to 6, Tipo.SFORBICIATA to 4, Tipo.TAP_IN to 7))
            gol && distanza(e) > Conclusioni.LONTANISSIMO -> Tipo.DA_CENTROCAMPO
            distanza(e) > 0.19f -> if (gol) r.pesca(listOf(Tipo.DA_FUORI to 60, Tipo.A_GIRO to 25, Tipo.PALLONETTO to 15))
                else r.pesca(listOf(Tipo.DA_FUORI to 75, Tipo.A_GIRO to 25))
            daCross(e) -> if (gol) r.pesca(listOf(Tipo.TESTA to 40, Tipo.TUFFO_TESTA to 12, Tipo.VOLEE to 18, Tipo.ROVESCIATA to 9,
                    Tipo.SFORBICIATA to 5, Tipo.TAP_IN to 10, Tipo.TACCO to 6))
                else r.pesca(listOf(Tipo.TESTA to 50, Tipo.VOLEE to 28, Tipo.ROVESCIATA to 12, Tipo.TUFFO_TESTA to 10))
            gol -> r.pesca(listOf(Tipo.RASOTERRA to 34, Tipo.A_GIRO to 12, Tipo.RIBATTUTA to 13, Tipo.DRIBBLING to 10, Tipo.TAP_IN to 9,
                Tipo.PALLONETTO to 7, Tipo.VOLEE to 6, Tipo.TESTA to 6, Tipo.TACCO to 3))
            else -> r.pesca(listOf(Tipo.RASOTERRA to 55, Tipo.A_GIRO to 15, Tipo.VOLEE to 12, Tipo.TESTA to 12, Tipo.PALLONETTO to 6))
        }
    }

    // ---- Telecronaca ----

    /** Frase gridata (voce del telecronista) sul tipo di gol; null = gol normale. */
    fun gridoGol(t: Tipo, en: Boolean = false): String? = if (en) when (t) {
        Tipo.ROVESCIATA -> "A bicycle kick! What a spectacular strike!"
        Tipo.SFORBICIATA -> "A scissor kick! Pure acrobatics!"
        Tipo.TESTA -> "With his head!"
        Tipo.TUFFO_TESTA -> "A diving header! He threw himself at it!"
        Tipo.VOLEE -> "On the volley! He didn't let it bounce!"
        Tipo.TACCO -> "With the backheel! Pure class!"
        Tipo.PALLONETTO -> "A lob! Over the goalkeeper!"
        Tipo.DA_FUORI -> "From distance! What a thunderbolt!"
        Tipo.A_GIRO -> "Curled into the corner!"
        Tipo.RIBATTUTA -> "On the rebound! He was there to pounce!"
        Tipo.TAP_IN -> "Into the empty net!"
        Tipo.DRIBBLING -> "He rounds the goalkeeper and slots it in!"
        Tipo.PUNIZIONE -> "Free kick over the wall!"
        Tipo.OLIMPICO -> "Straight from the corner! An Olympic goal!"
        Tipo.CUCCHIAIO -> "A Panenka! What nerve!"
        Tipo.DA_CENTROCAMPO -> "From the halfway line! The keeper was off his line!"
        else -> null
    } else when (t) {
        Tipo.ROVESCIATA -> "In rovesciata! Che gesto spettacolare!"
        Tipo.SFORBICIATA -> "In sforbiciata! Acrobazia pura!"
        Tipo.TESTA -> "Di testa!"
        Tipo.TUFFO_TESTA -> "In tuffo di testa! Si è lanciato sul pallone!"
        Tipo.VOLEE -> "Al volo! Non l'ha fatta rimbalzare!"
        Tipo.TACCO -> "Di tacco! Che classe!"
        Tipo.PALLONETTO -> "Pallonetto! Scavalca il portiere!"
        Tipo.DA_FUORI -> "Da fuori area! Una bomba!"
        Tipo.A_GIRO -> "A giro sul palo lontano!"
        Tipo.RIBATTUTA -> "Sulla ribattuta! Il più lesto di tutti!"
        Tipo.TAP_IN -> "A porta vuota!"
        Tipo.DRIBBLING -> "Salta il portiere e deposita in rete!"
        Tipo.PUNIZIONE -> "Su punizione! Sopra la barriera!"
        Tipo.OLIMPICO -> "Direttamente dalla bandierina! Gol olimpico!"
        Tipo.CUCCHIAIO -> "Il cucchiaio! Che freddezza!"
        Tipo.DA_CENTROCAMPO -> "Da centrocampo! Il portiere era fuori dai pali!"
        else -> null
    }

    /** Frase descrittiva per i telecronisti scritti (con il nome del marcatore); null = gol normale. */
    fun racconto(t: Tipo, nome: String, rng: Random): String? = when (t) {
        Tipo.ROVESCIATA -> listOf("$nome si coordina in aria e calcia in rovesciata: palla sotto la traversa!",
            "Rovesciata di $nome! Spalle alla porta, gambe al cielo, ed è gol!")
        Tipo.SFORBICIATA -> listOf("Sforbiciata di $nome sul cross: un gesto da circo!", "$nome colpisce in sforbiciata, il portiere resta di sasso.")
        Tipo.TESTA -> listOf("Stacco imperioso di $nome, colpo di testa e gol!", "$nome sale più in alto di tutti e la mette di testa.")
        Tipo.TUFFO_TESTA -> listOf("$nome si tuffa sul cross basso: colpo di testa in volo e rete!", "Tuffo di testa di $nome, coraggio e precisione!")
        Tipo.VOLEE -> listOf("$nome calcia al volo senza farla toccare terra: gol!", "Al volo $nome! Il pallone non ha mai toccato il prato.")
        Tipo.TACCO -> listOf("Colpo di tacco di $nome, beffati tutti!", "$nome la tocca di tacco: un gol d'autore.")
        Tipo.PALLONETTO -> listOf("$nome vede il portiere fuori dai pali e lo scavalca con un pallonetto!", "Pallonetto delizioso di $nome!")
        Tipo.DA_FUORI -> listOf("Bordata di $nome da fuori area, il portiere non la vede nemmeno!", "$nome ci prova da lontano: una sassata all'incrocio!")
        Tipo.A_GIRO -> listOf("$nome la piazza a giro sul palo lontano!", "Tiro a giro di $nome, la palla curva e si infila.")
        Tipo.RIBATTUTA -> listOf("Il portiere respinge, ma $nome è il più veloce sulla ribattuta!", "Ribattuta vincente di $nome dopo la parata!")
        Tipo.TAP_IN -> listOf("$nome deve solo spingerla in rete a porta vuota.", "Tocco facile di $nome sul secondo palo.")
        Tipo.DRIBBLING -> listOf("$nome salta anche il portiere e deposita in rete!", "Finta, dribbling sul portiere e gol di $nome!")
        Tipo.PUNIZIONE -> listOf("Punizione di $nome: palla sopra la barriera e dentro!", "$nome disegna una parabola perfetta su punizione!")
        Tipo.OLIMPICO -> listOf("Incredibile! $nome segna direttamente dal calcio d'angolo!", "Gol olimpico di $nome, la palla gira e si infila sul primo palo!")
        Tipo.DA_CENTROCAMPO -> listOf("$nome alza la testa, vede il portiere fuori dai pali e segna da centrocampo!", "Da metà campo! $nome beffa il portiere che era uscito a prendere aria!")
        Tipo.CUCCHIAIO -> listOf("$nome batte il rigore a cucchiaio! Freddezza assoluta.", "Cucchiaio di $nome dal dischetto: il portiere è già a terra.")
        else -> null
    }?.let { it[rng.nextInt(it.size)] }

    /** Parata o tiro fuori: frase breve sul tipo di conclusione (voce); null = niente di speciale. */
    fun gridoTiro(t: Tipo, gol: Boolean, en: Boolean = false): String? {
        if (gol) return gridoGol(t, en)
        return if (en) when (t) {
            Tipo.ROVESCIATA -> "A bicycle kick attempt!"; Tipo.TESTA, Tipo.TUFFO_TESTA -> "A header!"
            Tipo.VOLEE -> "On the volley!"; Tipo.DA_FUORI -> "A shot from distance!"; else -> null
        } else when (t) {
            Tipo.ROVESCIATA -> "Ci prova in rovesciata!"; Tipo.TESTA, Tipo.TUFFO_TESTA -> "Di testa!"
            Tipo.VOLEE -> "Al volo!"; Tipo.DA_FUORI -> "Ci prova da fuori!"; else -> null
        }
    }
}
