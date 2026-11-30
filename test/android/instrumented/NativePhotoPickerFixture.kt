package com.medical.doglyad.ai.tests

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts

class NativePhotoPickerFixture
constructor(
    private val context: Context,
) : AutoCloseable {
    private val images = mutableListOf<Uri>()

    val packageNames: Set<String>
        get() =
            setOf(
                "com.google.android.photopicker",
                requireNotNull(
                        ActivityResultContracts.PickVisualMedia()
                            .createIntent(
                                context,
                                PickVisualMediaRequest(
                                    ActivityResultContracts.PickVisualMedia
                                        .ImageOnly,
                                ),
                            )
                            .resolveActivity(
                                context.packageManager,
                            ),
                    )
                    .packageName,
            )

    fun prepare() {
        for (index in 0..1) {
            val uri =
                requireNotNull(
                    context.contentResolver.insert(
                        MediaStore.Images.Media
                            .EXTERNAL_CONTENT_URI,
                        ContentValues().apply {
                            put(
                                MediaStore.Images.Media
                                    .DISPLAY_NAME,
                                "doglyad-preview-$index.png",
                            )
                            put(
                                MediaStore.Images.Media
                                    .MIME_TYPE,
                                "image/png",
                            )
                            put(
                                MediaStore.Images.Media
                                    .IS_PENDING,
                                1,
                            )
                        },
                    ),
                )
            images += uri
            val image =
                Bitmap.createBitmap(
                    320,
                    240,
                    Bitmap.Config.ARGB_8888,
                )
            try {
                image.eraseColor(
                    if (index == 0) Color.DKGRAY
                    else Color.LTGRAY,
                )
                context.contentResolver
                    .openOutputStream(
                        uri,
                    )
                    .use { output ->
                        check(
                            image.compress(
                                Bitmap.CompressFormat.PNG,
                                100,
                                requireNotNull(
                                    output,
                                ),
                            ),
                        )
                    }
                context.contentResolver.update(
                    uri,
                    ContentValues().apply {
                        put(
                            MediaStore.Images.Media
                                .IS_PENDING,
                            0,
                        )
                    },
                    null,
                    null,
                )
            } finally {
                image.recycle()
            }
        }
    }

    override fun close() {
        images.forEach {
            context.contentResolver.delete(
                it,
                null,
                null,
            )
        }
        images.clear()
    }
}
