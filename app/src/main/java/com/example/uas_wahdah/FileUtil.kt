package com.example.uas_wahdah

import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.provider.MediaStore

object Utils {
    fun getRealPathFromUri(context: Context, contentUri: Uri): String {
        var result = ""
        val cursor: Cursor? = context.contentResolver.query(
            contentUri, null, null, null, null
        )
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(MediaStore.Images.Media.DATA)
                if (idx != -1) result = cursor.getString(idx)
            }
            cursor.close()
        }
        if (result.isEmpty()) {
            result = contentUri.path ?: ""
        }
        return result
    }
}
