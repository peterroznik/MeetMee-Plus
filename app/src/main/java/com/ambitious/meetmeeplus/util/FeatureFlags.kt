package com.ambitious.meetmeeplus.util

import java.util.concurrent.atomic.AtomicBoolean

object FeatureFlags {
    @JvmField
    val ENABLE_CONFIRM_COMPOSE: AtomicBoolean = AtomicBoolean(true)
}
