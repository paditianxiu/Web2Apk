package com.padi.web2apk.ui.viewModel

import android.app.Application
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class AppInfo(
    var name: String = "",
    var packageName: String = "com.example.padi",
    var url: String = "",
    var iconPath: String = "",
    var versionName: String = "1.0",
    var versionCode: Int = 1,
    var description: String = "",
    var createdAt: Long = System.currentTimeMillis()
)

data class AddAppUiState(
    val appInfo: AppInfo = AppInfo(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AddAppViewModel(
    private val application: Application
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddAppUiState())
    val uiState = _uiState.asStateFlow()

    val projectDir: File
        get() = File(
            application.getExternalFilesDir("projects"), _uiState.value.appInfo.name
        ).apply {
            if (!exists()) {
                mkdirs()
            }
        }


    fun updateAppInfo(appInfo: AppInfo) {
        _uiState.update {
            it.copy(appInfo = appInfo)
        }
    }


    fun resetToDefault() {
        _uiState.update {
            it.copy(appInfo = AppInfo())
        }
    }

    fun updateApp() {
        val appInfo = _uiState.value.appInfo
        val projectsDir = application.getExternalFilesDir("projects")
        val projectDir = File(projectsDir, appInfo.name)

        if (!projectDir.exists()) {
            projectDir.mkdirs()
        }

        val json = Json { encodeDefaults = true; prettyPrint = true }
        val jsonString = json.encodeToString(appInfo)
        val configFile = File(projectDir, "main.json")
        configFile.writeText(jsonString)
        val currentIcon = File(appInfo.iconPath)
        if (currentIcon.exists() && currentIcon.name != "icon.png") {
            val targetIcon = File(projectDir, "icon.png")
            currentIcon.copyTo(targetIcon, overwrite = true)
        }
    }

    fun validateAppInfo(): Boolean {
        val appInfo = _uiState.value.appInfo

        val error = when {
            appInfo.name.isBlank() -> "应用名称不能为空"
            appInfo.packageName.isBlank() -> "应用包名不能为空"
            appInfo.url.isBlank() -> "网站地址不能为空"
            !appInfo.packageName.matches(Regex("^[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+$")) -> "包名格式错误，应为小写字母开头，如：com.example.padi"

            !appInfo.url.startsWith("http://") && !appInfo.url.startsWith("https://") -> "网站地址格式错误，应以 http:// 或 https:// 开头"

            else -> null
        }

        _uiState.update { it.copy(errorMessage = error) }

        return error == null
    }

    fun createApp() {
        val appInfo = _uiState.value.appInfo

        val json = Json {
            encodeDefaults = true
            prettyPrint = true
        }

        val jsonString = json.encodeToString(appInfo)

        val file = File(projectDir, "main.json")
        file.writeText(jsonString)

        println("保存成功：${file.absolutePath}")
    }


}
