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

import android.hardware.Camera
import android.os.Build
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.test.core.app.ActivityScenario
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [Build.VERSION_CODES.O_MR1], shadows = [CameraIdRefreshTest.CountingCamera::class])
class CameraIdRefreshTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    @Test
    fun refreshesCameraIdsOncePerViewModel() {
        CountingCamera.queries = 0
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            awaitCameraList()
            assertEquals(1, CountingCamera.queries)

            scenario.recreate()
            awaitCameraList()
            assertEquals(1, CountingCamera.queries)
        }

        ActivityScenario.launch(MainActivity::class.java).use {
            awaitCameraList()
            assertEquals(2, CountingCamera.queries)
        }
    }

    private fun awaitCameraList() {
        compose.waitUntil(timeoutMillis = 5_000) {
            compose.onAllNodesWithText("Loading...").fetchSemanticsNodes().isEmpty()
        }
    }

    @Implements(Camera::class)
    class CountingCamera {
        companion object {
            var queries = 0

            @JvmStatic
            @Implementation
            fun getNumberOfCameras(): Int {
                queries++
                return 0
            }
        }
    }
}
