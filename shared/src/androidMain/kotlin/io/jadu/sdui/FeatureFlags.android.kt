package io.jadu.sdui

import com.sdk.growthbook.GBSDKBuilder
import com.sdk.growthbook.GrowthBookSDK
import com.sdk.growthbook.model.toGbString
import com.sdk.growthbook.network.GBNetworkDispatcherOkHttp
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.suspendCancellableCoroutine

actual class FeatureFlags {
    private var sdk: GrowthBookSDK? = null

    actual suspend fun initialize() {
        try {
            suspendCancellableCoroutine { continuation ->
                val builder = GBSDKBuilder(
                    apiKey = "your-api-key",
                    apiHost = "$baseUrl/",
                    attributes = mapOf("id" to "user-1".toGbString()),
                    trackingCallback = { _, _ -> },
                    networkDispatcher = GBNetworkDispatcherOkHttp(
                        OkHttpClient.Builder()
                            .connectTimeout(30, TimeUnit.SECONDS)
                            .readTimeout(30, TimeUnit.SECONDS)
                            .build()
                    ),
                    remoteEval = false
                )
                builder.setRefreshHandler { isRefreshed, _ ->
                    if (continuation.isActive) continuation.resumeWith(Result.success(Unit))
                }
                sdk = builder.initialize()
            }
        } catch (_: Exception) {}
    }

    actual fun useNewUi(): Boolean {
        return sdk?.feature("use-new-ui")?.on ?: false
    }
}
