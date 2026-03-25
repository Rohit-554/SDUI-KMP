package io.jadu.sdui

expect class FeatureFlags() {
    suspend fun initialize()
    fun useNewUi(): Boolean
}
