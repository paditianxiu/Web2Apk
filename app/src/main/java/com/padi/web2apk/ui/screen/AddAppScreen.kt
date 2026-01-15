package com.padi.web2apk.ui.screen

import android.annotation.SuppressLint
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.padi.web2apk.ui.viewModel.AddAppViewModel
import com.padi.web2apk.ui.viewModel.AppInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import org.koin.androidx.compose.koinViewModel
import java.io.File


@SuppressLint("Recycle")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppScreen(
    navController: NavController, appName: String = "", viewModel: AddAppViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(
        appName
    ) {
        if (appName.isNotEmpty()) {
            loadAppFromStorage(context, appName, viewModel)
        } else {
            viewModel.resetToDefault()
        }
    }


    var previewImage by remember {
        mutableStateOf<Any?>(null)
    }
    val imgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            previewImage = uri
            val inputStream = context.contentResolver.openInputStream(it)
            val file = File(viewModel.projectDir, "icon.png")
            file.parentFile?.mkdirs()
            inputStream?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            viewModel.updateAppInfo(uiState.appInfo.copy(iconPath = file.path))
        }
    }

    val isEditMode = appName.isNotEmpty()
    val screenTitle = if (isEditMode) "编辑应用" else "创建应用"
    val fabIcon = if (isEditMode) Icons.Default.Edit else Icons.Default.Save
    val fabAction = if (isEditMode) {
        { viewModel.updateApp() }
    } else {
        { viewModel.createApp() }
    }



    Scaffold(topBar = {
        TopAppBar(title = { Text(screenTitle) }, navigationIcon = {
            IconButton(onClick = {
                navController.popBackStack()
            }) {
                Icon(Icons.Default.ArrowBack, "返回")
            }
        })
    }, floatingActionButton = {
        FloatingActionButton(onClick = {
            if (viewModel.validateAppInfo()) {
                if (viewModel.validateAppInfo()) {
                    fabAction()
                    navController.popBackStack()
                }
            }
        }) {
            Icon(fabIcon, null)
        }
    }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
        ) {
            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                ) {
                    Text(
                        text = "基本信息", style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    val iconPath = uiState.appInfo.iconPath
                    val modifier = Modifier
                        .size(70.dp)
                        .clickable {
                            if (uiState.appInfo.name.isNotBlank()) {
                                imgLauncher.launch("image/*")
                            }
                        }
                    val imageModel = previewImage ?: uiState.appInfo.iconPath.takeIf { it.isNotBlank() }

                    if (imageModel == null) {
                        Image(
                            painter = rememberAsyncImagePainter(android.R.drawable.sym_def_app_icon),
                            contentDescription = "应用图标",
                            modifier = modifier
                        )
                    } else {
                        AsyncImage(
                            model =imageModel, contentDescription = "应用图标", modifier = modifier
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.appInfo.name,
                        onValueChange = {
                            viewModel.updateAppInfo(uiState.appInfo.copy(name = it))
                        },
                        label = { Text("应用名称") },
                        placeholder = { Text("输入应用显示名称") },
                        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.appInfo.packageName,
                        onValueChange = {
                            viewModel.updateAppInfo(uiState.appInfo.copy(packageName = it))
                        },
                        label = { Text("应用包名") },
                        placeholder = { Text("输入应用的包名") },
                        leadingIcon = { Icon(Icons.Outlined.ShoppingBag, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = uiState.appInfo.url,
                        {
                            viewModel.updateAppInfo(uiState.appInfo.copy(url = it))
                        },
                        label = { Text("网站地址") },
                        placeholder = { Text("https://example.com") },
                        leadingIcon = { Icon(Icons.Outlined.Link, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done
                        ),
                    )
                }
            }

        }

    }
}


private suspend fun loadAppFromStorage(
    context: Context, appName: String, viewModel: AddAppViewModel
) = withContext(Dispatchers.IO) {
    try {
        val projectsDir = context.getExternalFilesDir("projects")
        val projectDir = File(projectsDir, appName)
        if (projectsDir?.exists() ?: false) {
            val configFile = File(projectDir, "main.json")
            if (configFile.exists()) {
                val content = configFile.readText()
                val json = Json { encodeDefaults = true }
                val appInfo = json.decodeFromString<AppInfo>(content)
                val iconFile = File(projectDir, "icon.png")
                val updatedAppInfo = if (iconFile.exists()) {
                    appInfo.copy(iconPath = iconFile.absolutePath)
                } else {
                    appInfo
                }
                viewModel.updateAppInfo(updatedAppInfo)
            }
        }


    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}