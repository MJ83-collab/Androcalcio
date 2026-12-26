package it.androcalcio.engine

import kotlin.random.Random

/**
 * Le battute di Biagio nel menu iniziale e in Home (Marco, 24/12): trecento, in italiano e in inglese.
 * Per aggiungerne una basta una coppia: la traduzione viene letta da qui (ui/Traduzioni).
 */
object BiagioBattute {
    private val PRIME: List<Pair<String, String>> = listOf(
        "Bentornato. Ho tenuto io la panchina calda. Letteralmente." to
            "Welcome back. I kept the bench warm. Literally.",
        "Ho analizzato la rosa. Tre hanno fame, due hanno sonno, uno sono io." to
            "I analysed the squad. Three are hungry, two are sleepy, one is me.",
        "Il modulo perfetto esiste: uno in porta, dieci davanti alla ciotola." to
            "The perfect formation exists: one in goal, ten in front of the bowl.",
        "Il vice dice che siamo in crescita. Io vedo solo la pancia del Mister." to
            "The assistant says we are growing. All I see is the Gaffer's belly.",
        "Ho scavato sotto la sede. Petrolio niente, ma ho trovato la tattica dell'anno scorso." to
            "I dug under the head office. No oil, but I found last season's tactics.",
        "Il segreto del successo? Dormire venti ore e colpire nelle altre quattro." to
            "The secret of success? Sleep twenty hours and strike in the other four.",
        "Mi hanno chiesto un pronostico. Ho risposto “bau”. Finora è il più azzeccato." to
            "They asked me for a prediction. I said “woof”. So far it is the most accurate one.",
        "Un attaccante che non segna è come un divano senza cuscini: ci stai, ma ti chiedi perché." to
            "A striker who doesn't score is like a sofa with no cushions: you put up with it, but you wonder why.",
        "Il presidente ha detto “fiducia illimitata”. Io intanto ho visto che aggiornava l'annuncio di lavoro." to
            "The president said “unlimited trust”. Meanwhile I saw him updating the job advert.",
        "Non inseguo le palline. Le pressioni alte si chiamano così." to
            "I don't chase tennis balls. It's called a high press.",
        "Hai cambiato modulo tre volte. Io ho cambiato cuccia una volta sola, e ho fatto uno studio." to
            "You changed formation three times. I changed kennel once, and I did a study first.",
        "Il nostro terzino spinge tanto. Soprattutto in fila alla mensa." to
            "Our full-back pushes hard. Especially in the canteen queue.",
        "Se il pallone è rotondo un motivo c'è: così rotola verso di me." to
            "If the ball is round there is a reason: so it rolls towards me.",
        "Il catenaccio è un'arte. Io la applico al mio osso." to
            "Catenaccio is an art. I apply it to my bone.",
        "Il preparatore ha detto “ripetute”. Io ripeto: no." to
            "The fitness coach said “repeats”. I repeat: no.",
        "Ho letto il contratto del nuovo acquisto. Anzi, l'ho mangiato. Era scritto bene." to
            "I read the new signing's contract. Actually, I ate it. It was well written.",
        "La differenza reti è come la dieta: meglio non guardarla ogni giorno." to
            "Goal difference is like a diet: better not to look at it every day.",
        "Ti vedo teso. Grattami la pancia: funziona a tutti e due." to
            "You look tense. Scratch my belly: it works for both of us.",
        "Il portiere ha mani d'oro. Le ho leccate: sanno di panino." to
            "The keeper has golden hands. I licked them: they taste of sandwich.",
        "Il calcio è semplice: corri, ansimi, qualcuno ti dà da bere. Sono nato per questo." to
            "Football is simple: you run, you pant, somebody gives you water. I was born for this.",
        "Hanno chiesto chi comanda qui. Il presidente ha guardato me. Tu eri in bagno." to
            "They asked who is in charge here. The president looked at me. You were in the toilet.",
        "Ho sotterrato la classifica. Se non si vede, non fa male." to
            "I buried the league table. If you can't see it, it doesn't hurt.",
        "Il nuovo schema è geniale. Peccato che lo capisca solo il gesso." to
            "The new set piece is brilliant. Pity only the chalk understands it.",
        "Gli avversari ci temono. O forse era il mio alito." to
            "Our opponents fear us. Or maybe it was my breath.",
        "Una volta ho giocato da libero. Libero di andarmene." to
            "I once played as a sweeper. I swept myself out of there.",
        "Il giardiniere mi odia. Io lo amo: mi rifà le buche nuove ogni settimana." to
            "The groundsman hates me. I love him: he gives me fresh ground to dig every week.",
        "Il VAR ha rivisto il mio furto del panino per sei minuti. Gol buono." to
            "VAR reviewed my sandwich theft for six minutes. Goal stands.",
        "Il capitano ha fatto un discorso commovente. Ho pianto. C'era cipolla nel panino." to
            "The captain gave a moving speech. I cried. There was onion in the sandwich.",
        "Mi sono seduto sulla lavagna. Ora giochiamo con un'impronta di sedere a centrocampo." to
            "I sat on the tactics board. Now we play with a bottom print in midfield.",
        "Se vinci sei un genio. Se perdi sei tu. Io sono sempre un barboncino." to
            "If you win you're a genius. If you lose, it's you. I'm always a poodle.",
        "Il mercato è come il parco: tutti annusano, pochi concludono." to
            "The transfer market is like the park: everyone sniffs, few close the deal.",
        "Ho parlato col procuratore. Lui abbaia più di me." to
            "I talked to the agent. He barks more than I do.",
        "Il nostro centravanti è freddo sotto porta. Mettiamogli una sciarpa." to
            "Our centre-forward is cold in front of goal. Let's give him a scarf.",
        "Il fisioterapista massaggia tutti tranne me. Segnalato all'ufficio reclami, cioè alla sua scarpa." to
            "The physio massages everybody but me. Reported to the complaints office, meaning his shoe.",
        "Pareggio fuori casa: mezza ciotola piena. O mezza vuota. Dipende da chi ha mangiato." to
            "Away draw: the bowl is half full. Or half empty. Depends on who's been eating.",
        "Ho visto l'allenamento a porte chiuse. Porte chiuse a tutti, tranne a chi passa dalla siepe." to
            "I watched the closed-door session. Closed to everyone except those who use the hedge.",
        "Il mister in seconda prende appunti. Ieri ho controllato: è la lista della spesa." to
            "The assistant takes notes. I checked yesterday: it's a shopping list.",
        "Il calcio moderno è complicato. Una volta bastava un prato e qualcuno che lanciasse." to
            "Modern football is complicated. Once all you needed was a lawn and someone to throw.",
        "Regola numero uno: mai fidarsi di chi dice “abbiamo margini di miglioramento”." to
            "Rule number one: never trust anyone who says “we have room for improvement”.",
        "Ho dato un consiglio al centrocampista: “Passala”. A me, intendevo." to
            "I gave the midfielder some advice: “Pass it”. To me, I meant.",
        "La stampa dice che sei in bilico. Io in bilico ci dormo benissimo." to
            "The press says you are on the edge. I sleep beautifully on the edge.",
        "I tifosi cantano il mio nome. Il tuo non fa rima con niente." to
            "The fans sing my name. Yours doesn't rhyme with anything.",
        "Un dirigente mi ha chiamato “risorsa”. Ho chiesto l'aumento." to
            "An executive called me a “resource”. I asked for a raise.",
        "Il nostro gioco è come la mia cuccia: poco ordinato, ma ci si vive." to
            "Our football is like my kennel: a bit messy, but you can live in it.",
        "Ho fatto le visite mediche. Cuore ottimo, coda in forma, appetito fuori scala." to
            "I had my medical. Excellent heart, tail in shape, appetite off the scale.",
        "Il segreto dei calci d'angolo? Arrivare prima di quello col panino." to
            "The secret of corner kicks? Get there before the guy with the sandwich.",
        "Non è vero che non ascolto. Ho sentito “biscotto” da tre stanze di distanza." to
            "It's not true that I don't listen. I heard “biscuit” from three rooms away.",
        "Il derby si gioca col cuore. E con i parastinchi, che è meglio." to
            "You play a derby with your heart. And with shin pads, which is wiser.",
        "Hai messo il nuovo in panchina. Mi ha chiesto dov'è il bar. Gli ho fatto strada." to
            "You benched the new guy. He asked me where the bar was. I showed him the way.",
        "Ho un cugino che gioca in Champions. Va be', abita vicino allo stadio." to
            "I have a cousin in the big cup. Well, he lives near the stadium.",
        "Il magazziniere conta i palloni ogni sera. Ogni sera ne manca uno. Mistero." to
            "The kit man counts the balls every night. Every night one is missing. Mystery.",
        "Dicono che il cane somiglia al padrone. Tranquillo, tu sei meno riccio." to
            "They say dogs look like their owners. Relax, you're less curly.",
        "Se la difesa balla, almeno mettiamo la musica giusta." to
            "If the defence is dancing, at least let's play the right music.",
        "Ho provato il gegenpressing col postino. Recupero palla in quattro secondi." to
            "I tried gegenpressing on the postman. Ball recovered in four seconds.",
        "Il giornale di oggi parla bene di te. L'ho usato con rispetto." to
            "Today's paper speaks well of you. I used it with respect.",
        "Un bomber vero si vede dal buffet." to
            "You recognise a true goalscorer at the buffet.",
        "Il mental coach mi ha chiesto dove mi vedo tra cinque anni. Sul tuo divano." to
            "The mental coach asked where I see myself in five years. On your sofa.",
        "Ho rincorso la mia coda per dieci minuti. Il vice ha detto: “Ecco, così si fa pressing”." to
            "I chased my tail for ten minutes. The assistant said: “See, that's how you press”.",
        "Quando dici “giochiamo a zona”, intendi la zona frigo, vero?" to
            "When you say “zonal marking”, you mean the fridge zone, right?",
        "La sconfitta insegna. Allora quest'anno siamo laureati." to
            "Defeat teaches. Then this year we have a degree.",
        "Il secondo portiere non gioca mai. Ha imparato a cucinare. Tienilo." to
            "The second keeper never plays. He learned to cook. Keep him.",
        "Ho visto un giocatore simulare. Ho simulato anch'io: mi hanno dato un biscotto." to
            "I saw a player dive. I dived too: they gave me a biscuit.",
        "La trasferta è lunga. Porto io i panini. Voi portate altri panini." to
            "It's a long away trip. I'll bring the sandwiches. You bring more sandwiches.",
        "Ho sentito che cerchi un leader. Sono libero dopo il pisolino." to
            "I hear you're looking for a leader. I'm free after my nap.",
        "I giovani del vivaio corrono, sudano, sognano. Poi scoprono i social." to
            "The academy kids run, sweat and dream. Then they discover social media.",
        "Mi hanno proposto un reality: “L'isola dei barboncini”. Ho detto no, sono un cane di spogliatoio." to
            "They offered me a reality show: “Poodle Island”. I said no, I'm a dressing-room dog.",
        "Il campo sintetico non mi piace. Non si scava e sa di gomma." to
            "I don't like artificial turf. You can't dig it and it tastes of rubber.",
        "Il quarto uomo mi ha mostrato la lavagna luminosa. Cambio: esce lui, entro io." to
            "The fourth official showed me the board. Substitution: he's off, I'm on.",
        "Mai vendere un giocatore dopo una vittoria. E mai comprarlo dopo una cena." to
            "Never sell a player after a win. And never buy one after dinner.",
        "Il tuo collega ha detto “una partita alla volta”. Bravo, e chi ne gioca due?" to
            "Your colleague said “one match at a time”. Well done, who plays two?",
        "Ho fatto da palo alla mensa. Quello è il mio ruolo naturale." to
            "I was the lookout at the canteen. That's my natural position.",
        "Ti do un consiglio da amico: sorridi alla conferenza. Fa più paura." to
            "A friend's advice: smile at the press conference. It's scarier.",
        "Il pallone d'oro non si mastica. Verificato." to
            "The golden ball is not chewable. Tested.",
        "La squadra ha bisogno di equilibrio. Io sto su tre zampe da anni, contro i pali." to
            "The team needs balance. I've been standing on three legs for years, against posts.",
        "Il giocatore ha chiesto la cessione. Io ho chiesto il suo armadietto." to
            "The player asked for a transfer. I asked for his locker.",
        "Per sbloccare una partita chiusa ci vuole fantasia. O un cane in campo." to
            "To unlock a tight match you need imagination. Or a dog on the pitch.",
        "Il direttore sportivo ha tre telefoni. Nessuno squilla per te. Tranquillo, neanche per me." to
            "The sporting director has three phones. None rings for you. Relax, none rings for me either.",
        "Mi hanno detto “cuccia” in conferenza stampa. Ho risposto “no comment”." to
            "They told me “down, boy” at the press conference. I said “no comment”.",
        "Il massimo della tattica: far credere all'avversario che hai una tattica." to
            "The height of tactics: making the opponent believe you have one.",
        "Se piove, il fango. Se c'è il sole, il pisolino. Il calcio pensa a tutti." to
            "If it rains, mud. If it's sunny, naps. Football takes care of everyone.",
        "Quel gol annullato mi brucia ancora. Come la pizza dell'altro giorno." to
            "That disallowed goal still burns. Like the other day's pizza.",
        "Ho mandato il curriculum a una big. Esperienza: stare seduto. Mi hanno risposto: “Panchina?”." to
            "I sent my CV to a big club. Experience: sitting. They replied: “Bench?”.",
        "La cassa del club fa eco. Ho provato ad abbaiarci dentro: mi ha risposto." to
            "The club safe echoes. I barked into it: it barked back.",
        "Hai comprato un campione a fine carriera. Bello. Ora serve anche il montascale." to
            "You bought an ageing champion. Lovely. Now we need a stairlift too.",
        "I nuovi abbonati aumentano. O sono parenti del terzino." to
            "Season tickets are up. Or they're the full-back's relatives.",
        "Quando la palla scotta, gli altri la passano. Io la lecco: si raffredda." to
            "When the ball is hot, the others pass it. I lick it: it cools down.",
        "Il pressing alto stanca. Quello basso pure. Io sono per il pressing sdraiato." to
            "High pressing is tiring. So is low pressing. I'm for lying-down pressing.",
        "Ho sognato che vincevamo il campionato. Poi mi hai pestato la coda." to
            "I dreamt we won the league. Then you stepped on my tail.",
        "Il massaggiatore dice che sono contratto. A tempo indeterminato, spero." to
            "The masseur says I'm under contraction. A permanent contract, I hope.",
        "La nuova maglia è bellissima. Taglia S. Il Mister ha detto “S come stretta”." to
            "The new shirt is gorgeous. Size S. The Gaffer said “S as in squeezed”.",
        "Un arbitro perfetto? Quello che non mi ha visto entrare in campo." to
            "A perfect referee? The one who didn't see me enter the pitch.",
        "Ho contato i trofei in bacheca. Ho finito presto. Ho contato anche la polvere." to
            "I counted the trophies in the cabinet. I finished early. I counted the dust too.",
        "Il talento non basta. Ci vuole anche qualcuno che ti apra la porta della cucina." to
            "Talent isn't enough. You also need somebody to open the kitchen door.",
        "Rinnova i contratti prima che scadano. Lo yogurt mi ha insegnato tanto." to
            "Renew contracts before they expire. Yoghurt taught me a lot.",
        "Il preparatore dei portieri lancia palloni tutto il giorno. È l'uomo della mia vita." to
            "The goalkeeping coach throws balls all day long. He's the man of my dreams.",
        "“Il gruppo è unito”: soprattutto quando c'è da pagare la cena, unito nella fuga." to
            "“The group is united”: especially when the dinner bill arrives, united in escape.",
        "Ho morso il pallone della finale. Si è sgonfiato. Un po' come la nostra difesa." to
            "I bit the ball from the final. It deflated. A bit like our defence.",
        "Il nostro bomber ha segnato di spalla. Dice che era voluto. Anche io, quando cado dal letto." to
            "Our striker scored with his shoulder. He says he meant it. Me too, when I fall out of bed.",
        "Pensavo che la “sosta nazionali” fosse un pranzo. Delusione." to
            "I thought the “international break” was a lunch. Disappointing.",
        "Se segui la palla con gli occhi impari il gioco. Se la segui con la bocca impari il fisioterapista." to
            "Follow the ball with your eyes and you learn the game. Follow it with your mouth and you meet the physio.",
    )
    private val SECONDE: List<Pair<String, String>> = listOf(
        "Ho chiesto all'analista video la mia mappa di calore. È tutta sul divano." to
            "I asked the video analyst for my heat map. It's all on the sofa.",
        "Il nostro regista vede il gioco prima degli altri. Peccato che poi guardi il telefono." to
            "Our playmaker sees the game before anyone else. Pity he then checks his phone.",
        "Una sconfitta di misura fa meno male. Misurata col metro del presidente, no." to
            "A narrow defeat hurts less. Not when the president does the measuring.",
        "Mai litigare con il magazziniere. Lui sa dove sono le tue scarpe." to
            "Never argue with the kit man. He knows where your boots are.",
        "Ho portato fortuna alla squadra per tre partite. Poi ho chiesto la percentuale." to
            "I brought the team luck for three matches. Then I asked for my cut.",
        "Sto scrivendo un libro: “Il fuorigioco spiegato ai gatti”. Capitolo uno: impossibile." to
            "I'm writing a book: “Offside explained to cats”. Chapter one: impossible.",
        "Il centrale difensivo è una roccia. Infatti non si gira." to
            "The centre-back is a rock. In fact he doesn't turn.",
        "Hai uno sguardo da vincente. O è la luce del frigorifero." to
            "You have a winner's look. Or it's the fridge light.",
        "Quando il mister dice “fate girare la palla”, io mi commuovo." to
            "When the coach says “move the ball around”, I get emotional.",
        "Oggi mi sento un numero dieci. Di chili, dopo la cena sociale." to
            "Today I feel like a number ten. In kilos, after the club dinner.",
        "Il tuo ultimo cambio è stato perfetto. Parlo della felpa." to
            "Your last change was perfect. I mean the jumper.",
        "Ho un piano B. B come Biagio. Comincia con un pisolino." to
            "I have a plan B. B as in Biagio. It starts with a nap.",
        "In ritiro si mangia in bianco. Io ho mangiato in nero, dal cestino." to
            "At training camp we eat plain. I ate off the books, from the bin.",
        "Non sono sovrappeso. Sono in fase di costruzione dal basso." to
            "I'm not overweight. I'm building up from the back.",
        "Il tifoso perfetto canta anche sotto la pioggia. Io abbaio anche sotto il tavolo." to
            "The perfect fan sings even in the rain. I bark even under the table.",
        "Se tuo figlio vuole fare il calciatore, compragli un pallone. Se vuole fare il procuratore, compragli due telefoni." to
            "If your kid wants to be a footballer, buy him a ball. If he wants to be an agent, buy him two phones.",
        "Lo sponsor mi vuole sulla maglia. Dice che ingrassa meno del logo di prima." to
            "The sponsor wants me on the shirt. They say I'm slimmer than the old logo.",
        "Ho sentito “tiki-taka” e ho pensato fosse il rumore delle crocchette." to
            "I heard “tiki-taka” and thought it was the sound of kibble.",
        "Chi ben comincia è a metà dell'opera. Noi siamo a metà classifica: coincidenza?" to
            "Well begun is half done. We're halfway down the table: coincidence?",
        "Il nostro esterno salta l'uomo. Poi salta anche il pullman del ritorno." to
            "Our winger beats his man. Then he misses the bus home.",
        "Mi hanno tolto dal gruppo della squadra. Mandavo solo foto di ossa." to
            "They removed me from the team chat. I only sent pictures of bones.",
        "Quando non sai cosa dire ai giocatori, abbaia. Loro capiscono “impegno”." to
            "When you don't know what to tell the players, bark. They hear “commitment”.",
        "Ho provato lo yoga con la squadra. “Cane a testa in giù”: finalmente qualcosa di serio." to
            "I did yoga with the team. “Downward dog”: finally something serious.",
        "L'erba del vicino è sempre più verde. Ci ho pensato io, di notte." to
            "The grass is always greener next door. I took care of that, at night.",
        "La barriera deve stare ferma. La mia, davanti al frigo, non ha mai ceduto." to
            "A wall must stand still. Mine, in front of the fridge, has never cracked.",
        "Calma e sangue freddo. E acqua fresca, ciotola grande, grazie." to
            "Stay calm and cool. And fresh water, large bowl, thank you.",
        "Il vecchio allenatore parlava ai muri. I muri hanno fatto un buon campionato." to
            "The old coach used to talk to walls. The walls had a good season.",
        "Se la zona retrocessione fosse un parco, ormai avremmo la panchina riservata." to
            "If the relegation zone were a park, by now we'd have our own bench.",
        "Ho leccato la coppa. Tecnicamente ora è mia." to
            "I licked the cup. Technically it's mine now.",
        "Non chiamarlo “scarto del vivaio”. Chiamalo “futuro rimpianto”." to
            "Don't call him an “academy reject”. Call him a “future regret”.",
        "Il pubblico vuole spettacolo. Io ho già il costume." to
            "The crowd wants a show. I already have the costume.",
        "Ho trovato un talento al parco. Destro, sinistro e mi ha dato mezza merenda. Firmatelo." to
            "I found a talent at the park. Right foot, left foot and he gave me half his snack. Sign him.",
        "Quel rigore lo sbagliavo anch'io. Però con più stile." to
            "I would have missed that penalty too. But with more style.",
        "Certi giocatori hanno il fiuto del gol. Io ho il fiuto, e basta avanza." to
            "Some players have a nose for goal. I have the nose, and that's plenty.",
        "La statistica dice che tiriamo poco. La statistica non ha visto la mia pallina." to
            "Stats say we don't shoot enough. Stats haven't seen my tennis ball.",
        "Il Mister ha perso la voce. L'ho cercata ovunque: era in tribuna." to
            "The Gaffer lost his voice. I looked everywhere: it was in the stands.",
        "Allenamento alle sette? Alle sette io sto ancora girando per trovare la posizione." to
            "Training at seven? At seven I'm still circling to find the right spot.",
        "Metti in campo chi ha fame. Allora metti me." to
            "Pick the hungry ones. So pick me.",
        "Il giocatore ha detto “darò tutto”. Io ho indicato il suo panino." to
            "The player said “I'll give everything”. I pointed at his sandwich.",
        "Ho sorvegliato il pullman tutta la notte. Mancano due sedili. Erano comodi." to
            "I guarded the team bus all night. Two seats are missing. They were comfy.",
        "Una rosa lunga costa. Una rosa corta zoppica. Una rosa di maggio profuma." to
            "A big squad is expensive. A short one limps. I'd settle for a tasty one.",
        "Occhio a chi bacia la maglia al primo gol. Al secondo bacia il contratto." to
            "Beware of those who kiss the shirt after the first goal. After the second they kiss the contract.",
        "Il nostro stadio ha un'acustica perfetta. Si sente ogni singolo fischio." to
            "Our stadium has perfect acoustics. You can hear every single whistle.",
        "Sto pensando di ritirarmi. In cucina, per cinque minuti." to
            "I'm thinking of retiring. To the kitchen, for five minutes.",
        "Ho insegnato al portiere a tuffarsi. Io lo faccio sul letto appena rifatto." to
            "I taught the keeper to dive. I do it on freshly made beds.",
        "Quando arriva l'offerta indecente, tu fai il serio. Io faccio la scorta." to
            "When the indecent offer arrives, you act serious. I stock up.",
        "Il turnover è facile: oggi dormo a destra, domani a sinistra." to
            "Rotation is easy: today I sleep on the right, tomorrow on the left.",
        "Prima regola del ritiro: non si parla dei biscotti sotto il letto." to
            "First rule of training camp: you don't talk about the biscuits under the bed.",
        "Il pressing psicologico esiste. Guardami mentre mangi." to
            "Psychological pressing exists. Look at me while you eat.",
        "I grandi allenatori hanno un'ossessione. La mia è gialla e rimbalza." to
            "Great managers have an obsession. Mine is yellow and bounces.",
        "Ho fatto pace col gatto della sede. Lui marca a uomo, io a cane." to
            "I made peace with the office cat. He marks men, I mark dogs.",
        "Il raccattapalle dell'anno? Modestamente. Però non le restituisco." to
            "Ball boy of the year? Yours truly. I just don't give them back.",
        "Se ti fischiano, inchinati. Se fischiano a me, arrivo." to
            "If they whistle at you, take a bow. If they whistle at me, I come running.",
        "La squadra è un orologio svizzero. Fermo, ma svizzero." to
            "The team is a Swiss watch. Stopped, but Swiss.",
        "Il dirigente ha detto “sinergia”. Ho controllato: non si mangia." to
            "The executive said “synergy”. I checked: you can't eat it.",
        "Ho visto il calendario: tre partite in sette giorni. Io in sette giorni faccio sette pisolini. Al giorno." to
            "I saw the fixtures: three matches in seven days. In seven days I take seven naps. A day.",
        "Se il tuo giocatore parla di sé in terza persona, aumenta il prezzo." to
            "If your player talks about himself in the third person, raise the price.",
        "Mi sono fatto un selfie con la coppa del nonno. Quella col caffè." to
            "I took a selfie with grandpa's cup. The one with coffee.",
        "Il motto della casa: crederci sempre, digiunare mai." to
            "House motto: always believe, never fast.",
        "Ho sentito lo spogliatoio ridere. O abbiamo vinto o è entrato il Mister in accappatoio." to
            "I heard the dressing room laughing. Either we won or the Gaffer walked in wearing his bathrobe.",
        "Un cross ben fatto è una lettera d'amore. Il nostro arriva sempre al vicino." to
            "A good cross is a love letter. Ours always gets delivered next door.",
        "Nel calcio contano i dettagli. Per esempio: chi ha finito il prosciutto?" to
            "In football details matter. For example: who finished the ham?",
        "Se sbagli un acquisto dì “è un investimento”. Se lo sbagli due volte dì “è un progetto”." to
            "If you get a signing wrong say “it's an investment”. If you get it wrong twice say “it's a project”.",
        "Non serve urlare dalla panchina. Serve un megafono e un buon avvocato." to
            "No need to shout from the bench. You need a megaphone and a good lawyer.",
        "Sono stato in tribuna d'onore. Poltrone buone. Imbottitura ottima, fino all'ultimo morso." to
            "I sat in the VIP box. Good seats. Excellent stuffing, to the last bite.",
        "Quando perdi, dai la colpa al vento. Quando vinci, dalla a me." to
            "When you lose, blame the wind. When you win, blame me.",
        "Il giovane ha personalità. Ieri mi ha detto “siediti”. A me!" to
            "The youngster has personality. Yesterday he told me “sit”. Me!",
        "Ho sostituito il fischietto dell'arbitro con quello per cani. Silenzio perfetto. Per voi." to
            "I swapped the ref's whistle for a dog whistle. Perfect silence. For you lot.",
        "Il fuorigioco è semplice: se il vice alza il braccio, forse sta solo salutando." to
            "Offside is simple: if the assistant raises his arm, he may just be waving.",
        "Mi piace l'inno prima della partita. Lo ululo in fa diesis." to
            "I like the anthem before the match. I howl it in F sharp.",
        "La palla di fuoco che hai visto? Non sono stato io. Forse un po'." to
            "That fireball you saw? It wasn't me. Maybe a little.",
        "Hai provato la Modalità Testoni? Finalmente qualcuno con la testa più riccia della mia." to
            "Have you tried Big Heads Mode? Finally somebody with a curlier head than mine.",
        "Le teste giganti ragionano di più? Ho guardato il vice. No." to
            "Do giant heads think more? I looked at the assistant. No.",
        "Un disco volante sul campo. Il vice ha chiesto se erano svincolati." to
            "A flying saucer over the pitch. The assistant asked if they were free agents.",
        "La nuova barella è comodissima. Ci ho dormito tre ore. Il ferito ha aspettato." to
            "The new stretcher is so comfy. I slept on it for three hours. The injured player waited.",
        "Il portiere ora tiene la palla in mano. Io la tengo in bocca: due scuole di pensiero." to
            "The keeper now holds the ball in his hands. I hold it in my mouth: two schools of thought.",
        "Mi hanno fatto entrare nella foto di squadra. Sono quello che guarda il panino." to
            "They let me in the team photo. I'm the one looking at the sandwich.",
        "Attento a quel che firmi dopo mezzanotte. Io una volta ho adottato un gatto." to
            "Careful what you sign after midnight. I once adopted a cat.",
        "Sette vite? Quelli sono i gatti. Tu hai la fiducia della dirigenza: ne ha una e mezza." to
            "Nine lives? That's cats. You have the board's trust: it has one and a half.",
        "Il calcio d'inizio è il momento che preferisco. Nessuno ha ancora sbagliato niente." to
            "Kick-off is my favourite moment. Nobody has done anything wrong yet.",
        "Ho studiato gli avversari. Il loro terzino ha paura dei cani. Dico solo questo." to
            "I studied our opponents. Their full-back is afraid of dogs. That's all I'm saying.",
        "La tua cravatta porta bene. Soprattutto a me: è masticabile." to
            "Your tie brings good luck. Especially to me: it's chewable.",
        "L'esperienza è quella cosa che ti fa dire “lo sapevo”. Dopo." to
            "Experience is what makes you say “I knew it”. Afterwards.",
        "Vuoi una squadra corta? Allora fai le riunioni brevi." to
            "Want a compact team? Then keep the meetings short.",
        "Un mio antenato giocava all'oratorio. Ala destra e tosaerba." to
            "An ancestor of mine played for the parish team. Right wing and lawnmower.",
        "Se la sfortuna bussa, abbaio io. Tu pensa alla difesa a tre." to
            "If bad luck knocks, I'll bark. You worry about the back three.",
        "Il nostro tiro da fuori è migliorato. Ieri è uscito dallo stadio. In orbita." to
            "Our long-range shooting has improved. Yesterday one left the stadium. In orbit.",
        "Ho il patentino da allenatore. L'ho trovato sotto un sedile. È tuo?" to
            "I have a coaching licence. I found it under a seat. Is it yours?",
        "Chi dorme non piglia pesci. Ma io volevo il pollo." to
            "The early bird catches the worm. I was after the chicken anyway.",
        "Zero a zero e palla al centro. Io intanto ho segnato: due pali e un albero." to
            "Nil-nil and back to the centre. Meanwhile I've been marking: two posts and a tree.",
        "Il destino è nelle nostre mani. Io ho le zampe: fai tu." to
            "Destiny is in our hands. I have paws: you do it.",
        "Se la partita è noiosa, conta le pecore. Se ne vedi una in campo, hai i Testoni accesi." to
            "If the match is boring, count sheep. If you see animals on the pitch, Big Heads is on.",
        "Meno chiacchiere, più CONTINUA. Il campionato non si gioca da solo." to
            "Less chatter, more CONTINUE. The league won't play itself.",
        "Ti voglio bene, Mister. Non dirlo al vice: gli ho detto la stessa cosa per un biscotto." to
            "I love you, boss. Don't tell the assistant: I told him the same thing for a biscuit.",
        "Il gol più bello? Quello che racconti al bar dopo dieci anni. Ogni anno più lontano dalla porta." to
            "The best goal? The one you tell at the bar ten years later. Every year from further out.",
        "Ho chiesto un autografo al campione. Mi ha firmato la zampa. Ora non la lavo più. Come prima." to
            "I asked the champion for an autograph. He signed my paw. I'll never wash it again. As before.",
        "La fortuna aiuta gli audaci. E i barboncini vicino al buffet." to
            "Fortune favours the bold. And poodles near the buffet.",
        "Il giocatore giusto al prezzo giusto non esiste. Esiste il panino giusto, ed è gratis se guardi bene." to
            "The right player at the right price doesn't exist. The right sandwich does, and it's free if you stare hard enough.",
        "Ho fatto il minuto di silenzio. Poi è passato uno scoiattolo." to
            "I observed the minute's silence. Then a squirrel went by.",
        "Il pallone è sempre dove non sei tu. Vale anche per le chiavi di casa." to
            "The ball is always where you're not. Same goes for your house keys.",
        "Il nostro capitano parla poco e corre tanto. Io mangio tanto e parlo di più. Ci completiamo." to
            "Our captain talks little and runs a lot. I eat a lot and talk more. We complete each other.",
    )

    val COPPIE: List<Pair<String, String>> = PRIME + SECONDE + BIAGIO_NUOVE
    val TUTTE: List<String> = COPPIE.map { it.first }

    private val NUOVE = BIAGIO_NUOVE.map { it.first }.toSet()
    /** Mazzo mescolato: si ripete solo quando sono finite tutte. */
    class Mazzo(private val rng: Random = Random.Default) {
        private val resto = ArrayList<String>()
        private var ultima = ""; private var prima = true
        fun pesca(): String {
            if (resto.isEmpty()) { resto += TUTTE.shuffled(rng).sortedBy { if (prima && it in NUOVE) 1 else 0 }; prima = false; if (resto.last() == ultima) resto.reverse() }
            return resto.removeAt(resto.lastIndex).also { ultima = it }
        }
    }
    /** Le nuove escono per prime: chi gioca da tempo non deve aspettare di finire le altre. */
    val mazzo = Mazzo()
}
