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

import com.amoseui.cameraspecs.data.camera2.CameraData
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraIdResourceTest {
    @Test
    fun unknownExtensionKeepsCameraAndKnownExtensions() {
        val camera = CameraData.Camera.newBuilder()
            .setCameraId("front")
            .addAllExtensions(listOf(4, 999, 3))
            .build()

        val resource = camera.toCameraIdResource()

        assertEquals("front", resource.id)
        assertEquals(listOf(ExtensionType.NIGHT, ExtensionType.HDR), resource.extensions)
        assertEquals(listOf(4, 999, 3), camera.extensionsList)
    }
}
