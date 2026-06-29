package com.hyperflow.operator.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.hyperflow.operator.HyperflowApp

@Composable
fun currentApp(): HyperflowApp {
    val context = LocalContext.current.applicationContext
    return context as HyperflowApp
}
