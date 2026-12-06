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

package com.amoseui.cameraspecs.feature.cameraid

import androidx.camera.core.CameraSelector
import androidx.camera.extensions.ExtensionMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CameraXExtensionsTest {
    private val primary = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
    private val other = CameraSelector.Builder().requireLensFacing(CameraSelector.LENS_FACING_BACK).build()
    private val cameras = sequenceOf("0" to primary, "00" to other)

    @Test
    fun queriesAllFiveModesWithTheSelectedCamerasOwnSelector() {
        val queried = mutableListOf<Int>()
        val result = queryCameraXExtensions("00", cameras) { selector, mode ->
            assertSame(other, selector)
            queried += mode
            mode == ExtensionMode.FACE_RETOUCH || mode == ExtensionMode.HDR
        }

        assertEquals(
            listOf(
                ExtensionMode.AUTO,
                ExtensionMode.FACE_RETOUCH,
                ExtensionMode.BOKEH,
                ExtensionMode.HDR,
                ExtensionMode.NIGHT,
            ),
            queried,
        )
        assertEquals(
            CameraXExtensions.Available(listOf(R.string.extension_face_retouch, R.string.extension_hdr)),
            result,
        )
    }

    @Test
    fun distinguishesAnAddressableCameraWithNoModesFromAnAbsentCamera() {
        assertEquals(
            CameraXExtensions.Available(emptyList()),
            queryCameraXExtensions("0", cameras) { selector, _ ->
                assertSame(primary, selector)
                false
            },
        )
        assertEquals(
            CameraXExtensions.Unavailable,
            queryCameraXExtensions("physical/2", cameras) { _, _ -> error("Unexpected mode query") },
        )
    }
}
