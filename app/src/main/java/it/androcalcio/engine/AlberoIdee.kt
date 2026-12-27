package it.androcalcio.engine

import it.androcalcio.engine.IdeeStaff.Ruolo
import it.androcalcio.engine.IdeeStaff.Tipo

/**
 * Le idee dello staff come un albero (27/12, richiesta di Marco): ogni ruolo ha qualche ramo, si parte dall'alto e ogni idea provata apre quelle sotto.
 *
 * - Un'idea è "provata" appena la usi una volta (servizio acceso, struttura costruita, azione fatta, scelta diversa da quella di partenza):
 *   da lì in poi resta provata, anche se sospendi il servizio.
 * - Le schede informative sono sempre aperte e valgono come provate.
 * - Nelle carriere già iniziate quello che era attivo resta attivo, anche se sta in fondo a un ramo.
 * - Gli eventi non stanno nell'albero: capitano da soli.
 */
object AlberoIdee {
    data class Nodo(val id: String, val figli: List<Nodo>) {
        val foglie: Int get() = if (figli.isEmpty()) 1 else figli.sumOf { it.foglie }
        val altezza: Int get() = 1 + (figli.maxOfOrNull { it.altezza } ?: 0)
        fun tutti(): List<Nodo> = listOf(this) + figli.flatMap { it.tutti() }
    }
    data class Ramo(val nome: String, val radice: Nodo)

    /** Nome del ramo: radice(figlio(nipote) figlio). */
    private val TESTO: Map<Ruolo, String> = mapOf(
        Ruolo.GIARDINIERE to "Erba: G28(G1 G2 G12(G8(G9)))|Acqua e inverno: G29(G3(G4(G11)) G6(G5(G7)))|Campo: G30(G10 G31(G32) G26(G17))|Stadio: G19(G21 G23(G33))|Vita da giardiniere: G34(G24(G25) G27)",
        Ruolo.FISIO to "Cure: F1(F2(F5) F3(F6(F7)))|Recupero: F12(F8(F4) F9(F10))|Prevenzione: F11(F14 F15(F22(F23)) F19(F20) F18)|Vita sana: F16(F17 F21)|Reparto: F13(F32(F30) F31 F29 F33)",
        Ruolo.MARKETING to "Tifosi: M30(M9(M10(M11)) M3(M17) M16)|Biglietti: M2(M1 M32)|Immagine: M29(M5(M6(M21)) M15(M8) M28)|Negozio: M14(M12 M13 M22(M23))|Affari: M33(M27 M25(M31(M4)) M19(M18(M20)))",
        Ruolo.ALLENATORE to "Spogliatoio: AL2(AL5(AL17 AL11) AL3(AL18 AL10))|Partita: AL19(AL1(AL13(AL9)) AL14(AL8 AL7))|Regole e stampa: AL4(AL12 AL16(AL20) AL15 AL6)",
        Ruolo.VICE to "Spogliatoio: VI1(VI18(VI8) VI15(VI20) VI6(VI7))|Campo: VI2(VI4(VI3(VI16)) VI5 VI17 VI19)|Palle inattive: VI9(VI10(VI12) VI11)|Avvisi: VI13(VI14)",
        Ruolo.GIOVANILI to "Talenti: GI1(GI17(GI10) GI2(GI13))|Crescita: GI20(GI6(GI8) GI7(GI9) GI11 GI12)|Scuola e vita: GI15(GI5(GI4) GI16(GI3))|Festa: GI14(GI19 GI18)",
        Ruolo.PREPARATORE to "Recupero: PR12(PR5(PR6(PR13)) PR10(PR9))|Forza e corsa: PR14(PR11(PR3) PR18(PR4(PR16)) PR7)|Ritiri: PR15(PR2(PR19) PR1 PR17)|Dieta: PR8(PR20)",
        Ruolo.ANALISTA to "Avversari: AN15(AN17(AN18) AN5(AN6) AN3(AN4) AN7)|I nostri: AN11(AN12(AN13) AN8(AN19))|Strumenti: AN10(AN2(AN14) AN9(AN1))|Emozioni: AN20(AN16)",
        Ruolo.PSICOLOGO to "Persona: PS1(PS4 PS5 PS16(PS19))|Gruppo: PS18(PS2(PS9) PS10 PS12)|Testa in campo: PS7(PS6(PS3) PS8 PS13(PS14(PS15)))|Vita fuori: PS11(PS17 PS20)",
        Ruolo.FONDAMENTALI to "Tecnica: FO1(FO16(FO4) FO10(FO20) FO8)|Tiro: FO5(FO2 FO13 FO7(FO6(FO14)))|Difesa e portieri: FO9(FO12(FO3 FO11))|Gara: FO15(FO18(FO17) FO19)",
        Ruolo.OSSERVATORI to "Reti nel mondo: OS9(OS4(OS3) OS5(OS1 OS2))|Schede: OS6(OS8(OS10 OS11) OS12(OS13))|Mercato: OS7(OS18(OS14) OS15)|Scommesse: OS19(OS16 OS17(OS20))"
    )

    private fun leggi(s: String): Nodo {
        var i = 0
        fun nodo(): Nodo {
            val da = i; while (i < s.length && s[i].isLetterOrDigit()) i++
            val id = s.substring(da, i); val figli = ArrayList<Nodo>()
            if (i < s.length && s[i] == '(') { i++; while (s[i] != ')') { if (s[i] == ' ') i++ else figli += nodo() }; i++ }
            return Nodo(id, figli)
        }
        return nodo()
    }

    private val RAMI: Map<Ruolo, List<Ramo>> by lazy { TESTO.mapValues { (_, t) -> t.split("|").map { val (n, a) = it.split(": "); Ramo(n, leggi(a)) } } }
    fun rami(r: Ruolo): List<Ramo> = RAMI[r].orEmpty()

    private val PADRI: Map<String, String> by lazy {
        val m = HashMap<String, String>(); fun giu(n: Nodo) { n.figli.forEach { m[it.id] = n.id; giu(it) } }
        RAMI.values.flatten().forEach { giu(it.radice) }; m
    }
    /** L'idea che apre questa; null per le radici. */
    fun padre(id: String): String? = PADRI[id]

    private fun attiva(id: String, s: IdeeStaff.Stato) = id in s.servizi || id in s.strutture || s.scelta(id) != 0 || id in s.azioni
    /** Usata almeno una volta, adesso o in passato. Le schede informative valgono sempre. */
    fun provata(id: String, s: IdeeStaff.Stato): Boolean = id in s.provate || attiva(id, s) || IdeeStaff.trova(id)?.tipo == Tipo.INFO
    /** Si può usare: è una radice, una scheda, è già stata usata, oppure quella sopra è stata provata. */
    fun aperta(id: String, s: IdeeStaff.Stato): Boolean = padre(id)?.let { provata(it, s) } ?: true || provata(id, s)
    /** Tutte quelle provate finora, da salvare. */
    fun provate(s: IdeeStaff.Stato): Set<String> = s.provate + s.servizi + s.strutture + s.azioni.keys + s.scelte.filterValues { it != 0 }.keys

    /** Posto di un nodo nel disegno: [x] 0..1 del ramo (centro), [riga] da 0. */
    data class Posto(val id: String, val x: Float, val riga: Int, val padre: String?)
    /** Dispone il ramo: ogni foglia ha la sua colonna, ogni padre sta al centro dei figli. */
    fun disponi(r: Ramo): List<Posto> {
        val out = ArrayList<Posto>(); val n = r.radice.foglie.toFloat()
        fun metti(nodo: Nodo, da: Int, riga: Int, padre: String?): Float {
            var c = da; val cx = if (nodo.figli.isEmpty()) da + 0.5f else nodo.figli.map { f -> metti(f, c, riga + 1, nodo.id).also { c += f.foglie } }.let { (it.first() + it.last()) / 2f }
            out += Posto(nodo.id, cx / n, riga, padre); return cx
        }
        metti(r.radice, 0, 0, null); return out.sortedWith(compareBy({ it.riga }, { it.x }))
    }
}
