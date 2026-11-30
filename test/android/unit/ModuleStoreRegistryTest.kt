package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.viewmodel.DModuleStoreRegistry
import org.junit.Assert.*
import org.junit.Test

class ModuleStoreRegistryTest constructor() {
    @Test
    fun activeEntryKeepsItsViewModelStore() {
        val registry = DModuleStoreRegistry()
        val owner =
            registry.owner(
                "screen",
            )
        registry.retain(
            setOf(
                "screen",
                "sheet",
            ),
        )
        assertSame(
            owner,
            registry.owner(
                "screen",
            ),
        )
    }

    @Test
    fun reopeningAPoppedEntryCreatesANewStore() {
        val registry = DModuleStoreRegistry()
        val previous =
            registry.owner(
                "sheet",
            )
        registry.retain(
            setOf(
                "root",
            ),
        )
        assertNotSame(
            previous,
            registry.owner(
                "sheet",
            ),
        )
    }

    @Test
    fun removedEntryClearsItsViewModels() {
        val registry = DModuleStoreRegistry()
        val owner =
            registry.owner(
                "sheet",
            )
        val model = ClearedViewModel()
        owner.viewModelStore.put(
            "test",
            model,
        )
        registry.retain(
            emptySet(),
        )
        assertTrue(
            model.isCleared,
        )
    }
}
