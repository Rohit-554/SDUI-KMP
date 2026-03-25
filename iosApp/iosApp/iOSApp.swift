import SwiftUI
import ComposeApp
import GrowthBook

@main
struct iOSApp: App {
    init() {
        setupGrowthBook()
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }

    private func setupGrowthBook() {
        let gb = GrowthBookBuilder(
            apiHost: "https://9bca-2405-201-802c-f03e-1da5-c69e-ec6a-dec9.ngrok-free.app",
            clientKey: "yuout-api-key",
            attributes: [:],
            trackingCallback: { _, _ in }
        ).initializer()

        GrowthBookBridge.shared.initialize = { }
        GrowthBookBridge.shared.isOn = { featureKey in
            KotlinBoolean(value: gb.isOn(feature: featureKey))
        }
    }
}
