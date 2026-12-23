package it.androcalcio.engine

import kotlin.random.Random

/**
 * Esultanze dopo un gol: dove corrono i compagni del marcatore. Solo posizioni (coordinate 0..1 del campo, la squadra di
 * casa attacca verso destra): il campo 2D e il falso 3D le usano allo stesso modo. Il portiere non partecipa.
 */
object Esultanza {
    /** Punto del campo (0..1). */
    data class Pt(val x: Float, val y: Float)

    /** Come si muovono i compagni (le posizioni). */
    enum class Schema { ABBRACCIO, BANDIERINA, PANCHINA, SCIVOLATA, TRENINO, CURVA, CERCHIO, FILA, VOLO, PIRAMIDE, SALTI,
        CORSA_PORTA, INSEGUIMENTO, FOTO, DISTANZA }

    /** Gesto del marcatore (e di qualche compagno): salti, capriole, giri, ginocchia a terra... Vedi [pose]. */
    enum class Gesto { NESSUNO, SALTO, CAPRIOLA, GIRO, GINOCCHIA, SDRAIATO, TREMA, BRACCIA, DONDOLA, ROBOT, GALLINA, PESCE }

    /** Cosa si vede in più: oggetti, mister, arbitro, compagni che cadono o fanno la ola. */
    enum class Extra { NESSUNO, TELEFONO, BIRILLI, CANNA, CULLA, MASCHERA, CHITARRA, TELECAMERA, FUMOGENI, MISTER, ARBITRO, OLA, GALLINE, ROBOT, RETRO }

    /** 66 esultanze: movimento dei compagni + gesto del marcatore + scritta in stile manga (vuota = nessuna). */
    enum class Tipo(val nome: String, val schema: Schema, val gesto: Gesto = Gesto.NESSUNO, val scritta: String = "",
                    val extra: Extra = Extra.NESSUNO) {
        ABBRACCIO("Abbraccio di gruppo", Schema.ABBRACCIO),
        BANDIERINA("Corsa alla bandierina", Schema.BANDIERINA),
        PANCHINA("Tutti verso la panchina", Schema.PANCHINA),
        SCIVOLATA("Scivolata sul prato", Schema.SCIVOLATA, Gesto.GINOCCHIA),
        TRENINO("Trenino a centrocampo", Schema.TRENINO),
        CURVA("Sotto la curva", Schema.CURVA, Gesto.BRACCIA),
        CAPRIOLA("Capriola", Schema.ABBRACCIO, Gesto.CAPRIOLA),
        SALTO_MORTALE("Salto mortale alla bandierina", Schema.BANDIERINA, Gesto.CAPRIOLA, "SALTO MORTALE!"),
        GIRO("Giro su se stesso", Schema.CERCHIO, Gesto.GIRO),
        AEROPLANO("Aeroplano a braccia aperte", Schema.VOLO, Gesto.BRACCIA, "VOLO!"),
        SILENZIO("Silenzio ai tifosi", Schema.DISTANZA, Gesto.BRACCIA, "SILENZIO!"),
        ORECCHIE("Mani alle orecchie", Schema.CURVA, Gesto.BRACCIA, "CHE RUMORE!"),
        GINOCCHIA("In ginocchio a braccia larghe", Schema.SCIVOLATA, Gesto.GINOCCHIA),
        PALLONE_MAGLIA("Pallone sotto la maglia", Schema.DISTANZA, Gesto.DONDOLA, "ARRIVA UN FIGLIO!"),
        DEDICA_CIELO("Dedica al cielo", Schema.DISTANZA, Gesto.BRACCIA, "PER TE!"),
        CULLA("La culla", Schema.FILA, Gesto.DONDOLA, "NINNA NANNA"),
        BALLETTO("Balletto con la bandierina", Schema.BANDIERINA, Gesto.GIRO, "BALLETTO!"),
        DANZA("Danza di squadra", Schema.CERCHIO, Gesto.SALTO, "BALLIAMO!"),
        PIRAMIDE("Piramide di compagni", Schema.PIRAMIDE, Gesto.SALTO),
        PILA("Pila di abbracci", Schema.PIRAMIDE, Gesto.TREMA),
        SALTI_CERCHIO("Salti in cerchio", Schema.CERCHIO, Gesto.SALTO),
        SALTO_GIOIA("Salto di gioia", Schema.SALTI, Gesto.SALTO),
        BRACCIA_APERTE("Tutti a braccia aperte", Schema.VOLO, Gesto.BRACCIA),
        CORSA_PORTA("Corsa verso la porta", Schema.CORSA_PORTA, Gesto.SALTO, "FORZA!"),
        INSEGUIMENTO("Tutti all'inseguimento", Schema.INSEGUIMENTO),
        FOTO_GRUPPO("Foto di gruppo", Schema.FOTO, Gesto.NESSUNO, "CHEESE!"),
        POSA("Posa da modello", Schema.FOTO, Gesto.BRACCIA, "STILE!"),
        FILA_INDIANA("Fila indiana", Schema.FILA),
        TRENINO_CAPRIOLA("Trenino con capriola", Schema.TRENINO, Gesto.CAPRIOLA),
        ONDA("Onda di squadra", Schema.FILA, Gesto.SALTO, "ONDA!"),
        GINOCCHIA_CURVA("In ginocchio sotto la curva", Schema.CURVA, Gesto.GINOCCHIA),
        TUFFO("Tuffo a pancia in giù", Schema.SCIVOLATA, Gesto.SDRAIATO),
        ROTOLATA("Rotolata sul prato", Schema.SCIVOLATA, Gesto.GIRO),
        PIANTO("A terra dalla gioia", Schema.DISTANZA, Gesto.SDRAIATO),
        CUORE("Cuore con le mani", Schema.CURVA, Gesto.DONDOLA, "❤"),
        BACIO_STEMMA("Bacio allo stemma", Schema.CURVA, Gesto.BRACCIA, "BACIO!"),
        SSSH("Dito sulla bocca", Schema.DISTANZA, Gesto.GINOCCHIA, "SSSH!"),
        COOL("Braccia incrociate", Schema.FILA, Gesto.NESSUNO, "COOL"),
        GELO("Freddezza assoluta", Schema.DISTANZA, Gesto.TREMA, "GELO"),
        SALUTO("Saluto militare", Schema.FILA, Gesto.BRACCIA, "AGLI ORDINI!"),
        REMATA("Remata di squadra", Schema.FILA, Gesto.DONDOLA, "REMA!"),
        CHITARRA("Chitarra immaginaria", Schema.DISTANZA, Gesto.DONDOLA, "ROCK!"),
        ARCIERE("L'arciere", Schema.VOLO, Gesto.BRACCIA, "FRECCIA!"),
        PUGNO("Pugno al cielo", Schema.CURVA, Gesto.SALTO),
        URLO("Urlo liberatorio", Schema.DISTANZA, Gesto.SALTO, "AAARGH!"),
        CORSA_PAZZA("Corsa pazza a centrocampo", Schema.TRENINO, Gesto.SALTO),
        GIROTONDO("Girotondo", Schema.CERCHIO, Gesto.GIRO, "GIROTONDO!"),
        TUFFO_PANCHINA("Tuffo davanti alla panchina", Schema.PANCHINA, Gesto.SDRAIATO),
        GRAZIE_MISTER("Abbraccio al mister", Schema.PANCHINA, Gesto.SALTO, "GRAZIE MISTER!"),
        CAPRIOLE_TUTTI("Capriole per tutti", Schema.SALTI, Gesto.CAPRIOLA, "CAPRIOLE!"),
        // Balletti di gruppo
        BALLO_ROBOT("Il ballo del robot", Schema.CERCHIO, Gesto.ROBOT, "BIP BIP!", Extra.ROBOT),
        GALLINA("La danza della gallina", Schema.CERCHIO, Gesto.GALLINA, "COCCODÈ!", Extra.GALLINE),
        OLA_SQUADRA("La ola dei giocatori", Schema.FILA, Gesto.SALTO, "OLÉ!", Extra.OLA),
        // Scenette
        SELFIE("Selfie di squadra", Schema.FOTO, Gesto.BRACCIA, "SELFIE!", Extra.TELEFONO),
        BOWLING("Bowling con i compagni", Schema.FILA, Gesto.GINOCCHIA, "STRIKE!", Extra.BIRILLI),
        PESCA("La pesca miracolosa", Schema.ABBRACCIO, Gesto.DONDOLA, "ABBOCCA!", Extra.CANNA),
        CULLA_GRUPPO("Culla di gruppo", Schema.FILA, Gesto.DONDOLA, "NANNA!", Extra.CULLA),
        // Con oggetti
        MASCHERA("La maschera da supereroe", Schema.VOLO, Gesto.BRACCIA, "SUPER!", Extra.MASCHERA),
        BANDIERINA_ROCK("La bandierina diventa chitarra", Schema.BANDIERINA, Gesto.DONDOLA, "ROCK 'N' GOL!", Extra.CHITARRA),
        IN_DIRETTA("Urlo nella telecamera", Schema.CORSA_PORTA, Gesto.SALTO, "CIAO MAMMA!", Extra.TELECAMERA),
        // Con mister e tifosi
        CORSA_IN_CURVA("Corsa sotto la curva in festa", Schema.CURVA, Gesto.SALTO, "SIAMO NOI!", Extra.FUMOGENI),
        MISTER_IN_BRACCIO("In braccio al mister", Schema.PANCHINA, Gesto.SALTO, "MISTEEER!", Extra.MISTER),
        BALLA_ARBITRO("Anche l'arbitro balla", Schema.CERCHIO, Gesto.ROBOT, "DAI ARBITRO!", Extra.ARBITRO),
        // Stile calcio da sala giochi anni '90: movimenti a scatti
        RETRO_BRACCIA("Anni '90: corsa a braccia alzate", Schema.INSEGUIMENTO, Gesto.BRACCIA, "GOOOL!", Extra.RETRO),
        RETRO_SCIVOLATA("Anni '90: scivolata infinita", Schema.SCIVOLATA, Gesto.PESCE, "GOLAZO!", Extra.RETRO),
        RETRO_CAPRIOLA("Anni '90: capriola a scatti", Schema.BANDIERINA, Gesto.CAPRIOLA, "WOW!", Extra.RETRO),
        // Come in ISS Deluxe (07/12, richiesta di Marco)
        ISS_PUGNO("ISS: corsa col pugno al cielo", Schema.CURVA, Gesto.BRACCIA, "GOAL!"),
        ISS_GINOCCHIA("ISS: scivolata in ginocchio", Schema.SCIVOLATA, Gesto.GINOCCHIA, "GOAL!"),
        ISS_CAPRIOLA("ISS: capriola in avanti", Schema.ABBRACCIO, Gesto.CAPRIOLA, "GOAL!"),
        ISS_AEREO("ISS: corsa a braccia larghe", Schema.VOLO, Gesto.BRACCIA, "GOAL!"),
        ISS_SALTI("ISS: salti verso i compagni", Schema.SALTI, Gesto.SALTO, "GOAL!")
    }

    /** Trasformazione dell'omino in un istante: [dy] salto in altezze d'omino, [rot] gradi attorno ai piedi, [sx]/[sy] scala. */
    data class Pose(val dy: Float = 0f, val rot: Float = 0f, val sx: Float = 1f, val sy: Float = 1f,
                    /** Giocatori nuovi (23/12): gesto vero da disegnare, secondi dall'inizio, braccia ad ali d'aereo. */
                    val gesto: Gesto = Gesto.NESSUNO, val t: Float = 0f, val aereo: Boolean = false,
                    /** Chi ha subito il gol (23/12 sera): come reagisce. null = nessuna reazione. */
                    val reazione: ReazioneGol.Modo? = null) {
        companion object { val FERMA = Pose() }
    }

    /** Gesto del marcatore al secondo [t] dall'inizio dell'esultanza. */
    fun pose(g: Gesto, t: Float): Pose = trasforma(g, t).let { if (it == Pose.FERMA) it else it.copy(gesto = g, t = t) }

    private fun trasforma(g: Gesto, t: Float): Pose = when (g) {
        Gesto.NESSUNO -> Pose.FERMA
        Gesto.SALTO -> Pose(dy = 0.55f * Math.abs(Math.sin(2 * Math.PI * 1.3 * t)).toFloat())
        Gesto.CAPRIOLA -> {
            val u = ((t - 0.4f) % 2.0f).let { if (it < 0f) 0f else it }
            if (t >= 0.4f && u < 1.0f) Pose(dy = 0.9f * Math.sin(Math.PI * u).toFloat(), rot = 360f * u) else Pose.FERMA
        }
        Gesto.GIRO -> Pose(sx = Math.abs(Math.cos(2 * Math.PI * 2.0 * t)).toFloat().coerceAtLeast(0.15f), dy = 0.12f * Math.abs(Math.sin(2 * Math.PI * 2.0 * t)).toFloat())
        Gesto.GINOCCHIA -> if (t >= 0.6f) Pose(sy = 0.72f) else Pose.FERMA
        Gesto.SDRAIATO -> if (t >= 0.7f) Pose(rot = 82f, sy = 0.9f) else Pose(rot = 82f * (t / 0.7f))
        Gesto.TREMA -> Pose(rot = 5f * Math.sin(2 * Math.PI * 8.0 * t).toFloat())
        Gesto.BRACCIA -> Pose(dy = 0.14f * Math.abs(Math.sin(2 * Math.PI * 1.5 * t)).toFloat(), sy = 1.06f)
        Gesto.DONDOLA -> Pose(rot = 12f * Math.sin(2 * Math.PI * 1.2 * t).toFloat())
        Gesto.ROBOT -> when ((t * 3f).toInt() % 4) {
            0 -> Pose(rot = 18f); 1 -> Pose(sy = 0.8f); 2 -> Pose(rot = -18f); else -> Pose(sy = 1.12f, dy = 0.1f)
        }
        Gesto.GALLINA -> Pose(dy = 0.18f * Math.abs(Math.sin(2 * Math.PI * 3.0 * t)).toFloat(), sx = 1.2f, sy = 0.82f,
            rot = 10f * Math.sin(2 * Math.PI * 3.0 * t).toFloat())
        Gesto.PESCE -> Pose(rot = 82f, sy = 0.9f, dy = 0.3f * Math.abs(Math.sin(2 * Math.PI * 1.8 * t)).toFloat())
    }

    /** Gesto del marcatore: quelle anni '90 si muovono a scatti. */
    fun poseMarcatore(tipo: Tipo, t: Float): Pose =
        pose(tipo.gesto, if (tipo.extra == Extra.RETRO) (t * 6f).toInt() / 6f else t).let { if (volo(tipo)) it.copy(aereo = true) else it }

    /** Esultanze di corsa con le braccia larghe, come un aereo. */
    private fun volo(tipo: Tipo) = tipo.schema == Schema.VOLO && tipo.gesto == Gesto.BRACCIA

    /** Anche i compagni saltano in alcune esultanze (ognuno un po' sfasato, [k] = suo numero). */
    fun poseCompagno(tipo: Tipo, t: Float, k: Int): Pose = when (tipo.extra) {
        Extra.OLA -> Pose(dy = 0.8f * Math.sin(2 * Math.PI * (0.8 * t - 0.09 * k)).toFloat().coerceAtLeast(0f))
        Extra.BIRILLI -> if (t > 1.2f + 0.1f * k) Pose(rot = if (k % 2 == 0) 85f else -85f, sy = 0.85f) else Pose.FERMA   // strike!
        Extra.ROBOT, Extra.ARBITRO -> pose(Gesto.ROBOT, t)
        Extra.GALLINE -> pose(Gesto.GALLINA, t + 0.11f * k)
        Extra.CULLA -> pose(Gesto.DONDOLA, t)
        else -> when (tipo.schema) {
        Schema.SALTI, Schema.CERCHIO, Schema.PIRAMIDE, Schema.TRENINO -> pose(Gesto.SALTO, t + 0.13f * k)
        Schema.VOLO -> pose(Gesto.BRACCIA, t + 0.1f * k).copy(aereo = true)
        Schema.ABBRACCIO, Schema.BANDIERINA, Schema.CURVA, Schema.PANCHINA, Schema.CORSA_PORTA ->
            if (k % 2 == 0) pose(Gesto.BRACCIA, t + 0.1f * k) else pose(Gesto.SALTO, t + 0.13f * k)   // braccia al cielo e salti, come in ISS
        else -> Pose.FERMA
        }
    }

    /**
     * Lavoro 107 (Marco 14/12: "brevissime, brutte e confuse"): 8 secondi in tre fasi.
     * CORSA: corre solo il marcatore (braccia al cielo); i compagni più vicini partono uno dopo l'altro.
     * ARRIVO: il marcatore fa il suo gesto, i compagni lo raggiungono. FINALE: gesto di gruppo, oggetti e scritta.
     * Gli avversari si fermano a testa bassa; i compagni lontani restano al loro posto ad applaudire.
     */
    const val DURATA_MS = 8000
    const val FINE_CORSA = 2.5f
    const val FINE_ARRIVO = 5.0f
    /** Compagni che raggiungono il marcatore: i più vicini. */
    const val PARTECIPANTI = 6

    enum class Fase { CORSA, ARRIVO, FINALE }
    fun fase(t: Float): Fase = when { t < FINE_CORSA -> Fase.CORSA; t < FINE_ARRIVO -> Fase.ARRIVO; else -> Fase.FINALE }

    /** Secondo in cui parte il compagno [k]-esimo per vicinanza (0 = il più vicino). */
    fun partenza(k: Int): Float = 0.5f + 0.3f * k

    /** Zoom della telecamera 3D sul marcatore: più largo mentre corre, più vicino nel finale. */
    fun zoom(t: Float): Float = 1.6f + 0.7f * ((t - FINE_CORSA) / 1.5f).coerceIn(0f, 1f)

    /** Gesto del marcatore nelle tre fasi: corre a braccia alzate, poi il suo gesto. */
    fun poseMarcatoreFasi(tipo: Tipo, t: Float): Pose =
        if (t < FINE_CORSA) pose(Gesto.BRACCIA, t).let { if (volo(tipo)) it.copy(aereo = true) else it } else poseMarcatore(tipo, t - FINE_CORSA)

    /** Compagni: corrono normali, poi il gesto di gruppo nel finale; chi non partecipa applaude sul posto. */
    fun poseCompagnoFasi(tipo: Tipo, t: Float, k: Int, partecipa: Boolean): Pose = when {
        !partecipa -> if (t > 1f) pose(Gesto.BRACCIA, t + 0.2f * k) else Pose.FERMA
        t < FINE_ARRIVO -> Pose.FERMA
        else -> poseCompagno(tipo, t - FINE_ARRIVO, k)
    }

    /** Avversari dopo il gol subito: fermi, un po' piegati, a testa bassa. */
    val DELUSO = Pose(rot = 6f, sy = 0.93f)

    /** Dove va e quando parte ogni giocatore di movimento della squadra che ha segnato. */
    data class Posto(val dove: Pt, val parte: Float, val partecipa: Boolean)

    /**
     * Piano dell'esultanza: il marcatore e i suoi [PARTECIPANTI] compagni più vicini vanno ai bersagli (calcolati solo su di
     * loro, così il gruppo è compatto); gli altri restano dove sono. Nelle esultanze "da solo" (DISTANZA) nessuno si muove.
     */
    fun piano(tipo: Tipo, casa: Boolean, marcatore: Int, pos: Map<Int, Pt>): Map<Int, Posto> {
        if (pos.isEmpty()) return emptyMap()
        val m = if (marcatore in pos) marcatore else pos.entries.maxByOrNull { if (casa) it.value.x else -it.value.x }!!.key
        val pm = pos.getValue(m)
        val vicini = pos.keys.filter { it != m }.sortedBy { i -> val p = pos.getValue(i); (p.x - pm.x) * (p.x - pm.x) + (p.y - pm.y) * (p.y - pm.y) }
        val scelti = if (tipo.schema == Schema.DISTANZA) emptyList() else vicini.take(PARTECIPANTI)
        val b = bersagli(tipo, casa, m, (scelti + m).associateWith { pos.getValue(it) })
        val r = HashMap<Int, Posto>()
        r[m] = Posto(b[m] ?: pm, 0f, true)
        scelti.forEachIndexed { k, i -> r[i] = Posto(b[i] ?: pos.getValue(i), partenza(k), true) }
        vicini.filter { it !in scelti }.forEach { i -> r[i] = Posto(pos.getValue(i), 0f, false) }
        return r
    }

    /** Esultanza in corso: [id] cambia a ogni gol, così il campo la riparte da capo. */
    data class Attiva(val id: Int, val tipo: Tipo, val casa: Boolean, val marcatoreId: Long)

    /** Una volta su due una delle scenette con effetti, così si vedono spesso. */
    fun scegli(rng: Random): Tipo {
        val l = if (rng.nextBoolean()) Tipo.values().filter { it.extra != Extra.NESSUNO } else Tipo.values().toList()
        return l[rng.nextInt(l.size)]
    }

    private fun dentro(o: Pt) = Pt(o.x.coerceIn(0.03f, 0.97f), o.y.coerceIn(0.05f, 0.95f))

    /**
     * Bersagli per i giocatori di movimento di una squadra. [pos]: indice del giocatore (come nel campo) → posizione attuale,
     * portiere escluso. [marcatore]: indice del marcatore (deve stare in [pos]; altrimenti il più avanzato).
     */
    fun bersagli(tipo: Tipo, casa: Boolean, marcatore: Int, pos: Map<Int, Pt>): Map<Int, Pt> {
        if (pos.isEmpty()) return emptyMap()
        val m = if (marcatore in pos) marcatore else pos.entries.maxByOrNull { if (casa) it.value.x else -it.value.x }!!.key
        val pm = pos.getValue(m)
        val altri = pos.keys.filter { it != m }.sorted()
        val lato = if (pm.y < 0.5f) -1f else 1f           // lato del campo più vicino al marcatore
        val avanti = if (casa) 1f else -1f
        val r = HashMap<Int, Pt>()
        when (tipo.schema) {
            Schema.ABBRACCIO -> {
                r[m] = pm
                altri.forEachIndexed { k, i ->
                    val a = 2 * Math.PI * k / altri.size
                    r[i] = dentro(Pt(pm.x + (0.045f * Math.cos(a)).toFloat(), pm.y + (0.07f * Math.sin(a)).toFloat()))
                }
            }
            Schema.BANDIERINA -> {
                val angolo = Pt(if (casa) 0.96f else 0.04f, if (lato < 0) 0.07f else 0.93f)
                r[m] = angolo
                altri.forEachIndexed { k, i ->
                    val t = (k + 1) / (altri.size + 1f)
                    r[i] = dentro(Pt(angolo.x - avanti * 0.05f * (1 + k % 3) , angolo.y - lato * 0.06f * (1 + k / 3) + 0.0f * t))
                }
            }
            Schema.PANCHINA -> {
                r[m] = dentro(Pt(0.5f, 0.93f))
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(0.5f + (k - altri.size / 2f) * 0.06f, 0.86f - 0.03f * (k % 2))) }
            }
            Schema.SCIVOLATA -> {
                r[m] = dentro(Pt(pm.x - avanti * 0.04f, if (lato < 0) 0.07f else 0.93f))
                altri.forEachIndexed { k, i ->
                    val p = pos.getValue(i)
                    r[i] = dentro(Pt(pm.x - avanti * (0.10f + 0.03f * (k % 4)), p.y + (0.5f - p.y) * 0.1f))
                }
            }
            Schema.TRENINO -> {
                r[m] = Pt(0.5f, 0.5f)
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(0.5f - avanti * 0.035f * (k + 1), 0.5f + 0.02f * (if (k % 2 == 0) 1 else -1))) }
            }
            Schema.CURVA -> {
                val fondo = if (casa) 0.94f else 0.06f
                r[m] = dentro(Pt(fondo, 0.5f))
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(fondo - avanti * 0.04f * (k % 2), 0.5f + (k - altri.size / 2f) * 0.055f)) }
            }
            Schema.CERCHIO -> {
                r[m] = pm
                altri.forEachIndexed { k, i ->
                    val a = 2 * Math.PI * k / altri.size
                    r[i] = dentro(Pt(pm.x + (0.10f * Math.cos(a)).toFloat(), pm.y + (0.16f * Math.sin(a)).toFloat()))
                }
            }
            Schema.FILA -> {
                r[m] = pm
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(pm.x - avanti * 0.07f, 0.12f + 0.76f * (k + 0.5f) / altri.size)) }
            }
            Schema.VOLO -> {
                r[m] = dentro(Pt(pm.x + avanti * 0.06f, pm.y))
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(pm.x - avanti * (0.03f + 0.025f * (k / 2)), if (k % 2 == 0) 0.1f + 0.05f * (k / 2) else 0.9f - 0.05f * (k / 2))) }
            }
            Schema.PIRAMIDE -> {
                r[m] = pm
                altri.forEachIndexed { k, i ->
                    val a = 2 * Math.PI * k / altri.size
                    r[i] = dentro(Pt(pm.x + (0.018f * Math.cos(a)).toFloat(), pm.y + (0.03f * Math.sin(a)).toFloat()))
                }
            }
            Schema.SALTI -> {
                r[m] = pm
                altri.forEach { i -> val p = pos.getValue(i); r[i] = dentro(Pt(p.x + (pm.x - p.x) * 0.35f, p.y + (pm.y - p.y) * 0.35f)) }
            }
            Schema.CORSA_PORTA -> {
                val porta = Pt(if (casa) 0.93f else 0.07f, pm.y)
                r[m] = dentro(porta)
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(porta.x - avanti * (0.05f + 0.04f * (k / 3)), 0.25f + 0.25f * (k % 3))) }
            }
            Schema.INSEGUIMENTO -> {
                val fine = Pt(pm.x - avanti * 0.25f, if (lato < 0) 0.06f else 0.94f)
                r[m] = dentro(fine)
                altri.forEachIndexed { k, i -> r[i] = dentro(Pt(fine.x + avanti * (0.04f + 0.035f * k), fine.y - lato * (0.03f + 0.02f * (k % 3)))) }
            }
            Schema.FOTO -> {
                r[m] = Pt(0.5f, 0.5f)
                altri.forEachIndexed { k, i ->
                    val fila = k % 2
                    r[i] = dentro(Pt(0.5f - avanti * 0.05f * (1 + fila), 0.5f + ((k / 2) - altri.size / 4f) * 0.09f + 0.045f * fila))
                }
            }
            Schema.DISTANZA -> {
                r[m] = dentro(Pt(pm.x + avanti * 0.04f, if (pm.y < 0.5f) 0.30f else 0.70f))
                altri.forEach { i -> r[i] = pos.getValue(i) }              // i compagni restano dov'erano: il marcatore è solo
            }
        }
        return r
    }
}
