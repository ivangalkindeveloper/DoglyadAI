package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.database.*

class UnusedDatabase constructor() :
    DDatabaseInterface by DDatabase(
        UnusedKeyValueStore(),
    )
