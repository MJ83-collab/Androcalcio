package it.androcalcio.engine

import it.androcalcio.data.Player

/**
 * Frecce di tendenza su forma, SF e morale (Marco 09/12): ▲ sale, ▼ scende rispetto all'ultimo giorno passato.
 * A ogni giorno si confronta il valore di ora con quello salvato il giorno prima; una differenza di meno di
 * [SOGLIA] punti non conta (niente frecce per il rumore). Solo grafica: non cambia nessun risultato.
 */
object TendenzaFM {
    const val SOGLIA = 2

    /** Condizione fisica, SF (campo fo) e morale. Segni: +1 sale, −1 scende, 0 stabile. */
    data class Tendenza(val forma: Int = 0, val sf: Int = 0, val morale: Int = 0)

    fun chiaveUltimo(id: Long) = "fm_ult_$id"
    fun chiaveTendenza(id: Long) = "fm_tr_$id"

    fun segno(nuovo: Int, vecchio: Int): Int {
        val d = nuovo - vecchio
        return when { d >= SOGLIA -> 1; d <= -SOGLIA -> -1; else -> 0 }
    }

    fun scrivi(p: Player) = "${p.condition},${p.fo},${p.morale}"

    /** Confronta i valori di ora con quelli salvati ("cond,fo,morale"); senza valori salvati nessuna freccia. */
    fun calcola(p: Player, salvato: String?): Tendenza {
        val v = salvato?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: return Tendenza()
        if (v.size != 3) return Tendenza()
        return Tendenza(segno(p.condition, v[0]), segno(p.fo, v[1]), segno(p.morale, v[2]))
    }

    fun codifica(t: Tendenza) = "${t.forma},${t.sf},${t.morale}"

    fun decodifica(s: String?): Tendenza {
        val v = s?.split(',')?.mapNotNull { it.trim().toIntOrNull() } ?: return Tendenza()
        return if (v.size == 3) Tendenza(v[0].coerceIn(-1, 1), v[1].coerceIn(-1, 1), v[2].coerceIn(-1, 1)) else Tendenza()
    }
}
