import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.io.File

data class ProjectInfo(
    val name: String,
    val version: String,
    val packageName: String,
    val iconPath: String? = null
)

class ProjectsViewModel(application: Application) : AndroidViewModel(application) {

    private val _projects = MutableStateFlow<List<ProjectInfo>>(emptyList())
    val projects = _projects.asStateFlow()

    private val projectsDir: File =
        File(application.getExternalFilesDir(null), "projects")

    init {
        ensureProjectsDir()
        loadProjects()
    }

    private fun ensureProjectsDir() {
        if (!projectsDir.exists()) {
            projectsDir.mkdirs()
        }
    }

    fun getProjectDir(name: String): File = File(projectsDir, name)


    fun loadProjects() {
        viewModelScope.launch {
            val list = mutableListOf<ProjectInfo>()
            projectsDir.listFiles()?.forEach { dir ->
                if (dir.isDirectory) {
                    val manifestFile = File(dir, "manifest.json")
                    if (manifestFile.exists()) {
                        val json = JSONObject(manifestFile.readText())
                        list.add(
                            ProjectInfo(
                                name = json.optString("name", dir.name),
                                version = json.optString("version", "1.0"),
                                packageName = json.optString("package", "unknown"),
                                iconPath = json.optString("icon", null)
                            )
                        )
                    } else {
                        // 没有 manifest.json 也加入
                        list.add(
                            ProjectInfo(
                                name = dir.name,
                                version = "1.0",
                                packageName = "unknown"
                            )
                        )
                    }
                }
            }
            _projects.value = list
        }
    }
}
