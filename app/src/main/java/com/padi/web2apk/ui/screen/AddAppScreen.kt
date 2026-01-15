package com.padi.web2apk.ui.screen

import android.annotation.SuppressLint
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import com.padi.web2apk.ui.viewModel.AddAppViewModel
import org.koin.androidx.compose.koinViewModel
import java.io.File

@SuppressLint("Recycle")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAppScreen(navController: NavController, viewModel: AddAppViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    val context = LocalContext.current

    val imgLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val inputStream = context.contentResolver.openInputStream(it)
            val name = uiState.appInfo.name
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



    Scaffold(topBar = {
        TopAppBar(title = { Text("创建应用") }, navigationIcon = {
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
                    viewModel.createApp()
                    navController.popBackStack()
                }
            }
        }) {
            Icon(Icons.Default.Save, null)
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
                    val file = uiState.appInfo.iconPath.let { File(it) }
                    val painter = if (file.exists()) {
                        rememberAsyncImagePainter(file)
                    } else {
                        rememberAsyncImagePainter(android.R.drawable.sym_def_app_icon) // 系统默认图标
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Image(
                        painter = painter,
                        contentDescription = "应用图标",
                        modifier = Modifier
                            .size(70.dp)
                            .clickable {
                                if (uiState.appInfo.name.isNotBlank()) {
                                    imgLauncher.launch("image/*")
                                }
                            })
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