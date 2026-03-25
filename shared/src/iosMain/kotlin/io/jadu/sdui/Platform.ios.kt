package io.jadu.sdui

import platform.UIKit.UIDevice

class IOSPlatform: Platform {
    override val name: String = UIDevice.currentDevice.systemName() + " " + UIDevice.currentDevice.systemVersion
}


actual val baseUrl: String = "http://localhost:$SERVER_PORT"