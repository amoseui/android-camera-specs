/*
 * Copyright 2024 amoseui (Amos Lim)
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

package com.amoseui.cameraspecs.data.camera2

import android.app.Application
import android.content.Context
import android.hardware.Camera
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraExtensionCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import com.amoseui.cameraspecs.testing.shadows.ShadowCameraCharacteristicsExtended
import com.amoseui.cameraspecs.testing.shadows.ShadowCameraExtensionCharacteristics
import com.amoseui.cameraspecs.testing.shadows.ShadowCameraExtensionManager
import dagger.hilt.android.testing.HiltAndroidTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Ignore
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowCamera
import org.robolectric.shadows.ShadowCameraCharacteristics

@HiltAndroidTest
@Config(
    sdk = [Build.VERSION_CODES.TIRAMISU],
    shadows = [
        ShadowCamera::class,
        ShadowCameraCharacteristicsExtended::class,
        ShadowCameraExtensionCharacteristics::class,
        ShadowCameraExtensionManager::class,
    ],
)
@RunWith(RobolectricTestRunner::class)
class CameraIdRepositoryTest {

    @Test
    fun getCameraDetailsReadsExactIdAndReturnsEmptyAfterRemoval() = runTest {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val repository = CameraIdRepository(CameraIdSystemDataSource(context))
        val id = "usb/front?port=2#lens%2F1"
        val characteristics = ShadowCameraCharacteristics.newCameraCharacteristics()
        val facing = CameraMetadata.LENS_FACING_EXTERNAL
        val level = CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL
        shadowOf(characteristics).set(CameraCharacteristics.LENS_FACING, facing)
        shadowOf(characteristics).set(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL, level)
        shadowOf(cameraManager).addCamera(id, characteristics)

        assertEquals(CameraDetails(lensFacing = facing, hardwareLevel = level), repository.getCameraDetails(id))

        shadowOf(cameraManager).removeCamera(id)
        assertEquals(CameraDetails(), repository.getCameraDetails(id))
    }

    @Test
    fun getCameraDetailsPreservesTheAvailableKey() = runTest {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val repository = CameraIdRepository(CameraIdSystemDataSource(context))
        val facingOnly = ShadowCameraCharacteristics.newCameraCharacteristics()
        val facing = CameraMetadata.LENS_FACING_FRONT
        shadowOf(facingOnly).set(CameraCharacteristics.LENS_FACING, facing)
        shadowOf(cameraManager).addCamera("front", facingOnly)
        val levelOnly = ShadowCameraCharacteristics.newCameraCharacteristics()
        val level = CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED
        shadowOf(levelOnly).set(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL, level)
        shadowOf(cameraManager).addCamera("back", levelOnly)

        assertEquals(CameraDetails(lensFacing = facing), repository.getCameraDetails("front"))
        assertEquals(CameraDetails(hardwareLevel = level), repository.getCameraDetails("back"))
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.O_MR1])
    fun refreshPreservesCameraIdsAndMatchesOnlyLegacyIndices() = runTest {
        val context = ApplicationProvider.getApplicationContext<Application>()
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        ShadowCamera.addCameraInfo(0, Camera.CameraInfo())
        val cameraIds = listOf("0", "usb-front", "00", "1", "-1")
        for (id in cameraIds) {
            shadowOf(cameraManager).addCamera(id, ShadowCameraCharacteristics.newCameraCharacteristics())
        }

        val repository = CameraIdRepository(CameraIdSystemDataSource(context))
        repository.refreshCameraIds()

        val cameras = repository.cameraIdStream.first()
        assertEquals(cameraIds.toSet(), cameras.map { it.cameraId }.toSet())
        assertEquals(listOf("0"), cameras.filter { it.camera1Legacy }.map { it.cameraId })
    }

    @Test
    @Config(minSdk = Build.VERSION_CODES.S)
    fun refreshQueriesExtensionsOnlyForStandaloneCameraIds() = runTest {
        ShadowCamera.addCameraInfo(0, Camera.CameraInfo())

        val cameraCharacteristics = ShadowCameraCharacteristicsExtended.newCameraCharacteristics()
        val shadowCameraCharacteristics = shadowOf(cameraCharacteristics)
        shadowCameraCharacteristics.set(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES,
            intArrayOf(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA),
        )

        val context = ApplicationProvider.getApplicationContext<Application>()
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val shadowCameraManager = shadowOf(cameraManager) as ShadowCameraExtensionManager
        shadowCameraManager.addCamera("0", cameraCharacteristics)
        shadowCameraManager.addCamera("2", ShadowCameraCharacteristics.newCameraCharacteristics())
        for (id in listOf("0", "2")) {
            shadowCameraManager.addCameraExtensionCharacteristics(id, ShadowCameraExtensionCharacteristics.newCameraExtensionCharacteristics())
        }

        val repository = CameraIdRepository(CameraIdSystemDataSource(context))
        repository.refreshCameraIds()

        val cameras = repository.cameraIdStream.first()
        assertEquals(
            listOf(
                "0" to CameraData.Type.TYPE_LOGICAL,
                "2" to CameraData.Type.TYPE_PHYSICAL,
                "5" to CameraData.Type.TYPE_PHYSICAL,
                "6" to CameraData.Type.TYPE_PHYSICAL,
                "2" to CameraData.Type.TYPE_NORMAL,
            ),
            cameras.map { it.cameraId to it.type },
        )
        val extensions = listOf(CameraExtensionCharacteristics.EXTENSION_AUTOMATIC, CameraExtensionCharacteristics.EXTENSION_HDR)
        assertEquals(listOf(extensions, extensions, emptyList(), emptyList(), extensions), cameras.map { it.extensionsList })
        assertEquals(listOf("0"), cameras.filter { it.camera1Legacy }.map { it.cameraId })
    }

    @Ignore("java.lang.OutOfMemoryError")
    @Test
    @Config(minSdk = Build.VERSION_CODES.P, maxSdk = Build.VERSION_CODES.R)
    fun refreshCameraIdsTest_minSdk_P_maxSdk_R() = runTest {
        val cameraCharacteristics = ShadowCameraCharacteristics.newCameraCharacteristics()
        val shadowCameraCharacteristics = shadowOf(cameraCharacteristics)
        shadowCameraCharacteristics.set(
            CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES,
            intArrayOf(),
        )

        val cameraManager = ApplicationProvider.getApplicationContext<Application>().getSystemService(Context.CAMERA_SERVICE) as CameraManager
        shadowOf(cameraManager).addCamera("0", cameraCharacteristics)

        val repository = CameraIdRepository(
            CameraIdSystemDataSource(
                ApplicationProvider.getApplicationContext(),
            ),
        )
        repository.refreshCameraIds()

        assertEquals("0", repository.cameraIdStream.first()[0].cameraId)
        assertEquals(CameraData.Type.TYPE_NORMAL, repository.cameraIdStream.first()[0].type)
        assertTrue(repository.cameraIdStream.first()[0].extensionsList.isEmpty())
    }

    @Test
    @Config(maxSdk = Build.VERSION_CODES.O_MR1)
    fun refreshCameraIdsTest_maxSdk_OMR1() = runTest {
        val cameraManager = ApplicationProvider.getApplicationContext<Application>().getSystemService(Context.CAMERA_SERVICE) as CameraManager
        shadowOf(cameraManager).addCamera("0", ShadowCameraCharacteristics.newCameraCharacteristics())

        val repository = CameraIdRepository(
            CameraIdSystemDataSource(
                ApplicationProvider.getApplicationContext(),
            ),
        )
        repository.refreshCameraIds()

        assertEquals("0", repository.cameraIdStream.first()[0].cameraId)
        assertEquals(CameraData.Type.TYPE_NORMAL, repository.cameraIdStream.first()[0].type)
        assertTrue(repository.cameraIdStream.first()[0].extensionsList.isEmpty())
    }
}
