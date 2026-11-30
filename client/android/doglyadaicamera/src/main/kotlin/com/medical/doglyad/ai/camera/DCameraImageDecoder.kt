package com.medical.doglyad.ai.camera

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DCameraImageDecoder
constructor(
    private val context: Context,
) {
    suspend fun decode(
        uri: Uri,
    ): Bitmap {
        var result: Bitmap? = null
        try {
            withContext(
                Dispatchers.IO,
            ) {
                result =
                    decodeImage(
                        uri,
                    )
            }
            return requireNotNull(
                    result,
                )
                .also { result = null }
        } finally {
            result?.recycle()
        }
    }

    private fun decodeImage(
        uri: Uri,
    ): Bitmap {
        val orientation =
            context.contentResolver
                .openInputStream(
                    uri,
                )
                .use { stream ->
                    requireNotNull(
                        stream,
                    )
                    ExifInterface(
                            stream,
                        )
                        .getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL,
                        )
                }
        val matrix =
            Matrix().apply {
                when (orientation) {
                    ExifInterface.ORIENTATION_FLIP_HORIZONTAL ->
                        setScale(
                            -1f,
                            1f,
                        )
                    ExifInterface.ORIENTATION_ROTATE_180 ->
                        setRotate(
                            180f,
                        )
                    ExifInterface.ORIENTATION_FLIP_VERTICAL ->
                        setScale(
                            1f,
                            -1f,
                        )
                    ExifInterface.ORIENTATION_TRANSPOSE -> {
                        setRotate(
                            90f,
                        )
                        postScale(
                            -1f,
                            1f,
                        )
                    }
                    ExifInterface.ORIENTATION_ROTATE_90 ->
                        setRotate(
                            90f,
                        )
                    ExifInterface.ORIENTATION_TRANSVERSE -> {
                        setRotate(
                            270f,
                        )
                        postScale(
                            -1f,
                            1f,
                        )
                    }
                    ExifInterface.ORIENTATION_ROTATE_270 ->
                        setRotate(
                            270f,
                        )
                }
            }
        val bitmap =
            context.contentResolver
                .openInputStream(
                    uri,
                )
                .use {
                    requireNotNull(
                        BitmapFactory.decodeStream(
                            requireNotNull(
                                it,
                            ),
                        ),
                    )
                }
        var result: Bitmap? = null
        try {
            result =
                Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.width,
                    bitmap.height,
                    matrix,
                    true,
                )
            return result
        } finally {
            if (result !== bitmap) bitmap.recycle()
        }
    }
}
