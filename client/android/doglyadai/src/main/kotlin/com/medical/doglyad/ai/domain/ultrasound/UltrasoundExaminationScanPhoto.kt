package com.medical.doglyad.ai.domain

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import com.medical.doglyad.ai.database.*
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationScanPhoto
constructor(
    val id: String = UUID.randomUUID().toString(),
    val data: String,
    @kotlinx.serialization.Transient
    val thumbnailData: String? = null,
) {
    override fun equals(
        other: Any?,
    ): Boolean = other is UltrasoundExaminationScanPhoto && id == other.id

    override fun hashCode(): Int = id.hashCode()

    fun toDraftDB(
        position: Int,
    ): UltrasoundExaminationDraftPhotoDB =
        UltrasoundExaminationDraftPhotoDB(
            id,
            position,
            data,
            thumbnailData,
        )

    fun toDB(): UltrasoundExaminationScanPhotoDB =
        UltrasoundExaminationScanPhotoDB(
            id,
            data,
            thumbnailData,
        )

    suspend fun encodedJPEGData(
        options: ScanPhotoEncodingOptions,
    ): String =
        withContext(
            Dispatchers.Default,
        ) {
            require(
                options.resizeMaxDimension.isFinite() &&
                    options.resizeMaxDimension >= 1,
            )
            require(
                options.compressionQuality.isFinite() &&
                    options.compressionQuality in 0.0..1.0,
            )
            val bytes =
                Base64.decode(
                    data,
                    Base64.DEFAULT,
                )
            val image =
                requireNotNull(
                    BitmapFactory.decodeByteArray(
                        bytes,
                        0,
                        bytes.size,
                    ),
                )
            try {
                encodeResized(
                    image,
                    options.resizeMaxDimension,
                    options.compressionQuality,
                )
            } finally {
                image.recycle()
            }
        }

    companion object {
        private const val thumbnailMaxDimension: Double = 192.0
        private const val thumbnailCompressionQuality: Double = 0.8

        suspend fun make(
            image: Bitmap,
        ): UltrasoundExaminationScanPhoto =
            withContext(
                Dispatchers.Default,
            ) {
                val output = ByteArrayOutputStream()
                check(
                    image.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output,
                    ),
                )
                UltrasoundExaminationScanPhoto(
                    UUID.randomUUID().toString(),
                    Base64.encodeToString(
                        output.toByteArray(),
                        Base64.NO_WRAP,
                    ),
                    encodeResized(
                        image,
                        thumbnailMaxDimension,
                        thumbnailCompressionQuality,
                    ),
                )
            }

        fun fromDraftDB(
            db: UltrasoundExaminationDraftPhotoDB,
        ): UltrasoundExaminationScanPhoto? {
            if (
                !isDecodableImage(
                    db.data,
                )
            )
                return null
            return UltrasoundExaminationScanPhoto(
                db.id,
                db.data,
                db.thumbnailData?.takeIf(
                    ::isDecodableImage,
                ),
            )
        }

        private fun isDecodableImage(
            data: String,
        ): Boolean {
            val bytes =
                try {
                    Base64.decode(
                        data,
                        Base64.DEFAULT,
                    )
                } catch (
                _: IllegalArgumentException,
                ) {
                    return false
                }
            val image =
                BitmapFactory.decodeByteArray(
                    bytes,
                    0,
                    bytes.size,
                ) ?: return false
            image.recycle()
            return true
        }

        private fun encodeResized(
            image: Bitmap,
            maxDimension: Double,
            quality: Double,
        ): String {
            val scale =
                minOf(
                    1.0,
                    maxDimension /
                        maxOf(
                            image.width,
                            image.height,
                        ),
                )
            val resized =
                Bitmap.createScaledBitmap(
                    image,
                    maxOf(
                        1,
                        (image.width * scale).toInt(),
                    ),
                    maxOf(
                        1,
                        (image.height * scale).toInt(),
                    ),
                    true,
                )
            try {
                val output = ByteArrayOutputStream()
                check(
                    resized.compress(
                        Bitmap.CompressFormat.JPEG,
                        (quality * 100).toInt(),
                        output,
                    ),
                )
                return Base64.encodeToString(
                    output.toByteArray(),
                    Base64.NO_WRAP,
                )
            } finally {
                if (resized !== image) resized.recycle()
            }
        }

        fun fromDB(
            db: UltrasoundExaminationScanPhotoDB,
        ): UltrasoundExaminationScanPhoto =
            UltrasoundExaminationScanPhoto(
                db.id,
                db.data,
                db.thumbnailData,
            )
    }
}
