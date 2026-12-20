package com.mmdparsadev.cheghad.utils

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat

object HapticUtils {

    fun vibrate(context: Context, type: HapticType) {
        try {
            val vibrator = resolveVibrator(context) ?: return
            if (!vibrator.hasVibrator()) return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = buildVibrationEffect(vibrator, type)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val vibrationAttributes = VibrationAttributes.Builder()
                        .setUsage(VibrationAttributes.USAGE_TOUCH)
                        .build()
                    vibrator.vibrate(effect, vibrationAttributes)
                } else {
                    val audioAttributes = AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .build()
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(effect, audioAttributes)
                }
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(type.duration)
            }
        } catch (_: Exception) {
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.getSystemService(context, VibratorManager::class.java)?.defaultVibrator
        } else {
            ContextCompat.getSystemService(context, Vibrator::class.java)
        }

    @RequiresApi(Build.VERSION_CODES.O)
    internal fun buildVibrationEffect(vibrator: Vibrator, type: HapticType): VibrationEffect {
        // Use strong hardware primitives on LRA motors so each gesture feels distinct and tangible.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            buildComposedEffect(vibrator, type)?.let { return it }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            buildPredefinedEffect(vibrator, type)?.let { return it }
        }

        return buildFallbackEffect(vibrator.hasAmplitudeControl(), type)
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun buildComposedEffect(vibrator: Vibrator, type: HapticType): VibrationEffect? {
        return when (type) {
            HapticType.LIGHT -> {
                if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_TICK)) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 1.0f)
                        .compose()
                } else null
            }

            HapticType.MEDIUM -> {
                if (vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_CLICK)) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.95f)
                        .compose()
                } else null
            }

            HapticType.HEAVY -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_THUD,
                        VibrationEffect.Composition.PRIMITIVE_CLICK
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.9f, 30)
                        .compose()
                } else if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL, 0.85f, 28)
                        .compose()
                } else null
            }

            HapticType.SUCCESS -> {
                if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_TICK
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.9f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 40)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.8f, 35)
                        .compose()
                } else if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_QUICK_RISE,
                        VibrationEffect.Composition.PRIMITIVE_CLICK
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_RISE, 0.9f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 40)
                        .compose()
                } else null
            }

            HapticType.ERROR -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                    vibrator.areAllPrimitivesSupported(VibrationEffect.Composition.PRIMITIVE_THUD)
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 1.0f, 55)
                        .compose()
                } else if (vibrator.areAllPrimitivesSupported(
                        VibrationEffect.Composition.PRIMITIVE_CLICK,
                        VibrationEffect.Composition.PRIMITIVE_QUICK_FALL
                    )
                ) {
                    VibrationEffect.startComposition()
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_QUICK_FALL, 1.0f, 50)
                        .addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 1.0f, 50)
                        .compose()
                } else null
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun buildPredefinedEffect(vibrator: Vibrator, type: HapticType): VibrationEffect? {
        // EFFECT_TICK is barely perceptible on many OEMs, so let LIGHT fall back to a crisp one-shot.
        val effectId = when (type) {
            HapticType.LIGHT -> return null
            HapticType.MEDIUM -> VibrationEffect.EFFECT_CLICK
            HapticType.HEAVY -> VibrationEffect.EFFECT_HEAVY_CLICK
            HapticType.SUCCESS -> VibrationEffect.EFFECT_DOUBLE_CLICK
            HapticType.ERROR -> return null
        }

        val supported = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            vibrator.areAllEffectsSupported(effectId) == Vibrator.VIBRATION_EFFECT_SUPPORT_YES
        } else {
            true
        }
        return if (supported) VibrationEffect.createPredefined(effectId) else null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    internal fun buildFallbackEffect(hasAmplitude: Boolean, type: HapticType): VibrationEffect {
        return when (type) {
            HapticType.LIGHT -> VibrationEffect.createOneShot(
                25,
                if (hasAmplitude) 135 else VibrationEffect.DEFAULT_AMPLITUDE
            )

            HapticType.MEDIUM -> VibrationEffect.createOneShot(
                40,
                if (hasAmplitude) 205 else VibrationEffect.DEFAULT_AMPLITUDE
            )

            HapticType.HEAVY -> VibrationEffect.createOneShot(
                65,
                if (hasAmplitude) 255 else VibrationEffect.DEFAULT_AMPLITUDE
            )

            HapticType.SUCCESS -> VibrationEffect.createWaveform(
                longArrayOf(0, 30, 50, 55),
                if (hasAmplitude) intArrayOf(0, 170, 0, 255)
                else intArrayOf(
                    0,
                    VibrationEffect.DEFAULT_AMPLITUDE,
                    0,
                    VibrationEffect.DEFAULT_AMPLITUDE
                ),
                -1
            )

            HapticType.ERROR -> VibrationEffect.createWaveform(
                longArrayOf(0, 50, 50, 50, 50, 65),
                if (hasAmplitude) intArrayOf(0, 255, 0, 255, 0, 255)
                else intArrayOf(
                    0,
                    VibrationEffect.DEFAULT_AMPLITUDE,
                    0,
                    VibrationEffect.DEFAULT_AMPLITUDE,
                    0,
                    VibrationEffect.DEFAULT_AMPLITUDE
                ),
                -1
            )
        }
    }
}

enum class HapticType(val duration: Long) {
    LIGHT(25),
    MEDIUM(40),
    HEAVY(65),
    SUCCESS(135),
    ERROR(265)
}
