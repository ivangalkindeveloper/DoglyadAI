package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.network.DHttpClient
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.repository.UltrasoundReportRepository
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.*
import okhttp3.mockwebserver.*
import org.junit.Assert.*
import org.junit.Test

class VoiceTransportTest constructor() {
    @Test
    fun factorySendsExactTranscriptRequestThroughRepositoryAndValidatesTheResponse() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody(
                        """{"proposals":[{"fieldId":"patient_height_cm","value":180,"evidence":"Height 180 cm","accuracy":"full"}]}""",
                    ),
            )
            val repository =
                UltrasoundReportRepository(
                    UnusedDatabase(),
                    DHttpClient(
                        baseUrl =
                            server
                                .url(
                                    "/",
                                )
                                .toString(),
                        baseVersionPrefix = "/v1",
                        interceptors = emptyList(),
                        json = Json,
                    ),
                    Json,
                )
            val factory =
                DNeuralUltrasoundModelFactory(
                    NeuralProviderDouble(
                        false,
                    ),
                    DNeuralUltrasoundModelServer(
                        repository::parseTranscript,
                    ),
                )
            val request =
                NeuralLocalizationFixture(
                        "en",
                    )
                    .request(
                        "Height 180 cm",
                    )
                    .copy(
                        selectedNeuralModelId =
                            "chosen-model",
                    )
            val response =
                factory
                    .model(
                        false,
                    )
                    .parseProposals(
                        request,
                    )
            val call = server.takeRequest()
            assertEquals(
                "/v1/ultrasound/parse_transcript",
                call.path,
            )
            val body =
                Json.parseToJsonElement(
                        call.body.readUtf8(),
                    )
                    .jsonObject
            assertEquals(
                setOf(
                    "selectedNeuralModelId",
                    "ultrasoundExaminationTypeId",
                    "transcript",
                ),
                body.keys,
            )
            assertEquals(
                "chosen-model",
                body
                    .getValue(
                        "selectedNeuralModelId",
                    )
                    .jsonPrimitive
                    .content,
            )
            assertEquals(
                "kidneys",
                body
                    .getValue(
                        "ultrasoundExaminationTypeId",
                    )
                    .jsonPrimitive
                    .content,
            )
            assertEquals(
                request.text,
                body
                    .getValue(
                        "transcript",
                    )
                    .jsonPrimitive
                    .content,
            )
            assertEquals(
                DNeuralVoiceFieldValue.Number(
                    180.0,
                ),
                response.proposals.single().value,
            )
            assertEquals(
                1,
                server.requestCount,
            )
        }
    }

    @Test
    fun audioResponseIsValidatedWithoutASecondModelRequest() = runBlocking {
        MockWebServer().use { server ->
            server.enqueue(
                MockResponse()
                    .setBody(
                        """{"transcript":"Weight 70 kg","result":{"proposals":[{"fieldId":"patient_weight_kg","value":70,"evidence":"Weight 70 kg","accuracy":"full"}]}}""",
                    ),
            )
            val repository =
                UltrasoundReportRepository(
                    UnusedDatabase(),
                    DHttpClient(
                        baseUrl =
                            server
                                .url(
                                    "/",
                                )
                                .toString(),
                        baseVersionPrefix = "/v1",
                        interceptors = emptyList(),
                        json = Json,
                    ),
                    Json,
                )
            val pcm =
                byteArrayOf(
                    0,
                    1,
                    -1,
                    0,
                )
            val response =
                repository.parseAudio(
                    pcm,
                    "chosen-model",
                    "kidneys",
                )
            val processed =
                DNeuralUltrasoundModelServer.process(
                    response.result,
                    NeuralLocalizationFixture(
                            "en",
                        )
                        .request(
                            response.transcript,
                        ),
                )
            val call = server.takeRequest()
            assertEquals(
                "/v1/ultrasound/parse_audio",
                call.requestUrl!!.encodedPath,
            )
            assertEquals(
                "chosen-model",
                call.requestUrl!!.queryParameter(
                    "selectedNeuralModelId",
                ),
            )
            assertEquals(
                "kidneys",
                call.requestUrl!!.queryParameter(
                    "ultrasoundExaminationTypeId",
                ),
            )
            assertEquals(
                "application/octet-stream",
                call.getHeader(
                    "Content-Type",
                ),
            )
            assertArrayEquals(
                pcm,
                call.body.readByteArray(),
            )
            assertEquals(
                DNeuralVoiceFieldValue.Number(
                    70.0,
                ),
                processed.proposals.single().value,
            )
            assertEquals(
                1,
                server.requestCount,
            )
        }
    }
}
