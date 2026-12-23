package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class ParticleKind {
    SUN_DUST,
    DOOR_SPARKLE,
    WIND_LEAF,
    FROST_FLAKE,
    FLAME_SPARK,
    STEAM_PUFF,
    SOAP_BUBBLE,
    TOAST_CRUMB,
    RELAX_STAR,
    CITRUS_DROP,
    GOLD_GLINT
}

class GameParticle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float,
    var rotation: Float,
    var rotSpeed: Float,
    var life: Float,
    var maxLife: Float,
    var color: Color,
    var kind: ParticleKind,
    var gravity: Float = 0f,
    var floorY: Float = 1.2f
) {
    val alpha: Float
        get() {
            val t = (life / maxLife).coerceIn(0f, 1f)
            return when (kind) {
                ParticleKind.SUN_DUST -> sin(t * PI.toFloat()) * 0.55f
                ParticleKind.STEAM_PUFF -> sin(t * PI.toFloat()) * 0.48f
                ParticleKind.TOAST_CRUMB -> if (t > 0.85f) (1f - t) / 0.15f else 1f
                else -> (1f - t * t).coerceIn(0f, 1f)
            }
        }
}

/**
 * Custom 60fps 2D physics, spring-damper animation, particle emitter, and hit-testing engine
 * for LociLingo's Sunlit Kitchen.
 */
class KitchenGameEngine {

    var frameTick: Long by mutableLongStateOf(0L)
        private set

    var elapsedSeconds: Float = 0f
        private set

    // #1 Front Door (la puerta) — spring-hinged open/close + riveted brass porthole
    var doorOpen: Boolean = false
    var doorAngle: Float = 0f
    private var doorVelocity: Float = 0f

    // #2 Wall Window (la ventana) — spring-hinged shutters + wind gusts
    var windowOpen: Boolean = false
    var windowAngle: Float = 0f
    private var windowVelocity: Float = 0f
    var windowGustEnergy: Float = 0f

    // #3 Refrigerator (el refrigerador) — door ajar + icy vibration shiver
    var fridgeOpen: Boolean = false
    var fridgeCrack: Float = 0f
    private var fridgeCrackVel: Float = 0f
    var fridgeShakeTimer: Float = 0f

    // #4 Gas Stove (la estufa) — blazing flames + rattling stuffed copper pot
    var stoveLit: Boolean = false
    var stoveFlame: Float = 0f
    var potBounceY: Float = 0f
    private var potBounceVel: Float = 0f

    // #5 Sink (el fregadero) — running water + dish stack scrubbing + soap bubbles
    var sinkRunning: Boolean = false
    var sinkFlow: Float = 0f
    var sinkScrubPhase: Float = 0f

    // #6 Coffee Counter (la taza) — warm glowing palms + aromatic steam
    var coffeeWarm: Boolean = false
    var coffeeGlow: Float = 0f
    var coffeePourPulse: Float = 0f

    // #7 Dining Table (la mesa) — hopping toast + gravity crumbs
    var tableCrumbPulse: Float = 0f
    var toastHopY: Float = 0f
    private var toastHopVel: Float = 0f

    // #8 Wooden Chair (la silla) — spring rock + relaxing "see ya!" wave
    var chairRockAngle: Float = 0f
    private var chairRockVel: Float = 0f
    var chairWaveTimer: Float = 0f

    // #9 Fruit Bowl & Knife (el cuchillo) — sharp koo-chee-yo flick slash + split orange
    var knifeSlashTimer: Float = 0f
    var orangeSplit: Float = 0f

    // Dynamic atmospheric crossfade (Morning / Golden Hour / Candlelit Dusk)
    var targetAtmosphere: RoomAtmosphere = RoomAtmosphere.MORNING
    var goldenBlend: Float = 0f
    var duskBlend: Float = 0f
    var wrongShakeTimer: Float = 0f

    // #10 Wall Shelf (el plato) — weighty ceramic platter settle + gleaming glint
    var platterAngle: Float = 0f
    private var platterVel: Float = 0f
    var platterGlintTimer: Float = 0f

    val particles: MutableList<GameParticle> = mutableListOf()
    private val rng = Random(42)
    private var ambientDustAcc = 0f
    private var continuousFxAcc = 0f

    init {
        // Seed initial warm golden dust motes drifting across the sunlit kitchen
        repeat(18) {
            spawnAmbientSunDust(initialRandomLife = true)
        }
    }

    /**
     * Advances all spring physics, prop timers, continuous ambient emitters, and particles.
     */
    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0.001f, 0.05f)
        elapsedSeconds += dt

        // Smooth 60fps atmospheric light grading transitions
        val targetGolden = if (targetAtmosphere == RoomAtmosphere.GOLDEN_HOUR) 1f else 0f
        val targetDusk = if (targetAtmosphere == RoomAtmosphere.CANDLELIT_DUSK) 1f else 0f
        goldenBlend += (targetGolden - goldenBlend) * (dt * 3.8f).coerceAtMost(1f)
        duskBlend += (targetDusk - duskBlend) * (dt * 3.8f).coerceAtMost(1f)
        wrongShakeTimer = (wrongShakeTimer - dt * 3.2f).coerceAtLeast(0f)

        // 1. Weighted walnut door hinge spring-damper (dignified architectural motion)
        val doorTarget = if (doorOpen) 1f else 0f
        val doorForce = (doorTarget - doorAngle) * 58f - doorVelocity * 12.8f
        doorVelocity += doorForce * dt
        doorAngle = (doorAngle + doorVelocity * dt).coerceIn(-0.02f, 1.04f)

        // 2. Window shutters spring-damper
        val winTarget = if (windowOpen) 1f else 0f
        val winForce = (winTarget - windowAngle) * 62f - windowVelocity * 12.4f
        windowVelocity += winForce * dt
        windowAngle = (windowAngle + windowVelocity * dt).coerceIn(-0.02f, 1.05f)
        windowGustEnergy = (windowGustEnergy - dt * 0.55f).coerceAtLeast(if (windowOpen) 0.35f else 0f)

        // 3. Refrigerator ajar + icy vibration shiver
        val fridgeTarget = if (fridgeOpen) 1f else 0f
        val fridgeForce = (fridgeTarget - fridgeCrack) * 70f - fridgeCrackVel * 12f
        fridgeCrackVel += fridgeForce * dt
        fridgeCrack = (fridgeCrack + fridgeCrackVel * dt).coerceIn(0f, 1.1f)
        fridgeShakeTimer = (fridgeShakeTimer - dt * 0.85f).coerceAtLeast(0f)

        // 4. Gas stove flame ramp + stuffed pot bounce
        val flameTarget = if (stoveLit) 1f else 0f
        stoveFlame += (flameTarget - stoveFlame) * (dt * 7f).coerceAtMost(1f)
        if (potBounceY < 0f || abs(potBounceVel) > 0.001f) {
            potBounceVel += 0.34f * dt // gravity downward
            potBounceY += potBounceVel * dt
            if (potBounceY > 0f) {
                potBounceY = 0f
                potBounceVel = -potBounceVel * 0.38f
                if (abs(potBounceVel) < 0.015f) potBounceVel = 0f
            }
        }

        // 5. Sink flow + scrub motion
        val sinkTarget = if (sinkRunning) 1f else 0f
        sinkFlow += (sinkTarget - sinkFlow) * (dt * 8f).coerceAtMost(1f)
        if (sinkFlow > 0.05f) {
            sinkScrubPhase += dt * 7.5f
        }

        // 6. Coffee warmth glow & pour pulse
        val coffeeTarget = if (coffeeWarm) 1f else 0f
        coffeeGlow += (coffeeTarget - coffeeGlow) * (dt * 6f).coerceAtMost(1f)
        coffeePourPulse = (coffeePourPulse - dt * 1.1f).coerceAtLeast(0f)

        // 7. Dining table toast hop + crumbs settle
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

        // 8. Wooden chair spring rock + wave
        val chairForce = -chairRockAngle * 54f - chairRockVel * 4.2f
        chairRockVel += chairForce * dt
        chairRockAngle += chairRockVel * dt
        chairWaveTimer = (chairWaveTimer - dt * 0.52f).coerceAtLeast(0f)

        // 9. Knife flick slash + orange split
        if (knifeSlashTimer > 0f) {
            knifeSlashTimer = (knifeSlashTimer - dt * 1.15f).coerceAtLeast(0f)
            val progress = 1f - knifeSlashTimer
            orangeSplit = if (progress > 0.25f) {
                ((progress - 0.25f) / 0.35f).coerceIn(0f, 1f)
            } else 0f
        } else {
            orangeSplit = (orangeSplit - dt * 0.6f).coerceAtLeast(0f)
        }

        // 10. Heavy wall platter wobble
        val platterForce = -platterAngle * 46f - platterVel * 3.8f
        platterVel += platterForce * dt
        platterAngle += platterVel * dt
        platterGlintTimer = (platterGlintTimer - dt * 0.65f).coerceAtLeast(0f)

        // Continuous ambient emitters
        ambientDustAcc += dt
        if (ambientDustAcc >= 0.35f) {
            ambientDustAcc = 0f
            if (particles.count { it.kind == ParticleKind.SUN_DUST } < 20) {
                spawnAmbientSunDust(initialRandomLife = false)
            }
        }

        continuousFxAcc += dt
        if (continuousFxAcc >= 0.14f) {
            continuousFxAcc = 0f
            if (stoveLit) {
                spawnSteam(0.58f, 0.255f, 1)
                if (rng.nextFloat() < 0.45f) spawnFlameSparks(0.58f, 0.335f, 1)
            }
            if (sinkRunning) {
                spawnSoapBubbles(0.80f, 0.34f, 1)
            }
            if (coffeeWarm) {
                spawnSteam(0.84f, 0.54f, 1)
            }
            if (windowOpen && rng.nextFloat() < 0.35f) {
                spawnWindLeaves(0.35f, 0.20f, 1)
            }
            if (fridgeOpen && rng.nextFloat() < 0.45f) {
                spawnFrostFlakes(0.16f, 0.36f, 1)
            }
        }

        // Advance particles
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.life += dt
            if (p.life >= p.maxLife) {
                iterator.remove()
                continue
            }
            p.vy += p.gravity * dt
            if (p.kind == ParticleKind.SOAP_BUBBLE || p.kind == ParticleKind.STEAM_PUFF) {
                p.vx += sin(elapsedSeconds * 5f + p.rotation) * 0.015f * dt
            }
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.rotation += p.rotSpeed * dt

            // Bounce crumbs gently onto tabletop
            if (p.kind == ParticleKind.TOAST_CRUMB && p.y >= p.floorY) {
                p.y = p.floorY
                p.vy = -abs(p.vy) * 0.35f
                p.vx *= 0.65f
                p.rotSpeed *= 0.5f
            }
        }

        frameTick++
    }

    /**
     * Triggers an interactive prop's physical animation & particle burst and returns the matching
     * synthesized foley sound effect to play.
     *
     * @param forceActive When true (e.g., during Walk & Recall Memory Hints), opens/activates the
     * prop's mnemonic state rather than toggling it closed.
     */
    fun triggerObject(locusId: Int, forceActive: Boolean = false): FoleySound {
        return when (locusId) {
            1 -> {
                doorOpen = if (forceActive) true else !doorOpen
                doorVelocity += if (doorOpen) 3.4f else -3.8f
                if (doorOpen) {
                    spawnDoorSparkles(0.14f, 0.72f, 12)
                    FoleySound.DOOR_OPEN
                } else {
                    FoleySound.DOOR_CLOSE
                }
            }

            2 -> {
                windowOpen = if (forceActive) true else !windowOpen
                windowVelocity += if (windowOpen) 3.6f else -3.2f
                windowGustEnergy = 1f
                if (windowOpen) {
                    spawnWindLeaves(0.35f, 0.20f, 9)
                }
                FoleySound.WINDOW_GUST
            }

            3 -> {
                fridgeOpen = if (forceActive) true else !fridgeOpen
                fridgeShakeTimer = 1f
                spawnFrostFlakes(0.16f, 0.36f, 12)
                FoleySound.FRIDGE_HUM
            }

            4 -> {
                stoveLit = if (forceActive) true else !stoveLit
                potBounceVel = -0.14f
                if (stoveLit) {
                    spawnFlameSparks(0.58f, 0.33f, 10)
                    spawnSteam(0.58f, 0.25f, 6)
                }
                FoleySound.STOVE_IGNITE
            }

            5 -> {
                sinkRunning = if (forceActive) true else !sinkRunning
                if (sinkRunning) {
                    spawnSoapBubbles(0.80f, 0.33f, 12)
                }
                FoleySound.SINK_BUBBLES
            }

            6 -> {
                coffeeWarm = if (forceActive) true else !coffeeWarm
                coffeePourPulse = 1f
                spawnSteam(0.84f, 0.535f, 8)
                spawnGoldGlints(0.84f, 0.56f, 6)
                FoleySound.COFFEE_POUR
            }

            7 -> {
                tableCrumbPulse = 1f
                toastHopVel = -0.06f
                spawnToastCrumbs(0.47f, 0.61f, 12)
                FoleySound.TABLE_CRUMBS
            }

            8 -> {
                chairRockVel = -1.6f
                chairWaveTimer = 1f
                spawnRelaxStars(0.34f, 0.70f, 5)
                FoleySound.CHAIR_ROCK
            }

            9 -> {
                knifeSlashTimer = 1f
                spawnCitrusDrops(0.545f, 0.56f, 8)
                FoleySound.KNIFE_SLICE
            }

            10 -> {
                platterVel = 1.6f
                platterGlintTimer = 1f
                spawnGoldGlints(0.68f, 0.14f, 6)
                FoleySound.PLATTER_CLINK
            }

            else -> FoleySound.PLATTER_CLINK
        }
    }

    fun triggerWrongGuessNudge() {
        wrongShakeTimer = 1f
    }

    /**
     * Resets open/active states gently when switching into Walk & Recall so hints can pop cleanly.
     */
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
    }

    /**
     * Normalized furniture hit-test boxes (0f..1f). Foreground / smaller props are checked first
     * so tapping the Fruit Bowl (#9) takes priority over the Dining Table (#7) beneath it.
     */
    fun hitTestFurniture(nx: Float, ny: Float): Int? {
        for ((id, box) in furnitureHitBoxes) {
            if (box.contains(androidx.compose.ui.geometry.Offset(nx, ny))) {
                return id
            }
        }
        return null
    }

    private fun trimParticlesIfNeeded() {
        while (particles.size > 135) {
            particles.removeAt(0)
        }
    }

    private fun spawnAmbientSunDust(initialRandomLife: Boolean) {
        val maxLife = 5.0f + rng.nextFloat() * 4.0f
        val isDusk = duskBlend > 0.45f
        particles.add(
            GameParticle(
                x = 0.18f + rng.nextFloat() * 0.64f,
                y = 0.16f + rng.nextFloat() * 0.66f,
                vx = (if (isDusk) (rng.nextFloat() - 0.5f) * 0.012f else 0.006f + rng.nextFloat() * 0.008f),
                vy = (if (isDusk) -0.006f - rng.nextFloat() * 0.006f else 0.003f + rng.nextFloat() * 0.006f),
                radius = 0.0024f + rng.nextFloat() * 0.0026f,
                rotation = rng.nextFloat() * 360f,
                rotSpeed = 8f,
                life = if (initialRandomLife) rng.nextFloat() * maxLife else 0f,
                maxLife = maxLife,
                color = if (isDusk) Color(0xFFFFCA6B) else Color(0xFFFFF0C4),
                kind = ParticleKind.SUN_DUST
            )
        )
        trimParticlesIfNeeded()
    }

    private fun spawnDoorSparkles(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            val angle = -0.7f + rng.nextFloat() * 1.4f
            val speed = 0.05f + rng.nextFloat() * 0.09f
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.06f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.14f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.02f,
                    radius = 0.0045f + rng.nextFloat() * 0.004f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = 90f,
                    life = 0f,
                    maxLife = 0.7f + rng.nextFloat() * 0.55f,
                    color = if (it % 2 == 0) Color(0xFFFFE07D) else Color(0xFFFFF8DC),
                    kind = ParticleKind.DOOR_SPARKLE
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnWindLeaves(cx: Float, cy: Float, count: Int) {
        val leafColors = listOf(Color(0xFF56A858), Color(0xFF79C462), Color(0xFFA2D977))
        repeat(count) {
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.08f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.08f,
                    vx = 0.14f + rng.nextFloat() * 0.16f,
                    vy = 0.02f + (rng.nextFloat() - 0.35f) * 0.08f,
                    radius = 0.008f + rng.nextFloat() * 0.005f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = (rng.nextFloat() - 0.5f) * 320f,
                    life = 0f,
                    maxLife = 1.1f + rng.nextFloat() * 0.7f,
                    color = leafColors[it % leafColors.size],
                    kind = ParticleKind.WIND_LEAF,
                    gravity = 0.04f
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnFrostFlakes(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = 0.03f + rng.nextFloat() * 0.07f
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.09f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.14f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed + 0.02f,
                    radius = 0.0055f + rng.nextFloat() * 0.0045f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = 70f,
                    life = 0f,
                    maxLife = 0.9f + rng.nextFloat() * 0.6f,
                    color = if (it % 2 == 0) Color(0xFFD6F4FF) else Color(0xFF7CCBF5),
                    kind = ParticleKind.FROST_FLAKE,
                    gravity = 0.03f
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnFlameSparks(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.08f,
                    y = cy,
                    vx = (rng.nextFloat() - 0.5f) * 0.08f,
                    vy = -0.10f - rng.nextFloat() * 0.12f,
                    radius = 0.004f + rng.nextFloat() * 0.0035f,
                    rotation = 0f,
                    rotSpeed = 0f,
                    life = 0f,
                    maxLife = 0.45f + rng.nextFloat() * 0.45f,
                    color = if (it % 2 == 0) Color(0xFFFFB72B) else Color(0xFFFF6324),
                    kind = ParticleKind.FLAME_SPARK
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnSteam(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.045f,
                    y = cy,
                    vx = (rng.nextFloat() - 0.5f) * 0.018f,
                    vy = -0.055f - rng.nextFloat() * 0.035f,
                    radius = 0.011f + rng.nextFloat() * 0.008f,
                    rotation = rng.nextFloat() * 6f,
                    rotSpeed = 0.5f,
                    life = 0f,
                    maxLife = 1.1f + rng.nextFloat() * 0.5f,
                    color = Color(0xE6FFFFFF),
                    kind = ParticleKind.STEAM_PUFF
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnSoapBubbles(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.09f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.04f,
                    vx = (rng.nextFloat() - 0.5f) * 0.04f,
                    vy = -0.06f - rng.nextFloat() * 0.06f,
                    radius = 0.0065f + rng.nextFloat() * 0.0065f,
                    rotation = rng.nextFloat() * 6f,
                    rotSpeed = 0.8f,
                    life = 0f,
                    maxLife = 1.0f + rng.nextFloat() * 0.8f,
                    color = if (it % 2 == 0) Color(0xBBE0F7FF) else Color(0xBBFFDFF7),
                    kind = ParticleKind.SOAP_BUBBLE
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnToastCrumbs(cx: Float, cy: Float, count: Int) {
        val crumbColors = listOf(Color(0xFFE3A140), Color(0xFFB86C23), Color(0xFFF5D08A))
        repeat(count) {
            val floor = cy + 0.015f + rng.nextFloat() * 0.055f
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.04f,
                    y = cy - 0.015f,
                    vx = (rng.nextFloat() - 0.5f) * 0.16f,
                    vy = -0.09f - rng.nextFloat() * 0.10f,
                    radius = 0.0038f + rng.nextFloat() * 0.0038f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = (rng.nextFloat() - 0.5f) * 280f,
                    life = 0f,
                    maxLife = 1.8f + rng.nextFloat() * 0.6f,
                    color = crumbColors[it % crumbColors.size],
                    kind = ParticleKind.TOAST_CRUMB,
                    gravity = 0.42f,
                    floorY = floor
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnRelaxStars(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.09f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.06f,
                    vx = (rng.nextFloat() - 0.5f) * 0.04f,
                    vy = -0.05f - rng.nextFloat() * 0.05f,
                    radius = 0.006f + rng.nextFloat() * 0.0045f,
                    rotation = rng.nextFloat() * 360f,
                    rotSpeed = 120f,
                    life = 0f,
                    maxLife = 0.9f + rng.nextFloat() * 0.5f,
                    color = if (it % 2 == 0) Color(0xFFFFD166) else Color(0xFFFF9671),
                    kind = ParticleKind.RELAX_STAR
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnCitrusDrops(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            val angle = -2.6f + rng.nextFloat() * 2.1f
            val speed = 0.08f + rng.nextFloat() * 0.12f
            particles.add(
                GameParticle(
                    x = cx,
                    y = cy,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    radius = 0.0042f + rng.nextFloat() * 0.0035f,
                    rotation = 0f,
                    rotSpeed = 0f,
                    life = 0f,
                    maxLife = 0.55f + rng.nextFloat() * 0.35f,
                    color = if (it % 2 == 0) Color(0xFFFF9B26) else Color(0xFFFFD154),
                    kind = ParticleKind.CITRUS_DROP,
                    gravity = 0.36f
                )
            )
        }
        trimParticlesIfNeeded()
    }

    private fun spawnGoldGlints(cx: Float, cy: Float, count: Int) {
        repeat(count) {
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = 0.04f + rng.nextFloat() * 0.06f
            particles.add(
                GameParticle(
                    x = cx + (rng.nextFloat() - 0.5f) * 0.08f,
                    y = cy + (rng.nextFloat() - 0.5f) * 0.04f,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed - 0.02f,
                    radius = 0.0065f + rng.nextFloat() * 0.0045f,
                    rotation = 0f,
                    rotSpeed = 90f,
                    life = 0f,
                    maxLife = 0.7f + rng.nextFloat() * 0.45f,
                    color = Color(0xFFFFD970),
                    kind = ParticleKind.GOLD_GLINT
                )
            )
        }
        trimParticlesIfNeeded()
    }

    companion object {
        private val furnitureHitBoxes: List<Pair<Int, Rect>> = listOf(
            // Smaller foreground props checked first for accurate taps
            9 to Rect(0.49f, 0.50f, 0.61f, 0.61f), // Fruit Bowl & Knife
            10 to Rect(0.54f, 0.08f, 0.83f, 0.21f), // Wall Shelf
            2 to Rect(0.24f, 0.07f, 0.46f, 0.30f), // Wall Window
            1 to Rect(0.02f, 0.50f, 0.23f, 0.94f), // Front Door
            3 to Rect(0.07f, 0.20f, 0.24f, 0.56f), // Refrigerator
            4 to Rect(0.48f, 0.22f, 0.68f, 0.52f), // Gas Stove
            5 to Rect(0.70f, 0.24f, 0.93f, 0.52f), // Stone Sink
            6 to Rect(0.74f, 0.47f, 0.97f, 0.70f), // Coffee Counter
            8 to Rect(0.25f, 0.64f, 0.43f, 0.88f), // Wooden Chair
            7 to Rect(0.33f, 0.52f, 0.66f, 0.74f)  // Dining Table
        )
    }
}
