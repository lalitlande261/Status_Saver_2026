package com.save.statussaver2026.ui.share

import android.content.Context
import android.content.Intent
import android.net.Uri

fun shareFile(context: Context, uri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = if (uri.toString().contains("mp4")) "video/*" else "image/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Status via"))
}