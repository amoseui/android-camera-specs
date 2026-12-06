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

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amoseui.cameraspecs.data.camera2.CameraDetails
import com.amoseui.cameraspecs.data.camera2.CameraIdRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

const val CAMERA_ID_ARGUMENT = "cameraId"

@HiltViewModel
class CameraDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: CameraIdRepository,
    @ApplicationContext context: Context,
) : ViewModel() {
    val cameraId: String = checkNotNull(savedStateHandle[CAMERA_ID_ARGUMENT])

    val details: StateFlow<CameraDetails?> = flow {
        emit(repository.getCameraDetails(cameraId))
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    internal val cameraXExtensions = loadCameraXExtensions(context, cameraId)
        .stateIn(viewModelScope, SharingStarted.Eagerly, CameraXExtensions.Loading)
}
