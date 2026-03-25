package io.jadu.sdui

import android.os.Build

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual val baseUrl: String = "http://10.0.2.2:$SERVER_PORT"