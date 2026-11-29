package com.example.shortlist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties

data class FilmProject(
    val id: String,
    val title: String,
    val description: String,
    val totalShots: Int = 0,
    val filmedShots: Int = 0
)

@Composable
fun ProjectsScreen(
    projects: List<FilmProject>,
    onCreateProject: (String, String) -> Unit,
    onProjectClick: (String) -> Unit,
    isSaving: Boolean,
    saveError: String?,
    createdProjectId: String?,
    onProjectCreatedHandled: () -> Unit,
    onClearError: () -> Unit
) {
    val gold = Color(0xFFFFD99A)
    val muted = Color(0xFFB9B1C8)

    var showNewProject by rememberSaveable {
        mutableStateOf(false)
    }

    var title by rememberSaveable {
        mutableStateOf("")
    }

    var description by rememberSaveable {
        mutableStateOf("")
    }

    var titleError by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val totalShots = projects.sumOf { it.totalShots }
    val filmedShots = projects.sumOf { it.filmedShots }

    // Close and clear the dialog only after Firestore confirms success.
    LaunchedEffect(createdProjectId) {
        if (createdProjectId != null) {
            showNewProject = false
            title = ""
            description = ""
            titleError = null
            onProjectCreatedHandled()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFF0B1020),
                        Color(0xFF24203F),
                        Color(0xFF45304C)
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "SHORTLIST",
                        color = gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )

                    Spacer(Modifier.height(18.dp))

                    Text(
                        text = "Your stories,\nyour next shot.",
                        color = Color.White,
                        fontSize = 34.sp,
                        lineHeight = 41.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "A little planning. A great film.",
                        color = muted,
                        fontSize = 15.sp
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.07f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 22.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProjectStatistic(
                            value = projects.size.toString(),
                            label = "Projects"
                        )

                        ProjectStatistic(
                            value = totalShots.toString(),
                            label = "Shots"
                        )

                        ProjectStatistic(
                            value = filmedShots.toString(),
                            label = "Filmed"
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        onClearError()
                        titleError = null
                        showNewProject = true
                    },
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(vertical = 16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = gold,
                        contentColor = Color(0xFF171426)
                    )
                ) {
                    Text(
                        text = "+  New Project",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My projects",
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (projects.size == 1) {
                            "1 project"
                        } else {
                            "${projects.size} projects"
                        },
                        color = muted,
                        fontSize = 13.sp
                    )
                }
            }

            if (projects.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(vertical = 20.dp)
                    ) {
                        Text(
                            text = "Your first story starts here",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(Modifier.height(10.dp))

                        Text(
                            text = "Tap New Project to start planning your film.",
                            color = muted,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }
            }

            items(
                items = projects,
                key = { it.id }
            ) { project ->
                FilmProjectCard(
                    project = project,
                    enabled = !isSaving,
                    onClick = {
                        onProjectClick(project.id)
                    }
                )
            }

            item {
                Text(
                    text = "Every story begins with an idea.",
                    color = muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }

    if (showNewProject) {
        AlertDialog(
            onDismissRequest = {
                if (!isSaving) {
                    showNewProject = false
                    onClearError()
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = !isSaving,
                dismissOnClickOutside = !isSaving
            ),
            containerColor = Color(0xFF252238),
            titleContentColor = Color.White,
            title = {
                Text(
                    text = "Start a new story",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Give your film a title and a short description.",
                        color = muted
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it.take(60)
                            titleError = null
                            onClearError()
                        },
                        enabled = !isSaving,
                        label = { Text("Project title") },
                        singleLine = true,
                        isError = titleError != null,
                        supportingText = {
                            Text(
                                text = titleError ?: "${title.length}/60"
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = projectFieldColors()
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it.take(250)
                            onClearError()
                        },
                        enabled = !isSaving,
                        label = { Text("Description (optional)") },
                        minLines = 3,
                        maxLines = 4,
                        supportingText = {
                            Text("${description.length}/250")
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = projectFieldColors()
                    )

                    saveError?.let { message ->
                        Text(
                            text = message,
                            color = Color(0xFFFFB4AB),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (isSaving) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = gold,
                                strokeWidth = 2.dp
                            )

                            Text(
                                text = "Saving your project…",
                                color = muted
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        if (title.isBlank()) {
                            titleError = "Enter a project title."
                        } else {
                            titleError = null
                            onClearError()

                            onCreateProject(
                                title.trim(),
                                description.trim()
                            )

                            // Do not close here: wait for createdProjectId.
                        }
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = gold,
                        disabledContentColor = muted.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        text = if (isSaving) {
                            "Saving…"
                        } else {
                            "Create project"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = {
                        showNewProject = false
                        titleError = null
                        onClearError()
                        // Keep the draft when the dialog is dismissed.
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = muted
                    )
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ProjectStatistic(
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            color = Color(0xFFFFD99A),
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(5.dp))

        Text(
            text = label,
            color = Color(0xFFB9B1C8),
            fontSize = 12.sp
        )
    }
}

@Composable
private fun FilmProjectCard(
    project: FilmProject,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val progress = if (project.totalShots > 0) {
        (project.filmedShots.toFloat() / project.totalShots)
            .coerceIn(0f, 1f)
    } else {
        0f
    }

    val status = when {
        project.totalShots == 0 -> "READY TO BEGIN"
        project.filmedShots >= project.totalShots -> "FILMING COMPLETE"
        else -> "IN PRODUCTION"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF302B45)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = enabled,
                    onClick = onClick
                )
                .padding(20.dp)
        ) {
            Text(
                text = status,
                color = if (
                    project.totalShots > 0 &&
                    project.filmedShots >= project.totalShots
                ) {
                    Color(0xFFA8DEBB)
                } else {
                    Color(0xFFFFD99A)
                },
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = project.title,
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = project.description.ifBlank {
                    "Your next film starts here."
                },
                color = Color(0xFFB9B1C8),
                fontSize = 14.sp,
                lineHeight = 21.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(
                        Color.White.copy(alpha = 0.1f),
                        RoundedCornerShape(50)
                    )
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .background(
                                Color(0xFFFFD99A),
                                RoundedCornerShape(50)
                            )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${project.filmedShots}/${project.totalShots} filmed",
                    color = Color(0xFFB9B1C8),
                    fontSize = 12.sp
                )

                Text(
                    text = "View shots →",
                    color = Color(0xFFFFD99A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun projectFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    disabledTextColor = Color(0xFFB9B1C8),
    cursorColor = Color(0xFFFFD99A),
    focusedBorderColor = Color(0xFFFFD99A),
    unfocusedBorderColor = Color(0xFF777085),
    focusedLabelColor = Color(0xFFFFD99A),
    unfocusedLabelColor = Color(0xFFB9B1C8),
    focusedSupportingTextColor = Color(0xFFB9B1C8),
    unfocusedSupportingTextColor = Color(0xFFB9B1C8),
    errorTextColor = Color.White,
    errorBorderColor = Color(0xFFFFB4AB),
    errorLabelColor = Color(0xFFFFB4AB),
    errorSupportingTextColor = Color(0xFFFFB4AB)
)

@Preview(showBackground = true)
@Composable
private fun ProjectsScreenPreview() {
    MaterialTheme {
        ProjectsScreen(
            projects = emptyList(),
            onCreateProject = { _, _ -> },
            onProjectClick = {},
            isSaving = false,
            saveError = null,
            createdProjectId = null,
            onProjectCreatedHandled = {},
            onClearError = {}
        )
    }
}