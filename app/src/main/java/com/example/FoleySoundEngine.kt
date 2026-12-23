package com.example

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

enum class FoleySound {
    DOOR_OPEN,
    DOOR_CLOSE,
    WINDOW_GUST,
    FRIDGE_HUM,
    STOVE_IGNITE,
    SINK_BUBBLES,
    COFFEE_POUR,
    TABLE_CRUMBS,
    CHAIR_ROCK,
    KNIFE_SLICE,
    PLATTER_CLINK,
    HARMONIC_LOW,
    HARMONIC_MID,
    HARMONIC_HIGH,
    SOFT_NUDGE
}

/**
 * 100% offline procedural PCM foley sound synthesizer backed by Android SoundPool.
 * Generates short organic 16-bit mono WAV clips into app cache on a background thread
 * so object interactions play with instant, polyphonic game-engine latency.
 */
class FoleySoundEngine(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(6)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val soundIds = mutableMapOf<FoleySound, Int>()
    @Volatile
    private var isMuted: Boolean = false
    @Volatile
    private var isReleased: Boolean = false

    init {
        scope.launch {
            kotlinx.coroutines.delay(300L)
            synthesizeAllClips()
        }
    }

    fun setMuted(muted: Boolean) {
        isMuted = muted
    }

    fun play(sound: FoleySound, volume: Float = 0.85f) {
        if (isMuted || isReleased) return
        val id = soundIds[sound] ?: return
        soundPool.play(id, volume, volume, 1, 0, 1.0f)
    }

    fun playStreakHarmonic(streak: Int) {
        val clip = when {
            streak >= 5 -> FoleySound.HARMONIC_HIGH
            streak >= 2 -> FoleySound.HARMONIC_MID
            else -> FoleySound.HARMONIC_LOW
        }
        play(clip, volume = 0.72f)
    }

    fun release() {
        isReleased = true
        scope.cancel()
        runCatching { soundPool.release() }
    }

    private fun synthesizeAllClips() {
        val dir = File(appContext.cacheDir, "locilingo_sfx").apply { mkdirs() }
        val builders: Map<FoleySound, () -> ShortArray> = mapOf(
            FoleySound.DOOR_OPEN to ::buildDoorOpenSfx,
            FoleySound.DOOR_CLOSE to ::buildDoorCloseSfx,
            FoleySound.WINDOW_GUST to ::buildWindowGustSfx,
            FoleySound.FRIDGE_HUM to ::buildFridgeHumSfx,
            FoleySound.STOVE_IGNITE to ::buildStoveIgniteSfx,
            FoleySound.SINK_BUBBLES to ::buildSinkBubblesSfx,
            FoleySound.COFFEE_POUR to ::buildCoffeePourSfx,
            FoleySound.TABLE_CRUMBS to ::buildTableCrumbsSfx,
            FoleySound.CHAIR_ROCK to ::buildChairRockSfx,
            FoleySound.KNIFE_SLICE to ::buildKnifeSliceSfx,
            FoleySound.PLATTER_CLINK to ::buildPlatterClinkSfx,
            FoleySound.HARMONIC_LOW to { buildNylonChordSfx(doubleArrayOf(293.66, 440.00, 587.33)) },
            FoleySound.HARMONIC_MID to { buildNylonChordSfx(doubleArrayOf(329.63, 493.88, 659.25)) },
            FoleySound.HARMONIC_HIGH to { buildNylonChordSfx(doubleArrayOf(392.00, 587.33, 783.99)) },
            FoleySound.SOFT_NUDGE to ::buildSoftNudgeSfx
        )

        builders.forEach { (sfx, generator) ->
            if (isReleased) return
            runCatching {
                val samples = generator()
                val file = File(dir, "${sfx.name.lowercase()}.wav")
                writeWavFile(file, samples, sampleRate)
                val loadedId = soundPool.load(file.absolutePath, 1)
                soundIds[sfx] = loadedId
            }
        }
    }

    private fun buildDoorOpenSfx(): ShortArray {
        // Metallic brass latch click followed by rising warm wooden hinge creak
        val duration = 0.58
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(101)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // Latch release click (0.00 - 0.05s)
            if (t < 0.05) {
                val clickEnv = exp(-t * 95.0)
                sample += (sin(2 * PI * 1450.0 * t) * 0.45 + (rng.nextDouble() * 2 - 1) * 0.35) * clickEnv
            }
            // Wooden hinge creak (0.06 - 0.54s) with organic slow vibrato + saw harmonics
            if (t >= 0.05) {
                val ct = t - 0.05
                val env = sin((ct / 0.53).coerceIn(0.0, 1.0) * PI) * exp(-ct * 1.4)
                val baseFreq = 210.0 + 165.0 * (ct / 0.53) + 28.0 * sin(2 * PI * 14.0 * ct)
                phase += 2 * PI * baseFreq / sampleRate
                val harmonic = sin(phase) * 0.55 + sin(phase * 2.0) * 0.25 + sin(phase * 3.0) * 0.14
                sample += harmonic * env * 0.52
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildDoorCloseSfx(): ShortArray {
        // Quick wooden swing whoosh + deep solid door thud + brass latch snap
        val duration = 0.42
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(102)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // Soft air whoosh (0.00 - 0.16s)
            if (t < 0.16) {
                val raw = rng.nextDouble() * 2 - 1
                lp += 0.08 * (raw - lp)
                val wEnv = sin((t / 0.16) * PI)
                sample += lp * wEnv * 0.35
            }
            // Solid wooden thud at 0.15s
            if (t >= 0.15) {
                val tt = t - 0.15
                val thudEnv = exp(-tt * 22.0)
                val thudFreq = 115.0 * exp(-tt * 8.0) + 52.0
                sample += sin(2 * PI * thudFreq * tt) * thudEnv * 0.85
                val knockEnv = exp(-tt * 55.0)
                sample += (rng.nextDouble() * 2 - 1) * knockEnv * 0.30
            }
            // Brass latch snap at 0.20s
            if (t >= 0.20) {
                val lt = t - 0.20
                val clickEnv = exp(-lt * 110.0)
                sample += sin(2 * PI * 1820.0 * lt) * clickEnv * 0.35
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildWindowGustSfx(): ShortArray {
        // Crisp wooden shutter flick + airy swirling Mediterranean breeze
        val duration = 0.65
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(202)
        var lp1 = 0.0
        var lp2 = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            if (t < 0.04) {
                sample += sin(2 * PI * 980.0 * t) * exp(-t * 80.0) * 0.35
            }
            val raw = rng.nextDouble() * 2 - 1
            val cutoff = 0.06 + 0.14 * sin((t / duration) * PI)
            lp1 += cutoff * (raw - lp1)
            lp2 += cutoff * (lp1 - lp2)
            val env = sin((t / duration) * PI) * (0.7 + 0.3 * sin(2 * PI * 5.0 * t))
            // Soft wind whistle overtone
            val whistle = sin(2 * PI * (560.0 + 140.0 * sin(2 * PI * 2.2 * t)) * t) * 0.10
            sample += (lp2 * 1.65 + whistle) * env * 0.65
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildFridgeHumSfx(): ShortArray {
        // Low vibrating 60/120Hz icy compressor hum + sparkling frost chime
        val duration = 0.62
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = sin((t / duration) * PI)
            val hum = (sin(2 * PI * 62.0 * t) * 0.45 +
                sin(2 * PI * 124.0 * t) * 0.28 +
                sin(2 * PI * 186.0 * t) * 0.14) * (0.8 + 0.2 * sin(2 * PI * 18.0 * t))
            // Crystalline ice shimmer harmonics
            val iceEnv = exp(-t * 5.2)
            val shimmer = (sin(2 * PI * 1568.0 * t) * 0.16 + sin(2 * PI * 2093.0 * t) * 0.12) * iceEnv
            out[i] = clampToShort(hum * env * 0.62 + shimmer)
        }
        return out
    }

    private fun buildStoveIgniteSfx(): ShortArray {
        // Piezo igniter click + gas flame whoosh + warm sizzling & copper pot rattle
        val duration = 0.68
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(404)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // Two quick piezo igniter clicks
            if (t < 0.025) {
                sample += (rng.nextDouble() * 2 - 1) * exp(-t * 160.0) * 0.6
            } else if (t in 0.07..0.095) {
                sample += (rng.nextDouble() * 2 - 1) * exp(-(t - 0.07) * 160.0) * 0.55
            }
            // Gas flame ignition whoosh + sizzle (0.10 - 0.68s)
            if (t >= 0.10) {
                val ft = t - 0.10
                val raw = rng.nextDouble() * 2 - 1
                lp += 0.12 * (raw - lp)
                val whooshEnv = exp(-ft * 3.8) * (1.0 - exp(-ft * 40.0))
                val sizzle = (raw - lp) * 0.24 * exp(-ft * 2.5)
                sample += lp * whooshEnv * 0.95 + sizzle
                // Subtle copper pot lid clink at 0.24s
                if (ft >= 0.14) {
                    val ct = ft - 0.14
                    val clinkEnv = exp(-ct * 18.0)
                    sample += (sin(2 * PI * 920.0 * ct) * 0.22 + sin(2 * PI * 1385.0 * ct) * 0.12) * clinkEnv
                }
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildSinkBubblesSfx(): ShortArray {
        // Running water splash + 4 ascending playful soap bubble pops
        val duration = 0.66
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(505)
        var lp = 0.0
        val popStarts = listOf(0.08 to 420.0, 0.21 to 560.0, 0.34 to 710.0, 0.47 to 880.0)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val raw = rng.nextDouble() * 2 - 1
            lp += 0.22 * (raw - lp)
            val waterEnv = sin((t / duration) * PI)
            var sample = (raw - lp * 0.5) * waterEnv * 0.22
            for ((start, baseFreq) in popStarts) {
                if (t >= start && t < start + 0.09) {
                    val bt = t - start
                    val bEnv = exp(-bt * 36.0)
                    val freq = baseFreq + bt * 1900.0
                    sample += sin(2 * PI * freq * bt) * bEnv * 0.42
                }
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildCoffeePourSfx(): ShortArray {
        // Warm espresso trickle + cozy ceramic mug & saucer clink
        val duration = 0.56
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(606)
        var lp = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            if (t < 0.38) {
                val raw = rng.nextDouble() * 2 - 1
                lp += 0.16 * (raw - lp)
                val pourEnv = sin((t / 0.38) * PI)
                val pitchMod = sin(2 * PI * (320.0 + t * 480.0) * t) * 0.12
                sample += (lp * 0.55 + pitchMod) * pourEnv * 0.55
            }
            // Ceramic clink at 0.34s
            if (t >= 0.34) {
                val ct = t - 0.34
                val env = exp(-ct * 22.0)
                sample += (sin(2 * PI * 1680.0 * ct) * 0.36 + sin(2 * PI * 2510.0 * ct) * 0.18) * env
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildTableCrumbsSfx(): ShortArray {
        // Playful crisp toast crunch + tumbling crumb taps on wooden table
        val duration = 0.48
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(707)
        val taps = listOf(0.02, 0.07, 0.11, 0.17, 0.23, 0.30, 0.36)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            for ((idx, start) in taps.withIndex()) {
                if (t >= start && t < start + 0.045) {
                    val tt = t - start
                    val env = exp(-tt * 95.0)
                    val tone = sin(2 * PI * (520.0 + idx * 140.0) * tt) * 0.3
                    val crunch = (rng.nextDouble() * 2 - 1) * 0.55
                    sample += (tone + crunch) * env * 0.65
                }
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildChairRockSfx(): ShortArray {
        // Gentle wooden rocking creak + warm relaxing acoustic two-note chime
        val duration = 0.58
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // Soft wood rock creak
            if (t < 0.28) {
                val env = sin((t / 0.28) * PI)
                val freq = 185.0 + 45.0 * sin(2 * PI * 4.0 * t)
                phase += 2 * PI * freq / sampleRate
                sample += (sin(phase) * 0.4 + sin(phase * 2.0) * 0.18) * env * 0.42
            }
            // Warm relaxing chord shimmer (C5 + G5)
            if (t >= 0.12) {
                val ct = t - 0.12
                val env = exp(-ct * 6.5)
                sample += (sin(2 * PI * 523.25 * ct) * 0.25 + sin(2 * PI * 783.99 * ct) * 0.18) * env
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildKnifeSliceSfx(): ShortArray {
        // Metallic steel knife "shing!" + brisk juicy fruit slice swish
        val duration = 0.45
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        val rng = Random(909)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            // Metallic blade shing (0.00 - 0.34s)
            val metalEnv = exp(-t * 10.5)
            val shing = sin(2 * PI * (2420.0 + t * 650.0) * t) * 0.24 +
                sin(2 * PI * 3680.0 * t) * 0.16 +
                sin(2 * PI * 5110.0 * t) * 0.10
            sample += shing * metalEnv
            // Brisk slice swish at 0.08s
            if (t >= 0.08 && t < 0.24) {
                val st = t - 0.08
                val swishEnv = sin((st / 0.16) * PI)
                sample += (rng.nextDouble() * 2 - 1) * swishEnv * 0.36
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildPlatterClinkSfx(): ShortArray {
        // Heavy ceramic platter resonant ring + woody shelf settle thump
        val duration = 0.56
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 8.5)
            val ceramic = sin(2 * PI * 1180.0 * t) * 0.38 +
                sin(2 * PI * 1790.0 * t) * 0.22 +
                sin(2 * PI * 2840.0 * t) * 0.11
            val thump = sin(2 * PI * 150.0 * t) * exp(-t * 28.0) * 0.38
            out[i] = clampToShort(ceramic * env + thump)
        }
        return out
    }

    private fun buildNylonChordSfx(frequencies: DoubleArray): ShortArray {
        // Warm arpeggiated Spanish nylon-guitar harmonic chord
        val duration = 0.78
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0
            frequencies.forEachIndexed { idx, freq ->
                val start = idx * 0.055
                if (t >= start) {
                    val nt = t - start
                    val attack = (nt / 0.008).coerceAtMost(1.0)
                    val decay = exp(-nt * 4.4)
                    val body = sin(2 * PI * freq * nt) * 0.56 +
                        sin(2 * PI * freq * 2.0 * nt) * 0.24 * exp(-nt * 3.0) +
                        sin(2 * PI * freq * 3.0 * nt) * 0.09 * exp(-nt * 5.0)
                    sample += body * attack * decay * 0.42
                }
            }
            out[i] = clampToShort(sample)
        }
        return out
    }

    private fun buildSoftNudgeSfx(): ShortArray {
        // Understated muted hollow timber tap for gentle wrong-guess feedback
        val duration = 0.18
        val count = (sampleRate * duration).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 32.0)
            val freq = 185.0 * exp(-t * 7.0) + 95.0
            out[i] = clampToShort(sin(2 * PI * freq * t) * env * 0.48)
        }
        return out
    }

    private fun clampToShort(value: Double): Short {
        val scaled = (value * 26000.0).coerceIn(Short.MIN_VALUE.toDouble(), Short.MAX_VALUE.toDouble())
        return scaled.toInt().toShort()
    }

    private fun writeWavFile(file: File, pcmSamples: ShortArray, sampleRate: Int) {
        val dataSize = pcmSamples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16) // PCM chunk size
            putShort(1) // AudioFormat = PCM
            putShort(1) // Mono
            putInt(sampleRate)
            putInt(sampleRate * 2) // ByteRate
            putShort(2) // BlockAlign
            putShort(16) // BitsPerSample
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }
        val body = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (sample in pcmSamples) {
            body.putShort(sample)
        }
        FileOutputStream(file).use { fos ->
            fos.write(header.array())
            fos.write(body.array())
        }
    }
}
