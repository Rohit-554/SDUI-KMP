package io.jadu.sdui

actual class FeatureFlags {
    actual suspend fun initialize() {}
    actual fun useNewUi(): Boolean = false
}
