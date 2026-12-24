package com.example

object PalaceData {

    /**
     * Room 1: The Kitchen (La Cocina) — ordered cleanly Left -> Right across the 3D architectural loft!
     * X progression: Door (-3.92) -> Fridge (-3.10) -> Chair (-1.58) -> Window (-1.25) ->
     * Table (-0.15) -> Knife (+0.62) -> Stove (+0.65) -> Shelf (+2.35) -> Sink (+2.42) -> Mug (+3.10)
     */
    val kitchenLoci: List<LocusItem> = listOf(
        LocusItem(
            id = 1, roomId = 1, roomOrder = 1,
            landmark = "Front Door",
            normalizedX = 0.10f, normalizedY = 0.65f,
            spanishFull = "la puerta",
            english = "the door",
            gender = NounGender.FEMININE,
            memoryHook = "Imagine pushing a heavy port hole right through the dark oak door.",
            hookKeyword = "port",
            exampleSpanish = "Cierra la puerta, por favor.",
            exampleEnglish = "Close the door, please."
        ),
        LocusItem(
            id = 2, roomId = 1, roomOrder = 2,
            landmark = "Refrigerator",
            normalizedX = 0.16f, normalizedY = 0.34f,
            spanishFull = "el refrigerador",
            english = "the fridge",
            gender = NounGender.MASCULINE,
            memoryHook = "Easy cognate—feel the icy hum vibrating the brushed-steel door.",
            hookKeyword = "icy hum",
            exampleSpanish = "La leche está en el refrigerador.",
            exampleEnglish = "The milk is in the fridge."
        ),
        LocusItem(
            id = 3, roomId = 1, roomOrder = 3,
            landmark = "Wooden Chair",
            normalizedX = 0.28f, normalizedY = 0.72f,
            spanishFull = "la silla",
            english = "the chair",
            gender = NounGender.FEMININE,
            memoryHook = "Sit back and say 'see ya!' (see-yah) to a long day.",
            hookKeyword = "see ya!",
            exampleSpanish = "Siéntate en la silla.",
            exampleEnglish = "Sit down on the chair."
        ),
        LocusItem(
            id = 4, roomId = 1, roomOrder = 4,
            landmark = "Loft Window",
            normalizedX = 0.35f, normalizedY = 0.22f,
            spanishFull = "la ventana",
            english = "the window",
            gender = NounGender.FEMININE,
            memoryHook = "Fresh vent air sweeps straight through the steel-framed glass.",
            hookKeyword = "vent",
            exampleSpanish = "Abre la ventana.",
            exampleEnglish = "Open the window."
        ),
        LocusItem(
            id = 5, roomId = 1, roomOrder = 5,
            landmark = "Dining Table",
            normalizedX = 0.46f, normalizedY = 0.62f,
            spanishFull = "la mesa",
            english = "the table",
            gender = NounGender.FEMININE,
            memoryHook = "Picture a mess of artisan sourdough crumbs across the wide oak table.",
            hookKeyword = "mess",
            exampleSpanish = "Pon los platos en la mesa.",
            exampleEnglish = "Put the plates on the table."
        ),
        LocusItem(
            id = 6, roomId = 1, roomOrder = 6,
            landmark = "Fruit Bowl & Knife",
            normalizedX = 0.56f, normalizedY = 0.56f,
            spanishFull = "el cuchillo",
            english = "the knife",
            gender = NounGender.MASCULINE,
            memoryHook = "Picture a sharp 'koo-chee-yo' flash slicing cleanly through fresh citrus.",
            hookKeyword = "koo-chee-yo",
            exampleSpanish = "Ten cuidado con el cuchillo.",
            exampleEnglish = "Be careful with the knife."
        ),
        LocusItem(
            id = 7, roomId = 1, roomOrder = 7,
            landmark = "Gas Stove",
            normalizedX = 0.60f, normalizedY = 0.30f,
            spanishFull = "la estufa",
            english = "the stove",
            gender = NounGender.FEMININE,
            memoryHook = "Stuff a heavy copper stockpot onto the blazing blue burner.",
            hookKeyword = "Stuff a",
            exampleSpanish = "La estufa está caliente.",
            exampleEnglish = "The stove is hot."
        ),
        LocusItem(
            id = 8, roomId = 1, roomOrder = 8,
            landmark = "Wall Shelf",
            normalizedX = 0.74f, normalizedY = 0.18f,
            spanishFull = "el plato",
            english = "the plate",
            gender = NounGender.MASCULINE,
            memoryHook = "A heavy cobalt-rimmed platter balances high on the floating oak shelf.",
            hookKeyword = "platter",
            exampleSpanish = "Este plato está limpio.",
            exampleEnglish = "This plate is clean."
        ),
        LocusItem(
            id = 9, roomId = 1, roomOrder = 9,
            landmark = "Stone Sink",
            normalizedX = 0.78f, normalizedY = 0.36f,
            spanishFull = "el fregadero",
            english = "the sink",
            gender = NounGender.MASCULINE,
            memoryHook = "Think of fretting while scrubbing a stack of dishes under running water.",
            hookKeyword = "fretting",
            exampleSpanish = "Deja los platos en el fregadero.",
            exampleEnglish = "Leave the dishes in the sink."
        ),
        LocusItem(
            id = 10, roomId = 1, roomOrder = 10,
            landmark = "Espresso Counter",
            normalizedX = 0.88f, normalizedY = 0.52f,
            spanishFull = "la taza",
            english = "the mug / cup",
            gender = NounGender.FEMININE,
            memoryHook = "A hot stoneware mug tastes bold and warms your palms.",
            hookKeyword = "tastes",
            exampleSpanish = "Quiero una taza de café.",
            exampleEnglish = "I want a cup of coffee."
        )
    )

    val houseRooms: List<PalaceRoom> = listOf(
        PalaceRoom(
            id = 1,
            title = "The Kitchen",
            spanishTitle = "La Cocina",
            floorLabel = "Ground Level · Stop 1",
            pathwayNote = "Start inside the open loft kitchen, moving left to right from the brass-porthole door to the espresso bar.",
            loci = kitchenLoci
        )
    ) + HouseRoomsPart1.rooms + HouseRoomsPart2.rooms

    val allLoci: List<LocusItem> = houseRooms.flatMap { it.loci }
}
