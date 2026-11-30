package com.medical.doglyad.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.initializer
import com.medical.doglyad.ai.application.root.*
import com.medical.doglyad.ai.core.initialization.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.permission.RuntimePermissionController
import com.medical.doglyad.ai.utility.robokassa.RobokassaPaymentController

class MainActivity constructor() : ComponentActivity() {
    private var arguments: List<String> = emptyList()
    private val paymentController: RobokassaPaymentController by viewModels()
    private val permissionController: RuntimePermissionController by viewModels()
    private val applicationModel: ApplicationRootViewModel by viewModels {
        androidx.lifecycle.viewmodel.viewModelFactory {
            initializer {
                val context = applicationContext
                val openCheckout = paymentController::open
                val requestPermission = permissionController::request
                ApplicationRootViewModel(
                    createProcess = {
                        InitializationProcess(
                            context,
                            openCheckout,
                            requestPermission,
                        )
                    },
                    stepSets =
                        listOf(
                            InitializationProcess.stepsTier1,
                            InitializationProcess.stepsTier2(
                                arguments,
                            ),
                            InitializationProcess.stepsTier3,
                            InitializationProcess.stepsTier4,
                            InitializationProcess.stepsTier5,
                            InitializationProcess.stepsTier6,
                        ),
                )
            }
        }
    }

    override fun onCreate(
        savedInstanceState: Bundle?,
    ) {
        super.onCreate(
            savedInstanceState,
        )
        if (
            savedInstanceState == null &&
                intent.getBooleanExtra(
                    "resetLocalData",
                    false,
                )
        ) {
            arguments =
                listOf(
                    "--reset-local-data",
                )
        }
        intent.removeExtra(
            "resetLocalData",
        )
        permissionController.attach(
            this,
            activityResultRegistry,
        )
        paymentController.attach(
            this,
        )
        enableEdgeToEdge()
        val captureSplash =
            BuildConfig.DEBUG &&
                BuildConfig.APPLICATION_ID == "com.medical.doglyad.ai.local" &&
                intent.getStringExtra(
                    "regressionCaptureSplash",
                ) == "true"
        intent.removeExtra(
            "regressionCaptureSplash",
        )
        setContent {
            DThemeWrapperModifier {
                ApplicationRootView(
                    applicationModel,
                    captureSplash,
                )
            }
        }
    }

    override fun onPause() {
        paymentController.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        paymentController.onResume()
    }

    override fun onNewIntent(
        intent: android.content.Intent,
    ) {
        super.onNewIntent(
            intent,
        )
        paymentController.onNewIntent(
            intent,
        )
    }

    override fun onDestroy() {
        permissionController.detach(
            this,
        )
        paymentController.detach(
            this,
        )
        super.onDestroy()
    }
}
