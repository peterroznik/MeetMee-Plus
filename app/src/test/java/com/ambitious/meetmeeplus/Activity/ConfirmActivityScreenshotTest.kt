package com.ambitious.meetmeeplus.Activity

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ambitious.meetmeeplus.util.FeatureFlags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import org.robolectric.shadows.ShadowLooper
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xxhdpi")
class ConfirmActivityScreenshotTest {

    @Test
    fun testConfirmActivity_01_initial() {
        FeatureFlags.ENABLE_CONFIRM_COMPOSE.set(false)
        ActivityScenario.launch(ConfirmActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val okBtn = activity.findViewById<View>(com.ambitious.meetmeeplus.R.id.ok_btn)
                assertNotNull("OK button should be inflated in View mode", okBtn)
                assertEquals(View.VISIBLE, okBtn.visibility)

                val root = activity.window.decorView.rootView
                val width = if (root.width > 0) root.width else 1080
                val height = if (root.height > 0) root.height else 2400
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                root.draw(canvas)
                saveScreenshot(bitmap, "testConfirmActivity_01_initial")
            }
        }
    }

    @Test
    fun testConfirmActivity_01_initial_compose() {
        FeatureFlags.ENABLE_CONFIRM_COMPOSE.set(true)
        ActivityScenario.launch(ConfirmActivity::class.java).use { scenario ->
            ShadowLooper.idleMainLooper()
            scenario.onActivity { activity ->
                val root = activity.window.decorView.rootView
                val width = if (root.width > 0) root.width else 1080
                val height = if (root.height > 0) root.height else 2400
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                canvas.drawColor(Color.WHITE)
                root.draw(canvas)
                saveScreenshot(bitmap, "testConfirmActivity_01_initial_compose")
            }
        }
    }

    private fun saveScreenshot(bitmap: Bitmap, fileName: String) {
        val localDir = File("build/outputs/screenshots/${this::class.java.simpleName}")
        if (!localDir.exists()) {
            localDir.mkdirs()
        }
        val file = File(localDir, "$fileName.png")
        try {
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            println("SCREENSHOT_DIR: ${localDir.absolutePath}")
        } catch (e: IOException) {
            e.printStackTrace()
        }
    }
}
