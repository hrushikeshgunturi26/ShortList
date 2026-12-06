package com.example.shortlist.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shortlist.ui.theme.ShortListTheme

@Composable
fun ShotDetailsScreen(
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

    BackHandler(onBack = onBackClick)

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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            TextButton(
                onClick = onBackClick,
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

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "SHOT DETAILS",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )

                Text(
                    text = "Scene $sceneNumber · Shot $shotOrder",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )

                Text(
                    text = projectTitle.ifBlank { "Untitled project" },
                    style = MaterialTheme.typography.titleMedium,
                    color = secondaryText
                )

                Text(
                    text = "Everything you need before the next take.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryText
                )
            }

            Surface(
                shape = RoundedCornerShape(50.dp),
                color = statusColor.copy(alpha = 0.14f)
            ) {
                Text(
                    text = if (isFilmed) "Filmed" else "Not filmed yet",
                    modifier = Modifier.padding(
                        horizontal = 18.dp,
                        vertical = 10.dp
                    ),
                    color = statusColor,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.labelLarge
                )
            }

            ShotDetailsInfoCard(
                label = "Shot type",
                value = shotType.ifBlank { "Not specified" }
            )

            ShotDetailsInfoCard(
                label = "Description",
                value = description.ifBlank {
                    "No description added."
                }
            )

            ShotDetailsInfoCard(
                label = "Production notes",
                value = notes.ifBlank {
                    "No notes added."
                }
            )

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
        }
    }
}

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

@Preview(
    name = "Shot details",
    showBackground = true,
    widthDp = 390,
    heightDp = 900
)
@Composable
private fun ShotDetailsScreenPreview() {
    ShortListTheme {
        ShotDetailsScreen(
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