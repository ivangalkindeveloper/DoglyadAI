package com.medical.doglyad.ai.module.photoview

import android.graphics.Bitmap
import android.graphics.Matrix
import android.util.Base64
import com.medical.doglyad.ai.camera.SimulatorCameraImageFactory
import com.medical.doglyad.ai.domain.*

class PhotoViewPreviewFactory private constructor() {
    companion object {
        val portraitPhotos by lazy {
            listOf(
                makePhoto(
                    makePortrait(),
                    "portrait",
                ),
            )
        }
        val squarePhotos by lazy {
            listOf(
                makePhoto(
                    makeSquare(),
                    "square",
                ),
            )
        }

        fun remarks(
            photos: List<UltrasoundExaminationScanPhoto>,
        ): List<UltrasoundExaminationPhotoRemarks> =
            photos.map { photo ->
                UltrasoundExaminationPhotoRemarks(
                    photo.id,
                    listOf(
                        UltrasoundExaminationPhotoRemarkPoint(
                            "preview-contour",
                            0.46,
                            0.42,
                            "Проверьте контур",
                            "Учебное замечание к синтетическому снимку. Уточните границу области измерения.",
                        ),
                        UltrasoundExaminationPhotoRemarkPoint(
                            "preview-measurement",
                            0.65,
                            0.61,
                            "Область измерения",
                            "Учебная отметка модели. Снимок не предназначен для диагностики.",
                        ),
                    ),
                )
            }

        private fun makePortrait(): Bitmap {
            val source =
                SimulatorCameraImageFactory.makeImage(
                    2,
                )
            try {
                return Bitmap.createBitmap(
                    source,
                    0,
                    0,
                    source.width,
                    source.height,
                    Matrix().apply {
                        postRotate(
                            90f,
                        )
                    },
                    true,
                )
            } finally {
                source.recycle()
            }
        }

        private fun makeSquare(): Bitmap {
            val source =
                SimulatorCameraImageFactory.makeImage(
                    3,
                )
            val side =
                minOf(
                    source.width,
                    source.height,
                )
            val result =
                Bitmap.createBitmap(
                    source,
                    (source.width - side) / 2,
                    (source.height - side) / 2,
                    side,
                    side,
                )
            if (result !== source) source.recycle()
            return result
        }

        private fun makePhoto(
            image: Bitmap,
            id: String,
        ): UltrasoundExaminationScanPhoto {
            try {
                val output = java.io.ByteArrayOutputStream()
                check(
                    image.compress(
                        Bitmap.CompressFormat.PNG,
                        100,
                        output,
                    ),
                )
                return UltrasoundExaminationScanPhoto(
                    "preview-$id",
                    Base64.encodeToString(
                        output.toByteArray(),
                        Base64.NO_WRAP,
                    ),
                )
            } finally {
                image.recycle()
            }
        }
    }
}
