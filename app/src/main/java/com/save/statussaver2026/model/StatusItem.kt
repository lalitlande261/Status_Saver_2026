package com.save.statussaver2026.model

import android.net.Uri

data class StatusItem(
    val uri: Uri,
    val isVideo: Boolean,
    val lastModified :Long
)