package com.example

/**
 * Rooms 2–5 of the 10-Room Architectural Loft House (40 unique Spanish nouns, ordered Left -> Right per room).
 */
object HouseRoomsPart1 {

    val rooms: List<PalaceRoom> = listOf(
        // ROOM 2: Entry Foyer (El Recibidor) — IDs 11..20
        PalaceRoom(
            id = 2,
            title = "Entry Foyer",
            spanishTitle = "El Recibidor",
            floorLabel = "Ground Level · Stop 2",
            pathwayNote = "Step into the sunlit arrival vestibule lined with walnut paneling and travertine stone.",
            loci = listOf(
                LocusItem(
                    id = 11, roomId = 2, roomOrder = 1,
                    landmark = "Tall Mirror",
                    normalizedX = 0.12f, normalizedY = 0.45f,
                    spanishFull = "el espejo", english = "the mirror", gender = NounGender.MASCULINE,
                    memoryHook = "You spot every tiny speck (es-peh-ho) on your jacket in the tall glass.",
                    hookKeyword = "speck",
                    exampleSpanish = "Me miro en el espejo antes de salir.",
                    exampleEnglish = "I look in the mirror before leaving."
                ),
                LocusItem(
                    id = 12, roomId = 2, roomOrder = 2,
                    landmark = "Coat Rack",
                    normalizedX = 0.20f, normalizedY = 0.36f,
                    spanishFull = "el perchero", english = "the coat rack", gender = NounGender.MASCULINE,
                    memoryHook = "Hats and scarves perch high on the tall blackened-steel branches.",
                    hookKeyword = "perch",
                    exampleSpanish = "Cuelga tu chaqueta en el perchero.",
                    exampleEnglish = "Hang your jacket on the coat rack."
                ),
                LocusItem(
                    id = 13, roomId = 2, roomOrder = 3,
                    landmark = "Wool Coat",
                    normalizedX = 0.28f, normalizedY = 0.54f,
                    spanishFull = "el abrigo", english = "the coat", gender = NounGender.MASCULINE,
                    memoryHook = "A brisk cold breeze makes you pull your thick wool coat tight.",
                    hookKeyword = "brisk",
                    exampleSpanish = "Necesito mi abrigo esta noche.",
                    exampleEnglish = "I need my coat tonight."
                ),
                LocusItem(
                    id = 14, roomId = 2, roomOrder = 4,
                    landmark = "Umbrella Stand",
                    normalizedX = 0.36f, normalizedY = 0.68f,
                    spanishFull = "el paraguas", english = "the umbrella", gender = NounGender.MASCULINE,
                    memoryHook = "Literally 'stops water' (para + aguas) standing upright in a brass cylinder.",
                    hookKeyword = "stops water",
                    exampleSpanish = "Lleva el paraguas porque va a llover.",
                    exampleEnglish = "Take the umbrella because it is going to rain."
                ),
                LocusItem(
                    id = 15, roomId = 2, roomOrder = 5,
                    landmark = "Woven Rug",
                    normalizedX = 0.46f, normalizedY = 0.78f,
                    spanishFull = "la alfombra", english = "the rug", gender = NounGender.FEMININE,
                    memoryHook = "Picture an elf rolling out a thick woven rug across the stone floor.",
                    hookKeyword = "elf",
                    exampleSpanish = "La alfombra del recibidor es muy suave.",
                    exampleEnglish = "The foyer rug is very soft."
                ),
                LocusItem(
                    id = 16, roomId = 2, roomOrder = 6,
                    landmark = "Brass Key Tray",
                    normalizedX = 0.55f, normalizedY = 0.48f,
                    spanishFull = "la llave", english = "the key", gender = NounGender.FEMININE,
                    memoryHook = "Hear the metallic 'yah-veh' clink as you drop the brass key into the stone bowl.",
                    hookKeyword = "yah-veh",
                    exampleSpanish = "¿Dónde dejaste la llave de la casa?",
                    exampleEnglish = "Where did you leave the house key?"
                ),
                LocusItem(
                    id = 17, roomId = 2, roomOrder = 7,
                    landmark = "Leather Shoes",
                    normalizedX = 0.64f, normalizedY = 0.72f,
                    spanishFull = "el zapato", english = "the shoe", gender = NounGender.MASCULINE,
                    memoryHook = "Zap a toe right into sleek polished leather shoes tucked under the bench.",
                    hookKeyword = "Zap a toe",
                    exampleSpanish = "Me falta un zapato negro.",
                    exampleEnglish = "I am missing a black shoe."
                ),
                LocusItem(
                    id = 18, roomId = 2, roomOrder = 8,
                    landmark = "Floating Stairs",
                    normalizedX = 0.74f, normalizedY = 0.34f,
                    spanishFull = "la escalera", english = "the stairs", gender = NounGender.FEMININE,
                    memoryHook = "Climb each architectural oak step to escalate to the upper loft.",
                    hookKeyword = "escalate",
                    exampleSpanish = "Sube por la escalera con calma.",
                    exampleEnglish = "Go up the stairs calmly."
                ),
                LocusItem(
                    id = 19, roomId = 2, roomOrder = 9,
                    landmark = "Wall Clock",
                    normalizedX = 0.82f, normalizedY = 0.24f,
                    spanishFull = "el reloj", english = "the clock", gender = NounGender.MASCULINE,
                    memoryHook = "Re-lock your eyes on the sweeping brass hands ticking above the console.",
                    hookKeyword = "Re-lock",
                    exampleSpanish = "El reloj marca las ocho.",
                    exampleEnglish = "The clock shows eight o'clock."
                ),
                LocusItem(
                    id = 20, roomId = 2, roomOrder = 10,
                    landmark = "Mail Envelope",
                    normalizedX = 0.90f, normalizedY = 0.50f,
                    spanishFull = "la carta", english = "the letter / mail", gender = NounGender.FEMININE,
                    memoryHook = "A crisp wax-sealed card rests beside the foyer entryway.",
                    hookKeyword = "card",
                    exampleSpanish = "Llegó una carta importante hoy.",
                    exampleEnglish = "An important letter arrived today."
                )
            )
        ),

        // ROOM 3: Living Room (La Sala) — IDs 21..30
        PalaceRoom(
            id = 3,
            title = "Living Room",
            spanishTitle = "La Sala",
            floorLabel = "Ground Level · Stop 3",
            pathwayNote = "Move from the foyer into the sunken architectural lounge anchored by a concrete fireplace.",
            loci = listOf(
                LocusItem(
                    id = 21, roomId = 3, roomOrder = 1,
                    landmark = "Concrete Fireplace",
                    normalizedX = 0.12f, normalizedY = 0.52f,
                    spanishFull = "la chimenea", english = "the fireplace", gender = NounGender.FEMININE,
                    memoryHook = "Warm hearth embers rise up the tall dark chimney shaft.",
                    hookKeyword = "chimney",
                    exampleSpanish = "Encendimos la chimenea en invierno.",
                    exampleEnglish = "We lit the fireplace in winter."
                ),
                LocusItem(
                    id = 22, roomId = 3, roomOrder = 2,
                    landmark = "Framed Canvas",
                    normalizedX = 0.22f, normalizedY = 0.26f,
                    spanishFull = "el cuadro", english = "the painting", gender = NounGender.MASCULINE,
                    memoryHook = "Four quad corners frame an abstract architectural painting on the wall.",
                    hookKeyword = "quad",
                    exampleSpanish = "Ese cuadro moderno me encanta.",
                    exampleEnglish = "I love that modern painting."
                ),
                LocusItem(
                    id = 23, roomId = 3, roomOrder = 3,
                    landmark = "Linen Sofa",
                    normalizedX = 0.34f, normalizedY = 0.62f,
                    spanishFull = "el sofá", english = "the sofa", gender = NounGender.MASCULINE,
                    memoryHook = "Sink into the low architectural charcoal sofa—same word with a crisp accent.",
                    hookKeyword = "sofa",
                    exampleSpanish = "Descansa un rato en el sofá.",
                    exampleEnglish = "Rest a while on the sofa."
                ),
                LocusItem(
                    id = 24, roomId = 3, roomOrder = 4,
                    landmark = "Accent Cushion",
                    normalizedX = 0.42f, normalizedY = 0.56f,
                    spanishFull = "el cojín", english = "the cushion", gender = NounGender.MASCULINE,
                    memoryHook = "A cozy warm-ochre cushion ('ko-heen') props up your elbow.",
                    hookKeyword = "cozy",
                    exampleSpanish = "Pásame ese cojín gris, por favor.",
                    exampleEnglish = "Pass me that gray cushion, please."
                ),
                LocusItem(
                    id = 25, roomId = 3, roomOrder = 5,
                    landmark = "Linen Curtain",
                    normalizedX = 0.50f, normalizedY = 0.24f,
                    spanishFull = "la cortina", english = "the curtain", gender = NounGender.FEMININE,
                    memoryHook = "Sheer floor-to-ceiling curtains billow gently in the evening breeze.",
                    hookKeyword = "curtains",
                    exampleSpanish = "Corre la cortina para ver el atardecer.",
                    exampleEnglish = "Draw the curtain to see the sunset."
                ),
                LocusItem(
                    id = 26, roomId = 3, roomOrder = 6,
                    landmark = "Arc Floor Lamp",
                    normalizedX = 0.60f, normalizedY = 0.32f,
                    spanishFull = "la lámpara", english = "the lamp", gender = NounGender.FEMININE,
                    memoryHook = "A sweeping brushed-brass lamp casts a warm pool over the lounge.",
                    hookKeyword = "lamp",
                    exampleSpanish = "Enciende la lámpara de pie.",
                    exampleEnglish = "Turn on the floor lamp."
                ),
                LocusItem(
                    id = 27, roomId = 3, roomOrder = 7,
                    landmark = "Wall Television",
                    normalizedX = 0.70f, normalizedY = 0.38f,
                    spanishFull = "la televisión", english = "the television", gender = NounGender.FEMININE,
                    memoryHook = "Sleek flush-mounted dark glass screen—nearly identical to English.",
                    hookKeyword = "screen",
                    exampleSpanish = "Vemos una película en la televisión.",
                    exampleEnglish = "We watch a movie on the television."
                ),
                LocusItem(
                    id = 28, roomId = 3, roomOrder = 8,
                    landmark = "Leather Armchair",
                    normalizedX = 0.78f, normalizedY = 0.68f,
                    spanishFull = "el sillón", english = "the armchair", gender = NounGender.MASCULINE,
                    memoryHook = "A bigger, deeper 'silla' becomes an oversized lounge armchair (-ón).",
                    hookKeyword = "bigger",
                    exampleSpanish = "Leo cada noche en el sillón de cuero.",
                    exampleEnglish = "I read every night in the leather armchair."
                ),
                LocusItem(
                    id = 29, roomId = 3, roomOrder = 9,
                    landmark = "Pillar Candle",
                    normalizedX = 0.85f, normalizedY = 0.56f,
                    spanishFull = "la vela", english = "the candle", gender = NounGender.FEMININE,
                    memoryHook = "A quiet amber flame flickers like a tiny sail under a veil of dusk.",
                    hookKeyword = "veil",
                    exampleSpanish = "La vela ilumina toda la sala.",
                    exampleEnglish = "The candle illuminates the entire living room."
                ),
                LocusItem(
                    id = 30, roomId = 3, roomOrder = 10,
                    landmark = "Fiddle-Leaf Plant",
                    normalizedX = 0.92f, normalizedY = 0.50f,
                    spanishFull = "la planta", english = "the plant", gender = NounGender.FEMININE,
                    memoryHook = "Deep sculptural green leaves planted in a matte stone corner urn.",
                    hookKeyword = "planted",
                    exampleSpanish = "Riego la planta cada domingo.",
                    exampleEnglish = "I water the plant every Sunday."
                )
            )
        ),

        // ROOM 4: Dining Gallery (El Comedor) — IDs 31..40
        PalaceRoom(
            id = 4,
            title = "Dining Gallery",
            spanishTitle = "El Comedor",
            floorLabel = "Ground Level · Stop 4",
            pathwayNote = "Walk along the walnut dining gallery set for an evening architectural dinner.",
            loci = listOf(
                LocusItem(
                    id = 31, roomId = 4, roomOrder = 1,
                    landmark = "Vintage Bottle",
                    normalizedX = 0.12f, normalizedY = 0.48f,
                    spanishFull = "la botella", english = "the bottle", gender = NounGender.FEMININE,
                    memoryHook = "A dark-glass Rioja bottle stands tall on the walnut credenza.",
                    hookKeyword = "bottle",
                    exampleSpanish = "Abre la botella de vino tinto.",
                    exampleEnglish = "Open the bottle of red wine."
                ),
                LocusItem(
                    id = 32, roomId = 4, roomOrder = 2,
                    landmark = "Wine Glass",
                    normalizedX = 0.22f, normalizedY = 0.50f,
                    spanishFull = "la copa", english = "the wine glass", gender = NounGender.FEMININE,
                    memoryHook = "Think of a stemmed silver cup or trophy goblet raised for a toast.",
                    hookKeyword = "cup",
                    exampleSpanish = "Brindamos con una copa elegante.",
                    exampleEnglish = "We toast with an elegant wine glass."
                ),
                LocusItem(
                    id = 33, roomId = 4, roomOrder = 3,
                    landmark = "Linen Tablecloth",
                    normalizedX = 0.32f, normalizedY = 0.64f,
                    spanishFull = "el mantel", english = "the tablecloth", gender = NounGender.MASCULINE,
                    memoryHook = "Drape a heavy charcoal linen mantle cleanly across the dining table.",
                    hookKeyword = "mantle",
                    exampleSpanish = "Extendimos el mantel blanco para la cena.",
                    exampleEnglish = "We spread the white tablecloth for dinner."
                ),
                LocusItem(
                    id = 34, roomId = 4, roomOrder = 4,
                    landmark = "Folded Napkin",
                    normalizedX = 0.40f, normalizedY = 0.62f,
                    spanishFull = "la servilleta", english = "the napkin", gender = NounGender.FEMININE,
                    memoryHook = "A crisp linen serviette placed neatly by the dining service.",
                    hookKeyword = "serviette",
                    exampleSpanish = "Dobla la servilleta junto al plato.",
                    exampleEnglish = "Fold the napkin next to the plate."
                ),
                LocusItem(
                    id = 35, roomId = 4, roomOrder = 5,
                    landmark = "Steel Fork",
                    normalizedX = 0.48f, normalizedY = 0.60f,
                    spanishFull = "el tenedor", english = "the fork", gender = NounGender.MASCULINE,
                    memoryHook = "It holds (tener) your food steady—imagine ten tiny tines gleaming in brass.",
                    hookKeyword = "ten",
                    exampleSpanish = "Usa el tenedor para la ensalada.",
                    exampleEnglish = "Use the fork for the salad."
                ),
                LocusItem(
                    id = 36, roomId = 4, roomOrder = 6,
                    landmark = "Brass Spoon",
                    normalizedX = 0.57f, normalizedY = 0.60f,
                    spanishFull = "la cuchara", english = "the spoon", gender = NounGender.FEMININE,
                    memoryHook = "Scoop warm soup with a curved spoon—rhymes softly with 'coo-chah-rah'.",
                    hookKeyword = "coo-chah-rah",
                    exampleSpanish = "Necesito una cuchara para la sopa.",
                    exampleEnglish = "I need a spoon for the soup."
                ),
                LocusItem(
                    id = 37, roomId = 4, roomOrder = 7,
                    landmark = "Water Glass",
                    normalizedX = 0.66f, normalizedY = 0.54f,
                    spanishFull = "el vaso", english = "the drinking glass", gender = NounGender.MASCULINE,
                    memoryHook = "A sleek crystal vessel filled with chilled sparkling water.",
                    hookKeyword = "vessel",
                    exampleSpanish = "Dame un vaso de agua fría.",
                    exampleEnglish = "Give me a glass of cold water."
                ),
                LocusItem(
                    id = 38, roomId = 4, roomOrder = 8,
                    landmark = "Sculptural Vase",
                    normalizedX = 0.74f, normalizedY = 0.46f,
                    spanishFull = "el florero", english = "the vase", gender = NounGender.MASCULINE,
                    memoryHook = "Literally a 'flower-holder' (flor + ero) anchoring the centerpiece.",
                    hookKeyword = "flower-holder",
                    exampleSpanish = "El florero de cerámica está en el centro.",
                    exampleEnglish = "The ceramic vase is in the center."
                ),
                LocusItem(
                    id = 39, roomId = 4, roomOrder = 9,
                    landmark = "Linear Chandelier",
                    normalizedX = 0.82f, normalizedY = 0.22f,
                    spanishFull = "el candelabro", english = "the chandelier", gender = NounGender.MASCULINE,
                    memoryHook = "Suspended brass candelabra glowing softly above the table.",
                    hookKeyword = "candelabra",
                    exampleSpanish = "El candelabro brilla sobre el comedor.",
                    exampleEnglish = "The chandelier shines over the dining room."
                ),
                LocusItem(
                    id = 40, roomId = 4, roomOrder = 10,
                    landmark = "Walnut Tray",
                    normalizedX = 0.90f, normalizedY = 0.52f,
                    spanishFull = "la bandeja", english = "the serving tray", gender = NounGender.FEMININE,
                    memoryHook = "Picture a brass-banded platter carried across the gallery.",
                    hookKeyword = "banded",
                    exampleSpanish = "Trae el té en la bandeja de madera.",
                    exampleEnglish = "Bring the tea on the wooden tray."
                )
            )
        ),

        // ROOM 5: Home Study (El Estudio) — IDs 41..50
        PalaceRoom(
            id = 5,
            title = "Home Study",
            spanishTitle = "El Estudio",
            floorLabel = "Ground Level · Stop 5",
            pathwayNote = "Step into the quiet slate-blue architect's study built for focus and reading.",
            loci = listOf(
                LocusItem(
                    id = 41, roomId = 5, roomOrder = 1,
                    landmark = "Tall Bookshelf",
                    normalizedX = 0.12f, normalizedY = 0.42f,
                    spanishFull = "el estante", english = "the bookshelf", gender = NounGender.MASCULINE,
                    memoryHook = "Built-in oak shelves stand tall against the left study wall.",
                    hookKeyword = "stand",
                    exampleSpanish = "Acomoda las novelas en el estante.",
                    exampleEnglish = "Arrange the novels on the bookshelf."
                ),
                LocusItem(
                    id = 42, roomId = 5, roomOrder = 2,
                    landmark = "Hardcover Book",
                    normalizedX = 0.22f, normalizedY = 0.44f,
                    spanishFull = "el libro", english = "the book", gender = NounGender.MASCULINE,
                    memoryHook = "Library comes from 'libro'—a heavy architectural monograph.",
                    hookKeyword = "Library",
                    exampleSpanish = "Estoy leyendo un libro fascinante.",
                    exampleEnglish = "I am reading a fascinating book."
                ),
                LocusItem(
                    id = 43, roomId = 5, roomOrder = 3,
                    landmark = "Brass Globe",
                    normalizedX = 0.30f, normalizedY = 0.36f,
                    spanishFull = "el globo", english = "the globe", gender = NounGender.MASCULINE,
                    memoryHook = "Spin the matte-slate brass globe resting on its oak pedestal.",
                    hookKeyword = "globe",
                    exampleSpanish = "Busco Madrid en el globo terráqueo.",
                    exampleEnglish = "I look for Madrid on the globe."
                ),
                LocusItem(
                    id = 44, roomId = 5, roomOrder = 4,
                    landmark = "Architect's Desk",
                    normalizedX = 0.44f, normalizedY = 0.62f,
                    spanishFull = "el escritorio", english = "the desk", gender = NounGender.MASCULINE,
                    memoryHook = "Where a scribe writes scripts (escribir) on a wide walnut slab.",
                    hookKeyword = "scripts",
                    exampleSpanish = "Trabajo todos los días en el escritorio.",
                    exampleEnglish = "I work every day at the desk."
                ),
                LocusItem(
                    id = 45, roomId = 5, roomOrder = 5,
                    landmark = "Studio Computer",
                    normalizedX = 0.52f, normalizedY = 0.48f,
                    spanishFull = "la computadora", english = "the computer", gender = NounGender.FEMININE,
                    memoryHook = "Sleek dark-aluminum studio display glowing softly on the desk.",
                    hookKeyword = "display",
                    exampleSpanish = "Enciendo la computadora por la mañana.",
                    exampleEnglish = "I turn on the computer in the morning."
                ),
                LocusItem(
                    id = 46, roomId = 5, roomOrder = 6,
                    landmark = "Mechanical Keyboard",
                    normalizedX = 0.58f, normalizedY = 0.58f,
                    spanishFull = "el teclado", english = "the keyboard", gender = NounGender.MASCULINE,
                    memoryHook = "Tap tactile 'teclas' (keys) with crisp mechanical clicks.",
                    hookKeyword = "tactile",
                    exampleSpanish = "El teclado suena muy limpio.",
                    exampleEnglish = "The keyboard sounds very crisp."
                ),
                LocusItem(
                    id = 47, roomId = 5, roomOrder = 7,
                    landmark = "Leather Notebook",
                    normalizedX = 0.68f, normalizedY = 0.60f,
                    spanishFull = "el cuaderno", english = "the notebook", gender = NounGender.MASCULINE,
                    memoryHook = "Folded in four (cuatro) stitched quarto signatures bound in leather.",
                    hookKeyword = "quarto",
                    exampleSpanish = "Anoto mis ideas en el cuaderno.",
                    exampleEnglish = "I jot down my ideas in the notebook."
                ),
                LocusItem(
                    id = 48, roomId = 5, roomOrder = 8,
                    landmark = "Brass Ballpoint Pen",
                    normalizedX = 0.76f, normalizedY = 0.56f,
                    spanishFull = "el bolígrafo", english = "the pen", gender = NounGender.MASCULINE,
                    memoryHook = "A tiny rolling ball (bola) writes graphics (grafo) across paper.",
                    hookKeyword = "ball",
                    exampleSpanish = "¿Me prestas tu bolígrafo azul?",
                    exampleEnglish = "Can you lend me your blue pen?"
                ),
                LocusItem(
                    id = 49, roomId = 5, roomOrder = 9,
                    landmark = "Desk Telephone",
                    normalizedX = 0.84f, normalizedY = 0.52f,
                    spanishFull = "el teléfono", english = "the telephone", gender = NounGender.MASCULINE,
                    memoryHook = "Matte-black handset resting on its minimalist brass dock.",
                    hookKeyword = "handset",
                    exampleSpanish = "Suena el teléfono en el estudio.",
                    exampleEnglish = "The telephone is ringing in the study."
                ),
                LocusItem(
                    id = 50, roomId = 5, roomOrder = 10,
                    landmark = "Wall Calendar",
                    normalizedX = 0.91f, normalizedY = 0.30f,
                    spanishFull = "el calendario", english = "the calendar", gender = NounGender.MASCULINE,
                    memoryHook = "Minimalist grid of dates pinned neatly beside the doorway.",
                    hookKeyword = "dates",
                    exampleSpanish = "Marca la cita en el calendario.",
                    exampleEnglish = "Mark the appointment on the calendar."
                )
            )
        )
    )
}
