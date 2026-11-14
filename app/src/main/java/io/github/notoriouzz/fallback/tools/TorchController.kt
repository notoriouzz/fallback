package io.github.notoriouzz.fallback.tools

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

/**
 * Camera torch control via CameraManager.setTorchMode(). This requires no
 * CAMERA permission. Devices without a torch are reported via [hasTorch].
 */
class TorchController(context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

    val hasTorch: Boolean by lazy {
        runCatching { cameraManager.cameraIdList.any { isTorchUnit(it) } }.getOrDefault(false)
    }

    private var torchOn = false
    private var torchCameraId: String? = null

    private fun isTorchUnit(cameraId: String): Boolean =
        cameraManager.getCameraCharacteristics(cameraId)
            .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true

    fun setTorch(on: Boolean) {
        if (!hasTorch) return
        runCatching {
            val id = torchCameraId ?: cameraManager.cameraIdList.firstOrNull { isTorchUnit(it) } ?: return
            torchCameraId = id
            cameraManager.setTorchMode(id, on)
            torchOn = on
        }
    }

    fun isTorchOn(): Boolean = torchOn

    fun turnOff() = setTorch(false)
}
