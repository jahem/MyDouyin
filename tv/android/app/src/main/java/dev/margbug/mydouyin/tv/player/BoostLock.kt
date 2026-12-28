package dev.margbug.mydouyin.tv.player

/**
 * 长按加速 + 下滑锁倍速（对齐微信视频号，参照 Veyra `PlayerActivity` / `app.js`）:
 * 按住 [BOOST_HOLD_MS] 起 2×，胶囊「2×」；继续下滑到 [BoostSlideHintDp] 提示「下滑锁定」，
 * 到 [BoostSlideLockDp] 真锁定（胶囊「已锁定 / 再次长按解锁」，提示 1 秒自动收起，2× 保持）；
 * 锁定态下上下滑不再切条，只有再次长按解锁。
 *
 * 阈值与三态判定放在这里做成纯函数，手势层只负责喂位移，方便单测。
 */
internal const val BOOST_HOLD_MS = 500L

/** 下滑到这个距离（dp）先给提示，让用户知道再往下会锁定。 */
internal const val BoostSlideHintDp = 12f

/** 下滑到这个距离（dp）真正锁住 2×。 */
internal const val BoostSlideLockDp = 30f

/** 胶囊三态文案（对齐视频号）: 加速中「2× 倍速中」→「下滑锁定」→「已锁定 / 再次长按解锁」。 */
enum class BoostTip(val main: String, val sub: String) {
    SPEED("2× 倍速中", ""),
    SLIDE_HINT("下滑锁定", ""),
    LOCKED("已锁定", "再次长按解锁"),
}

/** 长按加速中一次竖向拖动的台阶：还不够提示 / 够提示 / 该锁定了。 */
internal enum class BoostSlide { SPEED, HINT, LOCK }

/** 长按加速中下滑 [dyPx] 走到哪一级；边界取 >=，先判锁定再判提示。 */
internal fun boostSlideAt(dyPx: Float, hintPx: Float, lockPx: Float): BoostSlide = when {
    dyPx >= lockPx -> BoostSlide.LOCK
    dyPx >= hintPx -> BoostSlide.HINT
    else -> BoostSlide.SPEED
}

/** 松手后这一下长按算什么。 */
internal enum class BoostRelease {
    /** 这一次手势自己锁上的：保持 2×，不回落。 */
    KEEP_LOCKED,

    /** 进来前就已经锁着：这次长按是解锁，回原倍速。 */
    UNLOCK,

    /** 普通长按加速：松手回原倍速。 */
    RELEASE,
}

/**
 * 松手三态：本次刚锁上的优先保持；否则锁定态的这一按算解锁；其余一律回原倍速。
 * 锁定态只可能由这次手势自己立起来（[lockBoost] 只在能加速的 session 上生效），所以不必再判按住与否。
 */
internal fun boostRelease(speedLocked: Boolean, lockedNow: Boolean): BoostRelease = when {
    lockedNow -> BoostRelease.KEEP_LOCKED
    speedLocked -> BoostRelease.UNLOCK
    else -> BoostRelease.RELEASE
}
