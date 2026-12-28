package dev.margbug.mydouyin.tv.player

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

/**
 * 长按加速 + 下滑锁倍速（对齐微信视频号，见 [BoostLock]）: 阈值台阶与松手三态是纯逻辑，
 * 这里钉住数值口径，免得改手势层时把 12dp / 30dp 和「刚锁上的要保住」改坏。
 */
class BoostLockTest {
    private val hint = BoostSlideHintDp.dp
    private val lock = BoostSlideLockDp.dp

    @Test
    fun `thresholds are 12dp then 30dp`() {
        assertEquals(12f, BoostSlideHintDp)
        assertEquals(30f, BoostSlideLockDp)
        assertEquals(500L, BOOST_HOLD_MS)
    }

    @Test
    fun `a short drag stays at speed`() {
        assertSame(BoostSlide.SPEED, boostSlideAt(dyPx = 0f, hintPx = 24f, lockPx = 60f))
        assertSame(BoostSlide.SPEED, boostSlideAt(dyPx = 23.5f, hintPx = 24f, lockPx = 60f))
        // 上滑（负位移）永远只是加速，不给「下滑锁定」。
        assertSame(BoostSlide.SPEED, boostSlideAt(dyPx = -80f, hintPx = 24f, lockPx = 60f))
    }

    @Test
    fun `passing the hint threshold arms the lock`() {
        assertSame(BoostSlide.HINT, boostSlideAt(dyPx = hint.value * 2, hintPx = hint.value * 2, lockPx = lock.value * 2))
        assertSame(BoostSlide.HINT, boostSlideAt(dyPx = 59f, hintPx = 24f, lockPx = 60f))
    }

    @Test
    fun `passing the lock threshold locks`() {
        assertSame(BoostSlide.LOCK, boostSlideAt(dyPx = 60f, hintPx = 24f, lockPx = 60f))
        assertSame(BoostSlide.LOCK, boostSlideAt(dyPx = 400f, hintPx = 24f, lockPx = 60f))
    }

    @Test
    fun `the hold that locked stays locked on release`() {
        assertSame(BoostRelease.KEEP_LOCKED, boostRelease(speedLocked = true, lockedNow = true))
    }

    @Test
    fun `a hold while already locked unlocks`() {
        assertSame(BoostRelease.UNLOCK, boostRelease(speedLocked = true, lockedNow = false))
    }

    @Test
    fun `a plain hold hands the speed back`() {
        assertSame(BoostRelease.RELEASE, boostRelease(speedLocked = false, lockedNow = false))
    }

    @Test
    fun `the capsule says what the gesture is doing`() {
        assertEquals("2× 倍速中", BoostTip.SPEED.main)
        assertEquals("下滑锁定", BoostTip.SLIDE_HINT.main)
        assertEquals("已锁定", BoostTip.LOCKED.main)
        assertEquals("再次长按解锁", BoostTip.LOCKED.sub)
        // 前两态没有副文案，胶囊才是一行。
        assertEquals("", BoostTip.SPEED.sub)
        assertEquals("", BoostTip.SLIDE_HINT.sub)
    }
}
