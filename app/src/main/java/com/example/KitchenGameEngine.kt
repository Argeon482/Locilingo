package com.example

import kotlin.math.abs

/**
 * Real-time 60fps spring-damper physics and articulated prop state engine for all 10 rooms
 * of LociLingo's Modern Architectural Loft House.
 */
class KitchenGameEngine {

    @Volatile
    var activeRoomId: Int = 1

    var elapsedSeconds: Float = 0f
        private set

    // --- ROOM 1 (La Cocina) Dedicated Articulated Spring-Damper Props (Left -> Right IDs 1..10) ---

    // #1 Front Door (la puerta) — spring-hinged open/close + riveted brass porthole
    var doorOpen: Boolean = false
    var doorAngle: Float = 0f
    private var doorVelocity: Float = 0f

    // #2 Refrigerator (el refrigerador) — door ajar + icy vibration shiver
    var fridgeOpen: Boolean = false
    var fridgeCrack: Float = 0f
    private var fridgeCrackVel: Float = 0f
    var fridgeShakeTimer: Float = 0f

    // #3 Wooden Chair (la silla) — spring rock + glide
    var chairRockAngle: Float = 0f
    private var chairRockVel: Float = 0f
    var chairWaveTimer: Float = 0f

    // #4 Loft Window (la ventana) — spring-hinged casement sashes + breeze
    var windowOpen: Boolean = false
    var windowAngle: Float = 0f
    private var windowVelocity: Float = 0f
    var windowGustEnergy: Float = 0f

    // #5 Dining Table (la mesa) — sourdough hop + crumbs pulse
    var tableCrumbPulse: Float = 0f
    var toastHopY: Float = 0f
    private var toastHopVel: Float = 0f

    // #6 Fruit Bowl & Knife (el cuchillo) — forged blade flick slash + split citrus
    var knifeSlashTimer: Float = 0f
    var orangeSplit: Float = 0f

    // #7 Gas Stove (la estufa) — gas burner ring + simmering copper stockpot
    var stoveLit: Boolean = false
    var stoveFlame: Float = 0f
    var potBounceY: Float = 0f
    private var potBounceVel: Float = 0f

    // #8 Wall Shelf (el plato) — artisanal cobalt platter settle + glint
    var platterAngle: Float = 0f
    private var platterVel: Float = 0f
    var platterGlintTimer: Float = 0f

    // #9 Stone Sink (el fregadero) — running stream + scrubbing stack + bubbles
    var sinkRunning: Boolean = false
    var sinkFlow: Float = 0f
    var sinkScrubPhase: Float = 0f

    // #10 Espresso Counter (la taza) — warm stoneware glow & aromatic steam
    var coffeeWarm: Boolean = false
    var coffeeGlow: Float = 0f
    var coffeePourPulse: Float = 0f

    // --- ROOMS 2–10 Per-Slot Real-Time 3D Articulation State (Slots 0..9 = Room Orders 1..10) ---
    val slotActive: BooleanArray = BooleanArray(10)
    val slotAnim: FloatArray = FloatArray(10)
    val slotPulse: FloatArray = FloatArray(10)

    // Dynamic atmospheric crossfade (Morning / Golden Hour / Evening Glow)
    @Volatile
    var targetAtmosphere: RoomAtmosphere = RoomAtmosphere.MORNING
    var goldenBlend: Float = 0f
    var duskBlend: Float = 0f
    var wrongShakeTimer: Float = 0f

    /**
     * Advances all spring physics, atmospheric light transitions, and multi-room prop animations.
     */
    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        elapsedSeconds += dt

        // Smooth 60fps atmospheric lighting blend
        val targetGolden = if (targetAtmosphere == RoomAtmosphere.GOLDEN_HOUR) 1f else 0f
        val targetDusk = if (targetAtmosphere == RoomAtmosphere.CANDLELIT_DUSK) 1f else 0f
        goldenBlend += (targetGolden - goldenBlend) * (dt * 3.8f).coerceAtMost(1f)
        duskBlend += (targetDusk - duskBlend) * (dt * 3.8f).coerceAtMost(1f)
        wrongShakeTimer = (wrongShakeTimer - dt * 3.2f).coerceAtLeast(0f)

        // Room 1 spring-dampers
        val doorTarget = if (doorOpen) 1f else 0f
        val doorForce = (doorTarget - doorAngle) * 58f - doorVelocity * 12.8f
        doorVelocity += doorForce * dt
        doorAngle = (doorAngle + doorVelocity * dt).coerceIn(-0.02f, 1.04f)

        val winTarget = if (windowOpen) 1f else 0f
        val winForce = (winTarget - windowAngle) * 62f - windowVelocity * 12.4f
        windowVelocity += winForce * dt
        windowAngle = (windowAngle + windowVelocity * dt).coerceIn(-0.02f, 1.05f)
        windowGustEnergy = (windowGustEnergy - dt * 0.55f).coerceAtLeast(if (windowOpen) 0.35f else 0f)

        val fridgeTarget = if (fridgeOpen) 1f else 0f
        val fridgeForce = (fridgeTarget - fridgeCrack) * 70f - fridgeCrackVel * 12f
        fridgeCrackVel += fridgeForce * dt
        fridgeCrack = (fridgeCrack + fridgeCrackVel * dt).coerceIn(0f, 1.1f)
        fridgeShakeTimer = (fridgeShakeTimer - dt * 0.85f).coerceAtLeast(0f)

        val flameTarget = if (stoveLit) 1f else 0f
        stoveFlame += (flameTarget - stoveFlame) * (dt * 7f).coerceAtMost(1f)
        if (potBounceY < 0f || abs(potBounceVel) > 0.001f) {
            potBounceVel += 0.34f * dt
            potBounceY += potBounceVel * dt
            if (potBounceY > 0f) {
                potBounceY = 0f
                potBounceVel = -potBounceVel * 0.38f
                if (abs(potBounceVel) < 0.015f) potBounceVel = 0f
            }
        }

        val sinkTarget = if (sinkRunning) 1f else 0f
        sinkFlow += (sinkTarget - sinkFlow) * (dt * 8f).coerceAtMost(1f)
        if (sinkFlow > 0.05f) {
            sinkScrubPhase += dt * 7.5f
        }

        val coffeeTarget = if (coffeeWarm) 1f else 0f
        coffeeGlow += (coffeeTarget - coffeeGlow) * (dt * 6f).coerceAtMost(1f)
        coffeePourPulse = (coffeePourPulse - dt * 1.1f).coerceAtLeast(0f)

        tableCrumbPulse = (tableCrumbPulse - dt * 0.4f).coerceAtLeast(0f)
        if (toastHopY < 0f || abs(toastHopVel) > 0.001f) {
            toastHopVel += 0.42f * dt
            toastHopY += toastHopVel * dt
            if (toastHopY > 0f) {
                toastHopY = 0f
                toastHopVel = -toastHopVel * 0.32f
                if (abs(toastHopVel) < 0.012f) toastHopVel = 0f
            }
        }

        val chairForce = -chairRockAngle * 54f - chairRockVel * 4.2f
        chairRockVel += chairForce * dt
        chairRockAngle += chairRockVel * dt
        chairWaveTimer = (chairWaveTimer - dt * 0.52f).coerceAtLeast(0f)

        if (knifeSlashTimer > 0f) {
            knifeSlashTimer = (knifeSlashTimer - dt * 1.15f).coerceAtLeast(0f)
            val progress = 1f - knifeSlashTimer
            orangeSplit = if (progress > 0.25f) {
                ((progress - 0.25f) / 0.35f).coerceIn(0f, 1f)
            } else 0f
        } else {
            orangeSplit = (orangeSplit - dt * 0.6f).coerceAtLeast(0f)
        }

        val platterForce = -platterAngle * 46f - platterVel * 3.8f
        platterVel += platterForce * dt
        platterAngle += platterVel * dt
        platterGlintTimer = (platterGlintTimer - dt * 0.65f).coerceAtLeast(0f)

        // Rooms 2–10 per-slot smooth articulation
        val slotLerp = (dt * 6.5f).coerceAtMost(1f)
        for (i in 0 until 10) {
            val target = if (slotActive[i]) 1f else 0f
            slotAnim[i] += (target - slotAnim[i]) * slotLerp
            slotPulse[i] = (slotPulse[i] - dt * 1.35f).coerceAtLeast(0f)
        }
    }

    /**
     * Triggers an interactive prop's 3D physical animation and returns its matching synthesized foley.
     */
    fun triggerObject(locusId: Int, forceActive: Boolean = false): FoleySound {
        if (locusId in 1..10) {
            return when (locusId) {
                1 -> { // Front Door (la puerta)
                    doorOpen = if (forceActive) true else !doorOpen
                    doorVelocity += if (doorOpen) 3.4f else -3.8f
                    if (doorOpen) FoleySound.DOOR_OPEN else FoleySound.DOOR_CLOSE
                }
                2 -> { // Refrigerator (el refrigerador)
                    fridgeOpen = if (forceActive) true else !fridgeOpen
                    fridgeShakeTimer = 1f
                    FoleySound.FRIDGE_HUM
                }
                3 -> { // Wooden Chair (la silla)
                    chairRockVel = -1.6f
                    chairWaveTimer = 1f
                    FoleySound.CHAIR_ROCK
                }
                4 -> { // Loft Window (la ventana)
                    windowOpen = if (forceActive) true else !windowOpen
                    windowVelocity += if (windowOpen) 3.6f else -3.2f
                    windowGustEnergy = 1f
                    FoleySound.WINDOW_GUST
                }
                5 -> { // Dining Table (la mesa)
                    tableCrumbPulse = 1f
                    toastHopVel = -0.06f
                    FoleySound.TABLE_CRUMBS
                }
                6 -> { // Fruit Bowl & Knife (el cuchillo)
                    knifeSlashTimer = 1f
                    FoleySound.KNIFE_SLICE
                }
                7 -> { // Gas Stove (la estufa)
                    stoveLit = if (forceActive) true else !stoveLit
                    potBounceVel = -0.14f
                    FoleySound.STOVE_IGNITE
                }
                8 -> { // Wall Shelf (el plato)
                    platterVel = 1.6f
                    platterGlintTimer = 1f
                    FoleySound.PLATTER_CLINK
                }
                9 -> { // Stone Sink (el fregadero)
                    sinkRunning = if (forceActive) true else !sinkRunning
                    FoleySound.SINK_BUBBLES
                }
                10 -> { // Espresso Counter (la taza)
                    coffeeWarm = if (forceActive) true else !coffeeWarm
                    coffeePourPulse = 1f
                    FoleySound.COFFEE_POUR
                }
                else -> FoleySound.PLATTER_CLINK
            }
        }

        // Rooms 2–10 (IDs 11..100)
        val slot = ((locusId - 1) % 10).coerceIn(0, 9)
        slotActive[slot] = if (forceActive) true else !slotActive[slot]
        slotPulse[slot] = 1f

        return when (locusId) {
            // Water / wash / rain sounds
            61, 62, 64, 65, 71, 78, 88 -> FoleySound.SINK_BUBBLES
            // Fire / warm glow / steam
            21, 29, 76, 81, 89 -> FoleySound.STOVE_IGNITE
            // Pour / liquids
            31, 32, 37, 63, 73, 100 -> FoleySound.COFFEE_POUR
            // Hinged doors, cabinets, drawers, car, toolbox
            51, 59, 60, 91, 98 -> if (slotActive[slot]) FoleySound.DOOR_OPEN else FoleySound.DOOR_CLOSE
            // Breeze, curtains, fans, dryer, vacuum, outdoor plants/trees/hammock
            25, 30, 72, 79, 83, 84, 85, 86 -> FoleySound.WINDOW_GUST
            // Soft wood / upholstery / beds / rugs / benches
            15, 18, 23, 24, 28, 33, 44, 53, 55, 56, 57, 58, 74, 75, 87 -> FoleySound.CHAIR_ROCK
            // Crisp mechanical / metallic / knives / saws / tools
            16, 35, 36, 46, 48, 94, 95, 96, 97 -> FoleySound.KNIFE_SLICE
            // Hum / electronics / appliances
            27, 45, 49, 54 -> FoleySound.FRIDGE_HUM
            // Crisp ceramic / glass / clock / everyday taps
            else -> FoleySound.PLATTER_CLINK
        }
    }

    fun triggerWrongGuessNudge() {
        wrongShakeTimer = 1f
    }

    fun onRoomChanged(roomId: Int) {
        activeRoomId = roomId
        resetInteractiveStatesForRecall()
    }

    fun resetInteractiveStatesForRecall() {
        doorOpen = false
        windowOpen = false
        fridgeOpen = false
        stoveLit = false
        sinkRunning = false
        coffeeWarm = false
        tableCrumbPulse = 0f
        chairWaveTimer = 0f
        knifeSlashTimer = 0f
        platterGlintTimer = 0f
        for (i in 0 until 10) {
            slotActive[i] = false
            slotAnim[i] = 0f
            slotPulse[i] = 0f
        }
    }
}
