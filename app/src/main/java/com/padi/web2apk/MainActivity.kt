package com.padi.web2apk

import ProjectInfo
import ProjectsViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.rememberAsyncImagePainter
import com.padi.web2apk.ui.screen.ProjectDetailScreen
import com.padi.web2apk.ui.theme.Web2ApkTheme


class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            Web2ApkTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = "projects",
                    enterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { it }, animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    exitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { -it / 2 }, animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    },
                    popEnterTransition = {
                        slideInHorizontally(
                            initialOffsetX = { -it / 2 }, animationSpec = tween(300)
                        ) + fadeIn(animationSpec = tween(300))
                    },
                    popExitTransition = {
                        slideOutHorizontally(
                            targetOffsetX = { it }, animationSpec = tween(300)
                        ) + fadeOut(animationSpec = tween(300))
                    }

                ) {
                    composable("projects") {
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            topBar = { TopAppBar(title = { Text("Web2Apk") }) },
                            floatingActionButton = {
                                ExtendedFloatingActionButton(onClick = {
                                    println(context.getExternalFilesDir(null))
                                }, icon = {
                                    Icon(
                                        Icons.Filled.Add, contentDescription = "新建项目"
                                    )
                                }, text = { Text("新建项目") })
                            }) { innerPadding ->

                            ProjectsScreen(
                                Modifier.padding(innerPadding), onProjectClick = { name ->
                                    navController.navigate("detail/$name")
                                })
                        }
                    }
                    composable("detail/{name}", arguments = listOf(navArgument("name") {
                        type = NavType.StringType
                    })) {
                        val name = it.arguments?.getString("name") ?: ""
                        ProjectDetailScreen(name = name, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}


@Composable
fun ProjectsScreen(
    modifier: Modifier = Modifier,
    viewModel: ProjectsViewModel = viewModel(),
    onProjectClick: (String) -> Unit
) {
    val projects = viewModel.projects.collectAsState()
    LazyColumn(
        modifier
            .fillMaxSize()
            .padding(8.dp)
    ) {
        items(projects.value) { project ->
            ProjectCard(project) { onProjectClick(project.name) }
        }
    }
}

@Composable
fun ProjectCard(project: ProjectInfo, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable {
                onClick()
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)
        ) {
            val iconPainter = if (project.iconPath != null) {
                rememberAsyncImagePainter(project.iconPath)
            } else {
                painterResource(id = R.drawable.ic_android_black_24dp)
            }

            Image(
                painter = iconPainter, contentDescription = null, modifier = Modifier.size(40.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    text = "${project.name} ${project.version}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = project.packageName, style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

