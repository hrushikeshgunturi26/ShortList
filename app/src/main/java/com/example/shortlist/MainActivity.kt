package com.example.shortlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.shortlist.ui.screens.AddEditShotScreen
import com.example.shortlist.ui.screens.FilmProject
import com.example.shortlist.ui.screens.FilmShot
import com.example.shortlist.ui.screens.LoginScreen
import com.example.shortlist.ui.screens.ProjectsScreen
import com.example.shortlist.ui.screens.ShotFormData
import com.example.shortlist.ui.screens.ShotListScreen
import com.example.shortlist.ui.screens.SignUpScreen
import com.example.shortlist.ui.screens.SplashScreen
import com.example.shortlist.ui.theme.ShortListTheme
import com.google.firebase.auth.FirebaseAuth
import java.util.UUID

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.dark(
                android.graphics.Color.TRANSPARENT
            )
        )

        val appViewModel = ViewModelProvider(this)
            .get(ShortListViewModel::class.java)

        setContent {
            ShortListTheme {
                ShortListApp(viewModel = appViewModel)
            }
        }
    }
}

@Composable
private fun ShortListApp(
    viewModel: ShortListViewModel
) {
    var showSplash by rememberSaveable {
        mutableStateOf(true)
    }

    if (showSplash) {
        SplashScreen(
            onSplashFinished = {
                showSplash = false
            }
        )
        return
    }

    // Show authentication screens unless a user is signed in.
    val userId = viewModel.userId

    // Reset screen state when the signed-in account changes.
    key(userId) {
        if (userId == null) {
            var showSignUp by rememberSaveable {
                mutableStateOf(false)
            }

            if (showSignUp) {
                SignUpScreen(
                    onSignUpSuccess = {
                        viewModel.refreshSession()
                    },
                    onLoginClick = {
                        showSignUp = false
                    }
                )
            } else {
                LoginScreen(
                    onLoginSuccess = {
                        viewModel.refreshSession()
                    },
                    onSignUpClick = {
                        showSignUp = true
                    }
                )
            }
        } else {
            SignedInScreens(viewModel = viewModel)
        }
    }
}

@Composable
private fun SignedInScreens(
    viewModel: ShortListViewModel
) {
    var currentScreen by rememberSaveable {
        mutableStateOf("projects")
    }

    var selectedProjectId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var editingShotId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    val selectedProject = viewModel.projects.firstOrNull {
        it.id == selectedProjectId
    }

    // Calculate project progress from its shot records.
    val projectsWithCounts = viewModel.projects.map { project ->
        val projectShots = viewModel.shots.filter {
            it.projectId == project.id
        }

        project.copy(
            totalShots = projectShots.size,
            filmedShots = projectShots.count { it.isFilmed }
        )
    }

    val returnToProjects: () -> Unit = {
        currentScreen = "projects"
        selectedProjectId = null
        editingShotId = null
    }

    // Recover safely if an in-memory project is no longer available.
    LaunchedEffect(
        currentScreen,
        selectedProjectId,
        selectedProject
    ) {
        if (
            currentScreen in listOf("shots", "shotForm") &&
            selectedProject == null
        ) {
            returnToProjects()
        }
    }

    BackHandler(
        enabled = currentScreen == "shots" ||
                currentScreen == "shotForm"
    ) {
        if (currentScreen == "shotForm") {
            editingShotId = null
            currentScreen = "shots"
        } else {
            returnToProjects()
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },
            title = {
                Text("Log out?")
            },
            text = {
                Text(
                    "Projects and shots are currently stored only " +
                            "in memory. Logging out will clear them."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    }
                ) {
                    Text("Log out")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    when (currentScreen) {
        "projects" -> {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                Surface(
                    color = Color(0xFF0F172A)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ShortList",
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(
                            onClick = {
                                showLogoutDialog = true
                            }
                        ) {
                            Text(
                                text = "Log out",
                                color = Color(0xFFA78BFA)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    ProjectsScreen(
                        projects = projectsWithCounts,
                        onCreateProject = { title, description ->
                            viewModel.addProject(
                                title = title,
                                description = description
                            )
                        },
                        onProjectClick = { projectId ->
                            selectedProjectId = projectId
                            currentScreen = "shots"
                        }
                    )
                }
            }
        }

        "shots" -> {
            selectedProject?.let { project ->
                ShotListScreen(
                    projectId = project.id,
                    projectTitle = project.title,
                    shots = viewModel.shots,
                    onBack = returnToProjects,
                    onAddShot = {
                        editingShotId = null
                        currentScreen = "shotForm"
                    },
                    onEditShot = { shotId ->
                        editingShotId = shotId
                        currentScreen = "shotForm"
                    },
                    onFilmedChange = { shotId, isFilmed ->
                        viewModel.setFilmed(
                            projectId = project.id,
                            shotId = shotId,
                            isFilmed = isFilmed
                        )
                    }
                )
            }
        }

        "shotForm" -> {
            selectedProject?.let { project ->
                val existingShot = viewModel.shots.firstOrNull {
                    it.id == editingShotId &&
                            it.projectId == project.id
                }

                var saveError by remember(
                    project.id,
                    editingShotId
                ) {
                    mutableStateOf<String?>(null)
                }

                AddEditShotScreen(
                    projectId = project.id,
                    projectTitle = project.title,
                    shotId = editingShotId,
                    initialShot = existingShot?.let { shot ->
                        ShotFormData(
                            sceneNumber = shot.sceneNumber,
                            shotOrder = shot.shotOrder,
                            description = shot.description,
                            shotType = shot.shotType,
                            notes = shot.notes
                        )
                    },
                    saveError = saveError,
                    onSave = { formData ->
                        val saved = viewModel.saveShot(
                            projectId = project.id,
                            shotId = editingShotId,
                            data = formData
                        )

                        if (saved) {
                            editingShotId = null
                            currentScreen = "shots"
                        } else {
                            saveError =
                                "Unable to save this shot. Go back and try again."
                        }
                    },
                    onBack = {
                        editingShotId = null
                        currentScreen = "shots"
                    }
                )
            }
        }
    }
}

class ShortListViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    var userId by mutableStateOf(auth.currentUser?.uid)
        private set

    // Temporary storage until Cloud Firestore is connected.
    private val projectItems = mutableStateListOf<FilmProject>()
    private val shotItems = mutableStateListOf<FilmShot>()

    val projects: List<FilmProject>
        get() = projectItems

    val shots: List<FilmShot>
        get() = shotItems

    private val authListener = FirebaseAuth.AuthStateListener {
        refreshSession()
    }

    init {
        auth.addAuthStateListener(authListener)
    }

    fun refreshSession() {
        val nextUserId = auth.currentUser?.uid

        if (nextUserId != userId) {
            // Clear the previous account's temporary data.
            projectItems.clear()
            shotItems.clear()

            userId = nextUserId
        }
    }

    fun logout() {
        auth.signOut()
        refreshSession()
    }

    private fun hasActiveSession(): Boolean {
        return userId != null &&
                auth.currentUser?.uid == userId
    }

    override fun onCleared() {
        auth.removeAuthStateListener(authListener)
        super.onCleared()
    }

    fun addProject(
        title: String,
        description: String
    ) {
        if (!hasActiveSession() || title.isBlank()) return

        projectItems.add(
            0,
            FilmProject(
                id = UUID.randomUUID().toString(),
                title = title.trim().take(60),
                description = description.trim().take(250)
            )
        )
    }

    fun saveShot(
        projectId: String,
        shotId: String?,
        data: ShotFormData
    ): Boolean {
        if (!hasActiveSession()) return false

        if (projectItems.none { it.id == projectId }) {
            return false
        }

        if (
            data.sceneNumber <= 0 ||
            data.shotOrder <= 0 ||
            data.description.isBlank() ||
            data.shotType.isBlank()
        ) {
            return false
        }

        if (shotId == null) {
            shotItems.add(
                FilmShot(
                    id = UUID.randomUUID().toString(),
                    projectId = projectId,
                    sceneNumber = data.sceneNumber,
                    shotOrder = data.shotOrder,
                    description = data.description.trim().take(200),
                    shotType = data.shotType,
                    notes = data.notes.trim().take(500),
                    isFilmed = false
                )
            )
        } else {
            val index = shotItems.indexOfFirst {
                it.id == shotId && it.projectId == projectId
            }

            if (index == -1) return false

            // Preserve the filming status when editing shot details.
            shotItems[index] = shotItems[index].copy(
                sceneNumber = data.sceneNumber,
                shotOrder = data.shotOrder,
                description = data.description.trim().take(200),
                shotType = data.shotType,
                notes = data.notes.trim().take(500)
            )
        }

        return true
    }

    fun setFilmed(
        projectId: String,
        shotId: String,
        isFilmed: Boolean
    ) {
        if (!hasActiveSession()) return

        val index = shotItems.indexOfFirst {
            it.id == shotId && it.projectId == projectId
        }

        if (index != -1) {
            shotItems[index] = shotItems[index].copy(
                isFilmed = isFilmed
            )
        }
    }
}