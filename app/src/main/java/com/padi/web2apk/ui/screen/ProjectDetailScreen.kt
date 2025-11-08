package com.padi.web2apk.ui.screen

import ProjectsViewModel
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.DismissibleNavigationDrawer
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.padi.web2apk.ui.view.CodeEditor
import com.padi.web2apk.ui.view.CodeEditorState
import com.padi.web2apk.ui.view.FileTree
import io.github.rosemoe.sora.text.Content
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    name: String, onBack: () -> Unit, viewModel: ProjectsViewModel = viewModel()
) {
    val context = LocalContext.current
    val state = remember { CodeEditorState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val dir = viewModel.getProjectDir(name)
    val mainFile = File(dir, "main.lua")
    var currentFile by remember { mutableStateOf<File?>(null) }

    if (mainFile.exists()) {
        mainFile.readText().let { content ->
            if (currentFile == null) {
                currentFile = mainFile
                state.setText(Content(content))
            }
        }
    }

    val iconRotation by animateFloatAsState(
        targetValue = if (drawerState.isOpen) 180f else 0f, label = "menuRotation"
    )

    DismissibleNavigationDrawer(
        gesturesEnabled = false, drawerState = drawerState, drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                Text(
                    text = "文件列表",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )
                FileTree(rootPath = dir.absolutePath) { file ->
                    if (file.isFile) {
                        currentFile?.writeText(state.getText())
                        val content = file.readText()
                        currentFile = file
                        state.setText(Content(content))
                        scope.launch { drawerState.close() }
                    }
                }
            }
        }) {
        Scaffold(topBar = {
            TopAppBar(title = { Text(name) }, navigationIcon = {
                IconButton(onClick = {
                    scope.launch {
                        if (drawerState.isOpen) drawerState.close()
                        else drawerState.open()
                    }
                }) {
                    Icon(
                        imageVector = if (drawerState.isOpen) Icons.Filled.ArrowForward else Icons.Filled.Menu,
                        contentDescription = "菜单",
                        modifier = Modifier.graphicsLayer { rotationZ = iconRotation })
                }
            }, actions = {
                // 撤销
                IconButton(onClick = { state.editor?.undo() }) {
                    Icon(Icons.Default.Undo, contentDescription = "撤销")
                }
                // 反撤销
                IconButton(onClick = { state.editor?.redo() }) {
                    Icon(Icons.Default.Redo, contentDescription = "重做")
                }
                // 保存
                IconButton(onClick = {
                    val file = currentFile
                    if (file != null) {
                        file.writeText(state.getText())
                        scope.launch {
                            Toast.makeText(context, "已保存 ${file.name}", Toast.LENGTH_SHORT)
                                .show()
                        }
                    } else {
                        scope.launch {
                            Toast.makeText(context, "未选择文件", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Icon(Icons.Default.Save, contentDescription = "保存")
                }
                // 运行
                IconButton(onClick = {
                    val file = currentFile
                    file?.writeText(state.getText())
                    if (mainFile.exists()) {
                        val intent = Intent(context, LuaScreen::class.java)
                        intent.putExtra("path", mainFile.absolutePath)
                        context.startActivity(intent)
                    } else {
                        scope.launch {
                            Toast.makeText(context, "未找到 main.lua", Toast.LENGTH_SHORT).show()
                        }
                    }
                }) {
                    Icon(Icons.Default.PlayArrow, contentDescription = "运行")
                }
            })
        }, content = { innerPadding ->
            Column(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                CodeEditor(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding(), state = state
                )
            }
        })
    }
}
