package com.example.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object BrandPhotoManager {
    fun savePickedPhotoToInternalStorage(context: Context, uri: Uri, roleKey: String): String? {
        return runCatching {
            val dir = File(context.filesDir, "brand_photos").apply { mkdirs() }
            val destFile = File(dir, "${roleKey}_${System.currentTimeMillis()}.jpg")
            // Clean older copies for the same role
            dir.listFiles()?.filter { it.name.startsWith("${roleKey}_") }?.forEach { it.delete() }
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) destFile.absolutePath else null
        }.getOrNull()
    }

    fun deleteCustomPhotosForRole(context: Context, roleKey: String) {
        runCatching {
            val dir = File(context.filesDir, "brand_photos")
            dir.listFiles()?.filter { it.name.startsWith("${roleKey}_") }?.forEach { it.delete() }
        }
    }
}
