package com.padi.web2apk

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.InstallMobile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.padi.web2apk.build.ApkBuilder.bin
import com.padi.web2apk.ui.screen.AddAppScreen
import com.padi.web2apk.ui.viewModel.AppInfo
import com.padi.web2apk.ui.viewModel.MainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.androidx.compose.koinViewModel
import java.io.File


sealed class Screen(val route: String) {
    object Home : Screen("Home")
    object AddApp : Screen("AddApp")
    object EditApp : Screen("EditApp/{appName}")
    companion object {
        fun getEditAppRoute(appName: String): String = "EditApp/$appName"
    }
}

sealed class BuildState {
    object Idle : BuildState() // 空闲状态
    object InProgress : BuildState() // 构建进行中
    data class Finished(val message: String) : BuildState() // 构建完成（包含结果信息）
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController, startDestination = Screen.Home.route
                ) {
                    composable(Screen.Home.route) {
                        MainApp(navController)
                    }
                    composable(Screen.AddApp.route) {
                        AddAppScreen(navController)
                    }

                    composable(
                        route = Screen.EditApp.route,
                        arguments = listOf(navArgument("appName") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val appName = backStackEntry.arguments?.getString("appName") ?: ""
                        AddAppScreen(navController, appName = appName)
                    }
                }

            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(
    navController: NavController, viewModel: MainViewModel = koinViewModel()
) {
    val appList by viewModel.appList.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        viewModel.loadProjects()
    }

    var buildState by remember { mutableStateOf<BuildState>(BuildState.Idle) }


    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeleteApp by remember { mutableStateOf<AppInfo?>(null) }


    Scaffold(topBar = { TopAppBar(title = { Text("我的应用") }) }, floatingActionButton = {
        FloatingActionButton(onClick = { navController.navigate(Screen.AddApp.route) }) {
            Icon(Icons.Default.Add, null)
        }
    }) { padding ->
        when (val currentBuildState = buildState) {
            is BuildState.InProgress -> {
                AlertDialog(onDismissRequest = {

                }, title = { Text("构建中") }, text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text("正在打包 APK...")
                    }
                }, confirmButton = {})
            }

            is BuildState.Finished -> {
                val isSuccess = !currentBuildState.message.startsWith("error:")
                AlertDialog(onDismissRequest = { buildState = BuildState.Idle }, title = {
                    Text(if (isSuccess) "构建成功" else "构建失败")
                }, text = {
                    Text(
                        if (isSuccess) {
                            "APK 构建完成！\n${currentBuildState.message}"
                        } else {
                            currentBuildState.message.replace("error:", "错误：")
                        }
                    )
                }, confirmButton = {
                    Button(onClick = { buildState = BuildState.Idle }) {
                        Text("确定")
                    }
                })
            }

            BuildState.Idle -> {

            }
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                    pendingDeleteApp = null
                },
                title = { Text("删除项目") },
                text = {
                    Text("确定要删除「${pendingDeleteApp!!.name}」吗？\n此操作不可恢复。")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val app = pendingDeleteApp!!
                            val projectDir = File(
                                context.getExternalFilesDir("projects"),
                                app.name
                            )
                            if (projectDir.exists()) {
                                projectDir.deleteRecursively()
                            }
                            viewModel.loadProjects()
                            showDeleteDialog = false
                            pendingDeleteApp = null
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        )
                    ) {
                        Text("删除")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                            pendingDeleteApp = null
                        }
                    ) {
                        Text("取消")
                    }
                }
            )
        }


        if (appList.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding), contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.InstallMobile,
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "暂无应用项目", style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "点击右下角按钮创建第一个应用",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appList) { app ->
                    AppItemCard(app = app, onEdit = {
                        navController.navigate(Screen.getEditAppRoute(it.name))
                    }, onBuild = {
                        buildState = BuildState.InProgress
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                val workspacePath = File(
                                    context.getExternalFilesDir("projects"), it.name
                                )

                                bin(
                                    context,
                                    workspacePath.parent,
                                    workspacePath.absolutePath,
                                    it.name,
                                    it.packageName,
                                    it.versionName,
                                    it.versionCode.toString(),
                                    it.iconPath,
                                    arrayOf(),
                                    false
                                )
                            }

                            withContext(Dispatchers.Main) {
                                buildState = BuildState.Finished(result)
                            }
                        }
                    }, onDelete = {
                        pendingDeleteApp = it
                        showDeleteDialog = true
                    }, onClick = {

                    })
                }
            }
        }
    }
}

@Composable
fun AppItemCard(
    app: AppInfo,
    onEdit: (AppInfo) -> Unit,
    onBuild: (AppInfo) -> Unit,
    onDelete: (AppInfo) -> Unit,
    onClick: (AppInfo) -> Unit
) {

    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable {
                onClick(app)
            }, elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            val iconFile = File(app.iconPath)
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (app.iconPath.isNotEmpty() && iconFile.exists()) {
                    AsyncImage(
                        model = iconFile,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Text(app.name.take(1), style = MaterialTheme.typography.titleLarge)
                }
            }

            Spacer(Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = app.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = "版本: ${app.versionName}", style = MaterialTheme.typography.labelSmall)
            }

            Box {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "更多选项")
                }
                DropdownMenu(
                    expanded = expanded, onDismissRequest = { expanded = false }) {
                    DropdownMenuItem(text = { Text("编辑") }, onClick = {
                        expanded = false
                        onEdit(app)
                    }, leadingIcon = { Icon(Icons.Outlined.Edit, null) })
                    DropdownMenuItem(text = { Text("构建 APK") }, onClick = {
                        expanded = false
                        onBuild(app)
                    }, leadingIcon = { Icon(Icons.Outlined.InstallMobile, null) })
                    HorizontalDivider()
                    DropdownMenuItem(text = { Text("删除") }, onClick = {
                        expanded = false
                        onDelete(app)
                    }, leadingIcon = {
                        Icon(
                            Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error
                        )
                    })
                }
            }
        }
    }
}

