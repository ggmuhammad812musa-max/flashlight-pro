package com.example.flashlightpro

import android.content.Context
import android.graphics.Color
import android.hardware.camera2.CameraManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var cameraManager: CameraManager? = null
    private var cameraId: String? = null
    private var isFlashOn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        cameraManager = getSystemService(Context.CAMERA_SERVICE) as CameraManager
        try {
            cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                cameraManager?.getCameraCharacteristics(id)
                    ?.get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
            cameraId = null
        }

        val toggleButton = Button(this).apply {
            text = "تشغيل الفلاش"
            textSize = 20f
            setPadding(48, 32, 48, 32)
            setOnClickListener {
                toggleFlashlight(this)
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#121212"))
            addView(toggleButton)
        }

        setContentView(layout)
    }

    private fun toggleFlashlight(button: Button) {
        val id = cameraId
        if (id == null) {
            Toast.makeText(this, "الفلاش غير متوفر على هذا الجهاز", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val nextState = !isFlashOn
            cameraManager?.setTorchMode(id, nextState)
            isFlashOn = nextState
            button.text = if (isFlashOn) "إيقاف الفلاش" else "تشغيل الفلاش"
        } catch (_: Exception) {
            Toast.makeText(this, "تعذر تغيير حالة الفلاش", Toast.LENGTH_SHORT).show()
        }
    }
}
