package it.androcalcio.engine

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot

/**
 * Animazioni dei giocatori del 3D (lavoro 14b): dalla posizione fotogramma per fotogramma ricava corsa (fase del passo,
 * velocità, verso) e i gesti: calcio (passaggio o tiro, quando la palla parte veloce vicino a un giocatore),
 * scivolata (chi ruba palla all'avversario), tuffo del portiere (palla veloce vicino a lui). Solo calcoli.
 * Misure in metri, tempi in secondi.
 */
object Animazioni {
    enum class Gesto(val durata: Float) { NESSUNO(0f), CALCIO(0.45f), SCIVOLATA(1.6f), TUFFO(0.9f), PASSAGGIO(0.35f), TESTA(0.6f), PRESA(0.8f),
        /** Duelli (lavoro B): contrasto col piede da davanti, spallata, attaccante che inciampa dopo l'entrata. */
        CONTRASTO(0.55f), SPALLATA(0.9f), INCIAMPO(1.9f),
        /** Controllo del pallone in arrivo (lavoro C): col piede (lato +1) o col petto sulla palla alta (lato -1). */
        CONTROLLO(0.45f),
        /** Tipi di gol (07/12, video ISS di Marco): rovesciata, sforbiciata, tuffo di testa, tiro al volo, colpo di tacco. */
        ROVESCIATA(1.0f), SFORBICIATA(0.9f), TUFFO_TESTA(1.0f), VOLEE(0.5f), TACCO(0.45f),
        /** Protesta in barriera (08/12): braccia larghe verso l'arbitro. */
        PROTESTA(1.2f),
        /** Dribbling (23/12): piede che gira attorno alla palla; giro completo del corpo. Solo chi ha tecnica (engine/Tecnica), solo stile 83Kfake. */
        DOPPIO_PASSO(1.1f), VERONICA(0.8f),
        /** Difensori svegli (23/12 sera): gamba allungata sulla palla, muro sul tiro con le braccia dietro la schiena. */
        AFFONDO(0.8f), MURO(0.75f) }

    /** Sopra questa velocità (m/s) il calcio è un tiro, sotto è un passaggio. */
    const val PALLA_TIRO = 19f

    /** Coefficiente di ammorbidimento [k] (per fotogramma a 60 Hz) riportato al tempo vero: uguale a 60, 90 e 120 Hz (22/12). */
    fun morbido(k: Float, dt: Float): Float = 1f - Math.pow((1f - k).toDouble(), (dt * 60f).toDouble()).toFloat()

    const val PALLA_CALCIATA = 9f       // m/s: sopra questa velocità la palla è stata calciata
    const val PALLA_FERMA = 5f

    class Stato {
        var x = 0f; var y = 0f
        var fase = 0f                   // radianti del ciclo di corsa
        var vel = 0f                    // m/s, ammorbidita
        var verso = 1f                  // +1 verso destra dello schermo, -1 verso sinistra
        var gesto = Gesto.NESSUNO
        var t = 0f                      // avanzamento del gesto 0..1
        var lato = 1f                   // lato del tuffo / della scivolata
        /** Verso di corsa rispetto alla telecamera: +1 si allontana (schiena), -1 viene verso (faccia), 0 di lato. */
        var frontale = 0f
        var nuovo = true
        /** Secondi di vita (movimenti da fermo: respiro, peso che passa da un piede all'altro). */
        var tempo = 0f
        /** Difensore attaccato al portatore (spalla, trattenuta) e portatore che protegge la palla col corpo. */
        var marca = false
        var protegge = false
        /** Direzione del corpo nel campo (radianti, 0 = verso la porta di destra): gira piano, mai a scatti (07/12). */
        var ang = 0f
        var angMira = 0f
        /** Velocità vettoriale ammorbidita (m/s) e "sta correndo": due soglie, così non cambia idea a ogni fotogramma (24/12). */
        var vx = 0f; var vy = 0f
        var corre = false
        /** Lavoro C: quanto gira (rad/s, + = a sinistra) e accelerazione (m/s²), ammorbidite: il corpo si piega in curva e in partenza. */
        var giro = 0f
        var acc = 0f
        /** Giocatori nuovi (23/12): direzione mostrata, girata piano verso la telecamera quando esulta; ultima direzione e ultima figura. */
        var angFigura = Float.NaN
        var tempoFigura = 0f
        var dirFigura = -1
        var ultimaFigura: Any? = null
        /** Mano destra disegnata adesso (metri dal centro del campo, altezza): chi tiene la pallina la tiene davvero. */
        var mano: FloatArray? = null
    }

    private fun giraVerso(s: Stato, dt: Float, rapido: Float) {
        var d = s.angMira - s.ang
        while (d > PI) d -= 2f * PI.toFloat()
        while (d < -PI) d += 2f * PI.toFloat()
        val tetto = rapido * 1.1f * dt        // rad: mai una piroetta in pochi fotogrammi
        val passo = (d * kotlin.math.min(1f, dt * rapido)).coerceIn(-tetto, tetto)
        s.ang += passo
        s.giro += (passo / dt.coerceAtLeast(0.001f) - s.giro) * morbido(0.15f, dt)
    }

    class Memoria {
        val st = HashMap<Long, Stato>()
        var bx = 0f; var by = 0f; var bv = 0f
        var palla = false
        var portatore = 0L; var portatoreCasa = true
        var ultimoNs = 0L
        /** Calci partiti in questo fotogramma (per il suono del tocco). */
        var calci = 0
        /** Finte nel duello: solo dove le figure esistono (83Kfake). [pausa] secondi prima di un'altra finta. */
        var finte = false
        var pausa = 0f
        var caso: kotlin.random.Random = kotlin.random.Random.Default
    }

    data class Giocatore(val chiave: Long, val xm: Float, val ym: Float, val casa: Boolean, val portiere: Boolean,
                         /** false = arbitro, guardalinee, fotografi, panchine: si muovono ma non toccano la palla (22/12). */
                         val attivo: Boolean = true, val tecnica: Int = 0,
                         /** Direzione imposta (radianti): il portiere in tuffo guarda il tiro, non dove vola. */
                         val verso: Float? = null,
                         /** Marca o temporeggia: si muove di lato e all'indietro guardando la palla. */
                         val guarda: Boolean = false)

    private fun avvia(s: Stato, g: Gesto, lato: Float = 1f) { if (s.gesto == Gesto.NESSUNO || s.t > 0.7f || s.gesto == Gesto.DOPPIO_PASSO || s.gesto == Gesto.VERONICA) { s.gesto = g; s.t = 0f; s.lato = lato } }

    /** Un passo di animazione: [gioc] e la palla ([bxm], [bym]) in metri, [dt] secondi dal fotogramma precedente. */
    fun aggiorna(m: Memoria, tutti: List<Giocatore>, bxm: Float, bym: Float, dt: Float, quotaM: Float = 0f) {
        if (dt <= 0f || dt > 0.5f) {   // primo fotogramma o pausa lunga: solo posizioni
            tutti.forEach { g -> m.st.getOrPut(g.chiave) { Stato() }.also { if (it.nuovo) g.verso?.let { v -> it.ang = v; it.angMira = v }; it.x = g.xm; it.y = g.ym; it.nuovo = false } }
            m.bx = bxm; m.by = bym; m.palla = true; m.bv = 0f
            return
        }
        for (g in tutti) {
            val s = m.st.getOrPut(g.chiave) { Stato() }
            if (s.nuovo) { s.x = g.xm; s.y = g.ym; s.nuovo = false }
            // cambio di scena: compare in un altro posto, non ci corre (24/12)
            if (hypot(g.xm - s.x, g.ym - s.y) > 4f) { s.x = g.xm; s.y = g.ym; s.vel = 0f; s.vx = 0f; s.vy = 0f; s.acc = 0f; s.corre = false; g.verso?.let { s.ang = it; s.angMira = it }; s.angFigura = Float.NaN }
            val dx = g.xm - s.x; val dy = g.ym - s.y
            val d = hypot(dx, dy)
            val velPrima = s.vel
            s.vel += (d / dt - s.vel) * morbido(0.25f, dt)
            s.acc += ((s.vel - velPrima) / dt - s.acc) * morbido(0.1f, dt)
            // Passo più lungo quando corre (engine/Andatura): i piedi restano fermi sul prato invece di pattinare
            s.fase = ((s.fase + d / Andatura.ciclo(s.vel) * 2f * PI.toFloat()) % (2f * PI.toFloat()))
            s.tempo += dt
            // Direzione del corpo: dove corre; da fermo guarda la palla
            s.vx += (dx / dt - s.vx) * morbido(0.12f, dt); s.vy += (dy / dt - s.vy) * morbido(0.12f, dt)
            val andatura = hypot(s.vx, s.vy)
            s.corre = if (s.corre) andatura > 0.8f else andatura > 1.6f
            val allaPalla = kotlin.math.atan2(bym - g.ym, bxm - g.xm)
            val palla = hypot(bxm - g.xm, bym - g.ym)
            // da fermo si volta solo se la palla è uscita di almeno 25 gradi da dove guarda
            val fuori = abs(kotlin.math.atan2(kotlin.math.sin(allaPalla - s.angMira), kotlin.math.cos(allaPalla - s.angMira))) > 0.44f
            if (g.verso != null) s.angMira = g.verso
            else if (g.guarda && s.vel < 5f && palla > 0.6f) s.angMira = allaPalla
            else if (s.corre) s.angMira = kotlin.math.atan2(s.vy, s.vx)
            else if (palla > 0.8f && fuori) s.angMira = allaPalla
            giraVerso(s, dt, if (s.gesto != Gesto.NESSUNO) 14f else 7f)
            if (abs(dx) > 0.01f && d / dt > 1.2f) s.verso = if (dx > 0) 1f else -1f
            else if (d / dt <= 1.2f && abs(bxm - g.xm) > 0.8f) s.verso = if (bxm > g.xm) 1f else -1f   // da fermo guarda la palla
            // Corsa soprattutto in profondità: si vede di schiena o di faccia (come gli sprite di ISS)
            if (d > 0.005f) s.frontale = when { abs(dy) > abs(dx) * 1.3f -> if (dy > 0) 1f else -1f; abs(dx) > abs(dy) * 0.9f -> 0f; else -> s.frontale }
            s.x = g.xm; s.y = g.ym
            if (s.gesto != Gesto.NESSUNO) {
                s.t += dt / s.gesto.durata
                if (s.t >= 1f) { s.gesto = Gesto.NESSUNO; s.t = 0f }
            }
        }
        val gioc = tutti.filter { it.attivo }
        m.calci = 0
        if (m.palla) {
            val bv = hypot(bxm - m.bx, bym - m.by) / dt
            val vicino = gioc.minByOrNull { hypot(it.xm - m.bx, it.ym - m.by) }
            // Calcio: la palla era quasi ferma e ora corre, vicino a un giocatore
            if (bv > PALLA_CALCIATA && m.bv < PALLA_FERMA && vicino != null && hypot(vicino.xm - m.bx, vicino.ym - m.by) < 2.5f) {
                val s = m.st[vicino.chiave]
                if (s != null) { s.verso = if (bxm >= m.bx) 1f else -1f; s.angMira = kotlin.math.atan2(bym - m.by, bxm - m.bx); avvia(s, if (bv > PALLA_TIRO) Gesto.CALCIO else Gesto.PASSAGGIO); m.calci++ }
            }
            // Colpo di testa: palla alta (1,6-3 m) che cambia direzione vicino a un giocatore
            if (quotaM in 1.6f..3.2f && bv > PALLA_FERMA && vicino != null && hypot(vicino.xm - bxm, vicino.ym - bym) < 1.4f && !vicino.portiere) {
                m.st[vicino.chiave]?.let { if (it.gesto == Gesto.NESSUNO) avvia(it, Gesto.TESTA) }
                // Duello aereo: l'avversario più vicino salta insieme a lui
                val rivale = gioc.filter { it.casa != vicino.casa && !it.portiere }.minByOrNull { hypot(it.xm - bxm, it.ym - bym) }
                if (rivale != null && hypot(rivale.xm - bxm, rivale.ym - bym) < 2.4f)
                    m.st[rivale.chiave]?.let { if (it.gesto == Gesto.NESSUNO) avvia(it, Gesto.TESTA) }
            }
            // Controllo (lavoro C): la palla che viaggiava si ferma vicino a un giocatore di movimento: la stoppa
            if (m.bv > PALLA_CALCIATA && bv < PALLA_FERMA && vicino != null && !vicino.portiere && hypot(vicino.xm - bxm, vicino.ym - bym) < 1.6f)
                m.st[vicino.chiave]?.let { if (it.gesto == Gesto.NESSUNO) avvia(it, Gesto.CONTROLLO, if (quotaM > 1.0f) -1f else 1f) }
            // Presa: palla che arriva sul portiere (il tuffo vero lo decide solo la scena del tiro)
            if (bv > 6f) gioc.filter { it.portiere && hypot(it.xm - bxm, it.ym - bym) < 2.2f }.forEach { p ->
                m.st[p.chiave]?.let { if (it.gesto == Gesto.NESSUNO) avvia(it, Gesto.PRESA) }
            }
            // Chi ha la palla (le entrate vere ora le decide il duello del campo: lavoro B, gesti forzati)
            val nuovo = gioc.minByOrNull { hypot(it.xm - bxm, it.ym - bym) }
            if (nuovo != null && hypot(nuovo.xm - bxm, nuovo.ym - bym) < 1.3f && bv < PALLA_FERMA) {
                m.portatore = nuovo.chiave; m.portatoreCasa = nuovo.casa
            }
            m.bv = bv
        }
        // Duello: il portatore protegge la palla, l'avversario più vicino gli sta addosso (spalla, trattenuta)
        gioc.forEach { g -> m.st[g.chiave]?.let { it.marca = false; it.protegge = false } }
        val porta = gioc.filter { !it.portiere }.minByOrNull { hypot(it.xm - bxm, it.ym - bym) }
        if (porta != null && hypot(porta.xm - bxm, porta.ym - bym) < 1.5f) {
            val dif = gioc.filter { it.casa != porta.casa && !it.portiere }.minByOrNull { hypot(it.xm - porta.xm, it.ym - porta.ym) }
            if (dif != null && hypot(dif.xm - porta.xm, dif.ym - porta.ym) < 2.0f) {
                m.st[porta.chiave]?.protegge = true
                m.pausa -= dt
                m.st[porta.chiave]?.let { s -> if (m.finte && m.pausa <= 0f && s.gesto == Gesto.NESSUNO && s.vel in 0.8f..6f && quotaM < 0.4f)
                    Tecnica.finta(porta.tecnica, dt, m.caso)?.let { g -> avvia(s, g); m.pausa = 3f } }
                m.st[dif.chiave]?.let { it.marca = true; it.verso = if (porta.xm >= dif.xm) 1f else -1f }
            }
        }
        m.bx = bxm; m.by = bym; m.palla = true
    }
}
