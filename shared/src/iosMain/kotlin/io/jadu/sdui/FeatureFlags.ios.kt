package io.jadu.sdui

actual class FeatureFlags {
    actual suspend fun initialize() {
        GrowthBookBridge.initialize()
    }

    actual fun useNewUi(): Boolean {
        return GrowthBookBridge.isOn("use-new-ui")
    }
}

// Implemented in Swift and set before MainViewController is created
object GrowthBookBridge {
    var initialize: () -> Unit = {}
    var isOn: (String) -> Boolean = { false }
}
