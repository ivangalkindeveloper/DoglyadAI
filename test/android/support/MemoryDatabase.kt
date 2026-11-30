package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.*

class MemoryDatabase
constructor(
    val storage: MemoryKeyValueStore = MemoryKeyValueStore(),
) :
    DDatabaseInterface by DDatabase(
        storage,
    ) {
    val values
        get() = storage.values
}
