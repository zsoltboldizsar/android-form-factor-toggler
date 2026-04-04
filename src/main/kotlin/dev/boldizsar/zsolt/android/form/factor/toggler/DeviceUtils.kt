package dev.boldizsar.zsolt.android.form.factor.toggler

import com.android.ddmlib.IDevice
import com.android.ddmlib.MultiLineReceiver
import com.intellij.openapi.actionSystem.AnActionEvent
import kotlinx.coroutines.suspendCancellableCoroutine
import java.awt.Container
import kotlin.coroutines.resume

private const val PHYSICAL_SIZE = "Physical size: "
private const val DELIMITER = "x"
private const val BASELINE_DENSITY = 160
private const val MINIMUM_TABLET_DENSITY = 600

suspend fun IDevice.isTablet(): Boolean = suspendCancellableCoroutine { continuation ->
    this.executeShellCommand("wm size", object : MultiLineReceiver() {
        override fun processNewLines(lines: Array<out String>?) {
            if (lines.isNullOrEmpty() || lines[0].isEmpty()) {
                continuation.cancel()
                return
            }

            for (line in lines) {
                if (line.startsWith(PHYSICAL_SIZE)) {
                    val (screenWidth, screenHeight) = line.substringAfter(PHYSICAL_SIZE).split(DELIMITER)
                    val densityMultiplier = this@isTablet.density / BASELINE_DENSITY.toDouble()
                    val widthDp = screenWidth.toInt() / densityMultiplier
                    val heightDp = screenHeight.toInt() / densityMultiplier

                    val isTablet = widthDp > MINIMUM_TABLET_DENSITY && heightDp > MINIMUM_TABLET_DENSITY
                    continuation.resume(isTablet)

                    break
                } else {
                    continuation.cancel()
                }
            }
        }

        override fun isCancelled() = false

    })

}

fun getDeviceInFocus(event: AnActionEvent): AndroidDevice? {
    val component = event.inputEvent?.component ?: return null
    var parent = component.parent

    while (parent != null) {
        if (parent.javaClass.simpleName.contains("DeviceToolWindowPanel")) {
            return getPhysicalDeviceInFocus(parent)
        } else if (parent.javaClass.simpleName.contains("EmulatorToolWindowPanel")) {
            return getVirtualDeviceInFocus(parent)
        }
        parent = parent.parent
    }
    return null
}

private fun getPhysicalDeviceInFocus(parent: Container): AndroidDevice? {
    return try {
        val deviceHandleField = parent.javaClass.getDeclaredField("deviceHandle").apply { isAccessible = true }
        val deviceHandle = deviceHandleField.get(parent)
        val serialNumberField = deviceHandle.javaClass.getDeclaredField("serialNumber").apply { isAccessible = true }
        val serialNumber = serialNumberField.get(deviceHandle) as String
        AndroidDevice(serialNumber = serialNumber)
    } catch (_: Exception) {
        null
    }
}

private fun getVirtualDeviceInFocus(parent: Container): AndroidDevice? {
    return try {
        val emulatorField = parent.javaClass.getDeclaredField("emulator").apply { isAccessible = true }
        val emulator = emulatorField.get(parent)
        val emulatorIdField = emulator.javaClass.getDeclaredField("emulatorId").apply { isAccessible = true }
        val emulatorId = emulatorIdField.get(emulator)
        val serialNumberField = emulatorId.javaClass.getDeclaredField("serialNumber").apply { isAccessible = true }
        val serialNumber = serialNumberField.get(emulatorId) as String
        AndroidDevice(serialNumber = serialNumber)
    } catch (_: Exception) {
        null
    }
}