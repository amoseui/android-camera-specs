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

package com.amoseui.cameraspecs.feature.cameraid

import android.os.Build
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CameraIdScreen(
    cameraIdViewModel: CameraIdViewModel = hiltViewModel(),
    onCameraClick: (String) -> Unit,
) {
    when (val state = cameraIdViewModel.uiState.collectAsStateWithLifecycle().value) {
        CameraIdUiState.Loading -> Column {
            DeviceInfo()
            Text(stringResource(R.string.loading))
        }
        is CameraIdUiState.Success -> LazyVerticalGrid(columns = GridCells.Fixed(1)) {
            item { DeviceInfo() }
            items(state.cameraIdResources) { camera ->
                CameraIdCard(cameraIdResource = camera, onClick = { onCameraClick(camera.id) })
            }
        }
    }
}

@Composable
private fun DeviceInfo() {
    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Text(stringResource(R.string.device_model, Build.MODEL))
        Text(stringResource(R.string.device_os, Build.VERSION.RELEASE, Build.VERSION.SDK_INT))
        Text(stringResource(R.string.device_build_id, Build.ID))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CameraIdCard(
    cameraIdResource: CameraIdResource,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
        modifier = Modifier
            .size(width = 200.dp, height = 160.dp).padding(horizontal = 10.dp, vertical = 5.dp),
    ) {
        LazyRow {
            item {
                Text(
                    text = stringResource(R.string.camera_id, cameraIdResource.id),
                    modifier = Modifier
                        .padding(horizontal = 10.dp),
                    textAlign = TextAlign.Center,
                )
            }
            item {
                Text(
                    text = cameraIdResource.type.name.lowercase().replaceFirstChar(Char::uppercase),
                    modifier = Modifier
                        .padding(horizontal = 4.dp),
                    textAlign = TextAlign.Center,
                )
            }
        }

        Text(
            text = "Camera1: ${cameraIdResource.camera1Legacy}",
            modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 4.dp),
            textAlign = TextAlign.Center,
        )
        FlowRow {
            cameraIdResource.extensions.forEach { extension ->
                SuggestionChip(
                    modifier = Modifier
                        .padding(horizontal = 4.dp, vertical = 0.dp),
                    label = { Text(extension.name) },
                    onClick = onClick,
                )
            }
        }
    }
}
