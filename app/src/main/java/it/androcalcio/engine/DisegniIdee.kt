package it.androcalcio.engine

/**
 * I disegni delle idee dello staff (27/12, richiesta di Marco): 260 disegni, uno diverso per ogni idea, fatti da due segni messi insieme.
 * Segni e abbinamenti sono originali, scritti a mano come forme semplici in un quadro 64 x 64. Li disegna ui/DisegnoIdea.kt.
 *
 * Una forma = colore + tipo + misure: c cerchio (x y r), o ellisse (x y rx ry), r rettangolo (x y largo alto angolo), p forma piena,
 * l linea grossa, t linea sottile (tracciati come negli SVG, senza la M iniziale). Tipo maiuscolo = senza bordo scuro.
 * Provini: strumenti/idee_staff/provini.py.
 */
object DisegniIdee {
    val COLORI: Map<Char, Long> = mapOf('k' to 0xFF14162B, 'n' to 0xFFFFFFFF, 'W' to 0xFFFFFFFF, 'r' to 0xFFE5383B, 'b' to 0xFF2F6FED, 'g' to 0xFF2FA84F, 'y' to 0xFFFFC629, 'Y' to 0xFFFFE58A, 'o' to 0xFFF58A1F, 's' to 0xFFF2B98A, 'm' to 0xFF8A5A34, 'a' to 0xFF9AA3B5, 'c' to 0xFF59C9E8, 'v' to 0xFF8B5CF6, 'd' to 0xFF3B4256, 'p' to 0xFFF48FB1, 'e' to 0xFF8FD16A)

    val SEGNI: Map<String, String> = mapOf(
        "aereo" to "np6 36l44-22q9-3 9 3 0 4-7 7L16 45z;bp28 26L14 14l7-2 21 8zM36 34l4 22 6-3 4-26z;rP6 36L4 24l6-1 6 9z",
        "arbitro" to "sc32 17 11;kp12 57q-1-26 20-26t20 26z;yP29 31h6v26h-6z;yr44 6 10 15 1;sl50 34V22",
        "ascolto" to "sp20 24q0-16 15-16t14 17q0 9-8 13-4 3-5 9t-9 6q-6-1-6-8;mt28 25q0-8 7-8t7 8q-1 5-6 7M32 30q4 0 4 5",
        "autobus" to "yr5 14 54 32 5;cR10 19 10 11 1;cR23 19 10 11 1;cR36 19 10 11 1;cR49 19 6 11 1;rR5 35 54 4 0;dc18 47 7;dc46 47 7;aC18 47 3;aC46 47 3",
        "bambino" to "sc32 17 11;mP21 16q0-11 11-11t11 11q-11-6-22 0z;yp20 54q-2-24 12-24t12 24z;kC28 19 1.500;kC36 19 1.500;kt28 23q4 3 8 0",
        "bandiera" to "ml14 6v52;rp14 9q12-6 22 0t20 0v24q-10 6-20 0t-22 0z;nP14 17q12-6 22 0t20 0v8q-10 6-20 0t-22 0z",
        "barriera" to "rp6 56V30q0-8 6-8t6 8v26zM26 56V30q0-8 6-8t6 8v26zM46 56V30q0-8 6-8t6 8v26z;rc12 14 6;rc32 14 6;rc52 14 6",
        "bersaglio" to "rc32 32 24;nC32 32 18;rC32 32 12;nC32 32 6;kt32 32L56 8;yP50 8l6-6 1 6 6 1-6 6h-7z",
        "biglietto" to "op4 20h56v8q-5 0-5 5t5 5v8H4v-8q5 0 5-5t-5-5z;nt42 21v24;nP25 24l3 6 6 1-5 4 2 6-6-3-5 3 1-6-5-4 7-1z",
        "bilancia" to "ar8 12 48 44 6;np18 18h28l-5 14H23z;rt32 32l6-10",
        "borraccia" to "cr20 20 24 38 5;br24 10 16 11 2;yr28 4 8 7 1;WR24 28 5 22 2;bP20 38h24v8H20z",
        "calendario" to "nr8 12 48 44 4;rP8 16q0-4 4-4h40q4 0 4 4v9H8z;dl20 7v9M44 7v9;aR15 31 8 7 0;aR28 31 8 7 0;gR41 31 8 7 0;aR15 43 8 7 0;aR28 43 8 7 0",
        "campana" to "yp32 8q16 0 16 20v12l7 9H9l7-9V28Q16 8 32 8z;oc32 53 5;WP23 28q0-10 6-13-3 5-2 13z",
        "cannone" to "dp10 30L44 8l8 14-34 22z;mc20 46 11;yC20 46 4;nc56 9 6",
        "capra" to "np18 24h24q8 4 8 14v14h-6V42H26v10h-6V38q-8-4-8-12z;np8 18h14v14q-7 6-12 0z;mt12 18Q8 8 2 10M19 18q0-10-7-12;kC14 24 2;aP11 34l3 9 3-8z",
        "carota" to "op22 24q10-8 20 4Q32 46 12 56q0-20 10-32z;gl38 24q0-12 8-16M42 27q4-10 14-10;mt22 34l6 4M18 42l5 3",
        "cartellino" to "yr12 12 24 36 3;rr28 18 24 36 3",
        "casa" to "mr14 28 36 27 0;rp32 8L6 31h52z;yr36 36 9 9 0;dr20 38 11 17 0",
        "cerotto" to "sp10 42L42 10q8-4 12 2t0 12L24 54q-8 4-12-2t-2-10z;nP24 32l8-8 8 8-8 8z;mC29 32 1.500;mC35 32 1.500;mC32 29 1.500;mC32 35 1.500",
        "chiave" to "ap44 8a14 14 0 0 0-17 18L8 45q-4 8 3 11 6 1 9-3l19-19a14 14 0 0 0 18-17l-9 8-8-2-2-8z",
        "computer" to "dr10 10 44 32 3;cR14 14 36 24 0;ar4 44 56 8 3;gt18 32l8-8 7 5 11-11",
        "cono" to "op32 8l14 40H18z;nP27 23h10l3 9H24z;or8 48 48 7 2",
        "contratto" to "nr12 6 40 52 2;at19 16h26M19 24h26M19 32h18;bt19 47q5-10 8 0t8-4l8 4;rC44 46 4",
        "coppa" to "yl19 16h-8q0 13 11 14M45 16h8q0 13-11 14;yp19 10h26v13q0 14-13 16-13-2-13-16z;yr29 38 6 9 0;mr21 47 22 8 2;WP24 13h4v12q-4-4-4-12z",
        "corda" to "ml6 14q26 14 52 0M6 40q26 14 52 0;sc22 27 5;sc42 27 5;yT14 18v24M50 18v24",
        "cravatta" to "np14 8h36l-4 14H18z;rp26 14h12l-3 9 7 24-10 11-10-11 7-24z;WP29 26h5l1 5z",
        "croce" to "rr8 8 48 48 8;nP26 16h12v10h10v12H38v10H26V38H16V26h10z",
        "cronometro" to "ar28 6 8 8 1;ac32 35 22;nC32 35 16;kt32 35V24M32 35l8 5;rC32 35 3",
        "cuffie" to "dl12 36V30q0-20 20-20t20 20v6;rr6 34 12 19 4;rr46 34 12 19 4",
        "cuore" to "rp32 55Q8 38 9 23 11 11 22 11q7 0 10 7 3-7 10-7 11 0 13 12 1 15-23 32z;WC21 21 4",
        "divano" to "rr10 18 44 24 6;rr4 28 12 24 4;rr48 28 12 24 4;rr14 36 36 14 2;dP10 52h5v5h-5zM49 52h5v5h-5z",
        "drone" to "al12 18h40M16 18l12 14M48 18L36 32;dr22 28 20 13 4;cC32 35 4;ao13 14 10 3;ao51 14 10 3;yT24 46l-5 12M40 46l5 12",
        "erba" to "eP6 54V40l6 8 2-20 7 18 5-28 5 27 8-24 2 25 8-18 1 20 8-12v18z;gR4 50 56 8 2",
        "famiglia" to "sc18 18 8;sc46 18 8;rp6 54q0-26 12-26t12 26z;bp34 54q0-26 12-26t12 26z;sc32 34 6;yp24 57q0-16 8-16t8 16z",
        "fascia" to "rp14 16q18-8 36 0v32q-18 8-36 0z;nP40 23a11 11 0 1 0 0 18l-3-4a6 6 0 1 1 0-10z",
        "figurina" to "nr14 6 36 52 3;bR18 10 28 32 0;sC32 22 7;rP20 42q0-12 12-12t12 12z;yR18 46 28 7 0",
        "fischietto" to "ap8 24h30q16 0 16 13T39 51 25 38H8z;dc39 37 6;al44 24v-9",
        "forbici" to "al20 40L46 8M44 40L18 8;rl16 47m-7 0a7 7 0 1 0 14 0 7 7 0 1 0-14 0M48 47m-7 0a7 7 0 1 0 14 0 7 7 0 1 0-14 0",
        "foto" to "dr6 16 52 36 5;dr22 9 18 8 2;ac32 34 13;cC32 34 9;nC29 31 3;yR47 21 6 5 1",
        "freccia" to "gp32 6L54 30H42v26H22V30H10z",
        "fulmine" to "yp38 4L12 36h16l-6 24 28-34H34z",
        "fumetti" to "np6 8h30q3 0 3 3v18q0 3-3 3H20l-8 8v-8H6q-3 0-3-3V11q0-3 3-3z;bp28 28h30q3 0 3 3v18q0 3-3 3h-6v8l-8-8H28q-3 0-3-3V31q0-3 3-3z;nT32 37h22M32 44h16",
        "fumetto" to "np10 10h44q4 0 4 4v26q0 4-4 4H30L18 56V44h-8q-4 0-4-4V14q0-4 4-4z;kC21 27 3;kC32 27 3;kC43 27 3",
        "fungo" to "np26 30h12l3 24H23z;rp8 34Q8 10 32 10t24 24z;nC22 22 4;nC38 18 4;nC46 28 3",
        "fuoco" to "rp32 4q4 14 14 20 10 16-2 28-12 10-24 0-10-12 0-24 4 4 5 6 4-14 7-30z;yP32 56q-12-2-9-14 5-4 7-12 14 14 11 21-3 5-9 5z",
        "gabbia" to "cr8 12 48 44 2;dt8 23h48M8 34h48M8 45h48M19 12v44M30 12v44M41 12v44;nc31 42 9;kC31 42 3",
        "gamepad" to "vp18 18h28q12 0 14 22 0 12-8 10l-9-9H21l-9 9q-8 2-8-10 2-22 14-22z;nP16 27h4v-4h4v4h4v4h-4v4h-4v-4h-4z;yC43 26 3;rC49 31 3",
        "giornale" to "nr10 10 44 44 2;kR15 15 34 7 0;aR15 27 15 14 0;at34 29h15M34 35h15M34 41h15M15 47h34",
        "goccia" to "cp32 6Q12 33 12 41a20 17 0 0 0 40 0Q52 33 32 6z;WP22 38q0 9 8 11-3-5-3-13z",
        "grafico" to "nr8 8 48 48 3;gR15 34 8 16 0;yR28 26 8 24 0;rR41 16 8 34 0;kt12 52h42",
        "gruppo" to "sc16 24 7;sc48 24 7;gp5 54q0-22 11-22t11 22zM37 54q0-22 11-22t11 22z;sc32 18 8;rp19 57q0-30 13-30t13 30z",
        "guanto" to "gp18 30V16q0-4 4-4t4 4V11q0-4 4-4t4 4v3q1-3 4-3t4 4v5q1-3 4-3 3 1 3 5l-2 18q-2 10-7 12H24q-6-4-7-12l-6-9q3-6 7 0z;nR22 47 20 5 2",
        "irrigatore" to "dl32 56V38;dr25 30 14 9 2;ct26 26Q18 10 6 18M38 26q8-16 20-8M32 26V8M22 30Q12 26 6 32M42 30q10-4 16 2",
        "laser" to "dr6 24 26 16 4;rl32 32h24;yT50 22l8-6M52 42l8 5M58 32h5;cR11 28 8 8 1",
        "laurea" to "dp32 12L4 25l28 13 28-13z;dp16 32v13q16 11 32 0V32l-16 8z;yt56 27v18;yC56 47 4",
        "lavagna" to "mr6 10 52 38 3;gR10 14 44 30 0;nt16 38q10-20 22-8l8-10M41 20h5v5M16 20l6 6M22 20l-6 6;mr12 48 4 9 0;mr48 48 4 9 0",
        "lavatrice" to "nr10 6 44 52 3;aR10 14 44 2 0;cc32 37 15;bP18 38q7-6 14 0t14 0q-1 13-14 13t-14-13z;rC18 10 2;gC25 10 2",
        "lente" to "ml42 42l13 13;ac27 27 20;cC27 27 14;WP18 24q2-8 10-9-6 4-7 11z",
        "letto" to "mr4 18 6 38 1;mr54 34 6 22 1;nr10 28 14 10 4;br10 36 46 12 3;nT48 10h9l-9 10h9M38 6h6l-6 7h6",
        "libro" to "bp32 16Q20 8 6 12v36q14-4 26 4 12-8 26-4V12q-14-4-26 4z;nP32 19Q21 12 10 15v28q12-3 22 3 10-6 22-3V15q-11-3-22 4z;at15 23q7-1 12 2M15 31q7-1 12 2M49 23q-7-1-12 2M49 31q-7-1-12 2M32 19v27",
        "lista" to "mr12 10 40 48 3;nR16 16 32 38 0;ar24 5 16 10 2;gt20 25l3 3 5-6M20 36l3 3 5-6M20 47l3 3 5-6;at32 26h13M32 37h13M32 48h13",
        "lucchetto" to "al20 28V18q0-10 12-10t12 10v10;yr12 27 40 30 4;kC32 40 4;kR30 41 4 9 1",
        "luna" to "yp40 8A25 25 0 1 0 56 42 21 21 0 0 1 40 8z;yC50 14 2.500;yC56 24 2",
        "maglia" to "rp21 11L7 19l5 13 7-3v25h26V29l7 3 5-13-14-8q-11 8-22 0z;nT28 24h8M32 24v14",
        "magliab" to "bp21 11L7 19l5 13 7-3v25h26V29l7 3 5-13-14-8q-11 8-22 0z;yP19 34h26v7H19z",
        "magliag" to "gp21 11L7 19l5 13 7-3v25h26V29l7 3 5-13-14-8q-11 8-22 0z;nP29 14h6v40h-6z",
        "mani" to "bp2 22l12-5 12 26-10 6zM62 22l-12-5-12 26 10 6z;sp14 22l14-4 10 3 12 0 2 16-14 12q-5 4-10-1L16 38z;mt28 28l8 6 8-7M30 40l5 4M36 36l6 5",
        "manubrio" to "al14 32h36;dr6 20 9 24 2;dr17 14 8 36 2;dr39 14 8 36 2;dr49 20 9 24 2",
        "mappa" to "ep6 14l17-6 18 6 17-6v42l-17 6-18-6-17 6z;gt23 8v42M41 14v42;rl14 40l10-8 8 6 12-16",
        "maschera" to "dp6 22q26-12 52 0 0 20-14 22-8 0-12-8-4 8-12 8Q6 42 6 22z;nP14 28q8-5 13 3-8 6-13-3zM50 28q-8-5-13 3 8 6 13-3z",
        "medaglia" to "bp18 4h10l6 22h-8zM46 4H36l-6 22h8z;yc32 40 17;oC32 40 11;yP32 31l3 6 6 1-5 4 2 6-6-3-6 3 2-6-5-4 6-1z",
        "megafono" to "rp12 26h12l26-14v40L24 38H12z;dr14 38 9 15 2;yt55 24l5-4M56 32h6M55 40l5 4",
        "mela" to "rp32 20q9-8 18 0 9 10 1 26-7 14-19 8-12 6-19-8-8-16 1-26 9-8 18 0z;mt32 20q0-8 5-13;gP36 13q8-8 14-3-5 7-14 3z",
        "microfono" to "dc32 19 12;at22 16h20M22 22h20;ap25 30h14l-3 26h-8z;rP27 38h10l-.5 4h-9z",
        "mister" to "aC20 14 6;aC27 8 7;aC37 8 7;aC44 14 6;aC19 21 4.500;aC45 21 4.500;sc32 21 10.500;aC25 12 4;aC32 10.500 5;aC39 12 4;kP24 26q8-5 16 0-3 5-8 2-5 3-8-2z;kC28 20 1.500;kC36 20 1.500;bp11 58q-1-24 21-24t21 24z;rP16 58q0-13 4-19h3q-3 7-3 19z;rP48 58q0-13-4-19h-3q3 7 3 19z",
        "mondo" to "bc32 32 24;gP14 20q8-10 18-8l2 8-8 4 2 8-8 6q-8-8-6-18zM36 34l12-4 6 6q-4 14-14 18l-6-10z;ct8 32h48",
        "moneta" to "yc32 32 22;oC32 32 16;yP41 23q-13-6-16 5h-4v3h4v3h-4v3h4q3 11 16 5v-5q-9 4-11 0h8v-3H29v-3h10v-3H30q2-4 11 0z",
        "montagna" to "ap2 54L24 14l22 40z;ap28 54l16-26 18 26z;nP24 14l-8 14 5-2 3 4 4-4 4 2z;gR2 52 60 4 0",
        "muro" to "op6 14h52v42H6z;nt6 28h52M6 42h52M24 14v14M42 14v14M15 28v14M33 28v14M51 28v14M24 42v14M42 42v14",
        "muscolo" to "sp12 50Q8 26 16 12q8-6 14 0l-2 8-6 1q0 8 4 12 8-10 20-4 12 6 10 20-10 10-24 8-12 1-20-7z;mt27 33q-1 6 4 9",
        "museo" to "np32 6L6 22h52z;nr8 22 48 5 0;nr12 28 7 22 0;nr24 28 6 22 0;nr35 28 6 22 0;nr46 28 7 22 0;ar6 50 52 6 0;yC32 16 3",
        "neve" to "cl32 6v52M9.500 19l45 26M9.500 45l45-26;nt32 14l-5-5M32 14l5-5M32 50l-5 5M32 50l5 5M17 23l-7 1M17 41l-7-1M47 23l7 1M47 41l7-1",
        "nota" to "vl22 46V14l28-6v32;vo16 47 8 6;vo44 41 8 6",
        "occhio" to "np4 32Q32 4 60 32 32 60 4 32z;bc32 32 11;kC32 32 5;nC36 28 2.500",
        "onda" to "cR4 30 56 26 3;bP4 38q7-9 14 0t14 0 14 0 14 0v18H4z;yC46 17 9",
        "ossigeno" to "cr6 18 52 30 15;nR14 24 28 18 8;dC49 33 4;ar14 48 8 7 0;ar42 48 8 7 0;bC22 33 3;bC31 30 2;bC34 36 2.500",
        "palazzo" to "ar14 6 36 50 1;yR20 13 6 7 0;yR30 13 6 7 0;yR40 13 5 7 0;yR20 26 6 7 0;cR30 26 6 7 0;yR40 26 5 7 0;dr27 42 10 14 0;gR6 55 52 3 0",
        "palla" to "nc32 32 21;kP32 22l9.5 6.9-3.6 11.2h-11.8l-3.6-11.2z;kt32 22V11M41.5 28.9l10.4-3.4M37.9 40.1l6.4 8.9M26.1 40.1l-6.4 8.9M22.5 28.9l-10.4-3.4",
        "parastinco" to "bp18 8h28q3 24-6 46H24Q15 32 18 8z;nT24 20h16M24 30h16M26 40h12",
        "pentola" to "dr12 24 40 28 5;al6 32h6M52 32h6;ar10 19 44 6 2;kC32 16 3;nT24 13q-3-4 0-8M40 13q-3-4 0-8",
        "persona" to "sc32 17 11;dP21 15q0-11 11-11t11 11q-11-5-22 0z;bp12 57q-1-26 20-26t20 26z",
        "piatto" to "nc32 34 20;aC32 34 13;eC28 32 6;oC37 37 5;at5 14v14M9 14v14M5 28q2 3 4 0M7 28v26M59 14v40",
        "pioggia" to "ap16 34a11 11 0 0 1 1-22 14 14 0 0 1 27 1 10 10 0 0 1 3 21z;cl20 41l-4 10M32 41l-4 10M44 41l-4 10",
        "piscina" to "cr4 28 56 28 3;bT8 38q6-5 12 0t12 0 12 0 12 0M8 48q6-5 12 0t12 0 12 0 12 0;at20 42V14q0-6 6-6M38 42V14q0-6 6-6M20 22h18M20 32h18",
        "porta" to "aT12 22l8-8h36v30l-8 8M12 30h36M12 38h36M20 22v30M28 22v30M36 22v30M44 22v30;nl10 54V20h40v34;gR4 53 56 5 0",
        "regalo" to "rr10 26 44 30 2;rr7 18 50 10 2;yR29 18 7 38 0;yt32 18q-16-2-10-10 8-2 10 10 2-12 10-10 6 8-10 10",
        "respiro" to "ct6 22q12-10 24 0t26-2M6 34q12-10 24 0t26-2M6 46q12-10 24 0t26-2;cL44 14q8-8 12 0",
        "riflettore" to "al32 22v34M22 56h20;dr14 8 36 18 2;yC21 13 3;yC32 13 3;yC43 13 3;yC21 21 3;yC32 21 3;yC43 21 3;YT8 30l-4 6M56 30l4 6",
        "righe" to "gr6 10 52 44 2;eR6 10 10 44 0;eR26 10 10 44 0;eR46 10 10 44 0;nt32 10v44;nT32 32m-9 0a9 9 0 1 0 18 0 9 9 0 1 0-18 0",
        "robot" to "ar12 26 40 22 8;cR18 31 28 9 4;kC26 35 2.500;kC38 35 2.500;dr8 44 48 8 4;rl32 26v-9;rC32 14 4",
        "sabbia" to "yP4 56q14-26 28-12 14-16 28 12z;oC20 50 1.500;oC32 52 1.500;oC44 49 1.500;bP4 20h56v6H4z;yC50 12 7",
        "scambio" to "gp6 22h32v-9l18 14-18 14v-9H6z;rp58 48H30v8L14 44l16-11v7h28z",
        "scarpa" to "bp6 20h14q5 11 16 12l14 5q8 3 8 9H6z;nR6 45 52 5 2;dP10 50h5v6h-5zM22 50h5v6h-5zM40 50h5v6h-5zM51 50h5v6h-5z;nt22 24l5-3M26 29l5-3M31 32l4-4",
        "sciarpa" to "rp6 14q26 14 52 0l2 12q-10 6-14 6l4 22-10 2-4-22q-18 0-32-8z;nT40 40l9-2M42 48l9-2;yP16 19l8 3-2 11-9-3z",
        "scudo" to "bp32 5l23 8q2 31-23 46Q7 44 9 13z;nP32 13l15 5q0 22-15 33z",
        "segnaposto" to "rp32 58Q12 36 12 25a20 19 0 0 1 40 0q0 11-20 33z;nC32 25 8",
        "seme" to "gl32 54V30;gp32 32Q12 32 10 13 31 12 32 32zM32 26Q34 8 54 9 53 27 32 26z;mR14 50 36 8 3",
        "sirena" to "rp16 42q0-28 16-28t16 28z;dr10 42 44 11 2;yT32 9V3M12 18L7 13M52 18l5-5;WP24 38q0-14 5-18-1 8-1 18z",
        "solare" to "bp16 12h36l8 30H8z;ct28 12l-3 30M40 12l3 30M13 22h42M11 32h46;al34 42v14M24 56h20",
        "soldi" to "gr6 18 46 26 2;gr12 24 46 26 2;eC35 37 8;gP39 33q-6-2-8 3h6v2h-6q2 5 8 3v3q-10 2-11-6h-2v-2h2q1-8 11-6z",
        "sole" to "ol32 6v7M32 51v7M6 32h7M51 32h7M14 14l5 5M45 45l5 5M50 14l-5 5M19 45l-5 5;yc32 32 14",
        "sospesa" to "ml10 8h44;dt32 10v18;nc32 41 14;kP32 34l6 5-2 7h-8l-2-7z",
        "stadio" to "ao32 38 28 17;gO32 36 19 9;nt32 27v18;dT10 28v-10M54 28V18M22 23V11M42 23V11;yC10 16 3;yC54 16 3;yC22 9 3;yC42 9 3",
        "stella" to "yp32 5l8 18 19 2-14 13 4 20-17-10-17 10 4-20L5 25l19-2z",
        "tagliaerba" to "rr10 28 34 18 5;kr18 20 14 9 2;al42 30L58 8;dc16 47 7;dc40 47 7;eP4 58l3-7 3 7 3-7 3 7z",
        "talpa" to "mo32 52 28 9;dp16 50q0-32 16-32t16 32z;pc32 34 4.500;kC25 28 2;kC39 28 2;pl14 46l-4-3M50 46l4-3;nr29 40 6 5 0",
        "telefono" to "dr18 6 28 52 5;cR21 12 22 38 1;nC32 54 2",
        "testa" to "sp18 54V42Q8 32 13 19q7-13 23-11 14 3 14 17l5 9-5 2v8q-1 5-9 4v6z;pp22 14q10-6 18 2 5 8-3 14-10 5-16-1-6-8 1-15z;mt26 18q6 0 6 6M36 18q-2 6 3 7",
        "tv" to "dr6 14 52 34 4;cR11 19 42 24 1;dr22 50 20 5 1;nP28 25v13l11-6.500z",
        "uccello" to "bp10 28q12-14 26-4l14-10-2 14q4 20-18 20-12 0-14-12z;oP10 28L2 31l9 3z;kC18 26 2;ot28 48v8M36 48v8",
        "valigia" to "ml24 16V9h16v7;mr6 16 52 36 5;yR6 30 52 5 0;yr28 28 8 10 1",
        "vasca" to "cP10 32h44v6H10z;nr4 32 56 6 2;np9 38h46q0 16-12 16H21Q9 54 9 38z;ct18 24q-4-5 0-10M30 24q-4-5 0-10M42 24q-4-5 0-10",
        "videocamera" to "dr6 20 36 27 4;ap42 30l15-9v25l-15-9z;rC16 28 4;ac18 14 7;ac33 14 7"
    )

    private val IDEE: Map<String, Pair<String, String>> = (
        "AL1:mister+fumetto AL2:fascia+gruppo AL3:gruppo+medaglia AL4:libro+fischietto AL5:piatto+gruppo AL6:gabbia+bandiera AL7:lucchetto+lavagna AL8:scambio+maglia " +
        "AL9:magliab+lucchetto AL10:mani+freccia AL11:mister+persona AL12:cronometro+cartellino AL13:soldi+coppa AL14:lavagna+maglia AL15:microfono+fuoco AL16:microfono+goccia " +
        "AL17:famiglia+palla AL18:medaglia+cono AL19:libro+mister AL20:microfono+lucchetto VI1:lista+cuore VI2:lista+freccia VI3:magliab+maglia VI4:palla+gruppo " +
        "VI5:cono+magliag VI6:mani+valigia VI7:fumetti+mondo VI8:mani+cuore VI9:bandiera+palla VI10:barriera+palla VI11:scudo+palla VI12:lista+porta " +
        "VI13:cartellino+campana VI14:contratto+campana VI15:regalo+gruppo VI16:lista+stella VI17:scambio+cronometro VI18:fascia+fumetti VI19:tv+lente VI20:microfono+persona " +
        "GI1:bambino+lente GI2:coppa+bambino GI3:casa+bambino GI4:laurea+moneta GI5:libro+lente GI6:bambino+maglia GI7:bambino+scambio GI8:bambino+mister " +
        "GI9:righe+bambino GI10:autobus+bambino GI11:guanto+bambino GI12:porta+bambino GI13:aereo+bambino GI14:famiglia+stadio GI15:contratto+bambino GI16:pentola+bambino " +
        "GI17:segnaposto+bambino GI18:nota+bambino GI19:medaglia+bambino GI20:grafico+bambino PR1:montagna+scarpa PR2:onda+gruppo PR3:manubrio+muscolo PR4:scarpa+fulmine " +
        "PR5:persona+respiro PR6:piscina+cuore PR7:maglia+segnaposto PR8:mela+bilancia PR9:pentola+mela PR10:letto+lista PR11:fuoco+scarpa PR12:cronometro+goccia " +
        "PR13:neve+cronometro PR14:cronometro+grafico PR15:onda+lista PR16:calendario+manubrio PR17:divano+calendario PR18:sabbia+scarpa PR19:sole+aereo PR20:persona+scudo " +
        "AN1:drone+cono AN2:videocamera+stadio AN3:guanto+lente AN4:bersaglio+persona AN5:segnaposto+scudo AN6:bandiera+bersaglio AN7:arbitro+lente AN8:videocamera+persona " +
        "AN9:tv+gruppo AN10:computer+grafico AN11:mappa+bersaglio AN12:mappa+palla AN13:tv+cronometro AN14:computer+persona AN15:libro+scudo AN16:tv+cuore " +
        "AN17:lavagna+lente AN18:scambio+lente AN19:grafico+freccia AN20:telefono+porta PS1:divano+fumetto PS2:gruppo+fumetti PS3:testa+porta PS4:cerotto+cuore " +
        "PS5:persona+cuore PS6:testa+bersaglio PS7:respiro+persona PS8:fuoco+goccia PS9:corda+gruppo PS10:piatto+telefono PS11:casa+famiglia PS12:telefono+libro " +
        "PS13:fischietto+scudo PS14:pioggia+freccia PS15:stella+scudo PS16:bersaglio+stella PS17:bambino+fumetto PS18:lista+fumetto PS19:fascia+testa PS20:divano+luna " +
        "FO1:muro+palla FO2:barriera+bersaglio FO3:cannone+guanto FO4:gabbia+cronometro FO5:bersaglio+palla FO6:palla+freccia FO7:sospesa+testa FO8:cono+persona " +
        "FO9:scarpa+scudo FO10:scarpa+scambio FO11:guanto+freccia FO12:guanto+palla FO13:porta+cronometro FO14:mani+palla FO15:righe+fulmine FO16:palla+cronometro " +
        "FO17:stella+persona FO18:lista+medaglia FO19:luna+palla FO20:tv+scarpa OS1:mondo+sole OS2:mondo+segnaposto OS3:mondo+neve OS4:righe+moneta " +
        "OS5:coppa+lente OS6:lista+moneta OS7:contratto+cronometro OS8:computer+soldi OS9:segnaposto+ascolto OS10:occhio+lista OS11:valigia+occhio OS12:testa+lente " +
        "OS13:croce+lente OS14:stella+lista OS15:persona+scambio OS16:stadio+mani OS17:lente+maglia OS18:cravatta+mani OS19:calendario+sole OS20:biglietto+bambino " +
        "G1:righe+tagliaerba G2:erba+cronometro G3:irrigatore+erba G4:pioggia+scudo G5:fuoco+erba G6:neve+persona G7:riflettore+erba G8:seme+lista " +
        "G9:erba+forbici G10:porta+erba G11:goccia+freccia G12:erba+lente G13:fungo+erba G14:talpa+erba G15:uccello+seme G16:nota+stadio " +
        "G17:robot+erba G18:righe+lente G19:porta+chiave G20:goccia+neve G21:stadio+chiave G22:riflettore+fulmine G23:lavatrice+maglia G24:carota+mela " +
        "G25:capra+bandiera G26:persona+erba G27:laurea+erba G28:coppa+erba G29:sole+pioggia G30:mappa+erba G31:scambio+righe G32:righe+soldi " +
        "G33:solare+goccia G34:libro+erba F1:vasca+neve F2:vasca+fuoco F3:mani+muscolo F4:piscina+freccia F5:ossigeno+cuore F6:muscolo+fulmine " +
        "F7:laser+muscolo F8:manubrio+croce F9:calendario+croce F10:cronometro+croce F11:riflettore+croce F12:libro+croce F13:persona+croce F14:lista+croce " +
        "F15:muscolo+grafico F16:letto+cronometro F17:mela+pentola F18:borraccia+goccia F19:fuoco+persona F20:goccia+scarpa F21:aereo+cuore F22:scarpa+chiave " +
        "F23:parastinco+maschera F24:croce+fumetti F25:croce+forbici F26:bandiera+croce F27:maschera+persona F28:cerotto+maschera F29:giornale+croce F30:croce+stella " +
        "F31:mani+croce F32:laurea+croce F33:medaglia+croce M1:megafono+biglietto M2:biglietto+famiglia M3:palazzo+gruppo M4:aereo+soldi M5:telefono+cuore " +
        "M6:telefono+fuoco M7:telefono+sirena M8:persona+stella M9:foto+gruppo M10:laurea+gruppo M11:cuore+palla M12:magliag+stella M13:maglia+lista " +
        "M14:sciarpa+stella M15:microfono+maglia M16:capra+lista M17:nota+megafono M18:museo+coppa M19:stadio+foto M20:tv+stella M21:cuffie+microfono " +
        "M22:figurina+stella M23:gamepad+palla M24:stadio+soldi M25:maglia+soldi M26:contratto+soldi M27:bersaglio+soldi M28:cartellino+soldi M29:grafico+cuore " +
        "M30:mappa+cuore M31:mondo+maglia M32:biglietto+freccia M33:giornale+grafico"
    ).split(" ").associate { val (id, d) = it.split(":"); val (a, b) = d.split("+"); id to (a to b) }

    /** I due segni di un'idea: quello grande e quello piccolo in basso a destra. */
    fun di(id: String): Pair<String, String>? = IDEE[id]
    val quanti: Int get() = IDEE.size

    data class Forma(val colore: Long, val tipo: Char, val bordo: Boolean, val velo: Boolean, val misure: FloatArray, val tracciato: String)
    /** Le forme di un segno, pronte da disegnare. */
    fun forme(segno: String): List<Forma> = SEGNI[segno].orEmpty().split(";").filter { it.length > 2 }.map { f ->
        val t = f[1].lowercaseChar(); val resto = f.substring(2)
        Forma(COLORI.getValue(f[0]), t, f[1].isLowerCase(), f[0] == 'W', if (t in "cor") resto.trim().split(" ").map { it.toFloat() }.toFloatArray() else FloatArray(0), "M$resto")
    }
}
