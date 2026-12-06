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

import android.content.Context
import android.hardware.Camera
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CameraMetadata
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.dataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

val Context.cameraDataStore: DataStore<CameraData> by dataStore(
    fileName = "camera.proto",
    serializer = CameraDataSerializer,
)

class CameraIdSystemDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    val cameraIdStream: Flow<List<CameraData.Camera>> = context.cameraDataStore.data.map {
        it.camerasList
    }

    suspend fun getCameraDetails(cameraId: String): CameraDetails = withContext(Dispatchers.IO) {
        val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return@withContext CameraDetails()
        val characteristics = try {
            // Android 9 exposes physical IDs but can query only standalone cameras.
            if (Build.VERSION.SDK_INT == Build.VERSION_CODES.P && cameraId !in cameraManager.cameraIdList) {
                return@withContext CameraDetails()
            }
            cameraManager.getCameraCharacteristics(cameraId)
        } catch (_: CameraAccessException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        } catch (_: SecurityException) {
            null
        }
        CameraDetails(
            lensFacing = characteristics?.get(CameraCharacteristics.LENS_FACING),
            hardwareLevel = characteristics?.get(CameraCharacteristics.INFO_SUPPORTED_HARDWARE_LEVEL),
        )
    }

    suspend fun refreshCameraIds() {
        val camera1Ids = (0 until Camera.getNumberOfCameras()).mapTo(mutableSetOf()) { it.toString() }
        context.cameraDataStore.updateData {
            val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
            val standaloneIds = cameraManager.cameraIdList.toSet()
            it.toBuilder()
                .clearCameras()
                .addAllCameras(
                    getCameraIds(cameraManager, standaloneIds).map { (cameraId, type) ->
                        CameraData.Camera.newBuilder()
                            .setCameraId(cameraId)
                            .setType(type)
                            .setCamera1Legacy(cameraId in camera1Ids)
                            .apply {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && cameraId in standaloneIds) {
                                    addAllExtensions(cameraManager.getCameraExtensionCharacteristics(cameraId).supportedExtensions)
                                }
                            }
                            .build()
                    },
                )
                .build()
        }
    }

    private fun getCameraIds(
        cameraManager: CameraManager,
        standaloneIds: Set<String>,
    ): List<Pair<String, CameraData.Type>> {
        val list = mutableListOf<Pair<String, CameraData.Type>>()
        standaloneIds.forEach {
            val cameraCharacteristics = cameraManager.getCameraCharacteristics(it)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && cameraCharacteristics.get(CameraCharacteristics.REQUEST_AVAILABLE_CAPABILITIES)
                    ?.contains(CameraMetadata.REQUEST_AVAILABLE_CAPABILITIES_LOGICAL_MULTI_CAMERA) == true
            ) {
                list.add(it to CameraData.Type.TYPE_LOGICAL)
                cameraCharacteristics.physicalCameraIds.forEach { physicalCameraId ->
                    list.add(physicalCameraId to CameraData.Type.TYPE_PHYSICAL)
                }
            } else {
                list.add(it to CameraData.Type.TYPE_NORMAL)
            }
        }
        return list
    }
}
