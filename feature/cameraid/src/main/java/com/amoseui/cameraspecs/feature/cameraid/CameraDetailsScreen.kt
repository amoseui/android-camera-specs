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
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CameraDetailsScreen(viewModel: CameraDetailsViewModel = hiltViewModel()) {
    val details = viewModel.details.collectAsStateWithLifecycle().value
    val extensions = viewModel.cameraXExtensions.collectAsStateWithLifecycle().value
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(stringResource(R.string.camera_id, viewModel.cameraId), style = MaterialTheme.typography.titleLarge)
        if (details == null) {
            Text(stringResource(R.string.loading))
        } else {
            Text(stringResource(R.string.lens_facing, stringResource(lensFacingLabel(details.lensFacing))))
            Text(stringResource(R.string.hardware_level, stringResource(hardwareLevelLabel(details.hardwareLevel))))
        }
        val modes = when (extensions) {
            CameraXExtensions.Loading -> stringResource(R.string.loading)
            CameraXExtensions.Unavailable -> stringResource(R.string.unavailable)
            is CameraXExtensions.Available -> if (extensions.modeLabels.isEmpty()) {
                stringResource(R.string.no_modes_supported)
            } else {
                extensions.modeLabels.map { stringResource(it) }.joinToString()
            }
        }
        Text(stringResource(R.string.camerax_extensions, modes))
    }
}

@StringRes
internal fun lensFacingLabel(value: Int?): Int = when (value) {
    CameraMetadata.LENS_FACING_FRONT -> R.string.front
    CameraMetadata.LENS_FACING_BACK -> R.string.back
    CameraMetadata.LENS_FACING_EXTERNAL -> R.string.external
    else -> R.string.unavailable
}

@StringRes
internal fun hardwareLevelLabel(value: Int?): Int = when (value) {
    CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LEGACY -> R.string.legacy
    CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_LIMITED -> R.string.limited
    CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_FULL -> R.string.full
    CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_3 -> R.string.level_3
    CameraMetadata.INFO_SUPPORTED_HARDWARE_LEVEL_EXTERNAL -> R.string.external
    else -> R.string.unavailable
}
