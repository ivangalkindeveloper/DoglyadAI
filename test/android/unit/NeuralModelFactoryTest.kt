package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.Assert.*
import org.junit.Test

@OptIn(
    ExperimentalCoroutinesApi::class,
)
class NeuralModelFactoryTest constructor() {
    @Test
    fun serverSelectionDoesNotCheckOrCreateLocalModel() = runTest {
        val provider =
            NeuralProviderDouble(
                false,
            )
        val server = NeuralModelDouble()
        val factory =
            DNeuralUltrasoundModelFactory(
                provider,
                server,
            )
        assertSame(
            server,
            factory.model(
                false,
            ),
        )
        factory.prewarm(
            false,
        )
        assertEquals(
            0,
            provider.checkCount,
        )
        assertEquals(
            0,
            provider.creationCount,
        )
        assertEquals(
            1,
            server.prewarmCount,
        )
        assertEquals(
            0,
            server.parseCount,
        )
    }

    @Test
    fun lossOfAvailabilityDropsTheCacheWithoutServerFallback() = runTest {
        val provider = NeuralProviderDouble()
        val server = NeuralModelDouble()
        val factory =
            DNeuralUltrasoundModelFactory(
                provider,
                server,
            )
        val first =
            factory.model(
                true,
            )
        assertSame(
            first,
            factory.model(
                true,
            ),
        )
        provider.isAvailableValue = false
        try {
            factory.model(
                true,
            )
            fail(
                "Unavailable local model must fail",
            )
        } catch (
        error: DNeuralModelError,
        ) {
            assertEquals(
                DNeuralModelError.Code.unavailable,
                error.code,
            )
        }
        assertEquals(
            0,
            server.parseCount,
        )
        assertEquals(
            0,
            server.prewarmCount,
        )
        provider.isAvailableValue = true
        assertNotSame(
            first,
            factory.model(
                true,
            ),
        )
        assertEquals(
            2,
            provider.creationCount,
        )
        assertEquals(
            4,
            provider.checkCount,
        )
    }

    @Test
    fun unloadAndChangingToServerReleaseTheCachedLocalModel() = runTest {
        val provider = NeuralProviderDouble()
        val factory =
            DNeuralUltrasoundModelFactory(
                provider,
                NeuralModelDouble(),
            )
        val first =
            factory.model(
                true,
            )
        factory.unload()
        val second =
            factory.model(
                true,
            )
        assertNotSame(
            first,
            second,
        )
        factory.model(
            false,
        )
        assertNotSame(
            second,
            factory.model(
                true,
            ),
        )
        assertEquals(
            3,
            provider.creationCount,
        )
    }

    @Test
    fun cancelledCapabilityCheckCannotCreateOrCacheAModel() = runTest {
        val provider = NeuralProviderDouble()
        val release = CompletableDeferred<Unit>()
        provider.check = {
            withContext(
                NonCancellable,
            ) {
                release.await()
            }
            true
        }
        val factory =
            DNeuralUltrasoundModelFactory(
                provider,
                NeuralModelDouble(),
            )
        val job = launch {
            factory.model(
                true,
            )
        }
        runCurrent()
        job.cancel()
        release.complete(
            Unit,
        )
        job.join()
        assertEquals(
            0,
            provider.creationCount,
        )
        provider.check = null
        factory.model(
            true,
        )
        assertEquals(
            1,
            provider.creationCount,
        )
    }

    @Test
    fun simultaneousLocalSelectionsReuseOneCreatedModel() = runTest {
        val provider = NeuralProviderDouble()
        val release = CompletableDeferred<Unit>()
        provider.check = {
            release.await()
            true
        }
        val factory =
            DNeuralUltrasoundModelFactory(
                provider,
                NeuralModelDouble(),
            )
        val one = async {
            factory.model(
                true,
            )
        }
        val two = async {
            factory.model(
                true,
            )
        }
        runCurrent()
        release.complete(
            Unit,
        )
        assertSame(
            one.await(),
            two.await(),
        )
        assertEquals(
            1,
            provider.creationCount,
        )
        assertEquals(
            2,
            provider.checkCount,
        )
    }
}
