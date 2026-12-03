package com.museo.egipto.data

import com.museo.egipto.R

/**
 * Contenido educativo del museo.
 *  - 3 salas temáticas × 5 artículos, cada uno adaptado a niños, adolescentes y adultos.
 *  - 33 imágenes de alta resolución (11 por sala, Wikimedia Commons / The Met Open Access),
 *    todas con audiodescripción detallada.
 *  - 15 pistas de audio (5 por sala) + narración por voz sintetizada de cada artículo.
 *  - 6 documentales + 1 video local de bienvenida.
 */
object ContenidoMuseo {

    private const val MUSEO_ARTE_METROPOLITANO = "The Metropolitan Museum of Art (CC0) vía Wikimedia Commons"
    private const val DOMINIO_PUBLICO = "Dominio público vía Wikimedia Commons"

    // =====================================================================================
    // SALA 1 · VIDA COTIDIANA
    // =====================================================================================
    private val agricultura = Articulo(
        id = "vc_agricultura",
        titulo = "El Nilo y la agricultura",
        periodo = "c. 3100 – 30 a. C.",
        contenido = EdadTexto(
            ninos = "El río Nilo era el mejor amigo de los egipcios. Cada verano se desbordaba y, al bajar, dejaba un lodo negro muy rico. ¡En ese lodo sembraban trigo para el pan y cebada para la cerveza! Los campesinos araban con vacas, sembraban a mano y cosechaban con hoces. Si el Nilo crecía poco, había hambre; si crecía demasiado, inundaba las casas.",
            adolescentes = "Egipto era, como escribió Heródoto, «un don del Nilo». El año agrícola tenía tres estaciones: Ajet (inundación), Peret (siembra y crecimiento) y Shemu (cosecha). Al retirarse el agua quedaba limo fértil donde se cultivaba trigo, cebada, lino para tejer y papiro. Los campesinos usaban arados tirados por bueyes, hoces con dientes de sílex y el shaduf, una palanca con contrapeso para subir agua a los canales. Gran parte de la cosecha se entregaba como impuesto al faraón y a los templos.",
            adultos = "La economía egipcia fue esencialmente agraria y redistributiva. La altura de la crecida se medía en nilómetros y servía para calcular el impuesto en grano, que la administración almacenaba en graneros estatales y de templos. Ese excedente sostenía a escribas, sacerdotes, artesanos y a las cuadrillas que construían monumentos. Las escenas de las tumbas de Najt y Sennedyem no son simples retratos del campo: tienen una función mágica, pues aseguraban al difunto el sustento eterno en el Campo de Juncos (Sejet-Iaru), un paraíso agrícola que reproducía idealmente el valle del Nilo. Una crecida insuficiente durante varios años está vinculada a crisis como el final del Reino Antiguo."
        ),
        datoImportante = listOf(
            "Kemet, «la tierra negra», era el nombre que los egipcios daban a su país.",
            "Tres estaciones de cuatro meses: inundación, siembra y cosecha.",
            "El shaduf permitía regar campos situados por encima del nivel del río.",
            "El grano funcionaba como medio de pago antes de que existiera la moneda."
        ),
        datoCurioso = "El Año Nuevo egipcio coincidía con la crecida, cuando la estrella Sirio volvía a verse en el cielo justo antes del amanecer.",
        imagenes = listOf(
            MuseoImagen(
                "Maler_der_Grabkammer_des_Sennudem_001.jpg", "Sennedyem arando la tierra",
                "Pintura mural de la cámara funeraria de Sennedyem, hacia el año 1200 antes de Cristo. Sobre un fondo amarillo dorado, un hombre vestido con un faldellín blanco guía un arado de madera tirado por dos vacas con manchas blancas y negras. Detrás de él, una mujer con vestido blanco y peluca negra lanza semillas sobre la tierra. Debajo corre una franja azul que representa un canal de agua. Las figuras se ven de perfil, con los hombros de frente, siguiendo las reglas del arte egipcio.",
                DOMINIO_PUBLICO
            ),
            MuseoImagen(
                "Agricultural_Scenes,_Tomb_of_Nakht_MET_DT306954.jpg", "Escenas agrícolas de la tumba de Najt",
                "Facsímil pintado de la capilla de Najt en Tebas. La pared se organiza en franjas horizontales, como una historieta. En ellas se ven campesinos arando con bueyes, otros sembrando, segando el trigo con hoces y aventando el grano con palas para separarlo de la paja. A un lado, Najt, de mayor tamaño, supervisa el trabajo sentado bajo un toldo. Predominan los tonos ocres, blancos y verdes.",
                MUSEO_ARTE_METROPOLITANO
            )
        )
    )

    private val familia = Articulo(
        id = "vc_familia",
        titulo = "La familia y el hogar",
        periodo = "Reino Nuevo, c. 1550 – 1070 a. C.",
        contenido = EdadTexto(
            ninos = "En Egipto las familias eran muy unidas. Los papás, los hijos y a veces los abuelos vivían juntos en casas de adobe, que se mantenían frescas en el calor. Los niños jugaban con pelotas, muñecas, trompos y animales de madera. ¡También tenían mascotas, como gatos, perros y hasta monos! Las mujeres podían tener sus propias cosas y hacer negocios.",
            adolescentes = "La familia nuclear era la base de la sociedad. Las casas eran de adobe con techos planos, donde se dormía en las noches calurosas. Los matrimonios solían acordarse entre familias, pero el arte muestra parejas afectuosas tomadas de la mano. Las mujeres egipcias tenían derechos poco comunes en la Antigüedad: podían heredar, poseer tierras, firmar contratos y divorciarse. Los niños aprendían el oficio de sus padres, y solo unos pocos iban a la «casa de la vida» para formarse como escribas.",
            adultos = "Los registros de Deir el-Medina, el poblado de los artesanos de las tumbas reales, permiten reconstruir con detalle la vida doméstica: casas en hilera de unos 70 m², contratos, préstamos, quejas, listas de lavandería e incluso registros de ausencias laborales por enfermedad o por «fermentar cerveza». Jurídicamente, la mujer conservaba los bienes aportados al matrimonio y un tercio de los bienes comunes en caso de divorcio. La iconografía funeraria idealiza la familia —la esposa representada a menor escala junto al esposo—, por lo que debe leerse como un modelo social más que como un retrato literal."
        ),
        datoImportante = listOf(
            "Las mujeres podían poseer propiedades, heredar y divorciarse.",
            "El gato era sagrado para la diosa Bastet y muy querido en los hogares.",
            "Deir el-Medina conserva miles de óstracos con textos de la vida diaria.",
            "La pesca y la caza en los pantanos eran actividades familiares de ocio."
        ),
        datoCurioso = "En Deir el-Medina se encontró un registro de asistencia donde un obrero faltó porque «lo picó un escorpión».",
        imagenes = listOf(
            MuseoImagen(
                "Nakht_and_Family_Fishing_and_Fowling,_Tomb_of_Nakht_MET_DT12059.jpg", "Najt y su familia cazando y pescando",
                "Facsímil de una pintura de la tumba de Najt. A la izquierda y a la derecha, dos figuras grandes de Najt de pie sobre ligeras barcas de papiro: en una lanza un bastón arrojadizo contra una bandada de aves que surge de un matorral de papiros; en la otra sostiene un arpón para pescar. Su esposa y sus hijos, más pequeños, lo acompañan y le pasan aves. Abajo, una franja de agua azul en zigzag con peces. Las aves tienen plumas de colores vivos.",
                MUSEO_ARTE_METROPOLITANO
            ),
            MuseoImagen(
                "Sennedjem_and_Iineferti_in_the_Fields_of_Iaru_MET_DT11771.jpg", "Sennedyem e Iineferti en el Campo de Juncos",
                "Facsímil de la pintura de la tumba de Sennedyem. El matrimonio trabaja unido en un paraíso agrícola rodeado por canales azules. En las franjas se ve a la pareja cosechando trigo con hoz, arrancando lino de flores azules y arando con vacas. En la parte inferior crecen palmeras datileras y árboles frutales. En lo alto, la pareja adora a dioses sentados. El fondo es amarillo intenso y las figuras están delineadas en negro.",
                MUSEO_ARTE_METROPOLITANO
            )
        )
    )

    private val alimentacion = Articulo(
        id = "vc_alimentacion",
        titulo = "Alimentación y banquetes",
        periodo = "c. 2600 – 1070 a. C.",
        contenido = EdadTexto(
            ninos = "¿Qué comían los egipcios? ¡Mucho pan y cerveza! La cerveza era espesa y casi no tenía alcohol, así que la tomaban niños y adultos. También comían cebollas, ajos, lentejas, pescado del Nilo, higos, dátiles y miel para endulzar. Las familias ricas hacían grandes fiestas con música, flores y conos de perfume sobre la cabeza.",
            adolescentes = "El pan y la cerveza eran la base de la dieta y también parte del salario: un obrero recibía raciones diarias de ambos. Se cultivaban legumbres, verduras, frutas como el dátil y el higo, y se pescaba en abundancia. La carne de res era cara y se reservaba para fiestas y ofrendas. En los banquetes de la élite, los invitados se sentaban en sillas o esteras, se ungían con perfumes y escuchaban arpistas, laúdes y flautas mientras los sirvientes ofrecían vino, frutas y collares de flores.",
            adultos = "Los análisis de restos de pan y de residuos en jarras confirman técnicas de fermentación avanzadas, con levaduras y cereales malteados. La distribución de raciones de pan y cerveza era la forma básica de remuneración del Estado. En la iconografía funeraria, la mesa de ofrendas y la fórmula «mil panes, mil jarras de cerveza, mil bueyes, mil aves» garantizaba mágicamente el sustento del ka. Las escenas de banquete del Reino Nuevo, como las de Najt, combinan placer terrenal y simbolismo regenerativo: la flor de loto, la música y la embriaguez se asociaban a Hathor y al renacimiento."
        ),
        datoImportante = listOf(
            "Pan y cerveza eran alimento diario y forma de pago.",
            "La miel era el endulzante principal; el azúcar no existía.",
            "Los conos sobre las cabezas en las pinturas podrían ser perfumes o un símbolo de festejo.",
            "La flor de loto azul simbolizaba el renacimiento."
        ),
        datoCurioso = "Se han hallado restos de pan en tumbas con más de 3 000 años de antigüedad.",
        imagenes = listOf(
            MuseoImagen(
                "Nakht_and_his_Wife_Receiving_Offerings,_Tomb_of_Nakht_MET_DT206358.jpg", "Najt y su esposa reciben ofrendas",
                "Facsímil de la tumba de Najt. A la izquierda, Najt y su esposa aparecen sentados y de mayor tamaño. Frente a ellos se amontona una gran mesa de ofrendas con panes redondos y alargados, racimos de uvas, higos, pepinos, piezas de carne, aves y jarras de cerveza y vino, adornadas con flores de loto. Hileras de personas más pequeñas avanzan desde la derecha cargando más alimentos. El fondo es blanco grisáceo y los colores son rojos, ocres, verdes y azules.",
                MUSEO_ARTE_METROPOLITANO
            ),
            MuseoImagen(
                "Banquet_Scene_with_Musicians,_Tomb_of_Nakht_MET_LC-15_5_19j-k_EGDP028769.jpg", "Banquete con músicos",
                "Facsímil de la escena de banquete de la tumba de Najt. En la franja superior, invitadas elegantemente vestidas de blanco, con pelucas negras y conos sobre la cabeza, se sientan en fila y se ofrecen flores de loto. Abajo, un arpista sentado toca un arpa arqueada, mientras otras figuras tocan instrumentos y sirven a los invitados. Las figuras se superponen ligeramente para indicar que están una al lado de otra.",
                MUSEO_ARTE_METROPOLITANO
            )
        )
    )

    private val ocio = Articulo(
        id = "vc_ocio",
        titulo = "Música, juegos y fiestas",
        periodo = "c. 3000 – 30 a. C.",
        contenido = EdadTexto(
            ninos = "¡A los egipcios les encantaba divertirse! Tocaban arpas, flautas, tambores y sonajas llamadas sistros. Bailaban en las fiestas de los dioses y jugaban senet, un juego de mesa de 30 casillas parecido a una carrera de fichas. Los niños jugaban a la cuerda, a las luchas y con canicas de barro.",
            adolescentes = "La música acompañaba el trabajo, las fiestas religiosas y los banquetes. Había arpas, laúdes, liras, flautas dobles, panderos y el sistro, un sonajero metálico sagrado de la diosa Hathor. El senet, uno de los juegos de mesa más antiguos del mundo, tenía 30 casillas; con el tiempo, avanzar en el tablero llegó a simbolizar el viaje del alma hacia el más allá. Otro juego popular era el mehen, con forma de serpiente enroscada. En fiestas como la Bella Fiesta del Valle, las familias visitaban las tumbas de sus antepasados con comida y música.",
            adultos = "La organología egipcia se conoce por instrumentos conservados, representaciones y textos: arpas de diversos tipos, laúdes de mástil largo introducidos en el Reino Nuevo, la flauta oblicua de caña (antecesora del ney) y percusiones de marco. No se ha conservado notación musical descifrable, por lo que cualquier reconstrucción —incluidas las de esta sala— es interpretativa. Las músicas de templo, frecuentemente mujeres de la élite con títulos como «cantora de Amón», tenían un papel ritual. El senet pasó de ser pasatiempo a juego ritual: el capítulo 17 del Libro de los Muertos alude al difunto jugando senet, y Tutankamón fue enterrado con varios tableros."
        ),
        datoImportante = listOf(
            "El sistro se agitaba para calmar a los dioses y alejar el mal.",
            "El senet se jugó durante más de 2 000 años.",
            "Las músicas profesionales podían pertenecer a templos importantes.",
            "No se conserva una partitura egipcia descifrada."
        ),
        datoCurioso = "Algunos tableros de senet tenían un cajón para guardar las fichas, ¡como los juegos de mesa modernos!",
        imagenes = listOf(
            MuseoImagen(
                "Tomb_of_Nacht,_3_musicians.jpg", "Las tres músicas de la tumba de Najt",
                "Pintura de la tumba de Najt con tres mujeres músicas de pie, una junto a otra. La de la izquierda toca una flauta doble; la del centro, casi desnuda y con un cinturón de cuentas, sostiene un laúd y gira la cabeza hacia atrás como si bailara; la de la derecha toca un arpa vertical. Las tres llevan largas pelucas negras, collares de colores, pendientes y un cono perfumado sobre la cabeza. Sus vestidos blancos son tan finos que se transparentan.",
                DOMINIO_PUBLICO
            )
        )
    )

    private val oficios = Articulo(
        id = "vc_oficios",
        titulo = "Oficios, escribas y escritura",
        periodo = "c. 3200 a. C. – 394 d. C.",
        contenido = EdadTexto(
            ninos = "En Egipto había muchos trabajos: carpinteros, joyeros, alfareros, panaderos, pescadores ¡y escribas! Los escribas sabían leer y escribir jeroglíficos, unos dibujitos que representan sonidos e ideas. Había más de 700 signos. Escribían con pinceles de junco sobre papiro, un papel hecho con una planta del Nilo.",
            adolescentes = "Los artesanos trabajaban en talleres del Estado y de los templos: metalurgos fundían cobre y bronce con fuelles de pie, joyeros perforaban cuentas de piedras preciosas y carpinteros fabricaban muebles y sarcófagos. Los escribas eran una élite: estudiaban años para dominar los jeroglíficos y la escritura hierática, más rápida. Llevaban la contabilidad de las cosechas, los impuestos y las obras. La Piedra de Rosetta, con un mismo decreto en jeroglífico, demótico y griego, permitió a Jean-François Champollion descifrar los jeroglíficos en 1822.",
            adultos = "La escritura jeroglífica combina fonogramas (uni, bi y triconsonánticos), logogramas y determinativos sin valor fonético que precisan el sentido. Coexistió con la hierática, cursiva usada en papiros administrativos, y desde el siglo VII a. C. con el demótico. Se estima que la alfabetización no superaba un pequeño porcentaje de la población, lo que convertía al escriba en pieza central del aparato estatal; textos escolares como la «Sátira de los oficios» exaltan su profesión frente a los trabajos manuales. La Piedra de Rosetta conserva el decreto de Menfis de 196 a. C. a favor de Ptolomeo V; el último jeroglífico datado, en Filé, es del año 394 d. C."
        ),
        datoImportante = listOf(
            "Los jeroglíficos podían leerse de derecha a izquierda, de izquierda a derecha o en columnas.",
            "Los nombres de los reyes se escribían dentro de un óvalo llamado cartucho.",
            "La paleta del escriba tenía tinta negra (hollín) y roja (ocre).",
            "Champollion anunció su desciframiento en 1822."
        ),
        datoCurioso = "La palabra «papel» viene de «papiro», el soporte de escritura inventado en Egipto.",
        imagenes = listOf(
            MuseoImagen(
                "Craftsmen,_Tomb_of_Nebamun_and_Ipuky_MET_DT10888.jpg", "Artesanos de la tumba de Nebamón e Ipuki",
                "Facsímil alargado de una pared con dos franjas de artesanos trabajando. Unos joyeros sentados perforan cuentas con taladros de arco y ensartan collares; otros pesan metales en una balanza. A la derecha, carpinteros dan forma con azuelas y sierras a un gran santuario de madera. Los obreros, de piel rojiza y faldellines blancos, aparecen inclinados o en cuclillas, concentrados en su tarea.",
                MUSEO_ARTE_METROPOLITANO
            ),
            MuseoImagen(
                "Casting_Metal,_Tomb_of_Rekhmire_MET_33.8.5_EGDP017259.jpg", "Fundición de metal en la tumba de Rejmira",
                "Facsímil de la tumba del visir Rejmira. Unos obreros pisan fuelles de cuero, uno con cada pie, para avivar un fuego donde se calientan crisoles. Otros, con varas, levantan los crisoles y vierten el metal fundido a través de embudos en moldes para fabricar las puertas de bronce de un templo. Se ven montones de carbón y lingotes. Las figuras trabajan en sincronía, como en una cadena de producción.",
                MUSEO_ARTE_METROPOLITANO
            ),
            MuseoImagen(
                "Seated_scribe_with_papyrus_scroll_Louvre.JPG", "Escriba sentado con rollo de papiro",
                "Fotografía de una escultura de piedra oscura, diorita, del Museo del Louvre. Un escriba está sentado con las piernas cruzadas sobre una base. Sobre su regazo, tensado por el faldellín, tiene un rollo de papiro desplegado. Su postura es serena, con la espalda recta y la mirada al frente. La superficie pulida brilla bajo la luz del museo. Es del Reino Nuevo, entre 1295 y 1069 antes de Cristo.",
                "Janmad, CC BY 3.0, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Rosetta_Stone.JPG", "La Piedra de Rosetta",
                "Fotografía de la Piedra de Rosetta en el Museo Británico: una losa de granodiorita gris oscura, con la parte superior rota de forma irregular. Su cara está cubierta por tres bloques de texto grabado: arriba, jeroglíficos; en medio, escritura demótica; abajo, letras griegas. Las letras están pintadas en tono claro para leerse mejor sobre la piedra oscura.",
                "Hans Hillewaert, CC BY-SA 4.0, vía Wikimedia Commons"
            )
        )
    )

    // =====================================================================================
    // SALA 2 · ARQUITECTURA
    // =====================================================================================
    private val guiza = Articulo(
        id = "ar_guiza",
        titulo = "Las pirámides de Guiza",
        periodo = "IV dinastía, c. 2560 – 2500 a. C.",
        contenido = EdadTexto(
            ninos = "Las pirámides de Guiza son tumbas gigantes de tres faraones: Keops, Kefrén y Micerinos. ¡La Gran Pirámide de Keops es tan alta como un edificio de 45 pisos! La construyeron con más de dos millones de bloques de piedra. No la hicieron esclavos: la levantaron miles de trabajadores que recibían comida, casa y atención médica.",
            adolescentes = "La Gran Pirámide, construida para Keops (Jufu) hacia 2560 a. C., medía unos 146 metros y fue la estructura más alta hecha por humanos durante casi 4 000 años. Su arquitecto pudo ser Hemiunu. Se calcula que se usaron unos 2,3 millones de bloques de caliza y granito. Las excavaciones del poblado de los trabajadores, con panaderías y tumbas propias, demuestran que eran equipos organizados y bien alimentados, no esclavos. Originalmente estaba cubierta de caliza blanca pulida que brillaba al sol.",
            adultos = "El complejo de Guiza integra pirámide, templo funerario, calzada y templo del valle, articulando el culto real. La precisión de la pirámide de Keops es notable: sus lados se orientan a los puntos cardinales con un error de fracciones de grado. El Diario de Merer, hallado en Wadi al-Jarf, documenta el transporte fluvial de caliza de Tura en tiempos de Keops, y las excavaciones de Mark Lehner y Zahi Hawass en Heit el-Ghurab revelaron la logística de raciones y viviendas. El método exacto de elevación —rampas rectas, en zigzag, envolventes o internas— sigue debatiéndose; probablemente se combinaron varias soluciones."
        ),
        datoImportante = listOf(
            "Es la única de las siete maravillas del mundo antiguo que sigue en pie.",
            "Altura original: unos 146 m; actual: cerca de 139 m.",
            "Los obreros firmaban grafitis con los nombres de sus cuadrillas.",
            "El revestimiento blanco fue reutilizado en construcciones medievales de El Cairo."
        ),
        datoCurioso = "Algunas cuadrillas de obreros se llamaban a sí mismas con nombres como «Amigos de Keops».",
        imagenes = listOf(
            MuseoImagen(
                "All_Gizah_Pyramids.jpg", "Las pirámides de Guiza",
                "Fotografía panorámica de las tres grandes pirámides de Guiza vistas desde el desierto bajo un cielo azul muy claro. De izquierda a derecha se alinean pirámides de distintos tamaños; delante de las mayores aparecen tres pirámides pequeñas de las reinas. La arena es de color beige y las pirámides tienen tonos dorados. Su perfil escalonado se distingue por la erosión de los bloques.",
                "Ricardo Liberato, CC BY-SA 2.0, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Great_Pyramid_of_Giza_-_20080716a.jpg", "La Gran Pirámide de Keops",
                "Fotografía de la Gran Pirámide de Keops desde su base. Las hileras de enormes bloques de piedra caliza forman escalones visibles que suben en diagonal hacia la cima. Las piedras tienen tonos crema y marrón claro, con bordes desgastados. El cielo es azul y la escala de la construcción hace que todo parezca inmenso.",
                "Barcex, CC BY-SA 3.0, vía Wikimedia Commons"
            )
        )
    )

    private val djoser = Articulo(
        id = "ar_djoser",
        titulo = "De la mastaba a la pirámide",
        periodo = "III dinastía, c. 2670 a. C.",
        contenido = EdadTexto(
            ninos = "Antes de las pirámides, los egipcios enterraban a sus reyes bajo bancos de adobe llamados mastabas. Un arquitecto genial, Imhotep, tuvo una idea: ¡poner seis mastabas una encima de otra! Así nació la primera pirámide, la del rey Djoser, que parece una escalera gigante hacia el cielo.",
            adolescentes = "Las primeras tumbas reales eran mastabas, estructuras rectangulares de adobe. Hacia 2670 a. C., el arquitecto Imhotep diseñó para el rey Djoser, en Saqqara, una pirámide escalonada de seis niveles: el primer gran edificio de piedra tallada de la historia. Después, el faraón Snefru experimentó en Meidum y Dahshur, con la Pirámide Acodada —que cambia de ángulo a media altura— y la Pirámide Roja, la primera de caras lisas. Mientras tanto, el adobe siguió siendo el material de casas, palacios y murallas.",
            adultos = "El complejo de Djoser en Saqqara traslada a la piedra caliza formas propias de la arquitectura en materiales perecederos: columnas fasciculadas que imitan haces de juncos, techos que reproducen troncos y fachadas de palacio con nichos. La pirámide se construyó en varias fases, ampliando una mastaba inicial hasta seis escalones de unos 60 m de altura. Imhotep fue divinizado siglos más tarde como sabio y sanador. La evolución hacia la pirámide verdadera bajo Snefru refleja un aprendizaje técnico por ensayo y error, así como el auge del culto solar: la pirámide evoca el montículo primordial y los rayos del sol. El adobe, fabricado con molde, nunca dejó de ser el material principal de la arquitectura doméstica."
        ),
        datoImportante = listOf(
            "Imhotep es el primer arquitecto de la historia conocido por su nombre.",
            "La Pirámide Acodada cambia su inclinación de unos 54° a 43°.",
            "Los ladrillos de adobe se hacían con barro del Nilo, paja y moldes de madera.",
            "Saqqara fue la necrópolis de Menfis, la antigua capital."
        ),
        datoCurioso = "Los ladrillos de adobe se siguen haciendo en Egipto con técnicas casi idénticas a las de hace 3 500 años.",
        imagenes = listOf(
            MuseoImagen(
                "Saqqara_pyramid_ver_2.jpg", "Pirámide escalonada de Djoser en Saqqara",
                "Fotografía de la pirámide escalonada de Djoser bajo un cielo azul. Se ven seis grandes escalones de piedra caliza color arena que disminuyen de tamaño hacia la cima. En la parte inferior hay andamios y estructuras de restauración. El terreno es desértico y llano.",
                "Wikimedia Commons, CC BY-SA 3.0"
            ),
            MuseoImagen(
                "Brickmakers,_Tomb_of_Rekhmire_MET_DT10882.jpg", "Fabricantes de ladrillos en la tumba de Rejmira",
                "Facsímil de una pintura de la tumba del visir Rejmira. Obreros sacan agua de un estanque rodeado de árboles, mezclan barro con azadas, lo colocan en moldes de madera y alinean ladrillos para que se sequen al sol. Otros cargan ladrillos con un yugo sobre los hombros y los suben por una rampa. Un capataz vigila con un bastón. Los obreros tienen piel rojiza y faldellines blancos.",
                MUSEO_ARTE_METROPOLITANO
            )
        )
    )

    private val esfinge = Articulo(
        id = "ar_esfinge",
        titulo = "La Gran Esfinge",
        periodo = "IV dinastía, c. 2500 a. C.",
        contenido = EdadTexto(
            ninos = "La Esfinge tiene cuerpo de león y cabeza de persona. Es como un guardián gigante que cuida las pirámides. ¡Su cuerpo mide tanto como seis autobuses en fila! Durante muchos años la arena la cubrió hasta los hombros y solo se veía su cabeza asomando en el desierto.",
            adolescentes = "La Gran Esfinge de Guiza fue tallada directamente en la roca caliza de la meseta. Mide unos 73 metros de largo y 20 de alto. La mayoría de los egiptólogos la atribuye al faraón Kefrén, cuyo rostro probablemente representa, porque está junto a la calzada de su pirámide. Simbolizaba la fuerza del león unida a la inteligencia del rey. Le falta la nariz, y quedan restos de pintura roja que muestran que originalmente estaba coloreada.",
            adultos = "Es la escultura monolítica más grande del mundo antiguo. Su núcleo se talló al excavar la cantera de la que salieron bloques para los templos adyacentes, lo que respalda su vinculación con el complejo de Kefrén. En el Reino Nuevo fue reinterpretada como imagen de Horemajet, «Horus en el horizonte». Entre sus patas se alza la Estela del Sueño de Tutmosis IV, que narra cómo el príncipe la liberó de la arena tras recibir en sueños la promesa del trono, un texto de clara función legitimadora. Las hipótesis de una antigüedad mucho mayor, basadas en la erosión, no cuentan con aceptación entre los especialistas."
        ),
        datoImportante = listOf(
            "Longitud: unos 73 m; altura: unos 20 m.",
            "Se talló en un solo bloque de roca madre.",
            "La Estela del Sueño de Tutmosis IV está entre sus patas.",
            "Tenía originalmente una barba ritual, de la que se conservan fragmentos en museos."
        ),
        datoCurioso = "Su nariz desapareció hace siglos; una crónica medieval atribuye el daño a un hombre que la consideraba un ídolo.",
        imagenes = listOf(
            MuseoImagen(
                "Great_Sphinx_of_Giza_-_20080716a.jpg", "La Gran Esfinge de Guiza",
                "Fotografía de la Gran Esfinge vista de frente y ligeramente de lado. La colosal escultura de piedra tiene cuerpo de león recostado, con las patas delanteras extendidas, y cabeza humana con el tocado real nemes, cuyas alas caen a los lados del rostro. La nariz está rota. La piedra es de color arena con capas horizontales visibles por la erosión. Detrás, el cielo es azul.",
                "Barcex, CC BY-SA 3.0, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Great_Sphinx_of_Giza_and_Pyramid_of_Cheops.jpg", "La Esfinge y la pirámide de Keops",
                "Fotografía de la Gran Esfinge de perfil, recostada en primer plano, con la silueta triangular de una gran pirámide detrás. La composición muestra la relación entre ambos monumentos en la meseta de Guiza. Los tonos son dorados y beige, y el cielo es claro.",
                "Wikimedia Commons"
            )
        )
    )

    private val karnak = Articulo(
        id = "ar_karnak",
        titulo = "El templo de Karnak",
        periodo = "c. 2000 – 30 a. C.",
        contenido = EdadTexto(
            ninos = "Karnak es uno de los templos más grandes del mundo. ¡Durante 2 000 años, muchos faraones le fueron agregando partes! Su sala más famosa tiene 134 columnas gigantes, tan gruesas que se necesitan varias personas tomadas de la mano para abrazar una. Arriba tienen forma de flores de papiro.",
            adolescentes = "Karnak, la antigua Ipet-sut, «el más selecto de los lugares», fue el principal centro religioso del dios Amón-Ra en Tebas. Más de treinta faraones lo ampliaron con patios, obeliscos, capillas, pilonos (las grandes puertas en forma de trapecio) y un lago sagrado. La Gran Sala Hipóstila, construida por Seti I y Ramsés II, tiene 134 columnas; las doce centrales miden unos 21 metros. El templo era también una gran empresa económica con tierras, talleres y miles de trabajadores.",
            adultos = "El templo egipcio reproduce el cosmos en el momento de la creación: el suelo asciende y el techo desciende hacia el santuario, donde la imagen divina reposa como en el montículo primordial; las columnas papiriformes evocan el pantano surgido de las aguas del Nun. La Sala Hipóstila (5 000 m²) emplea iluminación por claristorio sobre la nave central, más alta que las laterales. Karnak es un palimpsesto político: cada reinado inscribía su legitimidad, como muestran los obeliscos de Hatshepsut o los relieves de las campañas de Seti I. El Proyecto de la Gran Sala Hipóstila sigue documentando sus relieves e inscripciones."
        ),
        datoImportante = listOf(
            "Es uno de los complejos religiosos más grandes del mundo.",
            "La Sala Hipóstila tiene 134 columnas en 16 filas.",
            "Una avenida de esfinges lo unía con el templo de Luxor.",
            "Las columnas conservan restos de su pintura original."
        ),
        datoCurioso = "En la Sala Hipóstila cabría la catedral de Notre Dame de París.",
        imagenes = listOf(
            MuseoImagen(
                "Karnak_Hypostyle_Hall_R05.jpg", "Columnas de la Gran Sala Hipóstila",
                "Fotografía vertical tomada desde abajo entre las enormes columnas de la Sala Hipóstila de Karnak. Los fustes, de arenisca color miel, están cubiertos de relieves con figuras de dioses y faraones y de jeroglíficos. Arriba se ven los capiteles en forma de flor de papiro y pesados arquitrabes de piedra. Entre ellos asoman franjas de cielo azul. Algunas zonas conservan rastros de pintura azul, roja y amarilla.",
                "MJJR vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Karnakpanorama.jpg", "Panorámica de la Sala Hipóstila",
                "Fotografía panorámica muy ancha del interior de la Gran Sala Hipóstila de Karnak. Una sucesión de gruesas columnas se extiende de izquierda a derecha como un bosque de piedra. La luz del sol entra entre ellas y crea contrastes de luces y sombras sobre los relieves grabados.",
                "Blalonde vía Wikimedia Commons"
            )
        )
    )

    private val abuSimbel = Articulo(
        id = "ar_abu_simbel",
        titulo = "Los templos de Abu Simbel",
        periodo = "Ramsés II, c. 1264 – 1244 a. C.",
        contenido = EdadTexto(
            ninos = "Ramsés II mandó tallar dos templos dentro de una montaña. El más grande tiene cuatro estatuas gigantes del faraón sentado en la entrada. ¡Dos veces al año el sol entra hasta el fondo e ilumina las estatuas de los dioses! El más pequeño está dedicado a su esposa, la reina Nefertari.",
            adolescentes = "Los templos de Abu Simbel, en Nubia, celebraban a Ramsés II y a su esposa Nefertari, y mostraban el poder de Egipto en la frontera sur. La fachada del templo mayor tiene cuatro colosos sentados de unos 20 metros. En la década de 1960, la construcción de la presa de Asuán amenazaba con inundarlos. Una campaña internacional de la UNESCO los cortó en grandes bloques y los reconstruyó 65 metros más arriba, sobre una colina artificial.",
            adultos = "El gran templo, dedicado a Ra-Horajti, Amón, Ptah y al propio Ramsés divinizado, está orientado para que la luz del amanecer alcance el santuario alrededor del 22 de febrero y del 22 de octubre, iluminando tres de las cuatro estatuas; Ptah, dios vinculado al inframundo, permanece en sombra. El templo menor es excepcional porque las estatuas de la reina tienen el mismo tamaño que las del rey. El traslado (1964-1968), que dividió los templos en más de mil bloques, es un hito de la arqueología de rescate y dio impulso a la Convención del Patrimonio Mundial de 1972."
        ),
        datoImportante = listOf(
            "Los colosos de la fachada miden unos 20 m.",
            "El traslado costó unos 40 millones de dólares de la época.",
            "La fachada del templo de Nefertari tiene seis estatuas de pie.",
            "Fue redescubierto para Europa por J. L. Burckhardt en 1813."
        ),
        datoCurioso = "Uno de los cuatro colosos perdió la parte superior por un terremoto en la Antigüedad, y así se dejó durante el traslado.",
        imagenes = listOf(
            MuseoImagen(
                "Abu_Simbel_Temple_May_30_2007.jpg", "Gran templo de Ramsés II",
                "Fotografía de la fachada del gran templo de Abu Simbel, excavado en un acantilado de arenisca rosada. Cuatro estatuas colosales de Ramsés II sentado, con la doble corona y el tocado nemes, flanquean la puerta central. La segunda estatua desde la izquierda está rota y su cabeza y torso yacen a sus pies. Entre las piernas de los colosos hay figuras más pequeñas de miembros de la familia real. Sobre la puerta hay una estatua del dios Ra con cabeza de halcón.",
                "Than217, dominio público, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Nefertari_Temple_Abu_Simbel_May_30_2007.jpg", "Templo de Nefertari",
                "Fotografía del templo menor de Abu Simbel, dedicado a la diosa Hathor y a la reina Nefertari. La fachada inclinada, tallada en la roca, muestra seis estatuas de pie de unos 10 metros: cuatro de Ramsés II y dos de Nefertari, todas del mismo tamaño, separadas por contrafuertes con jeroglíficos. La piedra es de color ocre rosado y el cielo, azul intenso.",
                "Than217, dominio público, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Abusimbel.jpg", "El rescate de Abu Simbel",
                "Fotografía histórica de la década de 1960 durante el traslado de Abu Simbel. Una grúa sostiene con cables el enorme rostro de piedra de uno de los colosos de Ramsés II, separado del resto de la estatua, mientras los trabajadores lo colocan en su nueva posición. Se aprecian la escala gigantesca del rostro, de más de un metro entre las comisuras de los labios, y las estructuras de soporte alrededor.",
                "Wikimedia Commons"
            )
        )
    )

    // =====================================================================================
    // SALA 3 · ARTE
    // =====================================================================================
    private val tutankamon = Articulo(
        id = "at_tutankamon",
        titulo = "La máscara de Tutankamón",
        periodo = "XVIII dinastía, c. 1323 a. C.",
        contenido = EdadTexto(
            ninos = "Esta máscara de oro cubría la cara de la momia de Tutankamón, un faraón que se volvió rey ¡cuando tenía unos nueve años! Pesa unos 10 kilos y brilla como el sol. En la frente tiene una cobra y un buitre que lo protegían. La encontró Howard Carter en 1922, en una tumba casi intacta.",
            adolescentes = "Descubierta por Howard Carter en 1922 en el Valle de los Reyes (tumba KV62), la máscara está hecha de oro con incrustaciones de lapislázuli, cuarzo, obsidiana, cornalina, turquesa y vidrio. Tutankamón reinó poco tiempo y murió hacia los 19 años; no fue de los faraones más poderosos, pero su tumba, casi sin saquear, contenía más de 5 000 objetos y lo volvió el más famoso. El oro, que no se oxida, simbolizaba la carne inmortal de los dioses.",
            adultos = "La máscara sintetiza los cánones del arte funerario del Reino Nuevo: el oro evocaba la carne incorruptible de los dioses y el lapislázuli su cabello. En el dorso lleva grabado un fragmento del capítulo 151 del Libro de los Muertos, que asocia cada parte del rostro con una divinidad protectora. Estudios técnicos señalan que las orejas perforadas y ciertas soldaduras sugieren modificaciones, y se ha debatido si parte del ajuar fue concebido para otra persona de la corte de Amarna. En 2014 la barba se desprendió y fue reparada de forma inadecuada; una restauración posterior corrigió el daño."
        ),
        datoImportante = listOf(
            "Peso aproximado: 10 kg de oro.",
            "Tumba KV62, Valle de los Reyes, descubierta en noviembre de 1922.",
            "En la frente: la cobra (Uadyet) y el buitre (Nejbet), símbolos del Bajo y Alto Egipto.",
            "El tocado nemes alterna franjas de oro y lapislázuli."
        ),
        datoCurioso = "La máscara estaba pegada a la momia con resinas, y Carter tuvo que usar cuchillos calientes para separarlas.",
        imagenes = listOf(
            MuseoImagen(
                "CairoEgMuseumTaaMaskMostlyPhotographed.jpg", "Máscara funeraria de Tutankamón",
                "Fotografía frontal de la máscara de oro de Tutankamón. El rostro es joven y sereno, de oro brillante, con ojos de cuarzo blanco y obsidiana negra delineados con lapislázuli azul. El tocado nemes cae a ambos lados con franjas horizontales de oro y azul oscuro. En la frente sobresalen una cobra y una cabeza de buitre. Bajo la barbilla cuelga una barba trenzada y sobre el pecho se extiende un ancho collar de hileras de piedras de colores.",
                "Roland Unger vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Mask_of_Tutankhamun_2003-12-07.jpg", "La máscara en su vitrina",
                "Fotografía de la máscara de Tutankamón dentro de su vitrina en el Museo Egipcio de El Cairo, vista de frente. El oro refleja la luz de la sala sobre un fondo oscuro. Se aprecian el collar de cuentas multicolor, la barba ceremonial azul y dorada y los hombros del tocado.",
                "Bjørn Christian Tørrissen vía Wikimedia Commons"
            )
        )
    )

    private val nefertiti = Articulo(
        id = "at_nefertiti",
        titulo = "El busto de Nefertiti",
        periodo = "periodoo de Amarna, c. 1345 a. C.",
        contenido = EdadTexto(
            ninos = "Nefertiti fue una reina muy famosa. Su nombre significa «la bella ha llegado». Su busto está pintado con colores tan vivos que parece de verdad. ¡Pero le falta un ojo! Los arqueólogos creen que nunca se lo pusieron porque era un modelo para que otros artistas copiaran su rostro.",
            adolescentes = "El busto fue hallado en 1912 en el taller del escultor Tutmose, en Amarna, la nueva capital fundada por el faraón Akenatón, esposo de Nefertiti. Pertenece al arte de Amarna, un estilo más naturalista y expresivo que rompió con reglas tradicionales, de la mano de la reforma religiosa que puso al dios Atón, el disco solar, por encima de los demás. Está hecho de piedra caliza cubierta de estuco pintado y hoy se exhibe en el Neues Museum de Berlín.",
            adultos = "La obra (c. 1345 a. C.) combina un núcleo de caliza con capas de estuco de grosor variable que permitieron al escultor afinar el modelado; tomografías revelaron un rostro interior con ligeras arrugas, suavizado en la superficie. Su función como modelo de taller explica la ausencia de la incrustación del ojo izquierdo. La alta corona azul plana es un tocado exclusivo de Nefertiti. El busto llegó a Alemania tras el reparto de hallazgos de 1913 y Egipto ha solicitado su devolución en varias ocasiones, lo que lo convierte en un caso central del debate sobre la restitución de patrimonio."
        ),
        datoImportante = listOf(
            "Altura: unos 50 cm.",
            "Hallado el 6 de diciembre de 1912 por la expedición de Ludwig Borchardt.",
            "Materiales: caliza, estuco pintado y cristal de roca en el ojo derecho.",
            "Es una de las obras más copiadas de la historia del arte."
        ),
        datoCurioso = "El busto es casi perfectamente simétrico, lo que sugiere el uso de un sistema de medidas muy preciso.",
        imagenes = listOf(
            MuseoImagen(
                "Nofretete_Neues_Museum.jpg", "Busto de Nefertiti",
                "Fotografía del busto de Nefertiti en el Neues Museum de Berlín, de tres cuartos sobre fondo oscuro. La reina tiene un cuello largo y esbelto, pómulos altos, labios pintados de rojo y cejas finas delineadas en negro. Lleva una alta corona azul de lados planos, cruzada por una banda dorada con incrustaciones de colores, y un amplio collar de flores y cuentas en verde, rojo y azul. Su ojo derecho tiene incrustación de cristal; la cuenca izquierda está vacía.",
                "Philip Pikart, CC BY-SA 3.0, vía Wikimedia Commons"
            ),
            MuseoImagen(
                "Nefertiti_(Neues_Museum,_Berlin)_(6099517676).jpg", "Detalle del rostro de Nefertiti",
                "Fotografía de cerca del busto de Nefertiti. Destacan la piel de tono cálido, la línea negra que prolonga el ojo hacia la sien, la boca serena y la corona azul. La iluminación del museo resalta el modelado suave de las mejillas y del mentón.",
                "Jean-Pierre Dalbéra, CC BY 2.0, vía Wikimedia Commons"
            )
        )
    )

    private val libroMuertos = Articulo(
        id = "at_libro_muertos",
        titulo = "El Libro de los Muertos",
        periodo = "Reino Nuevo, c. 1550 – 1070 a. C.",
        contenido = EdadTexto(
            ninos = "Los egipcios creían que, después de morir, había que hacer un viaje mágico. En el juicio final, el dios Anubis, con cabeza de chacal, ponía el corazón en una balanza. Si pesaba igual que una pluma, ¡la persona viviría feliz para siempre! Si no, se lo comía un monstruo llamado Ammit.",
            adolescentes = "El Libro de los Muertos era una colección de fórmulas mágicas escritas e ilustradas sobre papiro y colocadas junto al difunto para guiarlo en el inframundo (la Duat). Su escena más famosa es el «pesaje del corazón»: Anubis compara el corazón con la pluma de Maat, diosa de la verdad y la justicia; Thot, con cabeza de ibis, anota el resultado, y Osiris, rey del más allá, recibe al justo. Cada copia se encargaba y personalizaba, por lo que no hay dos iguales.",
            adultos = "Conocido en egipcio como «Fórmulas para salir al día», el corpus deriva de los Textos de las Pirámides y de los Sarcófagos y se fijó en el Reino Nuevo. El capítulo 125 incluye la «confesión negativa» ante 42 jueces, donde el difunto declara no haber cometido faltas. Los papiros de Ani y de Hunefer, en el Museo Británico, son ejemplos de gran calidad pictórica, con viñetas que siguen las convenciones de la perspectiva jerárquica y el uso simbólico del color: el verde o negro de Osiris remite a la regeneración y al limo fértil. Su producción en serie, con espacios en blanco para el nombre, muestra un mercado funerario organizado."
        ),
        datoImportante = listOf(
            "Contiene alrededor de 190 capítulos o fórmulas conocidas.",
            "Ammit tenía cabeza de cocodrilo, parte delantera de león y parte trasera de hipopótamo.",
            "El papiro de Ani mide más de 20 metros.",
            "Los egipcios creían que el pensamiento residía en el corazón."
        ),
        datoCurioso = "Para evitar que su corazón «confesara» algo malo, los egipcios colocaban escarabajos de piedra con un hechizo sobre la momia.",
        imagenes = listOf(
            MuseoImagen(
                "The_judgement_of_the_dead_in_the_presence_of_Osiris.jpg", "El juicio de Hunefer ante Osiris",
                "Viñeta del papiro de Hunefer, que se lee de izquierda a derecha. Anubis, con cabeza de chacal negro, conduce de la mano a Hunefer, vestido de lino blanco. En el centro, Anubis ajusta una gran balanza: en un platillo está el corazón, representado como una vasija, y en el otro la pluma de Maat. Junto a la balanza espera Ammit, monstruo con cabeza de cocodrilo. Thot, con cabeza de ibis, anota el resultado. A la derecha, Horus presenta a Hunefer ante Osiris, de piel verde, sentado en un santuario, con Isis y Neftis detrás. Arriba, una fila de dioses sentados observa el juicio.",
                DOMINIO_PUBLICO
            ),
            MuseoImagen(
                "BD_Weighing_of_the_Heart.jpg", "El pesaje del corazón en el papiro de Ani",
                "Escena del papiro de Ani sobre fondo color crema. El escriba Ani y su esposa, a la izquierda, se inclinan respetuosamente. En el centro, Anubis se arrodilla ante una alta balanza con el corazón y la pluma. A la derecha, Thot con cabeza de ibis escribe con su pincel, y detrás de él aguarda Ammit. En la parte superior, doce dioses sentados en fila actúan como jueces. Los colores son ocre, verde, negro y rojo.",
                DOMINIO_PUBLICO
            ),
            MuseoImagen(
                "BD_Ani_before_Osiris.jpg", "Ani ante Osiris",
                "Viñeta del papiro de Ani en la que el difunto, vestido de blanco, se presenta ante Osiris, sentado en un trono dentro de un santuario con techo decorado con cobras. Osiris lleva la corona blanca con plumas, sostiene el cayado y el mayal, y tiene piel verde. Detrás de él están de pie las diosas Isis y Neftis. Ante el trono aparece una flor de loto con los cuatro hijos de Horus.",
                DOMINIO_PUBLICO
            )
        )
    )

    private val escultura = Articulo(
        id = "at_escultura",
        titulo = "La escultura y el canon",
        periodo = "IV – V dinastía, c. 2600 – 2350 a. C.",
        contenido = EdadTexto(
            ninos = "Los escultores egipcios seguían reglas muy precisas para que todas las estatuas fueran armoniosas. El Escriba sentado es una de las más famosas: un hombre con las piernas cruzadas, listo para escribir. ¡Sus ojos son de cristal de roca y parecen seguirte por la sala!",
            adolescentes = "El arte egipcio usaba un canon de proporciones: una cuadrícula que fijaba la medida de cada parte del cuerpo, para que las figuras fueran ideales y duraderas. Las estatuas se hacían para alojar el ka, la fuerza vital del difunto, por eso eran frontales, simétricas y estables. El Escriba sentado, hallado en Saqqara y hoy en el Louvre, rompe un poco esa rigidez: tiene un rostro muy realista, una barriga relajada y ojos incrustados de cristal de roca y cobre.",
            adultos = "La estatuaria privada del Reino Antiguo desarrolla tipos fijos —de pie, sedente, escriba— dentro de un canon basado en una cuadrícula de 18 cuadros hasta la línea del cabello, que en épocas posteriores pasaría a 21. El Escriba sentado (Louvre E 3023), de caliza pintada, se data entre la IV y la V dinastía y su identidad sigue siendo incierta. Su calidad expresiva procede de los ojos compuestos de cristal de roca, magnesita y cobre, y de una policromía muy bien conservada. Las estatuas de escriba, frecuentes en dignatarios, proclamaban la alfabetización como signo de estatus."
        ),
        datoImportante = listOf(
            "La cuadrícula de proporciones permitía copiar figuras a cualquier escala.",
            "Las estatuas de tumbas se colocaban a veces en el serdab, una cámara cerrada con ranura.",
            "El color rojizo de la piel masculina y el amarillento de la femenina eran convenciones.",
            "El Escriba sentado mide unos 53 cm."
        ),
        datoCurioso = "Muchas estatuas recibían una «ceremonia de apertura de la boca» para que pudieran «vivir» y recibir ofrendas.",
        imagenes = listOf(
            MuseoImagen(
                "Le_Scribe_accroupi_-_Musée_du_Louvre_Antiquités_égyptiennes_E_3023.jpg", "El Escriba sentado",
                "Fotografía de alta resolución del Escriba sentado del Museo del Louvre. Un hombre de piel pintada de rojo ocre está sentado en el suelo con las piernas cruzadas. Viste un faldellín blanco tensado sobre las rodillas, que le sirve de mesa para un rollo de papiro parcialmente desenrollado. Su mano derecha sostenía un pincel, hoy perdido. Tiene el cabello corto y negro, el torso algo blando y unos ojos incrustados muy vivos, de piedra blanca y cristal de roca, contorneados en cobre.",
                "Wikimedia Commons"
            ),
            MuseoImagen(
                "The_Seated_Scribe,_Louvre_28_May_2017_001_cropped.jpg", "Rostro del Escriba sentado",
                "Fotografía más cercana del Escriba sentado del Louvre, que permite apreciar el rostro: pómulos marcados, labios finos y cerrados, cejas pintadas y unos ojos claros que reflejan la luz. Las manos descansan sobre el papiro y el fondo de la vitrina es oscuro.",
                "xiquinhosilva vía Wikimedia Commons"
            )
        )
    )

    private val pintura = Articulo(
        id = "at_pintura",
        titulo = "Pintura, color y símbolos",
        periodo = "Reino Nuevo, c. 1479 – 1458 a. C.",
        contenido = EdadTexto(
            ninos = "Los pintores egipcios hacían sus propios colores moliendo piedras y minerales: rojo de tierra, amarillo de ocre, verde de malaquita y el famoso «azul egipcio», ¡el primer color artificial de la historia! Pintaban techos con estrellas y dioses para que el difunto viera el cielo para siempre.",
            adolescentes = "Cada color tenía un significado: el negro era la tierra fértil y la vida; el verde, el renacimiento; el rojo, la energía y también el peligro; el azul, el cielo y el agua; el amarillo y el oro, la eternidad del sol. Los artistas trabajaban en equipo: un dibujante trazaba con ocre rojo sobre una cuadrícula, un maestro corregía en negro y luego se rellenaba de color. En la tumba de Senenmut, consejero de la reina Hatshepsut, se pintó uno de los techos astronómicos más antiguos que se conocen.",
            adultos = "La paleta egipcia se basaba en pigmentos minerales (ocres, carbón, yeso, oropimente, malaquita) y en el azul egipcio, un silicato de calcio y cobre sintetizado a alta temperatura desde el III milenio a. C. El techo de la tumba TT353 de Senenmut combina listas de decanos —grupos de estrellas que marcaban las horas nocturnas— con constelaciones septentrionales personificadas y doce círculos que remiten a los meses del calendario lunar. Los facsímiles realizados por el equipo de Norman y Nina de Garis Davies para el Metropolitan a principios del siglo XX son hoy documentos esenciales, pues muchas pinturas originales se han deteriorado desde entonces."
        ),
        datoImportante = listOf(
            "El azul egipcio brilla bajo luz infrarroja, lo que ayuda a detectarlo en obras antiguas.",
            "Las líneas de cuadrícula aún se ven en algunas paredes inacabadas.",
            "Hathor, diosa del amor y la música, aparece con orejas de vaca.",
            "Los facsímiles del Met reproducen las pinturas a escala 1:1."
        ),
        datoCurioso = "El «azul egipcio» se usó durante casi 3 000 años y su receta se olvidó en la Edad Media.",
        imagenes = listOf(
            MuseoImagen(
                "Astronomical_Ceiling,_Tomb_of_Senenmut_MET_DT207429.jpg", "Techo astronómico de la tumba de Senenmut",
                "Facsímil del techo astronómico de la tumba de Senenmut. Está dividido en dos grandes paneles. En uno se alinean columnas de jeroglíficos con nombres de estrellas y figuras de dioses y barcas que representan planetas y grupos de estrellas. En el otro aparecen constelaciones del norte representadas como animales y figuras, entre ellas un toro y una hipopótamo, y doce círculos divididos en segmentos, uno por cada mes. Predominan el amarillo, el rojo y el negro sobre fondo claro.",
                MUSEO_ARTE_METROPOLITANO
            ),
            MuseoImagen(
                "Painted_Restoration_of_the_Hathor-Head_Frieze_in_the_Tomb_of_Senenmut_MET_37.4.1_EGDP013002.jpg", "Friso de cabezas de Hathor",
                "Reconstrucción pintada de un friso de la tumba de Senenmut. Una fila de rostros de la diosa Hathor, de frente, se repite a intervalos regulares. Cada rostro femenino tiene orejas de vaca y una peluca que termina en rizos, y está enmarcado por motivos geométricos de colores. La repetición rítmica crea un borde decorativo, como una cenefa.",
                MUSEO_ARTE_METROPOLITANO
            )
        )
    )

    // =====================================================================================
    // AUDIO · 5 pistas por sala (generadas procedimentalmente, ver tools/generar_audio.py)
    // =====================================================================================
    private val audioVida = listOf(
        SoundTrack("vc_nilo_amanecer", R.raw.vc_nilo_amanecer, "Amanecer en el Nilo", AudioKind.AMBIENTE,
            "Corriente del río, burbujas, aves del pantano y brisa suave entre los papiros."),
        SoundTrack("vc_taller_artesanos", R.raw.vc_taller_artesanos, "Taller de artesanos", AudioKind.AMBIENTE,
            "Martillos de joyeros, cinceles de carpinteros y sierras en un taller de Tebas."),
        SoundTrack("vc_arpa_banquete", R.raw.vc_arpa_banquete, "Arpa del banquete", AudioKind.MUSICA,
            "Arpa arqueada en modo Hijaz acompañada por un suave pandero, como en la tumba de Najt."),
        SoundTrack("vc_flauta_pastor", R.raw.vc_flauta_pastor, "Flauta del pastor", AudioKind.MUSICA,
            "Flauta de caña tipo ney con vibrato sobre un bordón grave y el viento del campo."),
        SoundTrack("vc_danza_sistro", R.raw.vc_danza_sistro, "Danza con sistros", AudioKind.MUSICA,
            "Ritmo maqsum de percusión, sistros sagrados, crótalos y laúd para una fiesta.")
    )
    private val audioArquitectura = listOf(
        SoundTrack("ar_viento_desierto", R.raw.ar_viento_desierto, "Viento de Guiza", AudioKind.AMBIENTE,
            "Ráfagas de viento y arena sobre la meseta de las pirámides."),
        SoundTrack("ar_cantera", R.raw.ar_cantera, "La cantera", AudioKind.AMBIENTE,
            "Cinceles de cobre golpeando la piedra y bloques arrastrados sobre trineos."),
        SoundTrack("ar_canto_obreros", R.raw.ar_canto_obreros, "Canto de los obreros", AudioKind.MUSICA,
            "Llamada y respuesta de voces graves con tambor, como un canto de trabajo."),
        SoundTrack("ar_templo_karnak", R.raw.ar_templo_karnak, "Dentro de Karnak", AudioKind.AMBIENTE,
            "Bordón sagrado, sistros lejanos y gotas que resuenan en la sala hipóstila."),
        SoundTrack("ar_amanecer_abu_simbel", R.raw.ar_amanecer_abu_simbel, "Amanecer en Abu Simbel", AudioKind.MUSICA,
            "Arpa y flauta que crecen como la luz del sol entrando en el santuario.")
    )
    private val audioArte = listOf(
        SoundTrack("at_taller_escultor", R.raw.at_taller_escultor, "Taller de Tutmose", AudioKind.AMBIENTE,
            "Cincel fino sobre caliza y el pulido con arena en el taller del escultor."),
        SoundTrack("at_himno_aton", R.raw.at_himno_aton, "Himno a Atón", AudioKind.MUSICA,
            "Melodía serena de arpa y flauta inspirada en el gran himno al disco solar."),
        SoundTrack("at_tumba_misterio", R.raw.at_tumba_misterio, "En la tumba", AudioKind.AMBIENTE,
            "Eco profundo, gotas de agua y voces lejanas en una cámara funeraria."),
        SoundTrack("at_juicio_osiris", R.raw.at_juicio_osiris, "El juicio de Osiris", AudioKind.MUSICA,
            "Pulso solemne como un latido, sistros y flauta ante la balanza de Maat."),
        SoundTrack("at_oro_tutankamon", R.raw.at_oro_tutankamon, "El oro de Tutankamón", AudioKind.MUSICA,
            "Cuerdas pulsadas brillantes y crótalos que evocan el tesoro del faraón niño.")
    )

    // =====================================================================================
    // SALAS
    // =====================================================================================
    val Secciones: List<Seccion> = listOf(
        Seccion(
            id = SeccionId.VIDA_COTIDIANA,
            titulo = "Vida cotidiana",
            subtitulo = "Campos, hogares, banquetes y oficios a orillas del Nilo",
            glifo = "𓉐",
            intro = EdadTexto(
                ninos = "¡Viaja al pasado y descubre cómo comían, jugaban y trabajaban las familias egipcias!",
                adolescentes = "Explora la vida diaria de campesinos, artesanos, escribas y familias durante tres mil años de historia.",
                adultos = "Una mirada a la economía agraria, la estructura familiar, la cultura material y la alfabetización en el Egipto faraónico."
            ),
            cover = agricultura.imagenes.first(),
            articulos = listOf(agricultura, familia, alimentacion, ocio, oficios),
            soundtracks = audioVida
        ),
        Seccion(
            id = SeccionId.ARQUITECTURA,
            titulo = "Arquitectura",
            subtitulo = "Pirámides, templos y monumentos para la eternidad",
            glifo = "𓉴",
            intro = EdadTexto(
                ninos = "¿Cómo se construyó una montaña de piedra sin máquinas? ¡Ven a averiguarlo!",
                adolescentes = "De las mastabas de adobe a los colosos de Abu Simbel: técnica, organización y poder.",
                adultos = "Evolución tipológica, simbolismo cósmico del espacio sagrado, logística constructiva y arqueología de rescate."
            ),
            cover = guiza.imagenes.first(),
            articulos = listOf(guiza, djoser, esfinge, karnak, abuSimbel),
            soundtracks = audioArquitectura
        ),
        Seccion(
            id = SeccionId.ARTE,
            titulo = "Arte",
            subtitulo = "Belleza, símbolos y la búsqueda de la vida eterna",
            glifo = "𓋹",
            intro = EdadTexto(
                ninos = "Oro, colores brillantes y dioses con cabeza de animal: ¡el arte egipcio es mágico!",
                adolescentes = "Descubre por qué el arte egipcio se ve así: reglas, colores con significado y creencias sobre el más allá.",
                adultos = "Canon de proporciones, función ritual de la imagen, técnicas y materiales, y debates actuales sobre restitución."
            ),
            cover = tutankamon.imagenes.first(),
            articulos = listOf(tutankamon, nefertiti, libroMuertos, escultura, pintura),
            soundtracks = audioArte
        )
    )

    // =====================================================================================
    // DOCUMENTALES
    // =====================================================================================
    val documentales: List<Documental> = listOf(
        Documental(
            id = "doc_medico", seccionId = SeccionId.VIDA_COTIDIANA,
            titulo = "Un día en la vida de una médica del antiguo Egipto",
            produjo = "TED-Ed · Elizabeth Cox", lenguaje = "Inglés (subtítulos en español disponibles)", duracion = "≈ 6 min",
            fuente = VideoSource.YouTube("2rvLEJrQm7g"),
            resumen = EdadTexto(
                ninos = "Acompaña a Peseshet, una doctora de Menfis, mientras cura a un obrero con un brazo roto y enseña en la Casa de la Vida.",
                adolescentes = "Animación que recorre la jornada de una médica (swnw): remedios con miel y ajo, papiros médicos y la Casa de la Vida.",
                adultos = "Reconstrucción animada de la práctica médica egipcia, entre conocimiento empírico (fracturas, ungüentos) y ritual mágico."
            )
        ),
        Documental(
            id = "doc_gran_piramide", seccionId = SeccionId.ARQUITECTURA,
            titulo = "¿Cómo se construyó la Gran Pirámide de Guiza?",
            produjo = "TED-Ed · Soraya Field Fiorio", lenguaje = "Inglés (subtítulos en español disponibles)", duracion = "≈ 5 min",
            fuente = VideoSource.YouTube("fJBlEPOj4Fk"),
            resumen = EdadTexto(
                ninos = "Descubre cómo miles de trabajadores, con cuerdas, trineos y mucho trabajo en equipo, levantaron la Gran Pirámide.",
                adolescentes = "El arquitecto Hemiunu, 25 000 obreros y un bloque colocado cada pocos minutos durante 20 años.",
                adultos = "Síntesis de la logística de construcción de la pirámide de Keops y de las hipótesis sobre rampas y organización laboral."
            )
        ),
        Documental(
            id = "doc_piramides_es", seccionId = SeccionId.ARQUITECTURA,
            titulo = "Pirámides de Egipto",
            produjo = "Documental doblado al español", lenguaje = "Español", duracion = "Documental",
            fuente = VideoSource.YouTube("kbBywFfO4LY"),
            resumen = EdadTexto(
                ninos = "Un recorrido por las pirámides más famosas de Egipto, ¡narrado en español!",
                adolescentes = "Documental en español sobre la historia, la construcción y los secretos de las pirámides.",
                adultos = "Panorama divulgativo en español sobre las pirámides egipcias y su contexto histórico."
            )
        ),
        Documental(
            id = "doc_secretos_piramide", seccionId = SeccionId.ARQUITECTURA,
            titulo = "Los secretos de la Gran Pirámide",
            produjo = "Documental HD en español", lenguaje = "Español", duracion = "Documental",
            fuente = VideoSource.YouTube("fw6RsA0Za6s"),
            resumen = EdadTexto(
                ninos = "¿Quién construyó la Gran Pirámide y cómo lo hizo? Este documental lo explica paso a paso.",
                adolescentes = "Documental sobre la construcción de la pirámide de Keops en la meseta de Guiza y quiénes la levantaron.",
                adultos = "Documental en español centrado en las técnicas constructivas y en la mano de obra de la Gran Pirámide."
            )
        ),
        Documental(
            id = "doc_libro_muertos", seccionId = SeccionId.ARTE,
            titulo = "El Libro de los Muertos: guía para el inframundo",
            produjo = "TED-Ed · Tejal Gala", lenguaje = "Inglés (subtítulos en español disponibles)", duracion = "≈ 4:30 min",
            fuente = VideoSource.YouTube("1yv_MXNYbAo"),
            resumen = EdadTexto(
                ninos = "Sigue a Ani, un escriba, en su viaje mágico por el inframundo hasta el juicio de la balanza.",
                adolescentes = "La momificación, los peligros de la Duat y el pesaje del corazón contados a través del papiro de Ani.",
                adultos = "Animación sobre la función del Libro de los Muertos, el juicio ante 42 dioses y el Campo de Juncos."
            )
        ),
        Documental(
            id = "doc_nefertiti", seccionId = SeccionId.ARTE,
            titulo = "Tutmose: el busto de Nefertiti",
            produjo = "Smarthistory · Beth Harris y Steven Zucker", lenguaje = "Inglés (subtítulos disponibles)", duracion = "≈ 4 min",
            fuente = VideoSource.YouTube("cZuYdIRAIAs"),
            resumen = EdadTexto(
                ninos = "Dos historiadores del arte visitan a Nefertiti en Berlín y nos cuentan por qué es tan especial.",
                adolescentes = "Análisis del busto en el Neues Museum: un modelo de taller y el nuevo estilo del periodoo de Amarna.",
                adultos = "Lectura formal e histórica del busto: estuco sobre caliza, simetría, función de modelo y contexto amarniense."
            )
        )
    )

    /** Video local de bienvenida (Media3 ExoPlayer, res/raw/intro_museo.mp4). */
    val introVideo = Documental(
        id = "intro", seccionId = SeccionId.ARQUITECTURA,
        titulo = "Bienvenida al museo", produjo = "Museo Interactivo de Arte del Antiguo Egipto",
        lenguaje = "Música original", duracion = "14 s",
        fuente = VideoSource.Local(R.raw.intro_museo),
        resumen = EdadTexto(
            ninos = "Mira cómo sale el sol sobre las pirámides.",
            adolescentes = "Amanecer animado sobre Guiza con música original.",
            adultos = "Animación de bienvenida con música original en modo Hijaz."
        )
    )

    val homeAmbient: SoundTrack get() = audioArquitectura.first()

    fun Seccion(id: SeccionId): Seccion = Secciones.first { it.id == id }
    fun documentary(id: String): Documental? = (documentales + introVideo).firstOrNull { it.id == id }
    fun documentariesFor(id: SeccionId): List<Documental> = documentales.filter { it.seccionId == id }
}
