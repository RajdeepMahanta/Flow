package com.rajdeep.flow.domain.usecase.media

import android.net.Uri
import com.rajdeep.flow.data.remote.firebase.storage.UploadResult
import com.rajdeep.flow.domain.repository.StorageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UploadFileUseCase @Inject constructor(
    private val storageRepository: StorageRepository
) {
    operator fun invoke(uri: Uri, pathString: String): Flow<UploadResult> {
        return storageRepository.uploadFileAndObserveProgress(uri, pathString)
    }
}
