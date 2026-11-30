package com.medical.doglyad.ai.application.router

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.medical.doglyad.ai.application.viewmodel.DModuleStoreRegistry
import com.medical.doglyad.ai.ui.DMessager
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.launch

class DRouterViewModel
constructor(
    initialRoute: ScreenType,
) : ViewModel() {
    val router =
        DRouter(
            RouteScreen(
                initialRoute,
            ),
        )
    val messager = DMessager()
    val moduleStores = DModuleStoreRegistry()
    private var isInitialized = false

    fun onInit() {
        if (isInitialized) return
        isInitialized = true
        viewModelScope.launch {
            router.state.collect { state ->
                moduleStores.retain(
                    buildSet {
                        add(
                            state.rootEntry.key,
                        )
                        addAll(
                            state.screenEntries.map {
                                it.key
                            },
                        )
                        state.sheetEntry?.let {
                            add(
                                it.key,
                            )
                        }
                        state.fullScreenCoverEntry?.let {
                            add(
                                it.key,
                            )
                        }
                    },
                )
            }
        }
    }

    override fun onCleared() {
        moduleStores.clear()
        super.onCleared()
    }
}
