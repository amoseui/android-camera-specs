/*
 * Copyright 2026 amoseui (Amos Lim)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.amoseui.cameraspecs

import android.content.ComponentName
import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.click
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowCameraCharacteristics

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.O_MR1])
class CameraDetailsNavigationTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun restoresRawIdAndListPositionAndShowsDetailsForTheNextSelection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Exercise the missing CameraX backend without starting its hardware initialization in Robolectric.
        shadowOf(context.packageManager).removeService(
            ComponentName(context, "androidx.camera.core.impl.MetadataHolderService"),
        )
        val manager = shadowOf(context.getSystemService(Context.CAMERA_SERVICE) as CameraManager)
        repeat(10) { manager.addCamera(it.toString(), ShadowCameraCharacteristics.newCameraCharacteristics()) }
        val rawId = "usb/front ?#%2F&+背"
        val front = ShadowCameraCharacteristics.newCameraCharacteristics()
        shadowOf(front).set(CameraCharacteristics.LENS_FACING, CameraMetadata.LENS_FACING_FRONT)
        shadowOf(front).set(
            CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL,
            CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL,
        )
        manager.addCamera(rawId, front)
        val unknown = ShadowCameraCharacteristics.newCameraCharacteristics()
        shadowOf(unknown).set(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL, 999)
        manager.addCamera("usb-front", unknown)

        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitForText("Camera1: false")
            val grid = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange))
            val camera = compose.onNodeWithText("Camera ID $rawId")
            grid.performScrollToNode(hasText("Camera ID $rawId"))
            val top = camera.getUnclippedBoundsInRoot().top
            camera.performTouchInput { click() }
            waitForText("Lens facing: Front")
            waitForText("CameraX Extensions: Unavailable")
            compose.onNodeWithText("Hardware level: Full").assertIsDisplayed()

            manager.removeCamera(rawId)
            scenario.recreate()
            camera.assertIsDisplayed()
            compose.onNodeWithText("Lens facing: Front").assertIsDisplayed()

            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            camera.assertTopPositionInRootIsEqualTo(top)
            grid.performScrollToNode(hasText("Camera ID usb-front"))
            val nextCamera = compose.onNodeWithText("Camera ID usb-front")
            val nextTop = nextCamera.getUnclippedBoundsInRoot().top
            nextCamera.performTouchInput { click() }
            waitForText("Lens facing: Unavailable")
            nextCamera.assertIsDisplayed()
            compose.onNodeWithText("Hardware level: Unavailable").assertIsDisplayed()

            compose.onNodeWithContentDescription("Navigate up").performClick()
            nextCamera.assertTopPositionInRootIsEqualTo(nextTop)
            compose.onNodeWithContentDescription("Navigate up").assertDoesNotExist()
        }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }
}
