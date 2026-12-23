package it.androcalcio.engine

import it.androcalcio.engine.Imprevisti.ef
import it.androcalcio.engine.Imprevisti.fa
import it.androcalcio.engine.Imprevisti.im
import it.androcalcio.engine.Imprevisti.op
import java.util.zip.Inflater
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

/**
 * Biagio (23/12), barboncino marrone e mascotte del gioco: guida sarcastica, combinaguai e portafortuna.
 * Tre cose: i suoi imprevisti con scelte (effetti subito e poi, spesso temporanei), i consigli in Home e nella Guida,
 * le comparsate a bordo campo (pallina da tennis, quarto uomo che lo rincorre, pipì sulla bandierina).
 */
object Biagio {
    const val KEY_AMICIZIA = "biagio_amicizia"     // 0..100, base 50
    const val KEY_VISTI = "biagio_visti"
    const val KEY_ULTIMO = "biagio_ultimo"
    const val AMICIZIA_BASE = 50
    /** Probabilità al giorno, in per mille: circa uno ogni due settimane, quando non c'è già un altro imprevisto. */
    const val CHANCE_MILLE = 70
    private val C = Imprevisti.Cat.BIAGIO

    /** Un guaio di Biagio e quanto cambia l'amicizia con lui per ogni scelta. */
    class Guaio(val imp: Imprevisti.Imp, vararg val amicizia: Int)

    val GUAI: List<Guaio> by lazy { listOf(
        Guaio(im(201, C, "Biagio ha trovato {A}", "{A} non si presentava da stamattina. Biagio ti tira per la tuta fino al bar dietro lo stadio: eccolo, al terzo cornetto.",
            op("Un cornetto anche a Biagio", "{A} ride, si scusa e corre ad allenarsi. Biagio mastica, soddisfatto.", ef(m = 3, c = 3), fa(10, ef(k = 2), "{A} vuole farsi perdonare: si allena il doppio.")),
            op("Multa a {A}", "Regole chiare. Biagio ti guarda come si guarda un vigile.", ef(s = 4, m = -2, f = 2), fa(10, ef(m = 2), "{A} ha capito. Il malumore è passato.")),
            op("Racconto tutto alla stampa", "“Il cane più professionale del giocatore”: titolone.", ef(o = 3, t = 2, c = -4), fa(14, ef(c = 3), "Lo spogliatoio ti ha perdonato. Quasi."))), 6, 0, 2),
        Guaio(im(202, C, "La scarpa fortunata", "Biagio ha sotterrato la scarpa fortunata di {A}. {A} dice che senza non segna. Biagio dice “bau”, ma con l'aria di chi sa.",
            op("Scaviamo tutti insieme", "Trovate la scarpa, due palloni e un telecomando.", ef(c = 4, p = -4), fa(12, ef(m = 2), "La caccia alla scarpa è diventata una leggenda dello spogliatoio.")),
            op("Compro scarpe nuove", "{A} apprezza il gesto, non il colore.", ef(s = -5, m = 1)),
            op("È superstizione, si gioca", "{A} entra in campo guardandosi i piedi.", ef(m = -3), fa(9, ef(m = 3, r = 1), "{A} si è sbloccato: era davvero solo superstizione."))), 4, 1, -2),
        Guaio(im(203, C, "Intervista rovinata", "Diretta TV. Dietro di te Biagio si rotola, poi fa ciao con la zampa. Nessuno ascolta più una parola sulla tattica.",
            op("Rispondo in coppia con lui", "Il video fa il giro del mondo.", ef(o = 4, r = 2, t = 2), fa(14, ef(o = -2), "La moda è passata. Ora va forte un pappagallo.")),
            op("Lo faccio portare via", "Biagio esce a testa alta. Tu un po' meno.", ef(f = 1, o = -1)),
            op("Faccio finta di niente", "Il cronista piange dal ridere. Tu parli di diagonali.", ef(r = -1, t = 2))), 6, -5, 1),
        Guaio(im(204, C, "Lo sponsor lo vuole", "Un marchio di crocchette offre un contratto. A Biagio, non a te.",
            op("Firmiamo", "Biagio firma con la zampa. Molto più veloce di certi procuratori.", ef(s = 35, o = 2), fa(21, ef(c = -2), "Biagio arriva in ritardo agli allenamenti: “impegni di marketing”."), fa(45, ef(s = 15), "Seconda rata delle crocchette incassata.")),
            op("Chiedo il doppio", "Lo sponsor ci pensa. Biagio sbadiglia: maestro di trattativa.", ef(s = 10), fa(12, ef(s = 45, o = 1), "Hanno accettato! Biagio pretende una commissione in biscotti.")),
            op("Biagio non è in vendita", "I tifosi applaudono, il cassiere no.", ef(t = 4, s = -1, c = 2))), 1, 0, 7),
        Guaio(im(205, C, "Pipì sul contratto", "Il presidente ha lasciato un contratto sulla sedia bassa. Biagio ha dato il suo parere legale.",
            op("Era un cattivo affare", "Il presidente rilegge: c'era una clausola assurda. Biagio è un genio.", ef(f = 3, s = 8), fa(15, ef(f = -1), "Il presidente ha scoperto che quella clausola l'aveva scritta lui.")),
            op("Pago la ristampa", "Carta nuova, sedia più alta.", ef(s = -3, f = 1)),
            op("Do la colpa a {A}", "{A} non la prende bene. Biagio fischietta, per quanto può.", ef(c = -4, m = -1), fa(10, ef(c = 3), "{A} ha riso, alla fine. Ti ha messo un pannolone nell'armadietto."))), 5, 0, 2),
        Guaio(im(206, C, "Il quarto uomo si arrende", "Il quarto uomo ha rincorso Biagio per undici minuti. Ora è seduto sul prato e chiede un cambio.",
            op("Gli offro acqua e un abbraccio", "Gli arbitri parlano bene di te. Succede una volta ogni dieci anni.", ef(r = 3, f = 1)),
            op("Faccio ripartire la corsa", "Lo stadio conta i giri ad alta voce.", ef(t = 4, r = -2), fa(12, ef(r = 1), "Il quarto uomo ti ha scritto: “Ho perso tre chili, grazie”.")),
            op("Ingaggio Biagio come ala", "Il regolamento non lo vieta. Il buon senso sì.", ef(m = 4, f = -1, o = 1))), 1, 6, 5),
        Guaio(im(207, C, "Spogliatoio allagato", "Biagio ha aperto il rubinetto con il muso. Nello spogliatoio ci sono dieci centimetri d'acqua e {B} con la maschera da sub.",
            op("Gara di tuffi", "Morale alle stelle, caviglie un po' meno.", ef(m = 5, c = 4, i = 2, s = -6)),
            op("Tutti ad asciugare", "Capitano e riserve, stesso straccio. Fa gruppo.", ef(c = 3, k = -2)),
            op("Chiamo l'idraulico", "L'idraulico è tifoso dell'altra squadra. Si vede dal conto.", ef(s = -14))), 5, 2, 0),
        Guaio(im(208, C, "Il fiuto dello scout", "Biagio si siede davanti a un ragazzino che palleggia al parco e non si muove più. Coda a mille.",
            op("Lo invito a un provino", "Il ragazzo ha i piedi buoni. E una bistecca in tasca.", ef(s = -3, t = 2), fa(20, ef(r = 3, o = 2), "Ora il ragazzo gioca nel vivaio e tutti lodano il tuo occhio. Biagio tossisce.")),
            op("Era per la bistecca", "Probabile. Ma il dubbio resta.", ef()),
            op("Assumo Biagio come osservatore", "Primo rapporto: “bau”. Più chiaro di tanti altri.", ef(s = -6, m = 2, o = 2))), 5, -3, 7),
        Guaio(im(209, C, "Selfie con i tifosi", "Fuori dallo stadio c'è una fila di trecento persone. Non per te. Per Biagio.",
            op("Foto gratis per tutti", "Trecento foto, trecento leccate.", ef(t = 5, o = 2), fa(10, ef(k = 1), "Biagio ha dormito due giorni. La squadra ha copiato: riposata.")),
            op("Un euro a foto, in beneficenza", "Raccolta bella e buona stampa.", ef(t = 3, r = 3)),
            op("Cinque euro a foto, per la cassa", "Incassi bene. Uno striscione dice: “Biagio sì, tu no”.", ef(s = 12, t = -4), fa(14, ef(t = 2), "I tifosi hanno dimenticato i cinque euro. Quasi tutti."))), 3, 5, -3),
        Guaio(im(210, C, "La lavagna mangiata", "Biagio ha mangiato metà della lavagna tattica. Quella con la difesa.",
            op("Allora si attacca", "La squadra si diverte come a scuola nell'ora buca.", ef(m = 4, c = 1), fa(7, ef(m = -2), "Passata l'euforia, qualcuno ha chiesto chi marca.")),
            op("La ridisegno con calma", "Biagio osserva. Corregge una freccia col naso: aveva ragione lui.", ef(r = 2, k = -1)),
            op("Tattica a voce", "Metà squadra ha capito. L'altra metà ha fame.", ef(c = -2, m = 1))), 5, 3, 0),
        Guaio(im(211, C, "Il derby dei cani", "La mascotte della squadra rivale, un bulldog, sfida Biagio in una corsa. Diretta sui social.",
            op("Accettiamo la sfida", "Biagio vince, poi torna indietro a prendere in giro l'altro.", ef(o = 4, t = 4), fa(14, ef(o = -2, t = -1), "Il bulldog chiede la rivincita. I social sono già altrove.")),
            op("Corsa truccata con un wurstel", "Vittoria schiacciante. Qualcuno ha filmato il wurstel.", ef(t = 3, r = -3), fa(16, ef(r = 2), "Lo scandalo del wurstel è archiviato: prove mangiate.")),
            op("Siamo gente seria", "Biagio ti fissa: “Noi?”.", ef(f = 2, t = -2))), 6, 3, -5),
        Guaio(im(212, C, "Panchina occupata", "Biagio dorme al centro della panchina. Le riserve stanno in piedi pur di non svegliarlo.",
            op("Lo lascio dormire", "Le riserve si scaldano per un'ora: mai state così pronte.", ef(k = 2, c = 2)),
            op("Lo sveglio con un biscotto", "Si sposta di dieci centimetri. Il biscotto è sparito.", ef(c = 1)),
            op("Compro una panchina per lui", "Imbottita, riscaldata, col suo nome. {A} è geloso.", ef(s = -10, t = 3, m = -1), fa(12, ef(m = 2), "Biagio divide la panchina nuova con {A}. Pace fatta."))), 4, 2, 8),
        Guaio(im(213, C, "Il pallone d'oro… di Biagio", "Biagio ha rubato il pallone della partita e l'ha portato a un bambino in curva.",
            op("Gli regaliamo anche la maglia", "Il bambino non dorme da tre giorni. Il padre si è abbonato.", ef(s = -2, t = 5, o = 2)),
            op("Rivoglio il pallone", "Millecinquecento persone ti fischiano. Il bambino no: piange.", ef(t = -5, f = 1), fa(14, ef(t = 3), "Hai mandato un biglietto di scuse. Firmato Biagio.")),
            op("Lo nomino ambasciatore", "Il bambino, non il cane. Il cane si offende.", ef(o = 3, t = 2))), 6, -5, -1),
        Guaio(im(214, C, "Buche a centrocampo", "Undici buche. In linea. “È un 4-4-2 con due riserve”, sostiene il vice.",
            op("Le copriamo subito", "Il giardiniere copre, impreca, copre.", ef(p = -3, s = -4)),
            op("Gli preparo un angolo per scavare", "Biagio ha il suo cantiere. Il prato ringrazia.", ef(s = -7, p = 1), fa(15, ef(p = 5), "Con Biagio al suo cantiere, il campo è un biliardo.")),
            op("Allenamento con le buche", "Riflessi migliorati, caviglie in sciopero.", ef(p = -7, k = 2, i = 3))), 0, 7, 3),
        Guaio(im(215, C, "Il talismano", "Da quando Biagio ha leccato la fronte a {A}, {A} non sbaglia un passaggio. Ora tutti vogliono la leccata.",
            op("Fila ordinata, uno alla volta", "Rito nuovo prima di ogni partita.", ef(m = 5, c = 2), fa(12, ef(m = -3), "Biagio è in ferie. Senza leccata, qualcuno si sente nudo.")),
            op("Solo per i titolari", "Le riserve offrono biscotti sottobanco.", ef(m = 2, c = -3), fa(12, ef(c = 2), "Biagio ha leccato anche le riserve. Di nascosto.")),
            op("Basta superstizioni", "{A} sbaglia il primo passaggio e ti guarda malissimo.", ef(m = -2, r = 1))), 4, 1, -4),
        Guaio(im(216, C, "Il procuratore di Biagio", "Un signore in giacca lucida dice di rappresentare Biagio. Chiede un aumento e la villa con giardino.",
            op("Aumento: più biscotti", "Affare fatto. Il procuratore vuole il dieci per cento dei biscotti.", ef(s = -2, c = 2)),
            op("Lascio fare a Biagio", "Biagio gli morde la valigetta. Trattativa chiusa.", ef(r = 2, t = 3, o = 1)),
            op("Minaccio la tribuna", "Biagio in tribuna ruba tre panini e il cuore del presidente.", ef(f = 2, t = 1, s = -1))), 4, 5, -3),
        Guaio(im(217, C, "Notte prima della partita", "Ore 3 del mattino. Biagio ulula alla luna sotto le camere dell'albergo. {B} ulula con lui.",
            op("Serenata per tutti", "Ululate in ventidue. L'albergo vi mette alla porta, ma uniti.", ef(c = 6, k = -4), fa(8, ef(k = 3), "Sonno recuperato. L'unione è rimasta.")),
            op("Lo faccio dormire da me", "Russa. Tu non dormi. La squadra sì.", ef(k = 2, r = -1)),
            op("Tappi per le orecchie", "Dormono così bene che perdono la colazione.", ef(s = -1, k = 1, m = -1))), 6, 5, -1),
        Guaio(im(218, C, "La statua", "Un artista locale propone una statua davanti allo stadio. Di Biagio. Alta quattro metri.",
            op("Si fa", "Inaugurazione con banda. Biagio marca subito il territorio.", ef(s = -28, t = 5, o = 3), fa(30, ef(o = 3, s = 10), "La statua è diventata tappa turistica. Vendono calamite.")),
            op("Una piccola, da scrivania", "Il presidente ne vuole una. Anche due.", ef(s = -4, f = 2)),
            op("Prima ne voglio una mia", "Silenzio imbarazzato. Biagio esce dalla stanza.", ef(r = -2, t = -2), fa(20, ef(r = 1, t = 1), "Qualcuno ha fatto una tua statua. Di neve. È già sciolta."))), 7, 3, -6),
        Guaio(im(219, C, "Biagio e il VAR", "Biagio è entrato nella sala VAR e si è seduto sul pulsante rosso. Per quattro minuti ha arbitrato lui.",
            op("Nessuno se n'è accorto", "Appunto. E questo dice molto.", ef(t = 3, r = 1), fa(14, ef(o = 2), "Un sondaggio: il 71% rivuole Biagio al VAR.")),
            op("Chiedo scusa alla lega", "Lettera formale, impronta di zampa in calce.", ef(f = 2, r = 1)),
            op("Chiedo che resti", "La lega ci pensa più del dovuto.", ef(o = 2, f = -2, m = 2))), 3, 0, 6),
        Guaio(im(220, C, "Colloquio motivazionale", "{A} è giù di corda. Prima che tu parli, Biagio gli appoggia il muso sul ginocchio.",
            op("Lascio fare a lui", "Dieci minuti in silenzio. {A} si alza e sorride.", ef(m = 4, c = 3)),
            op("Aggiungo due parole", "Parli venti minuti. Era meglio il muso.", ef(m = 1, r = 1)),
            op("Allenamento extra a {A}", "Biagio ti guarda e scuote la testa.", ef(k = 1, m = -3), fa(9, ef(m = 2), "{A} ha ritrovato il sorriso. Merito di chi ha quattro zampe."))), 6, 2, -5)) }

    fun trova(id: Int): Imprevisti.Imp? = if (id < 201) null else GUAI.firstOrNull { it.imp.id == id }?.imp

    fun arriva(giorni: Int, rng: Random): Boolean = rng.nextDouble() >= Math.pow(1.0 - CHANCE_MILLE / 1000.0, giorni.coerceIn(1, 7).toDouble())

    fun scegli(visti: List<Int>, rng: Random): Imprevisti.Imp = (GUAI.filter { it.imp.id !in visti }.ifEmpty { GUAI }).random(rng).imp
    fun aggiungiVisto(visti: List<Int>, id: Int): List<Int> = (if (visti.size >= GUAI.size - 1) emptyList() else visti) + id

    fun nuovaAmicizia(ora: Int, id: Int, opzione: Int): Int =
        (ora + (GUAI.firstOrNull { it.imp.id == id }?.amicizia?.getOrNull(opzione) ?: 0)).coerceIn(0, 100)

    /** Biagio aiuta chi gli vuole bene: da 65 in su le conseguenze brutte si dimezzano, sotto 30 aumentano della metà. */
    fun conAmicizia(e: Imprevisti.Ef, amicizia: Int): Imprevisti.Ef {
        fun q(x: Int) = if (x >= 0) x else when { amicizia >= 65 -> -((-x + 1) / 2); amicizia < 30 -> -((-x * 3 + 1) / 2); else -> x }
        return e.copy(s = q(e.s), m = q(e.m), c = q(e.c), f = q(e.f), t = q(e.t), k = q(e.k), p = q(e.p), r = q(e.r), o = q(e.o),
            i = if (amicizia >= 65) (e.i + 1) / 2 else e.i)
    }

    fun rapporto(amicizia: Int): String = when {
        amicizia >= 85 -> "Migliori amici"; amicizia >= 65 -> "Ti copre le spalle"; amicizia >= 45 -> "Ti studia"; amicizia >= 30 -> "Offeso"; else -> "Ha adottato il tuo vice" }

    // ---- Guida: i consigli di Biagio ----
    val CONSIGLI = listOf(
        "Vuoi un consiglio? CONTINUA fa passare il giorno. Dormire fa lo stesso, ma tu non hai la mia cuccia.",
        "Condizione bassa vuol dire infortuni. Fai girare la rosa: io giro sempre, soprattutto prima di sdraiarmi.",
        "Guarda la scheda dell'Analista video prima della partita. Io annuso l'avversario, lui usa il computer.",
        "Il fisioterapista costa. Sai cosa costa di più? Il tuo attaccante sul divano per due mesi.",
        "Prima di vendere un leader, guarda lo spogliatoio. L'ultima volta hanno pianto tutti. Tranne me: mangiavo.",
        "Prezzi dei biglietti troppo alti, stadio vuoto. L'eco è bella, ma non paga gli stipendi.",
        "Il vivaio è come una ciotola: se la riempi oggi, mangi domani. Io mangerei anche oggi.",
        "Se il prato è brutto la palla rimbalza male. No, le buche non sono mie. Non hai prove.",
        "Mai trattare con fretta. Io fisso il panino e aspetto. Alla fine cedono sempre.",
        "Tre no di fila e il giocatore si offende. Permaloso. Io al terzo no mi prendo il panino.",
        "Il mister in seconda parla tanto, ma ogni tanto ci prende. Leggilo prima di scegliere l'undici.",
        "Occhio alla fiducia della dirigenza: se scende troppo, cambiano allenatore. Il cane resta.",
        "Un giocatore fuori ruolo è come me in piscina: si può fare, ma non è uno spettacolo.",
        "Gli sponsor pagano meglio se sei popolare. Portami alle interviste, poi mi ringrazi.",
        "Salva la carriera in uno slot prima delle follie. Io le follie le faccio senza salvare, ma sono un professionista.",
        "La posta va letta. Io la mordo, tu almeno leggila.",
        "I giovani crescono anche senza mentore, ma con un mentore corrono di più. Io ho insegnato a tre a rubare le scarpe.",
        "Cantieri aperti nello stadio? Ottimo investimento. E pieno di posti dove nascondere le ossa.",
        "Se perdi due partite, respira. Se ne perdi cinque, respira lontano dal presidente.",
        "Hai già guardato gli obiettivi? Ognuno dà un bonus. Il mio obiettivo è la tua merenda.",
        "Il derby vale doppio per i tifosi. Se lo perdi, passa dall'uscita sul retro. La conosco, ti guido.",
        "Tattica nuova ogni settimana? Così non la impara nessuno. Io so tre comandi, e benissimo: siediti, cibo, cibo.",
        "Le amichevoli non sono obbligatorie. Le carezze sì.",
        "Un consiglio serio, uno solo: guarda i contratti in scadenza. Poi non dire che il cane non ti aveva avvisato.")

    /** Consiglio del giorno: cambia ogni giorno di calendario, poi ricomincia in un altro ordine. */
    fun consiglio(giorno: Long): String { val n = CONSIGLI.size; val g = Math.floorMod(giorno, n.toLong() * 5).toInt(); return CONSIGLI[(g * 7 + g / n) % n] }

    /** Se c'è qualcosa di urgente Biagio lo dice al posto del consiglio (il primo che vale). */
    fun urgente(fiducia: Int, clima: Int, tifosi: Int, stanchi: Int, infortunati: Int, cassa: Long): String? = when {
        cassa < 0 -> "La cassa è sotto zero. Ho controllato anche nella mia buca segreta: solo ossa."
        fiducia < 25 -> "Il presidente ha chiesto il numero di altri allenatori. Io ho fatto finta di dormire. Vinci la prossima."
        infortunati >= 5 -> "Hai $infortunati giocatori fermi. L'infermeria ha finito i lettini: guarda i carichi di allenamento."
        stanchi >= 6 -> "Ne ho contati $stanchi con la lingua fuori. E io me ne intendo. Falli riposare."
        clima < 30 -> "Nello spogliatoio c'è un'aria che non piace nemmeno a me. Parla col capitano."
        tifosi < 25 -> "I tifosi fischiano. Di solito fischiano per chiamare me: stavolta no."
        else -> null
    }

    // ---- Comparsate a bordo campo ----
    enum class Scena(val durata: Float) { PALLINA(11f), PIPI(10.5f), CURIOSO(9f),
        /** Le dieci scenette col guinzaglio arancione: copioni in [BiagioScenette]. */
        GUINZAGLIO_IN_MANO(11f), GUINZAGLIO_AL_COLLO(10.5f), ADESSO_SCAPPI_TU(11f), TIRO_ALLA_FUNE(10f), PACCO_REGALO(10f),
        LADRO_DI_CAPPELLI(11f), IL_PANINO(10f), FINTO_BRAVO(11.5f), TENAGLIA(9.5f), LA_SCARPA(11f),
        /** Venti con la pallina da tennis, il suo unico punto debole. */
        RIPORTARLA_MAI(10f), FINTO_LANCIO(10f), DUE_PALLINE(10.5f), GUARDIA_AL_TESORO(10f), DICHIARAZIONE(11f), NASCONDIGLIO_PERFETTO(11f), IL_BARATTO(10.5f), L_ESCA(11f), VIENI_DA_PAPA(10f), IPNOSI(10f), RACCATTAPALLE_DELL_ANNO(10f), TI_VEDO_MISTER(11f), FURTO_CON_DESTREZZA(10f), LE_DUE_VOCI(11f), IL_LIMONE(10f), TU_SEI_LIBERO(10f), RIGORE_DI_NASO(10f), SERVIZIO_FOTOGRAFICO(10.5f), LA_SCORTA(11f), NON_CI_PROVARE(11f) }

    /** Un attimo della scena, in metri lungo la linea laterale ([x]) e verso fuori ([y]); [verso] +1/-1 lungo x, 0 = guarda il campo. */
    data class Attimo(val x: Float, val y: Float, val mossa: String, val k: Float, val verso: Int, val pallina: Triple<Float, Float, Float>? = null, val quarto: Quarto? = null)
    data class Quarto(val x: Float, val y: Float, val gesto: Animazioni.Gesto? = null, val t: Float = 0f)

    private fun p(x: Float) = x - kotlin.math.floor(x)
    private const val PASSO_GALOPPO = 2.5f     // battute al secondo
    private const val V = 7.6f

    /** Cosa si vede al secondo [t]; null = scena finita. Le [x] partono da 0 e sono da moltiplicare per la direzione di marcia. */
    fun attimo(s: Scena, t: Float): Attimo? {
        if (t < 0f || t >= s.durata) return null
        fun gal(x: Float, y: Float, verso: Int, pal: Triple<Float, Float, Float>?, q: Quarto?) = Attimo(x, y, "galoppa", p(t * PASSO_GALOPPO), verso, pal, q)
        fun rimbalza(x: Float, u: Float) = Triple(x, 0f, 0.05f + 0.45f * abs(sin(u * 5.2f)))
        BiagioScenette.attimo(s, t)?.let { return Attimo(it.x, it.y, it.mossa, it.k, it.verso) }
        return when (s) {
            // la pallina scappa, Biagio dietro, il quarto uomo dietro a lui; finta, tuffo a vuoto, e via dall'altra parte
            Scena.PALLINA -> when {
                t < 4.2f -> gal(V * t, 0f, 1, rimbalza(V * t + 1.7f - 0.25f * t, t), Quarto(V * t * 0.86f - 5.5f, 0.2f))
                t < 5.8f -> { val u = t - 4.2f; val x = V * 4.2f
                    Attimo(x, 0f, "gioca", p(u * 1.6f), -1, null, Quarto(x * 0.86f - 5.5f + min(6.2f * u, 7.6f), 0.2f, if (u > 0.7f) Animazioni.Gesto.SCIVOLATA else null, ((u - 0.7f) / 0.9f).coerceIn(0f, 1f))) }
                else -> { val u = t - 5.8f; val x = V * 4.2f
                    gal(x - V * u, 0.9f * min(1f, u * 1.6f) * (if (u < 1.6f) 1f else max0(1f - (u - 1.6f))), -1, null,
                        if (u < 0.9f) Quarto(x * 0.86f + 2.1f, 0.2f, Animazioni.Gesto.SCIVOLATA, 1f) else Quarto(x * 0.86f + 2.1f - (V * 0.8f) * (u - 0.9f), 0.2f)) }
            }
            // arriva alla bandierina, fa quello che deve, il quarto uomo protesta, lui scappa contento
            Scena.PIPI -> when {
                t < 2.6f -> Attimo(-3.0f * (2.6f - t), 0.55f, "trotta", p(t * 2f), 1)
                t < 3.6f -> Attimo(0f, 0.55f, "annusa", p((t - 2.6f)), 1)
                t < 7.4f -> Attimo(0f, 0.55f, "pipi", p((t - 3.6f) * 0.5f), 1, null, if (t < 5.2f) null else Quarto(-9f + min((t - 5.2f) * 5.5f, 7.2f), 0.5f, if (t > 6.6f) Animazioni.Gesto.PROTESTA else null, p((t - 6.6f) * 0.8f)))
                else -> gal(-V * (t - 7.4f), 0.55f + 1.3f * min(1f, (t - 7.4f) * 2f), -1, null, Quarto(-1.8f - max0(t - 8.1f) * V * 0.8f, 0.5f))
            }
            // si siede a guardare la partita, annusa, si gratta la noia e se ne va
            Scena.CURIOSO -> when {
                t < 2f -> Attimo(3f * t, 0f, "trotta", p(t * 2f), 1)
                t < 5.4f -> Attimo(6f, 0f, "seduto", p((t - 2f) * 0.4f), 0)
                t < 6.8f -> Attimo(6f, 0f, "gioca", p((t - 5.4f)), 0)
                else -> gal(6f + V * (t - 6.8f), 0f, 1, null, null)
            }
            else -> null
        }
    }
    private fun min(a: Float, b: Float) = if (a < b) a else b
    private fun max0(a: Float) = if (a > 0f) a else 0f

    /** Quale scena: vicino al fondo campo spesso va alla bandierina, altrimenti a sorte fra quelle non ancora viste ([viste]). */
    fun scena(bx: Float, rng: Random, viste: Set<Scena> = emptySet()): Scena {
        if ((bx < 0.16f || bx > 0.84f) && Scena.PIPI !in viste && rng.nextInt(3) > 0) return Scena.PIPI
        val altre = Scena.values().filter { it != Scena.PIPI }
        return altre.filter { it !in viste }.ifEmpty { altre }.random(rng)
    }

    // ---- Figure retroHD (assets/biagio.bin, da strumenti/partita_3d/biagio_figure.py) ----
    class Figure(private val dati: ByteArray) {
        class Voce(val nome: String, val elev: Int, val ppm: Int, val n: Int, val dir: Int, val inizi: IntArray)
        class Figura(val w: Int, val h: Int, val ax: Int, val ay: Int, val colori: IntArray)
        private val voci = ArrayList<Voce>()
        private val tav: IntArray
        private val base: Int
        init {
            require(dati.size > 8 && String(dati, 0, 4, Charsets.US_ASCII) == "BIA1") { "biagio.bin non valido" }
            var i = 4
            fun b() = dati[i++].toInt() and 255
            fun i32() = b() or (b() shl 8) or (b() shl 16) or (b() shl 24)
            val quante = b() or (b() shl 8); val nc = b()
            tav = IntArray(nc + 2); tav[1] = 0xFF100C20.toInt()
            for (c in 0 until nc) tav[c + 2] = (255 shl 24) or (b() shl 16) or (b() shl 8) or b()
            repeat(quante) { val l = b(); val nome = String(dati, i, l, Charsets.US_ASCII); i += l; val e = b(); val ppm = b(); val n = b(); val d = b(); voci += Voce(nome, e, ppm, n, d, IntArray(n * d + 1) { i32() }) }
            base = i
        }
        fun voce(nome: String, elev: Float): Voce? = voci.filter { it.nome == nome }.minByOrNull { abs(it.elev - elev) }

        /** [yaw] in radianti: 0 = viene verso chi guarda, 90° = verso destra. */
        fun apri(v: Voce, k: Float, yaw: Float): Figura {
            val f = (k * v.n).toInt().coerceIn(0, v.n - 1); val d = Math.floorMod(Math.round(yaw / (2 * PI.toFloat()) * v.dir), v.dir)
            val q = f * v.dir + d; val inf = Inflater(true)
            try {
                inf.setInput(dati, base + v.inizi[q], v.inizi[q + 1] - v.inizi[q])
                val t = ByteArray(6); leggi(inf, t)
                val w = t[0].toInt() and 255; val h = t[1].toInt() and 255
                fun s(j: Int) = ((t[j].toInt() and 255) or (t[j + 1].toInt() shl 8)).toShort().toInt()
                val p = ByteArray(w * h); leggi(inf, p)
                return Figura(w, h, s(2), s(4), IntArray(w * h) { tav[p[it].toInt()] })
            } finally { inf.end() }
        }
        private fun leggi(inf: Inflater, a: ByteArray) { var i = 0; while (i < a.size) { val r = inf.inflate(a, i, a.size - i); check(r > 0) { "figura interrotta" }; i += r } }
    }
}
