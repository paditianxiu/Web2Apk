package com.padi.web2apk.ui.viewModel

import android.app.Application
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import java.io.File

class MainViewModel(
    private val application: Application
) : ViewModel() {

    // 存储解析后的应用列表
    private val _appList = MutableStateFlow<List<AppInfo>>(emptyList())
    val appList = _appList.asStateFlow()

    private val json = Json {
        ignoreUnknownKeys = true // 即使 JSON 中有冗余字段也不会报错
        coerceInputValues = true // 类型不匹配时尝试兼容
    }


    fun loadProjects() {
        val projectsDir = application.getExternalFilesDir("projects") ?: return

        // 1. 获取所有子文件夹
        val projectFolders = projectsDir.listFiles { file -> file.isDirectory } ?: emptyArray()

        val loadedApps = projectFolders.mapNotNull { folder ->
            // 2. 找到每个文件夹下的 main.json
            val configFile = File(folder, "main.json")
            if (configFile.exists()) {
                try {
                    // 3. 读取并解析
                    val content = configFile.readText()
                    json.decodeFromString<AppInfo>(content)
                } catch (e: Exception) {
                    e.printStackTrace()
                    null // 如果解析失败，跳过该文件夹
                }
            } else {
                null
            }
        }.sortedByDescending { it.createdAt } // 按创建时间排序

        // 4. 更新 UI 状态
        _appList.update { loadedApps }
    }
}