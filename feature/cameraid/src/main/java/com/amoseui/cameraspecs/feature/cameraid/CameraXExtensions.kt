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
import androidx.annotation.OptIn
import androidx.camera.camera2.interop.Camera2CameraInfo
import androidx.camera.camera2.interop.ExperimentalCamera2Interop
import androidx.camera.core.CameraSelector
import androidx.camera.extensions.ExtensionMode
import androidx.camera.extensions.ExtensionsManager
import androidx.camera.lifecycle.ProcessCameraProvider
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withTimeoutOrNull

internal sealed interface CameraXExtensions {
    data object Loading : CameraXExtensions
    data object Unavailable : CameraXExtensions
    data class Available(val modeLabels: List<Int>) : CameraXExtensions
}

private const val INITIALIZATION_TIMEOUT_MS = 10_000L

private val extensionModes = listOf(
    ExtensionMode.AUTO to R.string.extension_auto,
    ExtensionMode.FACE_RETOUCH to R.string.extension_face_retouch,
    ExtensionMode.BOKEH to R.string.extension_bokeh,
    ExtensionMode.HDR to R.string.extension_hdr,
    ExtensionMode.NIGHT to R.string.extension_night,
)

@OptIn(ExperimentalCamera2Interop::class)
internal fun loadCameraXExtensions(context: Context, cameraId: String): Flow<CameraXExtensions> = flow {
    val result = withTimeoutOrNull(INITIALIZATION_TIMEOUT_MS) {
        val provider = ProcessCameraProvider.getInstance(context).awaitShared()
        val selectors = provider.availableCameraInfos.asSequence().map {
            Camera2CameraInfo.from(it).cameraId to it.cameraSelector
        }
        val manager = ExtensionsManager.getInstanceAsync(context, provider).awaitShared()
        queryCameraXExtensions(cameraId, selectors, manager::isExtensionAvailable)
    }
    emit(result ?: CameraXExtensions.Unavailable)
}.catch { cause ->
    if (cause !is Exception && cause !is LinkageError) throw cause
    emit(CameraXExtensions.Unavailable)
}.flowOn(Dispatchers.IO)

internal fun queryCameraXExtensions(
    cameraId: String,
    selectors: Sequence<Pair<String, CameraSelector>>,
    isAvailable: (CameraSelector, Int) -> Boolean,
): CameraXExtensions {
    val selector = selectors.firstOrNull { it.first == cameraId }?.second ?: return CameraXExtensions.Unavailable
    val supported = extensionModes.filter { (mode, _) -> isAvailable(selector, mode) }
    return CameraXExtensions.Available(supported.map { it.second })
}

private suspend fun <T> ListenableFuture<T>.awaitShared(): T {
    // Cancelling a detail screen must not cancel the process-wide initialization future.
    val ready = CompletableDeferred<Unit>()
    addListener({ ready.complete(Unit) }, Runnable::run)
    ready.await()
    return get()
}
