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

import android.hardware.camera2.CameraMetadata
import org.junit.Assert.assertEquals
import org.junit.Test

class CameraDetailsLabelsTest {
    @Test
    fun lensFacingLabels() {
        assertEquals(R.string.front, lensFacingLabel(CameraMetadata.LENS_FACING_FRONT))
        assertEquals(R.string.back, lensFacingLabel(CameraMetadata.LENS_FACING_BACK))
        assertEquals(R.string.external, lensFacingLabel(CameraMetadata.LENS_FACING_EXTERNAL))
        assertEquals(R.string.unavailable, lensFacingLabel(null))
        assertEquals(R.string.unavailable, lensFacingLabel(-1))
    }

    @Test
    fun hardwareLevelLabels() {
        assertEquals(R.string.legacy, hardwareLevelLabel(CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY))
        assertEquals(R.string.limited, hardwareLevelLabel(CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED))
        assertEquals(R.string.full, hardwareLevelLabel(CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL))
        assertEquals(R.string.level_3, hardwareLevelLabel(CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_3))
        assertEquals(R.string.external, hardwareLevelLabel(CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL))
        assertEquals(R.string.unavailable, hardwareLevelLabel(null))
        assertEquals(R.string.unavailable, hardwareLevelLabel(-1))
    }
}
