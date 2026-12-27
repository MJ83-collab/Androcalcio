package it.androcalcio.engine

import it.androcalcio.data.Player
import kotlin.random.Random

/**
 * Tecnica individuale (23/12, richiesta di Marco): chi ha piedi buoni prova dribbling e colpi difficili, chi non li ha gioca semplice.
 * Decide solo COSA si vede (gesti e tipo di conclusione): chi vince il duello e se è gol lo decide sempre il motore della partita.
 */
object Tecnica {
    /** Voto 1..99: dribbling e qualità contano di più, poi tocco di palla e freddezza. */
    fun di(p: Player): Int = ((p.dr * 40 + p.qu * 30 + p.pa * 15 + p.fi * 15) / 100 + Scala.PUNTI).coerceIn(1, 99)

    /** Tecnica dei giocatori in campo adesso, per id. La riempie la partita dal vivo; fuori da lì è vuota e non cambia nulla. */
    @Volatile var inCampo: Map<Long, Int> = emptyMap()

    /** Sotto questa tecnica niente finte; sopra [VERONICA] anche il giro su se stesso. */
    const val FINTE = 62
    const val VERONICA = 80

    /** Probabilità (0..1) di provare una finta in un secondo di uno contro uno. */
    fun voglia(tecnica: Int): Float = if (tecnica < FINTE) 0f else ((tecnica - FINTE + 6) / 60f).coerceIn(0f, 0.65f)

    /** La finta da fare in questo istante ([dt] secondi), o null. */
    fun finta(tecnica: Int, dt: Float, r: Random): Animazioni.Gesto? = when {
        r.nextFloat() >= voglia(tecnica) * dt -> null
        tecnica >= VERONICA && r.nextInt(3) == 0 -> Animazioni.Gesto.VERONICA
        else -> Animazioni.Gesto.DOPPIO_PASSO
    }

    /** Quanto pesa un tipo di conclusione per chi ha quella tecnica: i colpi da campione restano rari per gli altri. */
    fun peso(tipo: TipoGol.Tipo, base: Int, tecnica: Int): Int {
        val k = ((tecnica - 40) / 30f).coerceIn(0f, 2f)      // 40 = mai, 70 = come prima, 99 = quasi il doppio
        return when (tipo) {
            TipoGol.Tipo.ROVESCIATA, TipoGol.Tipo.SFORBICIATA, TipoGol.Tipo.TACCO, TipoGol.Tipo.PALLONETTO, TipoGol.Tipo.DRIBBLING, TipoGol.Tipo.OLIMPICO -> (base * k).toInt()
            TipoGol.Tipo.A_GIRO, TipoGol.Tipo.VOLEE -> (base * (0.4f + 0.6f * k)).toInt().coerceAtLeast(1)
            else -> base
        }
    }
}
