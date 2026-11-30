package com.medical.doglyad.ai.camera

import android.graphics.*
import kotlin.math.*

object SimulatorCameraImageFactory {
    private const val imageWidth = 1024
    private const val imageHeight = 768

    fun makeImage(
        captureNumber: Int,
    ): Bitmap {
        val bitmap =
            Bitmap.createBitmap(
                imageWidth,
                imageHeight,
                Bitmap.Config.ARGB_8888,
            )
        val canvas =
            Canvas(
                bitmap,
            )
        drawBackground(
            canvas,
        )
        drawUltrasoundField(
            canvas,
            captureNumber,
        )
        drawLabels(
            canvas,
            captureNumber,
        )
        return bitmap
    }

    private fun drawBackground(
        canvas: Canvas,
    ) {
        canvas.drawColor(
            Color.BLACK,
        )
        val paint =
            Paint(
                    Paint.ANTI_ALIAS_FLAG,
                )
                .apply {
                    color =
                        Color.rgb(
                            89,
                            89,
                            89,
                        )
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                }
        canvas.drawRect(
            48f,
            56f,
            976f,
            712f,
            paint,
        )
    }

    private fun drawUltrasoundField(
        canvas: Canvas,
        captureNumber: Int,
    ) {
        val path =
            Path().apply {
                moveTo(
                    512f,
                    92f,
                )
                cubicTo(
                    660f,
                    210f,
                    850f,
                    480f,
                    918f,
                    682f,
                )
                cubicTo(
                    690f,
                    724f,
                    334f,
                    724f,
                    106f,
                    682f,
                )
                cubicTo(
                    174f,
                    480f,
                    364f,
                    210f,
                    512f,
                    92f,
                )
                close()
            }
        canvas.save()
        canvas.clipPath(
            path,
        )

        val pixels =
            IntArray(
                imageWidth * imageHeight,
            )
        for (y in 0 until imageHeight) for (x in 0 until imageWidth) {
            val dx = x - 512.0
            val dy = y - 120.0
            val a = 500.0 * 500.0 - 508.0 * 508.0
            val b = -2.0 * (dy * 500.0 + 12.0 * 508.0)
            val c = dx * dx + dy * dy - 12.0 * 12.0
            val t =
                ((-b -
                        sqrt(
                            max(
                                0.0,
                                b * b - 4 * a * c,
                            ),
                        )) / (2 * a))
                    .coerceIn(
                        0.0,
                        1.0,
                    )
            val intensity =
                if (t <= .55) .06 + (.35 - .06) * t / .55 else .35 + (.10 - .35) * (t - .55) / .45
            val gray = (intensity * 255).roundToInt()
            pixels[y * imageWidth + x] =
                Color.rgb(
                    gray,
                    gray,
                    gray,
                )
        }
        val gradient =
            Bitmap.createBitmap(
                pixels,
                imageWidth,
                imageHeight,
                Bitmap.Config.ARGB_8888,
            )
        canvas.drawBitmap(
            gradient,
            0f,
            0f,
            null,
        )
        gradient.recycle()
        drawSpeckle(
            canvas,
            captureNumber,
        )
        drawStructures(
            canvas,
            captureNumber,
        )
        canvas.restore()
        canvas.drawPath(
            path,
            Paint(
                    Paint.ANTI_ALIAS_FLAG,
                )
                .apply {
                    color =
                        Color.argb(
                            191,
                            184,
                            184,
                            184,
                        )
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                },
        )
    }

    private fun drawSpeckle(
        canvas: Canvas,
        captureNumber: Int,
    ) {
        val generator =
            SeededGenerator(
                (captureNumber.coerceAtLeast(
                        0,
                    ) + 1)
                    .toLong(),
            )
        val paint =
            Paint(
                Paint.ANTI_ALIAS_FLAG,
            )
        repeat(
            1400,
        ) {
            val x =
                generator
                    .next(
                        90.0,
                        934.0,
                    )
                    .toFloat()
            val y =
                generator
                    .next(
                        100.0,
                        690.0,
                    )
                    .toFloat()
            val radius =
                generator
                    .next(
                        .5,
                        2.2,
                    )
                    .toFloat()
            val brightness =
                (generator.next(
                        .35,
                        .95,
                    ) * 255)
                    .roundToInt()
            val alpha =
                (generator.next(
                        .08,
                        .42,
                    ) * 255)
                    .roundToInt()
            paint.color =
                Color.argb(
                    alpha,
                    brightness,
                    brightness,
                    brightness,
                )
            canvas.drawOval(
                x,
                y,
                x + radius,
                y + radius,
                paint,
            )
        }
    }

    private fun drawStructures(
        canvas: Canvas,
        captureNumber: Int,
    ) {
        val offset = (captureNumber % 7) * 4f
        val structures =
            listOf(
                RectF(
                    280f + offset,
                    350f,
                    730f + offset,
                    465f,
                ),
                RectF(
                    360f - offset,
                    475f,
                    660f - offset,
                    557f,
                ),
                RectF(
                    430f + offset,
                    575f,
                    595f + offset,
                    623f,
                ),
            )
        structures.forEachIndexed { index, rect ->
            canvas.drawOval(
                rect,
                Paint(
                        Paint.ANTI_ALIAS_FLAG,
                    )
                    .apply {
                        color =
                            if (index == 1)
                                Color.argb(
                                    204,
                                    20,
                                    20,
                                    20,
                                )
                            else
                                Color.argb(
                                    51,
                                    138,
                                    138,
                                    138,
                                )
                    },
            )
            canvas.drawOval(
                rect,
                Paint(
                        Paint.ANTI_ALIAS_FLAG,
                    )
                    .apply {
                        color =
                            Color.argb(
                                51,
                                217,
                                217,
                                217,
                            )
                        style = Paint.Style.STROKE
                        strokeWidth = 4f
                    },
            )
        }
    }

    private fun drawLabels(
        canvas: Canvas,
        captureNumber: Int,
    ) {
        val paint =
            Paint(
                    Paint.ANTI_ALIAS_FLAG,
                )
                .apply {
                    color = Color.WHITE
                    typeface =
                        Typeface.create(
                            Typeface.MONOSPACE,
                            Typeface.BOLD,
                        )
                    textSize = 22f
                }
        canvas.drawText(
            "SIMULATOR MOCK - NOT FOR DIAGNOSIS",
            72f,
            72f - paint.fontMetrics.top,
            paint,
        )
        paint.color =
            Color.rgb(
                209,
                209,
                209,
            )
        paint.typeface = Typeface.MONOSPACE
        paint.textSize = 17f
        canvas.drawText(
            String.format(
                java.util.Locale.ROOT,
                "DOG-LYAD TEST CAPTURE %02d",
                captureNumber.coerceAtLeast(
                    0,
                ),
            ),
            72f,
            112f - paint.fontMetrics.top,
            paint,
        )
    }

    private class SeededGenerator
    constructor(
        private var state: Long,
    ) {
        fun next(
            minimum: Double,
            maximum: Double,
        ): Double {
            state = state * 6364136223846793005L + 1442695040888963407L
            return minimum + (maximum - minimum) * (state ushr 11).toDouble() / 9007199254740992.0
        }
    }
}
