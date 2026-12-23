package it.androcalcio.engine

/**
 * Cognomi in più per ogni nazione (lavoro 6, passo 4): si aggiungono a quelli di [Nomi], così ogni elenco
 * almeno raddoppia. Comuni o inventati: nessun riferimento a giocatori reali.
 */
internal object NomiExtra {
    val EXTRA: Map<String, List<String>> = mapOf(
        "Italia" to ("Agostini Albanese Alberti Aloisi Ammirati Angelini Arena Armani Baldi Baldini Barbato Bartoli Battaglia Belli Bellucci " +
            "Berardi Bernini Bettini Bonfanti Bonomi Borghi Bresciani Bruni Bucci Cacciatore Calabrese Campana Cantoni Capuano Carboni " +
            "Casali Castelli Cattani Cavallo Cecchi Cerri Chiesa Cipriani Colella Coppola Corsi Cortese D'Angelo Damiani De Angelis " +
            "De Rosa Del Gaudio Di Carlo Di Lorenzo Di Mauro Dolci Elia Fabiani Falcone Fanelli Fiorentino Forte Fortunato Gaudio Giordano " +
            "Giuliani Grassi Iacono Innocenti Lanza Leoni Locatelli Lombardo Maggi Magnani Manfredi Marchesi Martelli Masi Mattei Merli " +
            "Milani Molinari Montagna Morandi Mura Nardi Nicolini Olivieri Pagani Paoli Pasini Pellegrino Perrone Piazza Pini Poli Puglisi " +
            "Raimondi Ranieri Rossetti Ruggeri Salvi Sanfilippo Santini Sartori Scala Sciarra Selva Sibilla Stella Taddei Tarantino Trevisan " +
            "Ungaro Vannucci Venturi Vergani Viola Zago Zanini Zeni Zucchi De Marchi Di Pietro Lo Presti La Torre Del Bene Del Prete").split(" "),
        "Spagna" to ("Abad Aguilar Alonso Arias Arroyo Ayala Bautista Benitez Bermudez Bravo Camacho Cardenas Carmona Carrillo Casas " +
            "Cervantes Colomer Cordero Crespo Duran Escobar Esteban Fernandez Ferrer Figueroa Fraile Gallardo Gimenez Gonzalo Guzman Heredia " +
            "Ibañez Izquierdo Lara Lazaro Lorenzo Luque Macias Maldonado Mateo Mena Miranda Monteiro Montero Mora Muñoz Nieto Olmo Ortuño " +
            "Pardo Pastor Pedraza Pineda Pizarro Plaza Quintana Rey Rivas Robles Roca Roldan Salazar Salinas Sevilla Soler Soto Tapia Toledo " +
            "Trujillo Valdes Varela Vidal Villar Zamora Zapata De La Cruz De La Fuente Del Rio Del Castillo De Los Santos Las Heras " +
            "Fernandez Ruiz Garcia Vega Lopez Mora Perez Rivas Gomez Sierra").split(" "),
        "Inghilterra" to ("Abbott Ackroyd Armstrong Ashton Atkinson Bagshaw Barker Bates Berry Birch Booth Bradley Brooks Burton Butler " +
            "Carr Chambers Chapman Cole Cook Crawford Dawson Dean Doyle Duffy Dunn Elliott Farrell Ford Foster Fox Francis Gardner " +
            "Gill Gordon Gregory Griffiths Hammond Hargreaves Hart Hawkins Henderson Hodgson Holland Hopkins Howard Hunt Hutchinson " +
            "Ingram Jenkins Kemp Knight Lambert Lawson Lewis Lindsay Long Lucas Marsh Martin Mills Newton Norris Osborne Page Pearson " +
            "Perry Pickering Powell Quinn Reid Rice Richards Rowe Russell Sanders Sharp Simpson Slater Spencer Stevens Stone Tucker " +
            "Vincent Walsh Warren Waters Webster Wells West Whitaker Wilkinson Willis Woods Yates").split(" "),
        "Germania" to ("Ackermann Adler Arnold Bauer Beyer Bode Böhm Brinkmann Burger Dietrich Dörr Ebert Eckert Engelhardt Ernst Fiedler " +
            "Förster Freitag Fröhlich Funk Gebhardt Geiger Gross Gruber Haase Hansen Heinrich Heinz Hess Hirsch Hofmann Holz Jäger Jahn " +
            "Jordan Kern Kessler Kirchner Klose Knoll Koller Kramer Kraus Kunz Lindner Löffler Maurer Meier Merkel Neuhaus Opitz Otto " +
            "Pfeiffer Ritter Rösch Sauer Schäfer Schmitt Schreiber Schubert Seifert Simon Stein Thiel Ullrich Vogt Voigt Wegner Weiss " +
            "Wendt Wolff Zander Ziegler Zimmer Von Hagen Von Berg Von Stein").split(" "),
        "Francia" to ("Adam Aubert Barbier Baron Barre Benoit Berger Besson Blanchard Bourgeois Brun Brunet Carlier Charles Charpentier " +
            "Chauvin Colin Collet Cousin Dacosta Daniel Delaunay Deschamps Dufour Dupuis Fabre Fleury Gaillard Gilbert Giraud Guillot " +
            "Guyot Hamon Hubert Jacob Jean Labbe Lacroix Lebrun Leclerc Leclercq Lecomte Lemoine Leroux Lucas Maillard Marchand Marie " +
            "Marty Menard Meunier Michaud Moulin Navarro Olivier Pascal Paris Philippe Picard Pierre Poirier Prevost Rey Rolland Royer " +
            "Schmitt Tessier Thibault Traore Vidal Weber Le Gall Le Goff Le Roux De La Haye").split(" "),
        "Brasile" to ("Abreu Albuquerque Amaral Azevedo Barros Bastos Borges Braga Bueno Camargo Cunha Duarte Figueiredo Franco Gaspar " +
            "Guimaraes Henrique Jesus Leal Leite Magalhaes Maia Matos Melo Miranda Neves Novaes Pacheco Pimentel Prado Ramalho Reis " +
            "Rangel Sampaio Sá Salgado Sena Simoes Tavora Torres Valente Vasconcelos Xavier Da Silva Da Costa Da Cruz Dos Santos " +
            "Dos Reis Do Nascimento De Souza De Oliveira De Lima De Paula De Jesus Da Rocha Da Luz Santos Silva Souza Pereira Gomes " +
            "Lima Alves Nogueira Cordeiro Furtado Lacerda Bandeira Saraiva Arruda Domingues Duarte").split(" "),
        "Argentina" to ("Aguilera Aquino Arce Avalos Baez Barrios Bravo Bustamante Campos Cano Carrasco Castillo Cejas Chavez Coria Cruz " +
            "Dellacasa Escobar Espindola Fernandez Franco Frias Gallo Garay Heredia Ibarra Iglesias Insaurralde Leiva Lescano Maidana " +
            "Maldonado Medina Mendoza Miranda Montenegro Navarro Ocampo Olivera Paredes Pizarro Quinteros Ramos Reyes Rivero Robledo " +
            "Rolon Salvatierra Sandoval Sequeira Soria Tello Toledo Valdez Varela Vazquez Velazquez Villagra Zabala Zarate " +
            "De La Vega De Paul De La Torre Del Castillo De Los Santos Di Maria Di Stefano Dos Santos").split(" "),
        "Portogallo" to ("Abrantes Aguiar Alves Amaral Ameixa Andrade Araujo Azevedo Bastos Batista Belo Borges Braga Bras Cabral " +
            "Camacho Campos Casimiro Castro Cruz Dias Domingues Esteves Faustino Figueiredo Freitas Garcia Guedes Henriques Jesus Lima " +
            "Macedo Machado Maia Medeiros Melo Miranda Mota Neto Noronha Paiva Peixoto Quaresma Ramalho Ramos Reis Salgado Sampaio " +
            "Sequeira Silveira Teles Valente Vaz Viana Xavier Da Silva Da Costa Da Cruz Dos Santos Do Vale Da Fonseca Dos Reis").split(" "),
        "Olanda" to ("Aarts Baars Bosman Boon Brands Claassen Coenen De Graaf De Groot De Haan De Wit De Ruiter Dijk Driessen Evers Gerritsen " +
            "Haan Hermans Jacobs Kamp Kemper Koster Kramer Lammers Linden Meijers Mol Nijhuis Oosterhuis Peeters Pol Rademaker Roos Schut " +
            "Slot Smits Stam Stokman Storm Terpstra Thijssen Veldhuis Verbeek Verhoef Visscher Vink Vroom Wolters Zijlstra " +
            "Van Beek Van Dam Van Dongen Van Gils Van Hout Van Rijn Van der Linden Van der Heijden").split(" "),
        "Belgio" to ("Adriaens Baert Beckers Bertrand Boone Brasseur Cornelis Dams Declercq Dekker Delvaux Dewulf Dierickx Etienne Francois " +
            "Gielen Goffin Hendrickx Huybrechts Lenaerts Lemmens Leroy Maertens Mathieu Moens Naessens Noel Pirotte Poncelet Raes Remy " +
            "Roels Rousseau Segers Servais Simons Stassen Thijs Vandamme Vandenbroeck Verhaegen Verlinden Vermeersch Wauters Wuyts " +
            "Van Acker Van Hecke Van Looy Van Gorp De Backer De Bruyne De Clercq De Cock De Wolf").split(" "),
        "Croazia" to ("Antic Bakic Banovic Bilic Bosnjak Brajkovic Cavar Crnjak Cuk Dukic Filipovic Galic Glavas Jelic Jurkovic Kolar " +
            "Kos Kralj Kristic Kuzmanovic Lukic Majstorovic Matijevic Medved Miletic Mlinaric Music Orsic Palac Pejic Perisic " +
            "Pranjic Rajkovic Ruzic Sertic Sipos Sunjic Tadic Tolic Vlasic Vrdoljak Zagar Zekic Zovko").split(" "),
        "Polonia" to ("Adamczyk Andrzejewski Baran Bielecki Borkowski Brzezinski Chmielewski Cieslak Czarnecki Duda Gajewski Glowacki " +
            "Gorski Jasinski Kaczmarek Kolodziej Konieczny Kubiak Laskowski Lis Maciejewski Marciniak Mroz Musial Nowacki Ostrowski " +
            "Pietrzak Rutkowski Sadowski Sikora Sobczak Sokolowski Stachowiak Szczepanski Szulc Tomaszewski Urban Walczak Wasilewski " +
            "Witkowski Wlodarczyk Zajac Zawadzki Zalewski").split(" "),
        "Serbia" to ("Aleksic Arsic Babic Bogdanovic Bozic Cvetkovic Damjanovic Dimitrijevic Filipovic Gajic Gavrilovic Grujic Ivanovic " +
            "Jevtic Kovacevic Knezevic Lukic Maksimovic Matic Mihajlovic Mirkovic Novakovic Obradovic Pantic Perovic Radic Rakic " +
            "Radosavljevic Spasic Stefanovic Stevanovic Tomic Trifunovic Vukovic Vuckovic Zdravkovic Zlatkovic").split(" "),
        "Stati Uniti" to ("Bailey Barnes Bennett Brown Bryant Burns Butler Coleman Cole Diaz Foster Gibson Gray Griffin Hayes Henderson " +
            "Hughes Jenkins Kelly Kennedy Long Marshall Myers Owens Patterson Perry Powell Price Reynolds Russell Sanders Simmons " +
            "Stevens Sullivan Tucker Washington Watson West Wood Woods Alexander Bishop Cunningham Dixon Fisher Franklin Fuller Hamilton " +
            "Harper Hawkins Hudson Hunt Jordan Knight Lawrence Mason Nichols Ortiz Palmer Pierce Reyes Rice Shaw Snyder Spencer " +
            "Warren Webb Wells Wheeler").split(" "),
        "Giappone" to ("Arai Fukuyama Furukawa Harada Hasegawa Hirano Hoshino Ichikawa Iida Imai Inagaki Ishida Ishii Iwasaki Kaneko " +
            "Kikuchi Kinoshita Kojima Komatsu Kubo Kuroda Masuda Matsuda Matsui Miyamoto Miyazaki Mizuno Nagai Nakagawa Nakajima " +
            "Nakano Nishida Noguchi Ohashi Okazaki Onishi Ono Sakurai Sano Sasaki Seki Shimada Sugawara Sugiyama Takagi Takeda Tamura " +
            "Taniguchi Tomita Uchida Ueno Wada Yamaguchi Yamashita Yokoyama Yoshikawa").split(" "),
        "Marocco" to ("Abbassi Akhannouch Alami Amine Aouad Bakkali Bencheikh Benmoussa Bouazza Boukhari Chakir Dahbi Derraz Echchaoui " +
            "El Fassi El Kadiri El Khatib El Mouden El Yazidi Faraj Ghazouani Hajji Hamdaoui Kabbaj Lamrani Lazrak Mekouar Mernissi " +
            "Moussaoui Ouali Rahmouni Slaoui Sqalli Tahiri Zahraoui Zniber").split(" "),
        "Turchia" to ("Acar Akgun Aksu Alkan Altun Avci Aydogan Balci Bayram Bozkurt Cakir Coskun Demirci Duman Ekinci Ergin Gok Gulec " +
            "Isik Kahraman Kaplan Karaaslan Kocak Kose Metin Ozer Ozkaya Sezer Sen Tuncer Turan Uysal Yalcin Yaman Yazici Yigit Yucel Zengin").split(" "),
        "Scozia" to ("Anderson Baird Black Brodie Buchanan Burns Cairns Calder Carmichael Colquhoun Crawford Dalziel Drummond Dunbar " +
            "Elliot Forbes Gordon Gunn Hay Hunter Irvine Johnston Keith Lindsay Lyon MacGregor Mackenzie MacKinnon MacLeod Menzies " +
            "Morrison Napier Ogilvie Rae Rennie Scott Spence Sutherland Taylor Wallace Watt Wilson Young").split(" "),
        "Grecia" to ("Alevras Anastasiou Andreou Apostolou Athanasiou Bakas Charalambous Chatzis Dalakis Daskalakis Diamantis Drosos " +
            "Efthymiou Fotiou Galanis Giannakis Giannopoulos Kalogeras Karamanlis Katsaros Kokkinos Kolokotronis Kyriakou Lambrou " +
            "Manolis Michailidis Mitsos Moraitis Nikolopoulos Ntinos Panayotou Pavlidis Petrakis Sarris Siskos Spyropoulos Tsakiris Vlachos Zografos").split(" "),
        "Svizzera" to ("Aebi Amstutz Bachmann Berger Bieri Blaser Bucher Burri Christen Dubois Egger Etter Fankhauser Fuchs Gasser Hess " +
            "Hofmann Jaggi Kaufmann Koch Lehmann Luthi Marti Mathys Michel Muller Niederberger Odermatt Portmann Ritter Rohrer Rutz " +
            "Schaer Schumacher Stalder Studer Suter Tschopp Vogel Wenger Zbinden Zurcher").split(" "),
        "Austria" to ("Auer Aigner Bruckner Dorfer Eibl Fink Fritz Gasser Haider Hauser Holzer Hutter Kaindl Koller Kremser Kofler " +
            "Lackner Mair Mandl Neuner Oberhofer Penz Posch Rainer Resch Riedl Schober Stocker Strasser Thaler Wallner Weiss Wieser Zechner").split(" "),
        "Danimarca" to ("Albertsen Bak Bruun Clausen Damgaard Dalgaard Frederiksen Friis Graversen Holm Holst Hvid Iversen Jakobsen " +
            "Kjaer Knudsen Krogh Laursen Lund Mikkelsen Nygaard Ostergaard Paulsen Riis Schmidt Simonsen Sondergaard Winther").split(" "),
        "Svezia" to ("Abrahamsson Ahlberg Alm Axelsson Blom Bergstrom Danielsson Ek Engstrom Forsberg Fransson Hedlund Holmberg Isaksson " +
            "Jakobsson Lund Lundgren Mattsson Nordin Norberg Nyberg Samuelsson Sjoberg Strand Wallin Wikstrom Ostlund").split(" "),
        "Norvegia" to ("Aasen Berge Bakke Bjerke Brekke Dalen Engen Evensen Fjeld Gundersen Haugland Holm Isaksen Knutsen Lund Moen " +
            "Myhre Nygard Paulsen Rasmussen Solberg Strand Sorensen Thorsen Vik Aas").split(" "),
        "Rep. Ceca" to ("Adamek Bartos Blaha Capek Cermak Danek Dostal Havlik Holub Janda Kadlec Krejci Maly Mares Matejka Musil " +
            "Pavlik Plhak Soucek Stanek Strnad Sykora Urban Vacek Vlcek Zeleny Zelenka").split(" "),
        "Ucraina" to ("Antonenko Bilyk Boichuk Chernenko Danylenko Dmytrenko Fedorenko Gavrilyuk Hrytsenko Ivanenko Karpenko Kharchenko " +
            "Kotenko Kuzmenko Lytvynenko Mazur Mykhailenko Panchenko Pavlenko Romanenko Sydorenko Tymoshenko Vasylenko Zinchenko").split(" "),
        "Uruguay" to ("Abreu Alonso Alvez Barreto Bentancor Bonilla Cardozo Correa Da Silva Delgado Ferreira Fleitas Gadea Hernandez " +
            "Ledesma Machado Maciel Olivera Pintos Pose Retamar Sellanes Tabarez Vera Viera Zeballos").split(" "),
        "Cile" to ("Aguilera Alarcon Arriagada Bravo Cabrera Carrasco Cortes Escobar Figueroa Gallardo Henriquez Ibarra Jara Lagos " +
            "Mella Meza Miranda Navarrete Orellana Pinto Poblete Riquelme Saavedra Salinas Toro Vergara Vidal Zuniga").split(" "),
        "Colombia" to ("Acosta Aguirre Angulo Arboleda Bedoya Caicedo Cardona Cordoba Echeverry Gaviria Giraldo Henao Lozano Mejia " +
            "Montoya Obando Ospina Osorio Pineda Quintero Restrepo Rios Salazar Tovar Uribe Velez Zapata").split(" "),
        "Paraguay" to ("Aquino Aranda Arevalo Barrios Bogado Britez Cabanas Centurion Cristaldo Duarte Escobar Fretes Gamarra Insfran " +
            "Lezcano Marecos Nunez Ocampos Ovelar Paniagua Portillo Riveros Samudio Torres Valdez Vazquez Zarza").split(" "),
        "Perù" to ("Abanto Aguilar Alarcon Arce Bustamante Cabrera Calderon Carrillo Castro Chuquihuaman Condori Cueva Delgado Farfan " +
            "Guevara Huaman Inca Lopez Medina Paredes Poma Pizarro Rivera Rodriguez Silva Soto Tello Valdivia Yupanqui Zevallos").split(" "),
        "Ecuador" to ("Aguirre Alcivar Arboleda Bravo Caicedo Cevallos Cortez Espinosa Gallardo Intriago Jaramillo Lara Loor Merchan " +
            "Montano Mora Naranjo Obando Paredes Pazmino Quiroz Reasco Salazar Tenorio Viteri Yepez Zurita").split(" "),
        "Messico" to ("Acosta Aguirre Alvarado Arellano Avila Barrera Cabrera Campos Cardenas Carrillo Cervantes Chavez Delgado Dominguez " +
            "Espinosa Estrada Fernandez Fuentes Guerrero Herrera Ibarra Juarez Lara Luna Medina Mejia Mora Munoz Navarro Nunez Ochoa " +
            "Orozco Pacheco Padilla Rangel Rios Rojas Salazar Santiago Soto Valdez Vega Zamora").split(" "),
        "Senegal" to ("Badji Ba Bathily Bousso Camara Cissokho Coly Dabo Dem Diatta Dieye Diagne Diedhiou Dramé Gaye Gomis Keita Kouyate " +
            "Loum Mbodj Mendy Ndoye Niane Samb Sane Sagna Sambou Sonko Tall Wade").split(" "),
        "Nigeria" to ("Adeleke Adewale Afolabi Aina Akinola Aliyu Anyanwu Babatunde Chinedu Danjuma Emenike Eyo Ezekiel Fashola Giwa " +
            "Idowu Igwe Kalu Lawal Madu Musa Nwankwo Odion Ogbu Okoro Olaniyan Oyelaran Shehu Suleiman Udoh Yakubu").split(" "),
        "Camerun" to ("Abanda Aboubakar Akono Bekolo Biya Bikoko Bile Djoum Ebogo Ekotto Enow Fotso Kamga Kamdem Mbock Mbida Meka Mfou " +
            "Ndi Nganou Njoh Nkodo Ondoa Tchuente Tsala Wango Zambo").split(" "),
        "Costa d'Avorio" to ("Adingra Aka Amani Assi Bah Bailly Boni Coulibaly Dje Dosso Fadiga Gbagbo Guei Kacou Keita Kouadio Kouakou " +
            "Kra Lago Meite Niamien Ouedraogo Sery Soro Tape Tiene Yapi Zadi").split(" "),
        "Ghana" to ("Abdul Adjei Adu Afriyie Agyei Akoto Amankwah Ampofo Annan Armah Asare Baah Bempah Dadzie Duah Fordjour Gyamfi " +
            "Kumi Larbi Obeng Okyere Oppong Quaye Tetteh Yawson Zakari").split(" "),
        "Egitto" to ("Abbas Abdallah Adel Amer Anwar Attia Badawi Barakat Darwish Eid Farouk Gaber Ghanem Hamdy Hussein Ismail " +
            "Khalil Lotfy Mansour Metwally Morsy Rashad Salem Samir Sayed Sherif Tawfik Wahba Zayed").split(" "),
        "Algeria" to ("Abdi Aissa Belaid Belhadj Benmohamed Bouchama Boukhalfa Cherfi Debbah Djaballah Guerfi Hadjadj Kaci Larbi Lounis " +
            "Merabet Messaoudi Naceri Ouali Rahim Sahraoui Yahiaoui").split(" "),
        "Corea del Sud" to ("Baek Bae Byun Choe Chung Gu Heo Hyun Im Jo Jin Ju Kwak Maeng Min Moon Nam No Paik Ryu Shim Sung Woo Yang Yeo Yu").split(" "),
        "Australia" to ("Anderson Baker Bell Campbell Clark Cooper Davies Edwards Evans Fraser Gibson Graham Hall Hill Jackson Kennedy " +
            "Lawson McDonald Miller Morgan Murray O'Brien O'Connor Patel Reid Roberts Ross Stewart Sullivan Thompson Turner Watson Wood").split(" "),
        "Cina" to ("Bai Cheng Dai Fan Fu Gu Hou Jia Kong Lei Liao Lu Meng Mo Niu Pei Qian Qin Qiu Ren Shao Shen Shi Tan Wan Wei Xia Xiong Yan Yao Yin Zhong Zou Bao Bi Cen Chang Ding Duan Fang Fei Gong Guan Hao He Jin Kang Ling Mei Ning Ou Qi Rong Su Wen Yue Zang Zhen Zhuang").split(" "),
        "Russia" to ("Abramov Afanasiev Antonov Belov Blinov Borisov Bykov Denisov Dmitriev Efimov Filippov Frolov Gavrilov Gerasimov " +
            "Grigoriev Ilyin Kalinin Karpov Kiselev Komarov Kondratiev Korolev Krylov Larionov Maksimov Medvedev Nikitin Ovchinnikov " +
            "Panov Romanov Safonov Sergeev Sidorov Tarasov Titov Ushakov Vinogradov Yakovlev Zaitsev Zakharov Aksenov Bogdanov Burov Chernov Dorofeev Evdokimov Fomin Golubev Isaev Kolesnikov Lazarev Mironov Nazarov Rybakov Samoilov").split(" ")
    )
}
