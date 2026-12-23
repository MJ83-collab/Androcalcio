package it.androcalcio.ui

/** Traduzioni dei lavori 72-76 (pareri del vice, urla e parole in partita, scheda nazionale, lavagna). Marco 09/12. */
internal val EN_VICE: Map<String, String> = mapOf(
    // Affari a mercato chiuso
    "{} ha già firmato: arriva il primo giorno di mercato aperto." to "{} has already signed: he arrives on the first day of the transfer window.",
    "{} firma: arriva il primo giorno di mercato aperto. Pagherai in quel momento." to "{} signs: he arrives on the first day of the transfer window. You will pay then.",
    "Affare saltato per {}: non è più disponibile." to "Deal off for {}: he is no longer available.",
    "Affare saltato per {}: mercato bloccato dal fair play finanziario." to "Deal off for {}: transfers are blocked by financial fair play.",
    "Affare saltato per {}: la rosa è piena." to "Deal off for {}: your squad is full.",
    "Affare saltato per {}: soldi insufficienti." to "Deal off for {}: not enough money.",
    "Mercato aperto: {} è arrivato." to "Transfer window open: {} has arrived.",
    // Titoli e pulsanti
    "Fai un'offerta" to "Make an offer",
    "Formazione e tattica" to "Lineup and tactics",
    "Mercato e contratti" to "Market and contracts",
    "In partita" to "In the match",
    "🧠 Il vice" to "🧠 The assistant",
    "🧠 Chiedi al vice" to "🧠 Ask the assistant",
    "Applica l'undici consigliato" to "Apply the recommended eleven",
    "Applica la tattica" to "Apply the tactic",
    // Formazione
    "Non hai un allenatore in seconda: assumilo dallo Staff per avere i suoi pareri." to
        "You have no assistant coach: hire one in Staff to get his opinions.",
    "Metti {} (overall {}, forma {}) al posto di {} (overall {}, forma {})." to
        "Play {} (overall {}, form {}) instead of {} (overall {}, form {}).",
    "L'undici attuale è anche il mio: confermo la formazione." to "The current eleven is also mine: I confirm the lineup.",
    "Hai {} titolari scelti: lascio decidere a me l'undici, applica la formazione consigliata." to
        "You have {} starters picked: leave the eleven to me, apply the recommended lineup.",
    "Mettigli sopra il difensore più veloce." to "Put your fastest defender on him.",
    // Rosa
    "Da far riposare: {}. Sotto 60 rendono meno e si infortunano di più." to
        "To rest: {}. Below 60 they perform worse and get injured more.",
    "Morale basso: {}. Falli giocare o parla con lo psicologo, altrimenti rendono sotto le attese." to
        "Low morale: {}. Play them or talk to the psychologist, otherwise they underperform.",
    "Infermeria: {}. Non forzare i rientri." to "Infirmary: {}. Do not rush the returns.",
    "Reparto scoperto: hai solo {} {} disponibili su un minimo di {}. Cercane uno sul mercato o promuovi un giovane." to
        "Short-staffed unit: you only have {} {} available out of a minimum of {}. Find one on the market or promote a youngster.",
    "Contratto in scadenza e {} anni: {} (overall {}). Ancora utile: rinnovo breve (1 anno)." to
        "Contract expiring and {} years old: {} (overall {}). Still useful: short renewal (1 year).",
    "Contratto in scadenza e {} anni: {} (overall {}). Meglio lasciarlo andare e investire sui giovani." to
        "Contract expiring and {} years old: {} (overall {}). Better to let him go and invest in youngsters.",
    "Da far crescere: {} ({} anni, overall {}): ha margine. Dagli minuti e un allenatore del fondamentale." to
        "To develop: {} ({} years old, overall {}): has room to grow. Give him minutes and a fundamentals coach.",
    "La rosa sta bene: nessun problema di forma, morale o organico." to "The squad is fine: no issues with form, morale or numbers.",
    // Allenamento
    "Forma media {}: abbassa l'intensità (ora {}) o fai riposare, altrimenti salgono gli infortuni." to
        "Average form {}: lower the intensity (now {}) or rest them, otherwise injuries go up.",
    "Forma media {}: la squadra sta bene, puoi alzare l'intensità e far crescere di più i giocatori." to
        "Average form {}: the team is doing well, you can raise the intensity and make the players grow more.",
    "Forma media {} con intensità {}: va bene così." to "Average form {} with intensity {}: all good.",
    "Assegna un allenatore del fondamentale a {}: hanno margine e crescono il 50% in più." to
        "Assign a fundamentals coach to {}: they have room to grow and develop 50% more.",
    "Il reparto più debole sono i {} (media titolari {}): metti lì gli allenatori dei fondamentali e il focus tecnica." to
        "The weakest unit is the {} (starters' average {}): put the fundamentals coaches there and the technique focus.",
    "Veterani da gestire: {}. Usa il carico leggero dai fisioterapisti." to
        "Veterans to manage: {}. Use the light workload with the physios.",
    "{} giocatori sotto forma {}: una giornata di riposo prima della partita vale più di un allenamento." to
        "{} players below form {}: a rest day before the match is worth more than a training session.",
    // Mercato
    "Ti manca un {}: ne hai {} su {}. Cerca prima lì." to "You are missing a {}: you have {} out of {}. Look there first.",
    "Punto debole: i {} (media {}). Un titolare da overall {} o più li alza." to
        "Weak spot: the {} (average {}). A starter with overall {} or more raises them.",
    "Contratto in scadenza: {}. Rinnovali prima che vadano via a zero." to "Contract expiring: {}. Renew them before they leave for free.",
    "Venderei ora: {}. A questa età il valore scende ogni anno." to "I would sell now: {}. At this age the value drops every year.",
    "Rosa quasi piena ({}/{}): fai spazio vendendo {}." to "Squad almost full ({}/{}): make room by selling {}.",
    "Budget disponibile: {}M. Non spenderlo tutto: tieni una riserva per gli stipendi." to
        "Available budget: {}M. Do not spend it all: keep a reserve for wages.",
    "Budget finito: puoi comprare solo vendendo prima." to "Budget used up: you can only buy by selling first.",
    // In partita
    "Siamo avanti ({}-{}) al {}': niente da cambiare, continua così." to "We are ahead ({}-{}) at {}': nothing to change, keep it up.",
    "Siamo sotto ({}-{}) al {}': per ora non vedo errori evidenti, tieni il ritmo e valuta i cambi." to
        "We are behind ({}-{}) at {}': no obvious mistakes for now, keep the pace and consider substitutions.",
    "Parità ({}-{}) al {}': la partita è equilibrata, nessun cambio urgente." to
        "Level ({}-{}) at {}': the match is balanced, no urgent changes.",
    // Urla dalla panchina
    "📣 Urla dalla panchina" to "📣 Shout from the bench",
    "Ora vale: {}" to "Now active: {}",
    "Potrai urlare di nuovo tra {} minuti." to "You can shout again in {} minutes.",
    "L'effetto dura {} minuti. Poi devi aspettare {} minuti." to "The effect lasts {} minutes. Then you must wait {} minutes.",
    "Attaccate!" to "Attack!",
    "Tutti avanti, attaccate!" to "Everybody forward, attack!",
    "Più occasioni per noi, ma ne concediamo qualcuna in più." to "More chances for us, but we concede a few more.",
    "Tutti dietro!" to "Everybody back!",
    "Stringete, tutti dietro!" to "Tighten up, everybody back!",
    "Concediamo meno, ma attacchiamo meno." to "We concede less, but we attack less.",
    "Teniamo palla" to "Keep the ball",
    "Calma, fate girare la palla!" to "Calm down, move the ball around!",
    "Più possesso e meno fatica, un po' meno pericolosi." to "More possession and less fatigue, a bit less dangerous.",
    "Pressate!" to "Press!",
    "Pressate, aggrediteli!" to "Press them, go at them!",
    "Più palloni recuperati, ma si stancano di più." to "More balls won back, but they get more tired.",
    "Concentrazione!" to "Concentration!",
    "Concentrati, non regaliamo niente!" to "Stay focused, we give nothing away!",
    "Meno occasioni concesse, il resto uguale." to "Fewer chances conceded, the rest unchanged.",
    // Parole ai singoli
    "🗣️ Parla a un giocatore" to "🗣️ Talk to a player",
    "🗣️ Parla con {}" to "🗣️ Talk to {}",
    "voto {} · morale {}" to "rating {} · morale {}",
    "Non è più in campo." to "He is no longer on the pitch.",
    "‹ Indietro" to "‹ Back",
    "👏 Complimenti" to "👏 Well done",
    "😠 Svegliati!" to "😠 Wake up!",
    "🤚 Calmati" to "🤚 Calm down",
    "🎯 Tira di più" to "🎯 Shoot more",
    "🔁 Passala di più" to "🔁 Pass more",
    "Funziona se sta giocando bene (voto 6,5 o più)." to "Works if he is playing well (rating 6.5 or more).",
    "Se gioca male e ha il morale alto si accende; con il morale basso si abbatte." to
        "If he plays badly and has high morale he fires up; with low morale he gets down.",
    "Se è ammonito o aggressivo rischia meno cartellini." to "If he is booked or aggressive he risks fewer cards.",
    "Cercherà la porta più spesso." to "He will look for goal more often.",
    "Tirerà meno e cercherà i compagni." to "He will shoot less and look for teammates.",
    "{} apprezza i complimenti: gioca ancora più sicuro." to "{} appreciates the praise: he plays even more confidently.",
    "{} non capisce i complimenti: sa di giocare male." to "{} does not get the praise: he knows he is playing badly.",
    "{} si offende: stava giocando bene." to "{} is offended: he was playing well.",
    "{} reagisce e si accende." to "{} reacts and fires up.",
    "{} si abbatte ancora di più." to "{} gets even more down.",
    "{} abbassa i toni: rischia meno cartellini." to "{} calms down: he risks fewer cards.",
    "{} era già tranquillo." to "{} was already calm.",
    "{} cercherà di più la porta." to "{} will look for goal more.",
    "{} cercherà di più i compagni." to "{} will look for teammates more.",
    // Scheda nazionale
    "Forza (media dei convocati): {} · giocatori disponibili: {}" to "Strength (average of call-ups): {} · available players: {}",
    "Titoli: {}" to "Titles: {}",
    "nessuno" to "none",
    "svincolato" to "free agent",
    "CONVOCATI ATTUALI ({})" to "CURRENT CALL-UPS ({})",
    "PARTITE DELLA STAGIONE" to "SEASON MATCHES",
    "Nessun convocabile." to "No one can be called up.",
    "Nessuna partita." to "No matches.",
    "Nessuna partita internazionale." to "No international matches.",
    "{} pres. {} gol" to "{} apps {} goals",
    // Lavagna
    "Effetto in partita: {}" to "Effect in the match: {}",
    "Occasioni {} · Gol subiti {} · Possesso {}" to "Chances {} · Goals conceded {} · Possession {}",
    // Legenda dei pallini (Tattica FM)
    "PALLINI SULLE CARTE: quanto sa fare il ruolo" to "DOTS ON THE CARDS: how well he plays the role",
    "Verde: ruolo naturale o ottimo (affinità 80 o più)." to "Green: natural or excellent role (affinity 80 or more).",
    "Giallo: lo sa fare, ma non al meglio (affinità 50-79)." to "Yellow: he can play it, but not at his best (affinity 50-79).",
    "Rosso: fuori ruolo o ruolo sconosciuto (sotto 50): rende meno." to "Red: out of position or unknown role (below 50): he performs worse.",
    "Tocca un giocatore e cambia il ruolo, oppure fagli imparare un ruolo nuovo con l'allenamento." to
        "Tap a player and change the role, or have him learn a new role through training.",
    "Per abbassare la propensione: PREVENZIONE (a pagamento, −{} punti, costa di più a ogni passaggio) o CARICO LEGGERO (gratis, −{} a settimana di gioco, ma il giocatore cresce il {}% in meno). Massimo −{}. Il rischio in partita scende davvero. 🪶 = carico leggero attivo." to
        "To lower the proneness: PREVENTION (paid, −{} points, costs more at every step) or LIGHT WORKLOAD (free, −{} per game week, but the player grows {}% less). Maximum −{}. The risk in matches really goes down. 🪶 = light workload on.",
    // Editor: ricerca giocatori (09/12)
    "Cerca un giocatore (tutto il gioco)" to "Search a player (whole game)",
    "Nome del giocatore" to "Player name",
    "Più potenziale" to "Highest potential",
    "Scrivi almeno due lettere o tocca \"Più potenziale\"." to "Type at least two letters or tap \"Highest potential\".",
    "Ruolo e nome · età · valore → potenziale · club" to "Role and name · age · rating → potential · club",
    // Editor: ingaggi a 1
    "Ingaggi di giocatori e staff a 1" to "Set players' and staff wages to 1",
    "Ingaggi a 1?" to "Set wages to 1?",
    "Gli ingaggi di tutti i giocatori e dello staff di {} diventano 1. I valori di prima non si recuperano: per rimetterli devi modificarli a mano." to
        "The wages of all players and staff of {} become 1. The previous values cannot be recovered: to restore them you must edit them by hand.",
    "Metti a 1" to "Set to 1",
    "Ingaggi a 1: {} giocatori e {} dello staff ({})." to "Wages set to 1: {} players and {} staff members ({}).",
    // Tattica FM: trascinamento libero (09/12)
    "Il ruolo con la palla e, se diverso, quello senza palla. Tocca un giocatore per cambiarli, trascinalo sulla carta di un altro per scambiare le posizioni, o lascialo dove vuoi nel campo: prende il ruolo di quella zona." to
        "The role with the ball and, if different, the one without. Tap a player to change them, drag him onto another player's card to swap positions, or drop him anywhere on the pitch: he takes the role of that zone.",
    "sosta prima della giornata {}" to "break before matchday {}",
    "sosta prima della giornata {} · partita {} di {}" to "break before matchday {} · match {} of {}",
    // Vice intelligente: ruoli e movimenti (pezzo 1)
    "Consiglio del vice applicato." to "Assistant's advice applied.",
    "Scambia {} e {}: {} da {} ({}), {} da {} ({}). La squadra rende il {}% in più in quei due posti." to
        "Swap {} and {}: {} as {} ({}), {} as {} ({}). The team performs {}% better in those two spots.",
    "{} da {} è fuori ruolo (affinità {}%): metti {}, che in quel ruolo rende di più ({})." to
        "{} as {} is out of position (affinity {}%): play {}, who performs better in that role ({}).",
    "{} da {} è fuori ruolo (affinità {}%), ma non hai di meglio. Fagli imparare il ruolo con l'allenamento tattico." to
        "{} as {} is out of position (affinity {}%), but you have nothing better. Have him learn the role with tactical training.",
    "Compiti adatti: {}" to "Suitable duties: {}",
    "Il loro {} (velocità {}) è molto più veloce di {} ({}): tienilo basso da terzino trattenuto, così non lo puntano alle spalle." to
        "Their {} (pace {}) is much faster than {} ({}): keep him deep as a holding full-back, so they cannot get in behind him.",
    "{} (velocità {}) è più veloce del loro {} ({}): spingilo in avanti, la fascia è tua." to
        "{} (pace {}) is faster than their {} ({}): push him forward, the flank is yours.",
    "{} (velocità {}) brucia il loro {} ({}): fallo restare alto ad attaccare la profondità." to
        "{} (pace {}) outruns their {} ({}): keep him high to attack the space in behind.",
    "{} è più veloce di tutti i tuoi centrali (velocità {}, il più rapido dei tuoi {}): {} copra la profondità invece di salire." to
        "{} is faster than all your centre-backs (pace {}, your quickest {}): {} should cover the space instead of stepping up.",
    "{} in area è letale (finalizzazione {}): {} (entrate {}) lo segua a uomo." to
        "{} is lethal in the box (finishing {}): {} (tackling {}) should man-mark him.",
    "Il gioco passa da {} (passaggio {}): {} gli stia addosso (entrate {}, resistenza {})." to
        "Their play goes through {} (passing {}): {} should stay on him (tackling {}, stamina {}).",
    "{} è più veloce dei loro centrali ({} contro {}): fallo giocare sul filo del fuorigioco." to
        "{} is faster than their centre-backs ({} vs {}): have him play on the shoulder of the last defender.",
    "entrate {}" to "tackling {}", "aggressività {}" to "aggression {}", "velocità {}" to "pace {}", "qualità {}" to "quality {}",
    "resistenza {}" to "stamina {}", "passaggio {}" to "passing {}", "dribbling {}" to "dribbling {}", "tiro {}" to "shooting {}",
    "finalizzazione {}" to "finishing {}", "parate {}" to "saves {}",
    "imposta bene (passaggio {})" to "builds play well (passing {})",
    "è veloce ({}) e copre lo spazio alle spalle" to "is quick ({}) and covers the space behind",
    "è aggressivo ({}) e anticipa" to "is aggressive ({}) and steps in early",
    "ha gamba e fiato per spingere (velocità {}, resistenza {})" to "has the legs and lungs to push on (pace {}, stamina {})",
    "non è veloce ma sa passare ({}): meglio dentro" to "is not quick but can pass ({}): better inside",
    "difende meglio di quanto spinga (entrate {})" to "defends better than he attacks (tackling {})",
    "aggressivo e resistente ({}, {})" to "aggressive and tireless ({}, {})",
    "forte nei contrasti ({})" to "strong in the tackle ({})",
    "ha fiato ({}) per creare anche salendo" to "has the stamina ({}) to create while moving up",
    "imposta dal basso (passaggio {})" to "builds from deep (passing {})",
    "corre tanto ({}) e arriva al tiro ({})" to "covers a lot of ground ({}) and gets shots off ({})",
    "è veloce ({}) negli spazi" to "is quick ({}) into space",
    "crea più che tirare (passaggio {})" to "creates more than he shoots (passing {})",
    "tra le linee cerca il tiro ({})" to "looks for the shot between the lines ({})",
    "taglia dentro e segna (finalizzazione {})" to "cuts inside and scores (finishing {})",
    "batte l'uomo in velocità ({}) e crossa" to "beats his man for pace ({}) and crosses",
    "sa giocare per la squadra (passaggio {})" to "plays for the team (passing {})",
    "è veloce ({}): resta alto per il contropiede" to "is quick ({}): stays high for the counter",
    "in area è letale (finalizzazione {})" to "is lethal in the box (finishing {})",
    "◀ Squadre" to "◀ Teams",
    "Scheda club" to "Club sheet",
    "È la tua squadra: {} giocatori." to "This is your team: {} players.",
    "{} giocatori. Tocca un giocatore per fare un'offerta" to "{} players. Tap a player to make an offer",
    "più uomini in difesa contro il loro {}" to "more men in defence against their {}",
    "più peso in attacco contro il loro {}" to "more weight in attack against their {}",
    "più uomini a centrocampo contro il loro {}" to "more men in midfield against their {}",
    "i tuoi giocatori rendono meglio contro il loro {}" to "your players do better against their {}",
    "Stile consigliato: {}. Perché: {}." to "Suggested style: {}. Why: {}.",
    "sono molto più forti (circa {}% in più): chiudi gli spazi e punta su un episodio" to "they are much stronger (about {}% more): close the spaces and bank on one moment",
    "sono più forti: difesa ordinata e ripartenze" to "they are stronger: an orderly defence and counter-attacks",
    "siete più forti: allarga il gioco e sfrutta le fasce" to "you are stronger: widen the play and use the wings",
    "sono più forti, ma la loro difesa è lenta (velocità {}) e i tuoi attaccanti corrono ({})" to "they are stronger, but their defence is slow (pace {}) and your strikers are quick ({})",
    "siete più forti e il tuo centrocampo passa meglio ({} contro {})" to "you are stronger and your midfield passes better ({} against {})",
    "siete più forti e hai più fiato a centrocampo ({} contro {}): pressa alto" to "you are stronger and have more stamina in midfield ({} against {}): press high",
    "forze pari, ma la loro difesa è lenta ({}): ripartenze veloci" to "level on strength, but their defence is slow ({}): quick counter-attacks",
    "forze pari, ma il loro centrocampo passa poco ({}): rubagli palla alta" to "level on strength, but their midfield passes little ({}): win the ball high",
    "Dentro {} ({})." to "On comes {} ({}).",
    "Ci stanno schiacciando: {} occasioni loro contro {} nostre negli ultimi 15 minuti. Meglio coprirsi." to "They are pinning us back: {} chances for them against {} for us in the last 15 minutes. Better to cover up.",
    "Comandiamo noi ({} occasioni contro {}) ma il risultato non si sblocca: alza il ritmo e insisti." to "We are in control ({} chances to {}) but the score will not budge: raise the tempo and keep pushing.",
    "{} ha già segnato due volte: non lasciarlo solo, raddoppia la marcatura." to "{} has already scored twice: do not leave him alone, double up the marking.",
    "Ti serve un {} di ruolo: ne hai {} su {}. Cercalo con il filtro \"Ruolo preciso\" nel Mercato." to "You need a natural {}: you have {} of {}. Look with the \"Exact position\" filter in the Market.",
    "{} ({} anni, overall {}) è titolare ma tra poco cala: prepara l'erede, un giovane {} vicino al suo livello." to "{} ({} years old, overall {}) is a starter but will decline soon: prepare a successor, a young {} close to his level.",
    "Troppi {} ({}, ne bastano {}): vendi {}." to "Too many {} ({}, {} are enough): sell {}.",
    "Non venderli: {} sono promesse. Falli crescere con i fondamentali." to "Do not sell them: {} are prospects. Develop them with the fundamentals.",
    "Calcio totale" to "Total football",
    "Tutti attaccano e tutti difendono: i ruoli si scambiano e la squadra si muove come un blocco unico." to "Everyone attacks and everyone defends: roles swap and the team moves as one block.",
    "Squadra corta e difficile da leggere" to "Compact team that is hard to read",
    "Molti uomini in ogni zona" to "Plenty of men in every zone",
    "Serve gente tecnica e con fiato" to "Needs technical players with stamina",
    "Gioco stretto" to "Narrow play",
    "Si gioca nel mezzo, tra le linee, con passaggi brevi e inserimenti dei trequartisti." to "Play through the middle, between the lines, with short passes and runs from the number tens.",
    "Centro del campo sempre popolato" to "The centre is always crowded",
    "Pochi palloni persi in zone pericolose" to "Few balls lost in dangerous areas",
    "Poco spazio sulle fasce" to "Little space on the wings",
    "Soffre chi si chiude al centro" to "Struggles against teams that sit in the middle",
    "Equilibrio" to "Balance",
    "Nessun rischio inutile: squadra ordinata, pressing normale, si gioca in base all'avversario." to "No needless risks: an orderly team, normal pressing, play according to the opponent.",
    "Semplice da applicare" to "Simple to apply",
    "Pochi squilibri" to "Few imbalances",
    "Poca sorpresa" to "Little surprise",
    "Poco incisivo contro chi si chiude" to "Not very incisive against teams that sit deep",
    "Tutti all'attacco" to "All-out attack",
    "Per rimontare: linea altissima, ritmo furioso e tutti in avanti. Si rischia tutto." to "To come from behind: a very high line, furious tempo and everyone forward. You risk everything.",
    "Molte occasioni create" to "Many chances created",
    "L'avversario si abbassa" to "The opponent drops back",
    "Si lasciano enormi spazi dietro" to "Huge spaces are left behind",
    "Squadra molto stanca" to "A very tired team",
    "Le mie tattiche ({}) · salva e carica" to "My tactics ({}) · save and load",
    "Le mie tattiche" to "My tactics",
    "Salva modulo, stile, istruzioni, ruoli, posizioni libere e titolari di adesso. Se usi un nome già presente, lo sostituisci." to "Saves the current formation, style, instructions, roles, free positions and starters. Using an existing name replaces it.",
    "Nome della tattica" to "Tactic name",
    "Salva la tattica di adesso" to "Save the current tactic",
    "Nessuna tattica salvata." to "No saved tactics.",
    "Conferma: elimina" to "Confirm: delete",
    "Scrivi un nome per la tattica." to "Type a name for the tactic.",
    "Hai già {} tattiche: eliminane una." to "You already have {} tactics: delete one.",
    "Tattica \"{}\" salvata." to "Tactic \"{}\" saved.",
    "Tattica \"{}\" caricata." to "Tactic \"{}\" loaded.",
    "Tattica \"{}\" caricata: {} titolari non disponibili (ceduti o infortunati), completa l'undici." to "Tactic \"{}\" loaded: {} starters unavailable (sold or injured), complete the eleven.",
    // Lavoro 96: abitudini sui rigori (Analista video)
    "Analista: {} calcia spesso {} (attendibile al {}%)." to "Analyst: {} usually shoots {} ({}% reliable).",
    "Analista: il loro portiere {} si tuffa spesso {} (attendibile al {}%)." to "Analyst: their goalkeeper {} usually dives {} ({}% reliable).",
    "Rigori: {} di solito calcia {} (attendibile al {}%)" to "Penalties: {} usually shoots {} ({}% reliable)",
    "Rigori: il portiere {} di solito si tuffa {} (attendibile al {}%)" to "Penalties: goalkeeper {} usually dives {} ({}% reliable)",
    "Rigori (dall'analista): {} calcia spesso {}, il loro portiere {} si tuffa spesso {}. Se decide il computer, i nostri ne tengono conto." to "Penalties (from the analyst): {} usually shoots {}, their goalkeeper {} usually dives {}. If the computer decides, our players take it into account.",
    "Rigori (dall'analista): {} calcia spesso {}. Se decide il computer, i nostri ne tengono conto." to "Penalties (from the analyst): {} usually shoots {}. If the computer decides, our players take it into account.",
    // Lavoro 97: controllo di fine stagione
    "Controllo fine stagione {} ({})." to "End of season check {} ({}).",
    "Nella classifica di fine stagione eri {}, ma nella schermata Classifica eri 1º." to "In the end of season table you were {}, but on the Table screen you were 1st.",
    "L'Albo d'oro indica {} come campione." to "The Roll of Honour shows {} as champion.",
    "Sei rimasto in {}." to "You stayed in {}.",
    "Dati salvati: {} punti in {} partite, {} partite registrate." to "Saved data: {} points in {} matches, {} matches recorded.",
    "Dati salvati: squadra non trovata in classifica, {} partite registrate." to "Saved data: team not found in the table, {} matches recorded.",
    "Manda uno screenshot di questo avviso a Claude." to "Send a screenshot of this notice to Claude.",
)
