package com.medical.doglyad.ai.tests

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.medical.doglyad.ai.camera.DCameraCropRegion
import com.medical.doglyad.ai.camera.DCameraPhotoCrop
import com.medical.doglyad.ai.domain.*
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ScanPhotoEncodingInstrumentedTest constructor() {
    @Test
    fun preparedRequestAndEmailUseJpegWithoutChangingTheReport() = runBlocking {
        val fixture =
            AndroidTestModuleFactory(
                androidx.test.platform.app.InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val bitmap =
            Bitmap.createBitmap(
                600,
                400,
                Bitmap.Config.ARGB_8888,
            )
        val photo =
            UltrasoundExaminationScanPhoto.make(
                bitmap,
            )
        bitmap.recycle()
        val data =
            UltrasoundExaminationData(
                "type",
                listOf(
                    photo,
                ),
                "1",
                "Patient",
                PatientGender.male,
                "1990-01-01T00:00:00Z",
                null,
                null,
                null,
                "Clinical text",
                true,
                true,
            )
        val settings =
            SettingsAI(
                TranscriberType.tOne,
                TranscriptParserType.server,
                "model",
                false,
            )
        val report =
            UltrasoundExaminationReport(
                date = "2026-11-16T00:00:00Z",
                settingsAI = settings,
                examinationData = data,
                actualModelReport =
                    UltrasoundExaminationModelReport(
                        date = "2026-11-16T00:00:00Z",
                        modelId = "model",
                        description = "Description",
                        conclusion = "Conclusion",
                    ),
                previousModelReports = emptyList(),
            )
        val options =
            ScanPhotoEncodingOptions(
                128.0,
                .5,
            )
        val request =
            UltrasoundReportGenerationRequest(
                "request",
                UltrasoundExaminationRequest(
                    settings,
                    data,
                    null,
                    true,
                    false,
                    false,
                ),
                null,
            )
        val prepared =
            fixture.container.ultrasoundReportRepository
                .prepareGeneration(
                    request,
                    options,
                )
        val wire =
            fixture.container.json.decodeFromString<
                UltrasoundReportGenerationRequest
            >(
                prepared,
            )
        val email =
            report.makeEmail(
                "doctor@example.com",
                mapOf(
                    "type" to
                        UltrasoundExaminationType(
                            "type",
                            "Server title",
                            emptyList(),
                        ),
                ),
                options,
                fixture.l10n,
            )
        assertEquals(
            "request",
            wire.requestId,
        )
        assertEquals(
            photo.id,
            wire.examination.examinationData.photos
                .single()
                .id,
        )
        assertEquals(
            wire.examination.examinationData.photos
                .single()
                .data,
            email.attachments.single().data,
        )
        assertNotEquals(
            photo.data,
            email.attachments.single().data,
        )
        assertEquals(
            "ultrasound-1.jpg",
            email.attachments.single().fileName,
        )
        assertEquals(
            "image/jpeg",
            email.attachments.single().mimeType,
        )
        assertEquals(
            "doctor@example.com",
            email.recipientEmail,
        )
        assertTrue(
            email.subject.contains(
                "Server title",
            ),
        )
        assertTrue(
            email.body.contains(
                "Patient",
            ),
        )
        assertEquals(
            photo.data,
            report.examinationData.photos.single().data,
        )
    }

    @Test
    fun transmissionEncodingLeavesTheStoredOriginalUnchanged() = runBlocking {
        val bitmap =
            Bitmap.createBitmap(
                600,
                400,
                Bitmap.Config.ARGB_8888,
            )
        val photo =
            UltrasoundExaminationScanPhoto.make(
                bitmap,
            )
        bitmap.recycle()
        val original = photo.data
        val encoded =
            photo.encodedJPEGData(
                ScanPhotoEncodingOptions(
                    128.0,
                    .5,
                ),
            )
        assertEquals(
            original,
            photo.data,
        )
        val bytes =
            Base64.decode(
                encoded,
                Base64.DEFAULT,
            )
        assertEquals(
            255,
            bytes[0].toInt() and 255,
        )
        assertEquals(
            216,
            bytes[1].toInt() and 255,
        )
        val output =
            BitmapFactory.decodeByteArray(
                bytes,
                0,
                bytes.size,
            )
        assertEquals(
            128,
            output.width,
        )
        assertEquals(
            85,
            output.height,
        )
        output.recycle()
        assertFalse(
            Json.encodeToString(
                    photo,
                )
                .contains(
                    "thumbnailData",
                ),
        )
    }

    @Test
    fun croppingUsesTheVisibleFrameWithTopLeftCoordinates() {
        val bitmap =
            Bitmap.createBitmap(
                600,
                400,
                Bitmap.Config.ARGB_8888,
            )
        bitmap.eraseColor(
            android.graphics.Color.BLUE,
        )
        for (y in 100..199) for (x in 100..249) bitmap
            .setPixel(
                x,
                y,
                android.graphics.Color.RED,
            )
        val crop =
            requireNotNull(
                DCameraPhotoCrop.crop(
                    bitmap,
                    DCameraCropRegion(
                        Rect(
                            100f,
                            100f,
                            250f,
                            200f,
                        ),
                        Size(
                            600f,
                            400f,
                        ),
                    ),
                ),
            )
        assertEquals(
            150,
            crop.width,
        )
        assertEquals(
            100,
            crop.height,
        )
        assertEquals(
            android.graphics.Color.RED,
            crop.getPixel(
                149,
                99,
            ),
        )
        crop.recycle()
        bitmap.recycle()
    }

    @Test
    fun draftMappingDropsCorruptImagesAndFallsBackFromCorruptThumbnails() =
        kotlinx.coroutines.runBlocking {
            val image =
                android.graphics.Bitmap.createBitmap(
                    24,
                    16,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
            val photo =
                UltrasoundExaminationScanPhoto.make(
                    image,
                )
            image.recycle()
            val original =
                photo.toDraftDB(
                    0,
                )
            assertNull(
                UltrasoundExaminationScanPhoto.fromDraftDB(
                    original.copy(
                        data = "not an image",
                    ),
                ),
            )
            val restored =
                UltrasoundExaminationScanPhoto.fromDraftDB(
                    original.copy(
                        thumbnailData = "not a thumbnail",
                    ),
                )!!
            assertEquals(
                photo.id,
                restored.id,
            )
            assertEquals(
                photo.data,
                restored.data,
            )
            assertNull(
                restored.thumbnailData,
            )
        }
}
