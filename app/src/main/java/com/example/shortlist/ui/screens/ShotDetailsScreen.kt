package com.example.shortlist.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.shortlist.ui.theme.ShortListTheme

@Composable
fun ShotDetailsScreen(
    userId: String,
    projectId: String,
    shotId: String,
    projectTitle: String,
    sceneNumber: Int,
    shotOrder: Int,
    shotType: String,
    description: String,
    notes: String,
    isFilmed: Boolean,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onFilmedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isUpdating: Boolean = false,
    errorMessage: String? = null
) {
    val primaryText = Color(0xFFF4F6FF)
    val secondaryText = Color(0xFFB7C1D8)
    val accent = Color(0xFFA99AFF)

    val statusColor = if (isFilmed) {
        Color(0xFF86E0B4)
    } else {
        Color(0xFFFFD38A)
    }

    val isPreview = LocalInspectionMode.current

    if (!isPreview) {
        BackHandler {
            if (!isUpdating) {
                onBackClick()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF202B4B),
                        Color(0xFF151C32),
                        Color(0xFF0C1222)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 24.dp,
                    vertical = 16.dp
                ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // Back navigation
            TextButton(
                onClick = onBackClick,
                enabled = !isUpdating,
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
            ) {
                Text(
                    text = "‹  Back to shots",
                    color = primaryText
                )
            }

            // Shot heading
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "SHOT DETAILS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    letterSpacing = 2.sp
                )

                Text(
                    text = "Scene $sceneNumber · Shot $shotOrder",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )

                Text(
                    text = projectTitle.ifBlank {
                        "Untitled project"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    color = secondaryText
                )

                Text(
                    text = "Everything you need before the next take.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryText
                )
            }

            // Filming status
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = statusColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = if (isFilmed) {
                        "Filmed"
                    } else {
                        "Not filmed yet"
                    },
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 10.dp
                    ),
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            // Native mobile feature - Gallery image selection
            if (isPreview) {
                ReferenceImageCard(
                    imageUri = null,
                    imageError = null,
                    enabled = true,
                    onChooseImage = {},
                    onRemoveImage = {},
                    onImageLoadError = {}
                )
            } else {
                key(userId, projectId, shotId) {
                    ShotReferenceImage(
                        userId = userId,
                        projectId = projectId,
                        shotId = shotId,
                        enabled = !isUpdating
                    )
                }
            }

            // Shot type
            ShotDetailsInfoCard(
                label = "Shot type",
                value = shotType.ifBlank {
                    "Not specified"
                }
            )

            // Shot description
            ShotDetailsInfoCard(
                label = "Description",
                value = description.ifBlank {
                    "No description added."
                }
            )

            // Production notes
            ShotDetailsInfoCard(
                label = "Production notes",
                value = notes.ifBlank {
                    "No notes added."
                }
            )

            // Firestore error message
            if (!errorMessage.isNullOrBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF482638)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Could not update this shot",
                            color = Color(0xFFFFD9E2),
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = errorMessage,
                            color = Color(0xFFFFD9E2),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // Shot management buttons
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        onFilmedChange(!isFilmed)
                    },
                    enabled = !isUpdating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF17132A),
                        disabledContainerColor = Color(0xFF48465F),
                        disabledContentColor = primaryText
                    )
                ) {
                    if (isUpdating) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(20.dp),
                            color = primaryText,
                            strokeWidth = 2.dp
                        )
                    }

                    Text(
                        text = when {
                            isUpdating -> "Saving status…"
                            isFilmed -> "Mark as not filmed"
                            else -> "Mark as filmed"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onEditClick,
                    enabled = !isUpdating,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = primaryText,
                        disabledContentColor = secondaryText
                    )
                ) {
                    Text(
                        text = "Edit shot",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }
    }
}

// Handles image selection and local storage.
@Composable
private fun ShotReferenceImage(
    userId: String,
    projectId: String,
    shotId: String,
    enabled: Boolean
) {
    val context = LocalContext.current

    // Store image references locally on the device.
    val preferences = remember(context) {
        context.getSharedPreferences(
            "shortlist_reference_images",
            Context.MODE_PRIVATE
        )
    }

    // Create a separate reference for each user's project and shot.
    val imageKey = remember(userId, projectId, shotId) {
        "image/${Uri.encode(userId)}/${Uri.encode(projectId)}/${Uri.encode(shotId)}"
    }

    // Retrieve the previously selected image.
    var imageUri by remember(imageKey) {
        mutableStateOf(
            preferences.getString(imageKey, null)?.let {
                Uri.parse(it)
            }
        )
    }

    var imageError by remember(imageKey) {
        mutableStateOf<String?>(null)
    }

    var showRemoveDialog by rememberSaveable(imageKey) {
        mutableStateOf(false)
    }

    var pendingImageKey by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    // Release access when no other shot uses this image.
    fun releaseUnusedImage(uri: Uri?) {
        if (uri == null) return

        val stillUsed = preferences.all.values.any {
            it == uri.toString()
        }

        if (!stillUsed) {
            try {
                context.contentResolver
                    .releasePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
            } catch (_: SecurityException) {
                // Access may already have been removed.
            }
        }
    }

    // Open the Android system photo picker.
    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { selectedUri ->

        val requestedKey = pendingImageKey
        pendingImageKey = null

        if (
            selectedUri != null &&
            requestedKey == imageKey
        ) {
            try {
                // Retain permission to read the selected image
                // after the application is restarted.
                context.contentResolver
                    .takePersistableUriPermission(
                        selectedUri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                val previousUri = imageUri

                preferences.edit()
                    .putString(
                        imageKey,
                        selectedUri.toString()
                    )
                    .apply()

                imageUri = selectedUri
                imageError = null

                if (previousUri != selectedUri) {
                    releaseUnusedImage(previousUri)
                }

            } catch (_: SecurityException) {
                imageError =
                    "Unable to keep access to this image. Please choose another image."

            } catch (_: Exception) {
                imageError =
                    "Unable to select this image. Please try again."
            }
        }
    }

    ReferenceImageCard(
        imageUri = imageUri,

        imageError = imageError,

        enabled = enabled,

        onChooseImage = {
            try {
                pendingImageKey = imageKey

                imagePicker.launch(
                    PickVisualMediaRequest(
                        ActivityResultContracts
                            .PickVisualMedia
                            .ImageOnly
                    )
                )
            } catch (_: Exception) {
                pendingImageKey = null

                imageError =
                    "Unable to open the photo picker."
            }
        },

        onRemoveImage = {
            showRemoveDialog = true
        },

        onImageLoadError = {
            imageError =
                "This image is unavailable. Please choose another image."
        }
    )

    // Confirm before removing the image reference.
    if (showRemoveDialog) {
        AlertDialog(
            onDismissRequest = {
                showRemoveDialog = false
            },

            title = {
                Text("Remove reference image?")
            },

            text = {
                Text(
                    "The image will be removed from this shot. " +
                            "The original photo will remain in your gallery."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {

                        val previousUri = imageUri

                        preferences.edit()
                            .remove(imageKey)
                            .apply()

                        imageUri = null
                        imageError = null
                        showRemoveDialog = false

                        releaseUnusedImage(previousUri)
                    }
                ) {
                    Text(
                        text = "Remove",
                        color = Color(0xFFB3261E)
                    )
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showRemoveDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// Displays the reference image and gallery controls.
@Composable
private fun ReferenceImageCard(
    imageUri: Uri?,
    imageError: String?,
    enabled: Boolean,
    onChooseImage: () -> Unit,
    onRemoveImage: () -> Unit,
    onImageLoadError: () -> Unit
) {
    val accent = Color(0xFFA99AFF)
    val primaryText = Color(0xFFF4F6FF)
    val secondaryText = Color(0xFFB7C1D8)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF25304A)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Reference image",
                color = accent,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )

            if (imageUri != null) {

                // Coil displays the selected gallery image.
                AsyncImage(
                    model = imageUri,

                    contentDescription =
                        "Reference image for this shot",

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF151C32)),

                    contentScale = ContentScale.Fit,

                    onError = {
                        onImageLoadError()
                    }
                )

            } else {

                // Empty image placeholder.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF19243B)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "+",
                            color = accent,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Light
                        )

                        Text(
                            text = "No reference image",
                            color = primaryText,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp
                        )

                        Text(
                            text = "Add a visual reference for your shot.",
                            color = secondaryText,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Image loading or selection errors.
            if (!imageError.isNullOrBlank()) {
                Text(
                    text = imageError,
                    color = Color(0xFFFFB4AB),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Select or replace an image.
            Button(
                onClick = onChooseImage,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7C3AED),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (imageUri == null) {
                        "Choose image from gallery"
                    } else {
                        "Replace reference image"
                    },
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Remove the selected image.
            if (imageUri != null) {
                TextButton(
                    onClick = onRemoveImage,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Remove image",
                        color = Color(0xFFFFB4AB),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                text = "Reference images are linked on this device only.",
                color = secondaryText,
                fontSize = 12.sp
            )
        }
    }
}

// Reusable card for displaying shot information.
@Composable
private fun ShotDetailsInfoCard(
    label: String,
    value: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF25304A)
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = label,
                color = Color(0xFFA99AFF),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = value,
                color = Color(0xFFF4F6FF),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}

// Android Studio Compose Preview
@Preview(
    name = "Shot Details",
    showBackground = true,
    widthDp = 390,
    heightDp = 1400
)
@Composable
private fun ShotDetailsScreenPreview() {
    ShortListTheme {
        ShotDetailsScreen(
            userId = "preview-user",
            projectId = "preview-project",
            shotId = "preview-shot",
            projectTitle = "Standing Shot",
            sceneNumber = 1,
            shotOrder = 1,
            shotType = "Extreme close-up",
            description = "A character waits on an empty platform.",
            notes = "Focus on the character's expression. Use soft lighting.",
            isFilmed = false,
            onBackClick = {},
            onEditClick = {},
            onFilmedChange = {}
        )
    }
}

// Preview for a completed shot.
@Preview(
    name = "Filmed Shot Details",
    showBackground = true,
    widthDp = 390,
    heightDp = 1400
)
@Composable
private fun FilmedShotDetailsPreview() {
    ShortListTheme {
        ShotDetailsScreen(
            userId = "preview-user",
            projectId = "preview-project",
            shotId = "preview-shot-2",
            projectTitle = "Standing Shot",
            sceneNumber = 2,
            shotOrder = 1,
            shotType = "Wide shot",
            description = "A train arrives at the platform.",
            notes = "Use natural lighting.",
            isFilmed = true,
            onBackClick = {},
            onEditClick = {},
            onFilmedChange = {}
        )
    }
}