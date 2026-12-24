package com.example

/**
 * Rooms 6–10 of the 10-Room Architectural Loft House (50 unique Spanish nouns, ordered Left -> Right per room).
 */
object HouseRoomsPart2 {

    val rooms: List<PalaceRoom> = listOf(
        // ROOM 6: Primary Bedroom (El Dormitorio) — IDs 51..60
        PalaceRoom(
            id = 6,
            title = "Primary Bedroom",
            spanishTitle = "El Dormitorio",
            floorLabel = "Upper Suite · Stop 6",
            pathwayNote = "Ascend the oak stairs to the tranquil limewash bedroom suite.",
            loci = listOf(
                LocusItem(
                    id = 51, roomId = 6, roomOrder = 1,
                    landmark = "Oak Wardrobe",
                    normalizedX = 0.12f, normalizedY = 0.44f,
                    spanishFull = "el armario", english = "the wardrobe / closet", gender = NounGender.MASCULINE,
                    memoryHook = "An armoire of warm slatted oak storing your entire wardrobe.",
                    hookKeyword = "armoire",
                    exampleSpanish = "Guarda la chaqueta en el armario.",
                    exampleEnglish = "Put the jacket away in the wardrobe."
                ),
                LocusItem(
                    id = 52, roomId = 6, roomOrder = 2,
                    landmark = "Linen Shirt",
                    normalizedX = 0.22f, normalizedY = 0.48f,
                    spanishFull = "la camisa", english = "the shirt", gender = NounGender.FEMININE,
                    memoryHook = "Think of a crisp tailored chemise hanging on a brass rail.",
                    hookKeyword = "chemise",
                    exampleSpanish = "Esta camisa blanca es de lino.",
                    exampleEnglish = "This white shirt is made of linen."
                ),
                LocusItem(
                    id = 53, roomId = 6, roomOrder = 3,
                    landmark = "Nightstand",
                    normalizedX = 0.30f, normalizedY = 0.62f,
                    spanishFull = "la mesita", english = "the nightstand", gender = NounGender.FEMININE,
                    memoryHook = "Literally a 'little mesa' (small bedside table) beside the mattress.",
                    hookKeyword = "little mesa",
                    exampleSpanish = "Dejé mis gafas sobre la mesita.",
                    exampleEnglish = "I left my glasses on the nightstand."
                ),
                LocusItem(
                    id = 54, roomId = 6, roomOrder = 4,
                    landmark = "Alarm Clock",
                    normalizedX = 0.36f, normalizedY = 0.54f,
                    spanishFull = "el despertador", english = "the alarm clock", gender = NounGender.MASCULINE,
                    memoryHook = "The 'waker-upper' (despertar) chiming softly at dawn.",
                    hookKeyword = "waker-upper",
                    exampleSpanish = "El despertador suena a las siete.",
                    exampleEnglish = "The alarm clock rings at seven."
                ),
                LocusItem(
                    id = 55, roomId = 6, roomOrder = 5,
                    landmark = "Platform Bed",
                    normalizedX = 0.50f, normalizedY = 0.56f,
                    spanishFull = "la cama", english = "the bed", gender = NounGender.FEMININE,
                    memoryHook = "Calm ('cah-mah') stillness settles over the low oak platform bed.",
                    hookKeyword = "Calm",
                    exampleSpanish = "La cama es muy cómoda.",
                    exampleEnglish = "The bed is very comfortable."
                ),
                LocusItem(
                    id = 56, roomId = 6, roomOrder = 6,
                    landmark = "Linen Pillow",
                    normalizedX = 0.54f, normalizedY = 0.42f,
                    spanishFull = "la almohada", english = "the pillow", gender = NounGender.FEMININE,
                    memoryHook = "Imagine resting your head on a cloud of soft almond-colored linen.",
                    hookKeyword = "almond",
                    exampleSpanish = "Prefiero una almohada firme.",
                    exampleEnglish = "I prefer a firm pillow."
                ),
                LocusItem(
                    id = 57, roomId = 6, roomOrder = 7,
                    landmark = "Wool Blanket",
                    normalizedX = 0.62f, normalizedY = 0.66f,
                    spanishFull = "la manta", english = "the blanket", gender = NounGender.FEMININE,
                    memoryHook = "A warm woven throw draped like a protective mantle across the foot of the bed.",
                    hookKeyword = "mantle",
                    exampleSpanish = "Tápate con la manta de lana.",
                    exampleEnglish = "Cover yourself with the wool blanket."
                ),
                LocusItem(
                    id = 58, roomId = 6, roomOrder = 8,
                    landmark = "Crisp Bedsheet",
                    normalizedX = 0.70f, normalizedY = 0.54f,
                    spanishFull = "la sábana", english = "the bedsheet", gender = NounGender.FEMININE,
                    memoryHook = "Vast smooth white cotton stretched wide like a serene savanna.",
                    hookKeyword = "savanna",
                    exampleSpanish = "Cambié la sábana esta mañana.",
                    exampleEnglish = "I changed the bedsheet this morning."
                ),
                LocusItem(
                    id = 59, roomId = 6, roomOrder = 9,
                    landmark = "Oak Dresser",
                    normalizedX = 0.82f, normalizedY = 0.50f,
                    spanishFull = "la cómoda", english = "the dresser", gender = NounGender.FEMININE,
                    memoryHook = "A commodious low walnut commode along the right wall.",
                    hookKeyword = "commode",
                    exampleSpanish = "La cómoda tiene seis compartimentos.",
                    exampleEnglish = "The dresser has six compartments."
                ),
                LocusItem(
                    id = 60, roomId = 6, roomOrder = 10,
                    landmark = "Sliding Drawer",
                    normalizedX = 0.90f, normalizedY = 0.58f,
                    spanishFull = "el cajón", english = "the drawer", gender = NounGender.MASCULINE,
                    memoryHook = "Slide out a heavy wooden box ('kah-hohn') on smooth brass runners.",
                    hookKeyword = "kah-hohn",
                    exampleSpanish = "Abre el primer cajón de la cómoda.",
                    exampleEnglish = "Open the top drawer of the dresser."
                )
            )
        ),

        // ROOM 7: Spa Bathroom (El Baño) — IDs 61..70
        PalaceRoom(
            id = 7,
            title = "Spa Bathroom",
            spanishTitle = "El Baño",
            floorLabel = "Upper Suite · Stop 7",
            pathwayNote = "Slide open the frosted glass door into the honed-limestone spa bathroom.",
            loci = listOf(
                LocusItem(
                    id = 61, roomId = 7, roomOrder = 1,
                    landmark = "Rain Shower",
                    normalizedX = 0.12f, normalizedY = 0.36f,
                    spanishFull = "la ducha", english = "the shower", gender = NounGender.FEMININE,
                    memoryHook = "Warm rainfall pours straight down from the matte-black ceiling head.",
                    hookKeyword = "rainfall",
                    exampleSpanish = "Tomo una ducha caliente al despertar.",
                    exampleEnglish = "I take a hot shower when waking up."
                ),
                LocusItem(
                    id = 62, roomId = 7, roomOrder = 2,
                    landmark = "Artisan Soap",
                    normalizedX = 0.22f, normalizedY = 0.52f,
                    spanishFull = "el jabón", english = "the soap", gender = NounGender.MASCULINE,
                    memoryHook = "A fragrant olive-oil bar ('hah-bohn') rests on a recessed stone ledge.",
                    hookKeyword = "hah-bohn",
                    exampleSpanish = "El jabón huele a lavanda.",
                    exampleEnglish = "The soap smells like lavender."
                ),
                LocusItem(
                    id = 63, roomId = 7, roomOrder = 3,
                    landmark = "Shampoo Bottle",
                    normalizedX = 0.30f, normalizedY = 0.44f,
                    spanishFull = "el champú", english = "the shampoo", gender = NounGender.MASCULINE,
                    memoryHook = "Amber apothecary pump bottle—sounds just like English shampoo.",
                    hookKeyword = "shampoo",
                    exampleSpanish = "Se acabó el champú en la ducha.",
                    exampleEnglish = "The shampoo ran out in the shower."
                ),
                LocusItem(
                    id = 64, roomId = 7, roomOrder = 4,
                    landmark = "Soaking Bathtub",
                    normalizedX = 0.44f, normalizedY = 0.64f,
                    spanishFull = "la bañera", english = "the bathtub", gender = NounGender.FEMININE,
                    memoryHook = "A deep freestanding sculptural stone vessel made for a long bath (baño).",
                    hookKeyword = "bath",
                    exampleSpanish = "Llena la bañera con agua tibia.",
                    exampleEnglish = "Fill the bathtub with warm water."
                ),
                LocusItem(
                    id = 65, roomId = 7, roomOrder = 5,
                    landmark = "Brass Faucet",
                    normalizedX = 0.54f, normalizedY = 0.50f,
                    spanishFull = "el grifo", english = "the faucet", gender = NounGender.MASCULINE,
                    memoryHook = "Picture a sleek sculpted griffin spout curving over the stone basin.",
                    hookKeyword = "griffin",
                    exampleSpanish = "Cierra bien el grifo para no gastar agua.",
                    exampleEnglish = "Turn off the faucet tightly so you don't waste water."
                ),
                LocusItem(
                    id = 66, roomId = 7, roomOrder = 6,
                    landmark = "Waffle Towel",
                    normalizedX = 0.64f, normalizedY = 0.44f,
                    spanishFull = "la toalla", english = "the towel", gender = NounGender.FEMININE,
                    memoryHook = "Thick warmed cotton towel ('toh-ah-yah') draped over a heated brass bar.",
                    hookKeyword = "towel",
                    exampleSpanish = "Aquí tienes una toalla limpia.",
                    exampleEnglish = "Here you have a clean towel."
                ),
                LocusItem(
                    id = 67, roomId = 7, roomOrder = 7,
                    landmark = "Bamboo Toothbrush",
                    normalizedX = 0.72f, normalizedY = 0.52f,
                    spanishFull = "el cepillo", english = "the brush / toothbrush", gender = NounGender.MASCULINE,
                    memoryHook = "A sleek minimalist bristle brush ('seh-pee-yo') in a slate tumbler.",
                    hookKeyword = "seh-pee-yo",
                    exampleSpanish = "Usa el cepillo de dientes después de comer.",
                    exampleEnglish = "Use the toothbrush after eating."
                ),
                LocusItem(
                    id = 68, roomId = 7, roomOrder = 8,
                    landmark = "Horn Comb",
                    normalizedX = 0.80f, normalizedY = 0.56f,
                    spanishFull = "el peine", english = "the comb", gender = NounGender.MASCULINE,
                    memoryHook = "Smooth teeth glide effortlessly without any tangle or pain ('pay-neh').",
                    hookKeyword = "pain",
                    exampleSpanish = "Guardo el peine junto al espejo.",
                    exampleEnglish = "I keep the comb next to the mirror."
                ),
                LocusItem(
                    id = 69, roomId = 7, roomOrder = 9,
                    landmark = "Modern Toilet",
                    normalizedX = 0.86f, normalizedY = 0.66f,
                    spanishFull = "el inodoro", english = "the toilet", gender = NounGender.MASCULINE,
                    memoryHook = "Literally 'odorless' (in + odor)—minimalist wall-hung ceramic fixture.",
                    hookKeyword = "odorless",
                    exampleSpanish = "El inodoro está detrás del muro de cristal.",
                    exampleEnglish = "The toilet is behind the glass partition."
                ),
                LocusItem(
                    id = 70, roomId = 7, roomOrder = 10,
                    landmark = "Glass Scale",
                    normalizedX = 0.92f, normalizedY = 0.76f,
                    spanishFull = "la báscula", english = "the scale", gender = NounGender.FEMININE,
                    memoryHook = "A sleek dark-glass balance platform resting flush on the limestone floor.",
                    hookKeyword = "balance",
                    exampleSpanish = "La báscula está en la esquina del baño.",
                    exampleEnglish = "The scale is in the corner of the bathroom."
                )
            )
        ),

        // ROOM 8: Laundry & Utility (La Lavandería) — IDs 71..80
        PalaceRoom(
            id = 8,
            title = "Laundry Room",
            spanishTitle = "La Lavandería",
            floorLabel = "Utility Wing · Stop 8",
            pathwayNote = "Follow the service hall down to the crisp concrete & steel utility room.",
            loci = listOf(
                LocusItem(
                    id = 71, roomId = 8, roomOrder = 1,
                    landmark = "Washing Machine",
                    normalizedX = 0.14f, normalizedY = 0.54f,
                    spanishFull = "la lavadora", english = "the washing machine", gender = NounGender.FEMININE,
                    memoryHook = "Front-loading steel drum that loves to wash (lavar) your linens.",
                    hookKeyword = "wash",
                    exampleSpanish = "Pon la ropa oscura en la lavadora.",
                    exampleEnglish = "Put the dark clothes in the washing machine."
                ),
                LocusItem(
                    id = 72, roomId = 8, roomOrder = 2,
                    landmark = "Tumble Dryer",
                    normalizedX = 0.24f, normalizedY = 0.54f,
                    spanishFull = "la secadora", english = "the dryer", gender = NounGender.FEMININE,
                    memoryHook = "Warm air dries (secar) every towel in seconds.",
                    hookKeyword = "dries",
                    exampleSpanish = "Saca las toallas de la secadora.",
                    exampleEnglish = "Take the towels out of the dryer."
                ),
                LocusItem(
                    id = 73, roomId = 8, roomOrder = 3,
                    landmark = "Detergent Jug",
                    normalizedX = 0.34f, normalizedY = 0.32f,
                    spanishFull = "el detergente", english = "the detergent", gender = NounGender.MASCULINE,
                    memoryHook = "Clean minimalist dispenser perched on the shelf—direct cognate.",
                    hookKeyword = "cognate",
                    exampleSpanish = "Añade un poco de detergente líquido.",
                    exampleEnglish = "Add a little liquid detergent."
                ),
                LocusItem(
                    id = 74, roomId = 8, roomOrder = 4,
                    landmark = "Woven Basket",
                    normalizedX = 0.44f, normalizedY = 0.72f,
                    spanishFull = "la cesta", english = "the laundry basket", gender = NounGender.FEMININE,
                    memoryHook = "A braided woven chest ('seh-stah') holding folded linens.",
                    hookKeyword = "chest",
                    exampleSpanish = "La cesta está llena de ropa limpia.",
                    exampleEnglish = "The basket is full of clean clothes."
                ),
                LocusItem(
                    id = 75, roomId = 8, roomOrder = 5,
                    landmark = "Folded Clothes",
                    normalizedX = 0.52f, normalizedY = 0.58f,
                    spanishFull = "la ropa", english = "the clothes", gender = NounGender.FEMININE,
                    memoryHook = "Neatly pressed garments stacked like robes ('roh-pah') on the oak counter.",
                    hookKeyword = "robes",
                    exampleSpanish = "Dobla la ropa antes de guardarla.",
                    exampleEnglish = "Fold the clothes before putting them away."
                ),
                LocusItem(
                    id = 76, roomId = 8, roomOrder = 6,
                    landmark = "Steam Iron",
                    normalizedX = 0.62f, normalizedY = 0.48f,
                    spanishFull = "la plancha", english = "the iron", gender = NounGender.FEMININE,
                    memoryHook = "Flattens every crease flat as a smooth plank (plancha).",
                    hookKeyword = "plank",
                    exampleSpanish = "Ten cuidado, la plancha sigue caliente.",
                    exampleEnglish = "Be careful, the iron is still hot."
                ),
                LocusItem(
                    id = 77, roomId = 8, roomOrder = 7,
                    landmark = "Oak Broom",
                    normalizedX = 0.72f, normalizedY = 0.46f,
                    spanishFull = "la escoba", english = "the broom", gender = NounGender.FEMININE,
                    memoryHook = "Sweeps dust clean out of every corner alcove ('es-koh-bah').",
                    hookKeyword = "alcove",
                    exampleSpanish = "Barre el suelo con la escoba.",
                    exampleEnglish = "Sweep the floor with the broom."
                ),
                LocusItem(
                    id = 78, roomId = 8, roomOrder = 8,
                    landmark = "Steel Bucket",
                    normalizedX = 0.78f, normalizedY = 0.68f,
                    spanishFull = "el cubo", english = "the bucket", gender = NounGender.MASCULINE,
                    memoryHook = "A galvanized pail holding a full cubic measure of water.",
                    hookKeyword = "cubic",
                    exampleSpanish = "Llena el cubo con agua y jabón.",
                    exampleEnglish = "Fill the bucket with water and soap."
                ),
                LocusItem(
                    id = 79, roomId = 8, roomOrder = 9,
                    landmark = "Stick Vacuum",
                    normalizedX = 0.85f, normalizedY = 0.48f,
                    spanishFull = "la aspiradora", english = "the vacuum", gender = NounGender.FEMININE,
                    memoryHook = "Powerful suction literally 'aspirates' (inhales) dust from the floor.",
                    hookKeyword = "aspirates",
                    exampleSpanish = "Pasa la aspiradora por la alfombra.",
                    exampleEnglish = "Run the vacuum over the rug."
                ),
                LocusItem(
                    id = 80, roomId = 8, roomOrder = 10,
                    landmark = "Trash Bin",
                    normalizedX = 0.92f, normalizedY = 0.64f,
                    spanishFull = "la basura", english = "the trash / bin", gender = NounGender.FEMININE,
                    memoryHook = "Matte-black step bin keeping every scrap tucked away cleanly.",
                    hookKeyword = "scrap",
                    exampleSpanish = "Saca la basura esta noche.",
                    exampleEnglish = "Take out the trash tonight."
                )
            )
        ),

        // ROOM 9: Rooftop Terrace (La Terraza) — IDs 81..90
        PalaceRoom(
            id = 9,
            title = "Rooftop Terrace",
            spanishTitle = "La Terraza",
            floorLabel = "Outdoor Deck · Stop 9",
            pathwayNote = "Step outside onto the cedar-decked terrace overlooking the open sky.",
            loci = listOf(
                LocusItem(
                    id = 81, roomId = 9, roomOrder = 1,
                    landmark = "Outdoor Grill",
                    normalizedX = 0.12f, normalizedY = 0.54f,
                    spanishFull = "la parrilla", english = "the grill", gender = NounGender.FEMININE,
                    memoryHook = "Glowing embers sear beneath heavy parallel iron grates ('pah-ree-yah').",
                    hookKeyword = "parallel",
                    exampleSpanish = "Preparamos verduras en la parrilla.",
                    exampleEnglish = "We prepare vegetables on the grill."
                ),
                LocusItem(
                    id = 82, roomId = 9, roomOrder = 2,
                    landmark = "Stone Planter",
                    normalizedX = 0.22f, normalizedY = 0.64f,
                    spanishFull = "la maceta", english = "the flowerpot", gender = NounGender.FEMININE,
                    memoryHook = "A massive terracotta-and-stone vessel ('mah-seh-tah') framing the deck.",
                    hookKeyword = "massive",
                    exampleSpanish = "Compré una maceta grande para la terraza.",
                    exampleEnglish = "I bought a large flowerpot for the terrace."
                ),
                LocusItem(
                    id = 83, roomId = 9, roomOrder = 3,
                    landmark = "Blooming Flower",
                    normalizedX = 0.28f, normalizedY = 0.48f,
                    spanishFull = "la flor", english = "the flower", gender = NounGender.FEMININE,
                    memoryHook = "Floral petals catching the warm afternoon breeze.",
                    hookKeyword = "Floral",
                    exampleSpanish = "Esa flor blanca huele increíble.",
                    exampleEnglish = "That white flower smells incredible."
                ),
                LocusItem(
                    id = 84, roomId = 9, roomOrder = 4,
                    landmark = "Olive Tree",
                    normalizedX = 0.38f, normalizedY = 0.34f,
                    spanishFull = "el árbol", english = "the tree", gender = NounGender.MASCULINE,
                    memoryHook = "Think of Arbor Day—a sculpted Mediterranean olive tree in cedar.",
                    hookKeyword = "Arbor",
                    exampleSpanish = "El árbol da sombra por la tarde.",
                    exampleEnglish = "The tree gives shade in the afternoon."
                ),
                LocusItem(
                    id = 85, roomId = 9, roomOrder = 5,
                    landmark = "Woven Hammock",
                    normalizedX = 0.50f, normalizedY = 0.60f,
                    spanishFull = "la hamaca", english = "the hammock", gender = NounGender.FEMININE,
                    memoryHook = "Sway effortlessly in a natural canvas hammock suspended on teak posts.",
                    hookKeyword = "hammock",
                    exampleSpanish = "Me gusta leer en la hamaca.",
                    exampleEnglish = "I like to read in the hammock."
                ),
                LocusItem(
                    id = 86, roomId = 9, roomOrder = 6,
                    landmark = "Sun Parasol",
                    normalizedX = 0.60f, normalizedY = 0.28f,
                    spanishFull = "la sombrilla", english = "the sun umbrella / parasol", gender = NounGender.FEMININE,
                    memoryHook = "Casts cool shade ('sombra') across the terrace lounge.",
                    hookKeyword = "sombra",
                    exampleSpanish = "Abre la sombrilla porque hace sol.",
                    exampleEnglish = "Open the sun umbrella because it is sunny."
                ),
                LocusItem(
                    id = 87, roomId = 9, roomOrder = 7,
                    landmark = "Teak Bench",
                    normalizedX = 0.68f, normalizedY = 0.66f,
                    spanishFull = "el banco", english = "the bench", gender = NounGender.MASCULINE,
                    memoryHook = "A long architectural teak seating bank overlooking the courtyard.",
                    hookKeyword = "bank",
                    exampleSpanish = "Nos sentamos en el banco de madera.",
                    exampleEnglish = "We sit on the wooden bench."
                ),
                LocusItem(
                    id = 88, roomId = 9, roomOrder = 8,
                    landmark = "Stone Fountain",
                    normalizedX = 0.78f, normalizedY = 0.52f,
                    spanishFull = "la fuente", english = "the fountain", gender = NounGender.FEMININE,
                    memoryHook = "Calm cascading water flows over a minimalist dark basalt fount.",
                    hookKeyword = "fount",
                    exampleSpanish = "El sonido de la fuente es relajante.",
                    exampleEnglish = "The sound of the fountain is relaxing."
                ),
                LocusItem(
                    id = 89, roomId = 9, roomOrder = 9,
                    landmark = "Brass Lantern",
                    normalizedX = 0.85f, normalizedY = 0.44f,
                    spanishFull = "la linterna", english = "the lantern", gender = NounGender.FEMININE,
                    memoryHook = "Warm architectural glass lantern glowing softly at twilight.",
                    hookKeyword = "lantern",
                    exampleSpanish = "Enciende la linterna cuando anochezca.",
                    exampleEnglish = "Turn on the lantern when night falls."
                ),
                LocusItem(
                    id = 90, roomId = 9, roomOrder = 10,
                    landmark = "City Bicycle",
                    normalizedX = 0.92f, normalizedY = 0.62f,
                    spanishFull = "la bicicleta", english = "the bicycle", gender = NounGender.FEMININE,
                    memoryHook = "Minimalist matte-black commuter bicycle parked by the terrace rail.",
                    hookKeyword = "bicycle",
                    exampleSpanish = "Voy al mercado en bicicleta.",
                    exampleEnglish = "I go to the market by bicycle."
                )
            )
        ),

        // ROOM 10: Workshop Garage (El Garaje) — IDs 91..100
        PalaceRoom(
            id = 10,
            title = "Workshop Garage",
            spanishTitle = "El Garaje",
            floorLabel = "Atelier Level · Stop 10",
            pathwayNote = "Complete the house tour in the concrete workshop and garage atelier.",
            loci = listOf(
                LocusItem(
                    id = 91, roomId = 10, roomOrder = 1,
                    landmark = "Parked Car",
                    normalizedX = 0.16f, normalizedY = 0.58f,
                    spanishFull = "el coche", english = "the car", gender = NounGender.MASCULINE,
                    memoryHook = "A sleek modern coach ('koh-cheh') parked cleanly on the epoxy floor.",
                    hookKeyword = "coach",
                    exampleSpanish = "El coche está listo en el garaje.",
                    exampleEnglish = "The car is ready in the garage."
                ),
                LocusItem(
                    id = 92, roomId = 10, roomOrder = 2,
                    landmark = "Spare Wheel",
                    normalizedX = 0.28f, normalizedY = 0.68f,
                    spanishFull = "la rueda", english = "the wheel / tire", gender = NounGender.FEMININE,
                    memoryHook = "Rolls smoothly down the road ('rweh-dah') on spoked alloy rims.",
                    hookKeyword = "road",
                    exampleSpanish = "Revisa la presión de cada rueda.",
                    exampleEnglish = "Check the pressure of each tire."
                ),
                LocusItem(
                    id = 93, roomId = 10, roomOrder = 3,
                    landmark = "Cycling Helmet",
                    normalizedX = 0.38f, normalizedY = 0.44f,
                    spanishFull = "el casco", english = "the helmet", gender = NounGender.MASCULINE,
                    memoryHook = "A matte-slate protective cask shell mounted on the wall rack.",
                    hookKeyword = "cask",
                    exampleSpanish = "Ponte siempre el casco al salir.",
                    exampleEnglish = "Always put on your helmet when heading out."
                ),
                LocusItem(
                    id = 94, roomId = 10, roomOrder = 4,
                    landmark = "Tool Rack",
                    normalizedX = 0.48f, normalizedY = 0.36f,
                    spanishFull = "la herramienta", english = "the tool", gender = NounGender.FEMININE,
                    memoryHook = "Forged from iron (hierro) and hung neatly along the steel pegboard.",
                    hookKeyword = "iron",
                    exampleSpanish = "Cada herramienta tiene su lugar exacto.",
                    exampleEnglish = "Every tool has its exact place."
                ),
                LocusItem(
                    id = 95, roomId = 10, roomOrder = 5,
                    landmark = "Oak Hammer",
                    normalizedX = 0.56f, normalizedY = 0.52f,
                    spanishFull = "el martillo", english = "the hammer", gender = NounGender.MASCULINE,
                    memoryHook = "Imagine martial precision striking a clean brass nail ('mar-tee-yo').",
                    hookKeyword = "martial",
                    exampleSpanish = "Pásame el martillo para colgar el cuadro.",
                    exampleEnglish = "Pass me the hammer to hang the frame."
                ),
                LocusItem(
                    id = 96, roomId = 10, roomOrder = 6,
                    landmark = "Screwdriver",
                    normalizedX = 0.64f, normalizedY = 0.54f,
                    spanishFull = "el destornillador", english = "the screwdriver", gender = NounGender.MASCULINE,
                    memoryHook = "Turns ('tornar') tiny screws smoothly into warm oak joinery.",
                    hookKeyword = "Turns",
                    exampleSpanish = "Ajusta la bisagra con el destornillador.",
                    exampleEnglish = "Tighten the hinge with the screwdriver."
                ),
                LocusItem(
                    id = 97, roomId = 10, roomOrder = 7,
                    landmark = "Hand Saw",
                    normalizedX = 0.72f, normalizedY = 0.46f,
                    spanishFull = "la sierra", english = "the saw", gender = NounGender.FEMININE,
                    memoryHook = "Serrated steel teeth jagged like the peaks of a Sierra mountain range.",
                    hookKeyword = "Sierra",
                    exampleSpanish = "Cortamos la tabla con la sierra.",
                    exampleEnglish = "We cut the board with the saw."
                ),
                LocusItem(
                    id = 98, roomId = 10, roomOrder = 8,
                    landmark = "Steel Toolbox",
                    normalizedX = 0.80f, normalizedY = 0.62f,
                    spanishFull = "la caja", english = "the box / toolbox", gender = NounGender.FEMININE,
                    memoryHook = "A matte-steel hinged case ('kah-hah') organizing every fastener.",
                    hookKeyword = "case",
                    exampleSpanish = "Guarda los clavos dentro de la caja.",
                    exampleEnglish = "Keep the nails inside the box."
                ),
                LocusItem(
                    id = 99, roomId = 10, roomOrder = 9,
                    landmark = "Coiled Rope",
                    normalizedX = 0.86f, normalizedY = 0.48f,
                    spanishFull = "la cuerda", english = "the rope", gender = NounGender.FEMININE,
                    memoryHook = "Thick braided cord coiled neatly on a blackened-steel wall hook.",
                    hookKeyword = "cord",
                    exampleSpanish = "Ata la carga con la cuerda resistente.",
                    exampleEnglish = "Tie the load with the sturdy rope."
                ),
                LocusItem(
                    id = 100, roomId = 10, roomOrder = 10,
                    landmark = "Paint Can",
                    normalizedX = 0.92f, normalizedY = 0.64f,
                    spanishFull = "la pintura", english = "the paint", gender = NounGender.FEMININE,
                    memoryHook = "A brushed tin of architectural slate paint ready for a fresh coat.",
                    hookKeyword = "paint",
                    exampleSpanish = "Elegimos una pintura gris cálida.",
                    exampleEnglish = "We chose a warm gray paint."
                )
            )
        )
    )
}
