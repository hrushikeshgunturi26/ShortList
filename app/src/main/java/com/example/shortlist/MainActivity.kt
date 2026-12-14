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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.shortlist.ui.screens.AddEditShotScreen
import com.example.shortlist.ui.screens.FilmProject
import com.example.shortlist.ui.screens.FilmShot
import com.example.shortlist.ui.screens.LoginScreen
import com.example.shortlist.ui.screens.ProjectsScreen
import com.example.shortlist.ui.screens.ShotDetailsScreen
import com.example.shortlist.ui.screens.ShotFormData
import com.example.shortlist.ui.screens.ShotListScreen
import com.example.shortlist.ui.screens.SignUpScreen
import com.example.shortlist.ui.screens.SplashScreen
import com.example.shortlist.ui.theme.ShortListTheme
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction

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

        val appViewModel =
            ViewModelProvider(this)[ShortListViewModel::class.java]

        setContent {
            ShortListTheme {
                ShortListApp(appViewModel)
            }
        }
    }
}

// Controls application startup and authentication.
@Composable
private fun ShortListApp(viewModel: ShortListViewModel) {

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

    val currentUserId = viewModel.userId

    key(currentUserId) {

        if (currentUserId == null) {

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

            SignedInScreens(
                viewModel = viewModel,
                userId = currentUserId
            )
        }
    }
}

// Controls navigation after successful authentication.
@Composable
private fun SignedInScreens(
    viewModel: ShortListViewModel,
    userId: String
) {
    var currentScreen by rememberSaveable {
        mutableStateOf("projects")
    }

    var selectedProjectId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var selectedShotId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var editingShotId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var returnToDetails by rememberSaveable {
        mutableStateOf(false)
    }

    var showLogoutDialog by remember {
        mutableStateOf(false)
    }

    // Retrieve the selected project.
    val selectedProject = viewModel.projects.firstOrNull {
        it.id == selectedProjectId
    }

    // Retrieve the selected shot.
    val selectedShot = viewModel.shots.firstOrNull {
        it.id == selectedShotId &&
                it.projectId == selectedProjectId
    }

    // Calculate filming progress for each project.
    val projectsWithCounts = viewModel.projects.map { project ->

        val projectShots = viewModel.shots.filter {
            it.projectId == project.id
        }

        project.copy(
            totalShots = projectShots.size,
            filmedShots = projectShots.count {
                it.isFilmed
            }
        )
    }

    // Return to Projects.
    val returnToProjects: () -> Unit = {
        if (!viewModel.isSaving) {
            selectedProjectId = null
            selectedShotId = null
            editingShotId = null
            returnToDetails = false
            currentScreen = "projects"
            viewModel.clearError()
        }
    }

    // Return to Shot List.
    val returnToShotList: () -> Unit = {
        if (!viewModel.isSaving) {
            selectedShotId = null
            editingShotId = null
            returnToDetails = false
            currentScreen = "shots"
            viewModel.clearError()
        }
    }

    // Return to the previous screen after leaving the form.
    val leaveShotForm: () -> Unit = {

        if (!viewModel.isSaving) {

            viewModel.clearError()
            editingShotId = null

            if (returnToDetails && selectedShot != null) {
                currentScreen = "shotDetails"
            } else {
                selectedShotId = null
                currentScreen = "shots"
            }

            returnToDetails = false
        }
    }

    // Validate restored navigation after loading data.
    LaunchedEffect(
        currentScreen,
        selectedProject,
        viewModel.isLoading,
        viewModel.loadFailed,
        viewModel.isSaving
    ) {
        if (
            !viewModel.isLoading &&
            !viewModel.loadFailed &&
            !viewModel.isSaving &&
            currentScreen != "projects" &&
            selectedProject == null
        ) {
            returnToProjects()
        }
    }

    // Navigate after Firestore confirms a successful save.
    LaunchedEffect(viewModel.savedShotProjectId) {

        viewModel.savedShotProjectId?.let { projectId ->

            selectedProjectId = projectId
            editingShotId = null

            if (
                returnToDetails &&
                selectedShotId != null &&
                viewModel.shots.any {
                    it.id == selectedShotId &&
                            it.projectId == projectId
                }
            ) {
                currentScreen = "shotDetails"
            } else {
                selectedShotId = null
                currentScreen = "shots"
            }

            returnToDetails = false
            viewModel.consumeShotSaved()
        }
    }

    // Android system back button.
    BackHandler(
        enabled = currentScreen != "projects" ||
                viewModel.isSaving
    ) {
        if (!viewModel.isSaving) {
            when (currentScreen) {
                "shotForm" -> leaveShotForm()
                "shotDetails" -> returnToShotList()
                "shots" -> returnToProjects()
                else -> returnToProjects()
            }
        }
    }

    // Logout confirmation.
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
                    "Your saved projects and shots will remain " +
                            "in your account."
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

    Column(
        modifier = Modifier.fillMaxSize()
    ) {

        // Application header.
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

                if (currentScreen == "projects") {

                    TextButton(
                        enabled = !viewModel.isLoading &&
                                !viewModel.isSaving,

                        onClick = {
                            viewModel.loadData()
                        }
                    ) {
                        Text(
                            text = "Refresh",
                            color = Color(0xFFA78BFA)
                        )
                    }
                }

                TextButton(
                    enabled = !viewModel.isSaving,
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

        // General Firebase error messages.
        if (
            viewModel.loadFailed ||
            currentScreen != "shotDetails"
        ) {
            viewModel.errorMessage?.let { message ->

                Surface(
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = message,
                            modifier = Modifier.weight(1f),
                            color = MaterialTheme
                                .colorScheme
                                .onErrorContainer
                        )

                        TextButton(
                            onClick = {
                                if (viewModel.loadFailed) {
                                    viewModel.loadData()
                                } else {
                                    viewModel.clearError()
                                }
                            }
                        ) {
                            Text(
                                if (viewModel.loadFailed) {
                                    "Retry"
                                } else {
                                    "Dismiss"
                                }
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // Loading state.
                viewModel.isLoading -> {

                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text("Loading your projects and shots…")
                    }
                }

                // Loading failure.
                viewModel.loadFailed -> {

                    Text(
                        text = "Unable to load your data. Tap Retry above.",
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                else -> {

                    when (currentScreen) {

                        // PROJECTS SCREEN
                        "projects" -> {

                            ProjectsScreen(
                                projects = projectsWithCounts,

                                onCreateProject = { title, description ->

                                    viewModel.addProject(
                                        title = title,
                                        description = description
                                    )
                                },

                                onProjectClick = { projectId ->

                                    viewModel.clearError()

                                    selectedProjectId = projectId
                                    selectedShotId = null
                                    editingShotId = null
                                    returnToDetails = false

                                    currentScreen = "shots"
                                },

                                isSaving = viewModel.isSaving,

                                saveError = viewModel.errorMessage,

                                createdProjectId =
                                    viewModel.createdProjectId,

                                onProjectCreatedHandled = {
                                    viewModel.consumeProjectCreated()
                                },

                                onClearError = {
                                    viewModel.clearError()
                                }
                            )
                        }

                        // SHOT LIST SCREEN
                        "shots" -> {

                            selectedProject?.let { project ->

                                ShotListScreen(
                                    projectId = project.id,

                                    projectTitle = project.title,

                                    shots = viewModel.shots,

                                    onBack = returnToProjects,

                                    onAddShot = {

                                        viewModel.clearError()

                                        editingShotId = null
                                        selectedShotId = null
                                        returnToDetails = false

                                        currentScreen = "shotForm"
                                    },

                                    onShotClick = { shotId ->

                                        viewModel.clearError()

                                        selectedShotId = shotId
                                        editingShotId = null
                                        returnToDetails = false

                                        currentScreen = "shotDetails"
                                    },

                                    onEditShot = { shotId ->

                                        viewModel.clearError()

                                        editingShotId = shotId
                                        selectedShotId = null
                                        returnToDetails = false

                                        currentScreen = "shotForm"
                                    },

                                    onFilmedChange = { shotId, filmed ->

                                        viewModel.setFilmed(
                                            projectId = project.id,
                                            shotId = shotId,
                                            isFilmed = filmed
                                        )
                                    },

                                    isUpdating = viewModel.isSaving
                                )
                            }
                        }

                        // SHOT DETAILS SCREEN
                        // Includes gallery reference image support.
                        "shotDetails" -> {

                            selectedProject?.let { project ->

                                val shot = selectedShot

                                if (shot == null) {

                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(24.dp),

                                        horizontalAlignment =
                                            Alignment.CenterHorizontally
                                    ) {

                                        Text(
                                            "This shot is no longer available."
                                        )

                                        Spacer(
                                            modifier = Modifier.height(12.dp)
                                        )

                                        TextButton(
                                            onClick = returnToShotList
                                        ) {
                                            Text("Back to shots")
                                        }
                                    }

                                } else {

                                    ShotDetailsScreen(

                                        // Identifiers used for reference images.
                                        userId = userId,

                                        projectId = project.id,

                                        shotId = shot.id,

                                        projectTitle = project.title,

                                        sceneNumber = shot.sceneNumber,

                                        shotOrder = shot.shotOrder,

                                        shotType = shot.shotType,

                                        description = shot.description,

                                        notes = shot.notes,

                                        isFilmed = shot.isFilmed,

                                        onBackClick = returnToShotList,

                                        onEditClick = {

                                            viewModel.clearError()

                                            editingShotId = shot.id
                                            returnToDetails = true

                                            currentScreen = "shotForm"
                                        },

                                        onFilmedChange = { filmed ->

                                            viewModel.setFilmed(
                                                projectId = project.id,
                                                shotId = shot.id,
                                                isFilmed = filmed
                                            )
                                        },

                                        isUpdating = viewModel.isSaving,

                                        errorMessage =
                                            viewModel.errorMessage
                                    )
                                }
                            }
                        }

                        // ADD AND EDIT SHOT SCREEN
                        "shotForm" -> {

                            selectedProject?.let { project ->

                                val existingShot =
                                    viewModel.shots.firstOrNull {

                                        it.id == editingShotId &&
                                                it.projectId == project.id
                                    }

                                if (
                                    editingShotId != null &&
                                    existingShot == null
                                ) {

                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .padding(24.dp),

                                        horizontalAlignment =
                                            Alignment.CenterHorizontally
                                    ) {

                                        Text(
                                            "This shot is no longer available."
                                        )

                                        Spacer(
                                            modifier = Modifier.height(12.dp)
                                        )

                                        TextButton(
                                            onClick = returnToShotList
                                        ) {
                                            Text("Back to shots")
                                        }
                                    }

                                } else {

                                    AddEditShotScreen(
                                        projectId = project.id,

                                        projectTitle = project.title,

                                        shotId = editingShotId,

                                        initialShot = existingShot?.let {

                                            ShotFormData(
                                                sceneNumber =
                                                    it.sceneNumber,

                                                shotOrder =
                                                    it.shotOrder,

                                                description =
                                                    it.description,

                                                shotType =
                                                    it.shotType,

                                                notes = it.notes
                                            )
                                        },

                                        saveError =
                                            viewModel.errorMessage,

                                        onSave = { formData ->

                                            viewModel.saveShot(
                                                projectId = project.id,
                                                shotId = editingShotId,
                                                data = formData
                                            )
                                        },

                                        onBack = leaveShotForm
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Prevent duplicate actions while saving.
    if (
        viewModel.isSaving &&
        currentScreen != "projects" &&
        currentScreen != "shotDetails"
    ) {

        Dialog(
            onDismissRequest = {},

            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false
            )
        ) {
            Surface(
                shape = MaterialTheme.shapes.large
            ) {

                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()

                    Spacer(
                        modifier = Modifier.height(16.dp)
                    )

                    Text("Saving to your account…")
                }
            }
        }
    }
}

// ViewModel responsible for Firebase Authentication,
// Cloud Firestore and application data.
class ShortListViewModel : ViewModel() {

    private val auth = FirebaseAuth.getInstance()

    private val database = FirebaseFirestore.getInstance()

    var userId by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var loadFailed by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var savedShotProjectId by mutableStateOf<String?>(null)
        private set

    var createdProjectId by mutableStateOf<String?>(null)
        private set

    private val projectItems = mutableStateListOf<FilmProject>()

    private val shotItems = mutableStateListOf<FilmShot>()

    val projects: List<FilmProject>
        get() = projectItems

    val shots: List<FilmShot>
        get() = shotItems

    // Ignore callbacks belonging to old accounts or requests.
    private var sessionGeneration = 0

    private var loadGeneration = 0

    private val authListener = FirebaseAuth.AuthStateListener {
        refreshSession()
    }

    init {
        refreshSession()
        auth.addAuthStateListener(authListener)
    }

    // Check the current Firebase authentication session.
    fun refreshSession() {

        val nextUserId = auth.currentUser?.uid

        if (nextUserId == userId) return

        sessionGeneration++
        loadGeneration++

        projectItems.clear()
        shotItems.clear()

        errorMessage = null
        savedShotProjectId = null
        createdProjectId = null

        isLoading = false
        isSaving = false
        loadFailed = false

        userId = nextUserId

        if (nextUserId != null) {
            loadData()
        }
    }

    // Log out of Firebase.
    fun logout() {

        if (isSaving) return

        auth.signOut()

        refreshSession()
    }

    fun clearError() {
        if (!loadFailed) {
            errorMessage = null
        }
    }

    fun consumeShotSaved() {
        savedShotProjectId = null
    }

    fun consumeProjectCreated() {
        createdProjectId = null
    }

    // Firestore path for the current user's projects.
    private fun projectsReference(uid: String) =
        database.collection("users")
            .document(uid)
            .collection("projects")

    // Check that the request belongs to the current account.
    private fun sessionMatches(
        uid: String,
        generation: Int
    ): Boolean {
        return generation == sessionGeneration &&
                userId == uid &&
                auth.currentUser?.uid == uid
    }

    private fun activeUid(): String? {

        val uid = userId

        return if (
            uid != null &&
            auth.currentUser?.uid == uid
        ) {
            uid
        } else {
            null
        }
    }

    // Retrieve projects and their shots from Firestore.
    fun loadData() {

        val uid = activeUid() ?: return

        if (isSaving || isLoading) return

        val session = sessionGeneration

        val request = ++loadGeneration

        isLoading = true
        loadFailed = false
        errorMessage = null

        fun isCurrent(): Boolean {
            return sessionMatches(uid, session) &&
                    request == loadGeneration
        }

        fun fail(exception: Exception) {

            if (!isCurrent()) return

            isLoading = false
            loadFailed = true
            errorMessage = readableError(exception)
        }

        projectsReference(uid)
            .get(Source.SERVER)
            .addOnSuccessListener { projectSnapshot ->

                if (!isCurrent()) return@addOnSuccessListener

                try {

                    val loadedProjects =
                        projectSnapshot.documents.map {

                            FilmProject(
                                id = it.id,
                                title = requiredText(it, "title"),
                                description = requiredText(
                                    it,
                                    "description"
                                )
                            )
                        }.sortedBy {
                            it.title.lowercase()
                        }

                    if (loadedProjects.isEmpty()) {

                        projectItems.clear()
                        shotItems.clear()

                        isLoading = false

                    } else {

                        val shotTasks = loadedProjects.map { project ->

                            projectsReference(uid)
                                .document(project.id)
                                .collection("shots")
                                .get(Source.SERVER)
                        }

                        Tasks.whenAllSuccess<QuerySnapshot>(shotTasks)
                            .addOnSuccessListener { snapshots ->

                                if (isCurrent()) {

                                    try {

                                        val loadedShots =
                                            snapshots.flatMapIndexed {
                                                    index, snapshot ->

                                                val projectId =
                                                    loadedProjects[index].id

                                                snapshot.documents.map {
                                                    readShot(
                                                        it,
                                                        projectId
                                                    )
                                                }
                                            }

                                        projectItems.clear()

                                        projectItems.addAll(
                                            loadedProjects
                                        )

                                        shotItems.clear()

                                        shotItems.addAll(
                                            loadedShots.sortedWith(
                                                compareBy<FilmShot> {
                                                    it.sceneNumber
                                                }.thenBy {
                                                    it.shotOrder
                                                }
                                            )
                                        )

                                        isLoading = false

                                    } catch (exception: Exception) {
                                        fail(exception)
                                    }
                                }
                            }
                            .addOnFailureListener {
                                fail(it)
                            }
                    }

                } catch (exception: Exception) {
                    fail(exception)
                }
            }
            .addOnFailureListener {
                fail(it)
            }
    }

    // Create a new film project.
    fun addProject(
        title: String,
        description: String
    ) {
        val uid = activeUid() ?: return

        if (isSaving || isLoading || loadFailed) return

        val cleanTitle = title.trim()

        val cleanDescription = description.trim()

        if (
            cleanTitle.isEmpty() ||
            cleanTitle.length > 60 ||
            cleanDescription.length > 250
        ) {
            errorMessage =
                "Enter a title of 1–60 characters and a description of up to 250 characters."

            return
        }

        createdProjectId = null

        val reference = projectsReference(uid).document()

        val project = FilmProject(
            id = reference.id,
            title = cleanTitle,
            description = cleanDescription
        )

        commitWrite(
            uid = uid,

            write = { transaction ->

                transaction.set(
                    reference,

                    mapOf(
                        "title" to cleanTitle,
                        "description" to cleanDescription,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
            },

            onSaved = {

                projectItems.add(0, project)

                createdProjectId = project.id
            }
        )
    }

    // Add a new shot or update an existing shot.
    fun saveShot(
        projectId: String,
        shotId: String?,
        data: ShotFormData
    ) {
        val uid = activeUid() ?: return

        if (isSaving || isLoading || loadFailed) return

        if (projectItems.none { it.id == projectId }) {
            errorMessage = "This project is no longer available."
            return
        }

        val description = data.description.trim()

        val shotType = data.shotType.trim()

        val notes = data.notes.trim()

        // Validate shot information.
        if (
            data.sceneNumber <= 0 ||
            data.shotOrder <= 0 ||
            description.isEmpty() ||
            description.length > 200 ||
            shotType.isEmpty() ||
            shotType.length > 80 ||
            notes.length > 500
        ) {
            errorMessage =
                "Check the scene and shot numbers, description, shot type and notes."

            return
        }

        val oldShot = shotItems.firstOrNull {
            it.id == shotId &&
                    it.projectId == projectId
        }

        if (shotId != null && oldShot == null) {
            errorMessage = "This shot is no longer available."
            return
        }

        val projectReference = projectsReference(uid)
            .document(projectId)

        val shotsReference = projectReference
            .collection("shots")

        val reference = if (shotId == null) {
            shotsReference.document()
        } else {
            shotsReference.document(shotId)
        }

        val updatedShot = FilmShot(
            id = reference.id,
            projectId = projectId,
            sceneNumber = data.sceneNumber,
            shotOrder = data.shotOrder,
            description = description,
            shotType = shotType,
            notes = notes,
            isFilmed = oldShot?.isFilmed ?: false
        )

        val fields = mapOf(
            "sceneNumber" to data.sceneNumber,
            "shotOrder" to data.shotOrder,
            "description" to description,
            "shotType" to shotType,
            "notes" to notes,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        commitWrite(
            uid = uid,

            write = { transaction ->

                check(transaction.get(projectReference).exists()) {
                    "The project no longer exists. Refresh your projects."
                }

                if (shotId == null) {

                    // Create a new Firestore document.
                    transaction.set(
                        reference,

                        fields + mapOf(
                            "isFilmed" to false,
                            "createdAt" to FieldValue.serverTimestamp()
                        )
                    )

                } else {

                    check(transaction.get(reference).exists()) {
                        "The shot no longer exists. Refresh your projects."
                    }

                    // Preserve the existing filming status.
                    transaction.update(
                        reference,
                        fields
                    )
                }
            },

            onSaved = {

                val index = shotItems.indexOfFirst {
                    it.id == reference.id &&
                            it.projectId == projectId
                }

                if (index == -1) {
                    shotItems.add(updatedShot)
                } else {
                    shotItems[index] = updatedShot
                }

                savedShotProjectId = projectId
            }
        )
    }

    // Update the filming status of an individual shot.
    fun setFilmed(
        projectId: String,
        shotId: String,
        isFilmed: Boolean
    ) {
        val uid = activeUid() ?: return

        if (isSaving || isLoading || loadFailed) return

        val existing = shotItems.firstOrNull {
            it.id == shotId &&
                    it.projectId == projectId
        } ?: return

        if (existing.isFilmed == isFilmed) return

        val projectReference = projectsReference(uid)
            .document(projectId)

        val reference = projectReference
            .collection("shots")
            .document(shotId)

        commitWrite(
            uid = uid,

            write = { transaction ->

                check(transaction.get(projectReference).exists()) {
                    "The project no longer exists. Refresh your projects."
                }

                check(transaction.get(reference).exists()) {
                    "The shot no longer exists. Refresh your projects."
                }

                transaction.update(
                    reference,

                    mapOf(
                        "isFilmed" to isFilmed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            },

            onSaved = {

                val index = shotItems.indexOfFirst {
                    it.id == shotId &&
                            it.projectId == projectId
                }

                if (index != -1) {

                    shotItems[index] = shotItems[index].copy(
                        isFilmed = isFilmed
                    )
                }
            }
        )
    }

    // Execute a Firestore transaction.
    private fun commitWrite(
        uid: String,
        write: (Transaction) -> Unit,
        onSaved: () -> Unit
    ) {
        val session = sessionGeneration

        isSaving = true
        errorMessage = null

        database.runTransaction<Unit> { transaction ->

            write(transaction)

        }.addOnSuccessListener {

            if (sessionMatches(uid, session)) {

                isSaving = false

                onSaved()
            }

        }.addOnFailureListener { exception ->

            if (sessionMatches(uid, session)) {

                isSaving = false

                errorMessage = readableError(exception)
            }
        }
    }

    // Retrieve a required text value from Firestore.
    private fun requiredText(
        document: DocumentSnapshot,
        field: String
    ): String {

        return document.getString(field)
            ?: throw IllegalStateException(
                "Saved data is missing the '$field' field."
            )
    }

    // Validate scene and shot numbers.
    private fun positiveNumber(
        document: DocumentSnapshot,
        field: String
    ): Int {

        val number = document.getLong(field)

        check(
            number != null &&
                    number in 1L..Int.MAX_VALUE.toLong()
        ) {
            "Saved data has an invalid '$field' value."
        }

        return number.toInt()
    }

    // Convert a Firestore document into a FilmShot object.
    private fun readShot(
        document: DocumentSnapshot,
        projectId: String
    ): FilmShot {

        return FilmShot(
            id = document.id,

            projectId = projectId,

            sceneNumber = positiveNumber(
                document,
                "sceneNumber"
            ),

            shotOrder = positiveNumber(
                document,
                "shotOrder"
            ),

            description = requiredText(
                document,
                "description"
            ),

            shotType = requiredText(
                document,
                "shotType"
            ),

            notes = requiredText(
                document,
                "notes"
            ),

            isFilmed = document.getBoolean("isFilmed")
                ?: throw IllegalStateException(
                    "Saved data is missing the filming status."
                )
        )
    }

    // Convert Firebase exceptions into readable messages.
    private fun readableError(
        exception: Exception
    ): String {

        return when (exception) {

            is FirebaseFirestoreException -> {

                when (exception.code) {

                    FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                        "Access denied. Check your Firestore rules and signed-in account."

                    FirebaseFirestoreException.Code.UNAUTHENTICATED ->
                        "Please log out and sign in again."

                    FirebaseFirestoreException.Code.UNAVAILABLE,
                    FirebaseFirestoreException.Code.DEADLINE_EXCEEDED ->
                        "Cannot reach Firestore. Check your internet connection and retry."

                    FirebaseFirestoreException.Code.NOT_FOUND ->
                        "This record no longer exists. Refresh your projects."

                    else ->
                        "Firestore could not complete the request. Please try again."
                }
            }

            is IllegalStateException ->
                exception.message
                    ?: "The saved data could not be read."

            else ->
                "Something went wrong. Check your connection and try again."
        }
    }

    // Remove the authentication listener when the ViewModel is cleared.
    override fun onCleared() {

        sessionGeneration++
        loadGeneration++

        auth.removeAuthStateListener(authListener)

        super.onCleared()
    }
}