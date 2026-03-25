package io.jadu.sdui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.yandex.divkit.multiplatform.DivKit
import com.yandex.divkit.multiplatform.dependencies.ActionHandler
import com.yandex.divkit.multiplatform.dependencies.DivKitDependencies
import com.yandex.divkit.multiplatform.dependencies.ErrorReporter
import kotlinx.coroutines.launch

private val dependencies = DivKitDependencies(
    actionHandler = object : ActionHandler {
        override fun handle(divKit: DivKit, url: String) {
            when {
                url.startsWith("app://action/") -> {
                    // handle deep link / navigation
                }
            }
        }
    },
    errorReporter = object : ErrorReporter {
        override fun report(cardId: String, message: String) {}
    }
)
private val repository = HomeRepository()
private val featureFlags = FeatureFlags()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App() {
    MaterialTheme {
        var jsonData by remember { mutableStateOf<String?>(null) }
        var error by remember { mutableStateOf<String?>(null) }
        var useNewUi by remember { mutableStateOf(false) }
        var isRefreshing by remember { mutableStateOf(false) }
        var refreshKey by remember { mutableStateOf(0) }
        val scope = rememberCoroutineScope()

        // Initialize GrowthBook once only
        LaunchedEffect(Unit) {
            try {
                featureFlags.initialize()
                useNewUi = featureFlags.useNewUi()
                jsonData = repository.getHomeJson()
            } catch (e: Exception) {
                error = e.message ?: "Unknown error"
            }
        }

        Box(modifier = Modifier.fillMaxSize().statusBarsPadding(), contentAlignment = Alignment.Center) {
            when {
                error != null -> Text("Error: $error")
                jsonData == null -> CircularProgressIndicator()
                else -> PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = {
                        scope.launch {
                            isRefreshing = true
                            try {
                                // Re-check flag and re-fetch JSON, but don't re-initialize SDK
                                useNewUi = featureFlags.useNewUi()
                                jsonData = repository.getHomeJson()
                                refreshKey++
                                error = null
                            } catch (e: Exception) {
                                error = e.message ?: "Unknown error"
                            } finally {
                                isRefreshing = false
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (useNewUi) {
                        key(refreshKey) {
                            DivKit(dependencies) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    DivView(
                                        cardId = "home_screen",
                                        jsonData = jsonData!!,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Old UI — feature flag is off")
                        }
                    }
                }
            }
        }
    }
}
