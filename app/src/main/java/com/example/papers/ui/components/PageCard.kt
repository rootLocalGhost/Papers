package com.example.papers.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.papers.theme.EmphasizedTypography
import com.example.papers.theme.ExpressiveMotion
import com.example.papers.theme.ExpressiveShapeTokens
import com.example.papers.theme.LocalReducedMotion

/**
 * Material 3 Expressive Page Card.
 * - Uses M3 MotionScheme spatial & effects springs.
 * - Enforces 48dp minimum touch targets for Checkbox and action IconButtons.
 * - Uses optical nested roundness: 20dp outer (largeIncreased) - 8dp padding = 12dp inner (medium).
 */
@Composable
fun PageCard(
    pageIndex: Int,
    bitmap: Bitmap?,
    pageWidth: Int = 595,
    pageHeight: Int = 842,
    isFailed: Boolean = false,
    isSelected: Boolean,
    rotationAngle: Int,
    onToggleSelect: () -> Unit,
    onRotatePage: () -> Unit,
    onOpenPreview: () -> Unit,
    onShareSingle: () -> Unit,
    onSaveSingle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val reducedMotion = LocalReducedMotion.current
    var showOverflowMenu by remember { mutableStateOf(false) }

    val selectScale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.985f,
        animationSpec = ExpressiveMotion.fastSpatialSpec(reducedMotion),
        label = "pageCardScale"
    )
    val animatedRotation by animateFloatAsState(
        targetValue = rotationAngle.toFloat(),
        animationSpec = ExpressiveMotion.fastSpatialSpec(reducedMotion),
        label = "pageRotation"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerLow
        },
        animationSpec = ExpressiveMotion.fastEffectsSpec(),
        label = "pageCardContainer"
    )

    Card(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onOpenPreview()
        },
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = selectScale
                scaleY = selectScale
            }
            .semantics {
                contentDescription = "Page ${pageIndex + 1}, ${if (isSelected) "selected" else "not selected"}. Double tap to preview."
            },
        shape = ExpressiveShapeTokens.LargeIncreased,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (isSelected) {
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        }
    ) {
        Column {
            // Header Bar with accessible 48dp targets
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleSelect()
                    },
                    modifier = Modifier.semantics {
                        contentDescription = "Select page ${pageIndex + 1}"
                    }
                )

                Text(
                    text = "Page ${pageIndex + 1}",
                    style = if (isSelected) {
                        EmphasizedTypography.titleSmall
                    } else {
                        MaterialTheme.typography.titleSmall
                    },
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (rotationAngle != 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = MaterialTheme.shapes.extraSmall,
                        color = MaterialTheme.colorScheme.tertiaryContainer
                    ) {
                        Text(
                            text = "${rotationAngle}°",
                            style = EmphasizedTypography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                IconButton(
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onRotatePage()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.RotateRight,
                        contentDescription = "Rotate page ${pageIndex + 1}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Box {
                    IconButton(onClick = { showOverflowMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More actions for page ${pageIndex + 1}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Export page") },
                            leadingIcon = { Icon(Icons.Default.Download, contentDescription = null) },
                            onClick = {
                                showOverflowMenu = false
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSaveSingle()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Share page") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null) },
                            onClick = {
                                showOverflowMenu = false
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onShareSingle()
                            }
                        )
                    }
                }
            }

            val rawAspectRatio = when {
                bitmap != null && !bitmap.isRecycled && bitmap.width > 0 && bitmap.height > 0 ->
                    bitmap.width.toFloat() / bitmap.height.toFloat()
                pageWidth > 0 && pageHeight > 0 ->
                    pageWidth.toFloat() / pageHeight.toFloat()
                else -> 0.707f
            }.coerceIn(0.35f, 2.8f)

            val cardAspectRatio = if (rotationAngle % 180 != 0) {
                (1f / rawAspectRatio).coerceIn(0.35f, 2.8f)
            } else {
                rawAspectRatio
            }

            // Document Page Preview (optical roundness: 20dp outer - 8dp padding = 12dp medium)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(cardAspectRatio)
                    .padding(start = 8.dp, end = 8.dp, bottom = 8.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(Color.White) // Paper sheet background
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                        shape = MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                when {
                    bitmap != null && !bitmap.isRecycled -> {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Rendered page ${pageIndex + 1}",
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationZ = animatedRotation },
                            contentScale = ContentScale.Fit
                        )
                    }
                    isFailed -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.BrokenImage,
                                contentDescription = "Failed to render page ${pageIndex + 1}",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Preview unavailable",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    else -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
