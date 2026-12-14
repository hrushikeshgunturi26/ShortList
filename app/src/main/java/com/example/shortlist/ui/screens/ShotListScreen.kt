package com.example.shortlist.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shortlist.ui.theme.ShortListTheme

// Data model representing an individual film shot.
data class FilmShot(
    val id: String,
    val projectId: String,
    val sceneNumber: Int,
    val shotOrder: Int,
    val description: String,
    val shotType: String,
    val notes: String = "",
    val isFilmed: Boolean = false
)

@Composable
fun ShotListScreen(
    projectId: String,
    projectTitle: String,
    shots: List<FilmShot>,
    onBack: () -> Unit,
    onAddShot: () -> Unit,
    onShotClick: (String) -> Unit,
    onEditShot: (String) -> Unit,
    onFilmedChange: (String, Boolean) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    isUpdating: Boolean = false
) {
    val gold = Color(0xFFFFD99A)
    val muted = Color(0xFFB9B1C8)

    // Remember the selected filter.
    var selectedFilter by rememberSaveable(projectId) {
        mutableStateOf("All")
    }

    // Retrieve shots belonging to the selected project.
    val projectShots = shots
        .filter { it.projectId == projectId }
        .sortedWith(
            compareBy<FilmShot> { it.sceneNumber }
                .thenBy { it.shotOrder }
                .thenBy { it.id }
        )

    // Calculate the number of completed shots.
    val filmedCount = projectShots.count {
        it.isFilmed
    }

    // Filter shots based on their filming status.
    val visibleShots = when (selectedFilter) {
        "Pending" -> projectShots.filter { !it.isFilmed }
        "Filmed" -> projectShots.filter { it.isFilmed }
        else -> projectShots
    }

    // Calculate filming progress.
    val progress = if (projectShots.isEmpty()) {
        0f
    } else {
        filmedCount.toFloat() / projectShots.size
    }

    BackHandler {
        if (!isUpdating) {
            onBack()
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Back navigation.
            item {
                TextButton(
                    onClick = onBack,
                    enabled = !isUpdating,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = gold
                    )
                ) {
                    Text("← Back to projects")
                }
            }

            // Project title and caption.
            item {
                Column {
                    Text(
                        text = "SHOT LIST",
                        color = gold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp
                    )

                    Spacer(
                        modifier = Modifier.height(12.dp)
                    )

                    Text(
                        text = projectTitle,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "One shot closer to your story.",
                        color = muted,
                        fontSize = 14.sp
                    )
                }
            }

            // Filming progress card.
            if (!isLoading) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White.copy(
                                alpha = 0.07f
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Filming progress",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(
                                modifier = Modifier.height(8.dp)
                            )

                            Text(
                                text = "$filmedCount of ${projectShots.size} shots filmed",
                                color = muted,
                                fontSize = 14.sp
                            )

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            // Progress bar.
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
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
                                                gold,
                                                RoundedCornerShape(50)
                                            )
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = "${projectShots.size - filmedCount} shots remaining",
                                color = gold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Add a new shot.
            item {
                Button(
                    onClick = onAddShot,
                    enabled = !isLoading && !isUpdating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(
                        vertical = 16.dp
                    ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = gold,
                        contentColor = Color(0xFF171426)
                    )
                ) {
                    Text(
                        text = "+  Add Shot",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Shot filtering options.
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        "All",
                        "Pending",
                        "Filmed"
                    ).forEach { filter ->

                        FilterChip(
                            selected = selectedFilter == filter,

                            onClick = {
                                selectedFilter = filter
                            },

                            label = {
                                Text(filter)
                            },

                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.Transparent,
                                labelColor = muted,
                                selectedContainerColor = gold,
                                selectedLabelColor = Color(0xFF171426)
                            )
                        )
                    }
                }
            }

            // Display an error message when necessary.
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Text(
                        text = errorMessage,
                        color = Color(0xFFFFB4AB),
                        fontSize = 14.sp
                    )
                }
            }

            // Loading state.
            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = gold,
                            modifier = Modifier
                                .padding(24.dp)
                                .size(32.dp)
                        )
                    }
                }

            } else if (visibleShots.isEmpty()) {

                // Empty list state.
                item {
                    Column(
                        modifier = Modifier.padding(
                            vertical = 24.dp
                        )
                    ) {
                        Text(
                            text = when {
                                !errorMessage.isNullOrBlank() ->
                                    "No shots to display"

                                projectShots.isEmpty() ->
                                    "Your first shot starts here"

                                selectedFilter == "Filmed" ->
                                    "No filmed shots yet"

                                else ->
                                    "No pending shots"
                            },
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = when {
                                !errorMessage.isNullOrBlank() ->
                                    "Resolve the error above to check your shots."

                                projectShots.isEmpty() ->
                                    "Tap Add Shot to start planning this project."

                                selectedFilter == "Filmed" ->
                                    "Mark a shot as filmed when it is complete."

                                else ->
                                    "All your current shots have been filmed."
                            },
                            color = muted,
                            fontSize = 14.sp
                        )
                    }
                }

            } else {

                // Display shots retrieved through the ViewModel.
                items(
                    items = visibleShots,
                    key = { it.id }
                ) { shot ->

                    ShotListCard(
                        shot = shot,

                        enabled = !isUpdating,

                        // Open the Shot Details screen.
                        onClick = {
                            onShotClick(shot.id)
                        },

                        // Open the Edit Shot screen.
                        onEdit = {
                            onEditShot(shot.id)
                        },

                        // Request a filming-status update.
                        onToggleFilmed = {
                            onFilmedChange(
                                shot.id,
                                !shot.isFilmed
                            )
                        }
                    )
                }
            }
        }
    }
}

// Individual clickable shot card.
@Composable
private fun ShotListCard(
    shot: FilmShot,
    enabled: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onToggleFilmed: () -> Unit
) {
    val gold = Color(0xFFFFD99A)
    val muted = Color(0xFFB9B1C8)

    Card(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF302B45),
            disabledContainerColor = Color(0xFF302B45)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Scene and shot numbers.
            Text(
                text = "SCENE ${shot.sceneNumber}  ·  SHOT ${shot.shotOrder}",
                color = gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Shot description.
            Text(
                text = shot.description,
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold
            )

            // Shot type.
            Text(
                text = shot.shotType,
                color = muted,
                fontSize = 13.sp
            )

            // Additional production notes.
            if (shot.notes.isNotBlank()) {
                Text(
                    text = shot.notes,
                    color = muted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }

            // Filming status.
            Text(
                text = if (shot.isFilmed) {
                    "FILMED"
                } else {
                    "PENDING"
                },
                color = if (shot.isFilmed) {
                    Color(0xFFA8DEBB)
                } else {
                    gold
                },
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Open complete shot details.
            TextButton(
                onClick = onClick,
                enabled = enabled,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = gold
                )
            ) {
                Text(
                    text = "View details →",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Change the filming status.
            OutlinedButton(
                onClick = onToggleFilmed,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = gold
                )
            ) {
                Text(
                    text = if (shot.isFilmed) {
                        "Mark as pending"
                    } else {
                        "Mark as filmed"
                    }
                )
            }

            // Edit the selected shot.
            TextButton(
                onClick = onEdit,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = muted
                )
            ) {
                Text("Edit shot")
            }
        }
    }
}

// Preview with sample shots.
// Sample data is only used inside Android Studio Preview.
@Preview(
    name = "Shot List",
    showBackground = true,
    widthDp = 390,
    heightDp = 1000
)
@Composable
private fun ShotListScreenPreview() {

    var previewShots by remember {
        mutableStateOf(
            listOf(
                FilmShot(
                    id = "preview-shot-1",
                    projectId = "preview-project",
                    sceneNumber = 1,
                    shotOrder = 1,
                    description = "A character waits on an empty platform.",
                    shotType = "Extreme close-up",
                    notes = "Focus on the character's expression.",
                    isFilmed = false
                ),
                FilmShot(
                    id = "preview-shot-2",
                    projectId = "preview-project",
                    sceneNumber = 1,
                    shotOrder = 2,
                    description = "A train arrives in the distance.",
                    shotType = "Wide shot",
                    notes = "Keep the platform in the foreground.",
                    isFilmed = true
                )
            )
        )
    }

    ShortListTheme {
        ShotListScreen(
            projectId = "preview-project",

            projectTitle = "Standing Shot",

            shots = previewShots,

            onBack = {},

            onAddShot = {},

            onShotClick = {},

            onEditShot = {},

            onFilmedChange = { shotId, filmed ->

                previewShots = previewShots.map { shot ->

                    if (shot.id == shotId) {
                        shot.copy(
                            isFilmed = filmed
                        )
                    } else {
                        shot
                    }
                }
            }
        )
    }
}

// Preview when a project contains no shots.
@Preview(
    name = "Empty Shot List",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun ShotListScreenEmptyPreview() {

    ShortListTheme {
        ShotListScreen(
            projectId = "preview-project",
            projectTitle = "My New Film",
            shots = emptyList(),
            onBack = {},
            onAddShot = {},
            onShotClick = {},
            onEditShot = {},
            onFilmedChange = { _, _ -> }
        )
    }
}

// Preview while shots are loading.
@Preview(
    name = "Loading Shots",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun ShotListScreenLoadingPreview() {

    ShortListTheme {
        ShotListScreen(
            projectId = "preview-project",
            projectTitle = "Standing Shot",
            shots = emptyList(),
            onBack = {},
            onAddShot = {},
            onShotClick = {},
            onEditShot = {},
            onFilmedChange = { _, _ -> },
            isLoading = true
        )
    }
}