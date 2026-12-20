package com.mmdparsadev.cheghad

import android.app.Application
import android.content.Context
import android.os.Vibrator
import android.os.VibratorManager
import androidx.test.core.app.ApplicationProvider
import com.mmdparsadev.cheghad.utils.HapticType
import com.mmdparsadev.cheghad.utils.HapticUtils
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], application = Application::class)
class HapticUtilsRobolectricTest {

    private val context: Context
        get() = ApplicationProvider.getApplicationContext()

    private fun defaultVibrator(): Vibrator =
        context.getSystemService(VibratorManager::class.java).defaultVibrator

    @Test
    fun fallbackEffects_useDistinctEffectsForEveryHapticTypeWithAmplitude() {
        val effects = HapticType.entries.associateWith { type ->
            HapticUtils.buildFallbackEffect(hasAmplitude = true, type = type)
        }

        effects.values.forEach { assertNotNull(it) }
        assertNotEquals(effects[HapticType.LIGHT], effects[HapticType.MEDIUM])
        assertNotEquals(effects[HapticType.MEDIUM], effects[HapticType.HEAVY])
        assertNotEquals(effects[HapticType.SUCCESS], effects[HapticType.ERROR])
        assertTrue(HapticType.ERROR.duration > HapticType.SUCCESS.duration)
    }

    @Test
    fun buildVibrationEffect_returnsDistinctEffectsOnApi36() {
        val vibrator = defaultVibrator()
        val effects = HapticType.entries.associateWith { type ->
            HapticUtils.buildVibrationEffect(vibrator, type)
        }

        effects.values.forEach { assertNotNull(it) }
        assertNotEquals(effects[HapticType.LIGHT], effects[HapticType.MEDIUM])
        assertNotEquals(effects[HapticType.MEDIUM], effects[HapticType.HEAVY])
        assertNotEquals(effects[HapticType.SUCCESS], effects[HapticType.ERROR])
    }
}
