package com.project.alumi.feature.about

import android.content.Context
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

data class AboutUiState(val versionName: String = "")

@HiltViewModel
class AboutViewModel @Inject constructor(
    @param:ApplicationContext context: Context
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        AboutUiState(
            versionName = runCatching {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName
            }.getOrNull().orEmpty()
        )
    )
    val uiState: StateFlow<AboutUiState> = _uiState.asStateFlow()
}
