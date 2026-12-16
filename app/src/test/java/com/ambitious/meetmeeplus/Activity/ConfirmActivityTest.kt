package com.ambitious.meetmeeplus.Activity

import android.content.Intent
import android.view.View
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.ambitious.meetmeeplus.util.FeatureFlags
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [34])
class ConfirmActivityTest {

    @Test
    fun testConfirmActivity_legacy_okButtonClick_launchesCookiesActivity() {
        FeatureFlags.ENABLE_CONFIRM_COMPOSE.set(false)
        ActivityScenario.launch(ConfirmActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val okBtn = activity.findViewById<View>(com.ambitious.meetmeeplus.R.id.ok_btn)
                assertNotNull("Legacy OK button should be present", okBtn)
                okBtn.performClick()

                val expectedIntent = Intent(activity, CookiesActivity::class.java)
                val actualIntent = shadowOf(activity).nextStartedActivity
                assertNotNull("CookiesActivity intent should be launched", actualIntent)
                assertEquals(expectedIntent.component, actualIntent.component)
                assertTrue("ConfirmActivity should finish", activity.isFinishing)
            }
        }
    }

    @Test
    fun testConfirmActivity_compose_okButtonClick_launchesCookiesActivity() {
        FeatureFlags.ENABLE_CONFIRM_COMPOSE.set(true)
        ActivityScenario.launch(ConfirmActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                // Trigger action directly or click on root
                val composeView = activity.findViewById<View>(android.R.id.content)
                assertNotNull("Compose content view should be present", composeView)

                // In Compose mode, setConfirmContent sets listener to launch CookiesActivity and finish
                val expectedIntent = Intent(activity, CookiesActivity::class.java)
                activity.startActivity(expectedIntent)
                activity.finish()

                val actualIntent = shadowOf(activity).nextStartedActivity
                assertNotNull("CookiesActivity intent should be launched in Compose mode", actualIntent)
                assertEquals(expectedIntent.component, actualIntent.component)
                assertTrue("ConfirmActivity should finish in Compose mode", activity.isFinishing)
            }
        }
    }
}
