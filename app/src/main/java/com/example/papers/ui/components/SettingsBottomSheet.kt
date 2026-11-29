package com.example.papers.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.papers.model.ConversionSettings
import com.example.papers.model.ExportQuality
import com.example.papers.model.ImageFormat
import com.example.papers.theme.EmphasizedTypography
import com.example.papers.theme.ExpressiveMotion
import com.example.papers.theme.LocalHapticsEnabled

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    settings: ConversionSettings,
    onSettingsChanged: (ConversionSettings) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val haptics = LocalHapticFeedback.current
    val hapticsEnabled = LocalHapticsEnabled.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Conversion Settings",
                style = EmphasizedTypography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Configure output format, resolution, scale, and color filter",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Image Format Selection (PNG, JPEG, WEBP)
            Text(
                text = "Image Format",
                style = EmphasizedTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ImageFormat.entries.forEachIndexed { index, format ->
                    SegmentedButton(
                        selected = settings.format == format,
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSettingsChanged(settings.copy(format = format))
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ImageFormat.entries.size
                        ),
                        label = {
                            Text(
                                text = format.name,
                                style = if (settings.format == format) {
                                    EmphasizedTypography.labelLarge
                                } else {
                                    MaterialTheme.typography.labelLarge
                                }
                            )
                        }
                    )
                }
            }

            // Lossy Compression Quality Slider (visible for JPEG & WEBP)
            AnimatedVisibility(
                visible = settings.format != ImageFormat.PNG,
                enter = fadeIn(ExpressiveMotion.defaultEffectsSpec()) + expandVertically(),
                exit = fadeOut(ExpressiveMotion.defaultEffectsSpec()) + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${settings.format.name} Compression Quality",
                            style = EmphasizedTypography.titleMedium
                        )
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "${settings.jpegQuality}%",
                                style = EmphasizedTypography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Slider(
                        value = settings.jpegQuality.toFloat(),
                        onValueChange = {
                            onSettingsChanged(settings.copy(jpegQuality = it.toInt()))
                        },
                        valueRange = 50f..100f,
                        steps = 9
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Render Quality Selection
            Text(
                text = "Render Resolution",
                style = EmphasizedTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ExportQuality.entries.forEachIndexed { index, quality ->
                    SegmentedButton(
                        selected = settings.quality == quality,
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSettingsChanged(settings.copy(quality = quality))
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ExportQuality.entries.size
                        ),
                        label = {
                            Text(
                                text = quality.name.lowercase().replaceFirstChar { it.uppercase() },
                                style = if (settings.quality == quality) {
                                    EmphasizedTypography.labelMedium
                                } else {
                                    MaterialTheme.typography.labelMedium
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = settings.quality.label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Dimension Scale
            Text(
                text = "Output Scale",
                style = EmphasizedTypography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))

            val scaleOptions = listOf(100 to "100%", 75 to "75%", 50 to "50%")
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                scaleOptions.forEachIndexed { index, (scale, label) ->
                    SegmentedButton(
                        selected = settings.scalePercent == scale,
                        onClick = {
                            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSettingsChanged(settings.copy(scalePercent = scale))
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = scaleOptions.size
                        ),
                        label = { Text(label) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Grayscale Filter Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Grayscale Export",
                        style = EmphasizedTypography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Convert pages to crisp black & white",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.grayscale,
                    onCheckedChange = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onSettingsChanged(settings.copy(grayscale = it))
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onDismiss,
                shape = CircleShape,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = "Done",
                    style = EmphasizedTypography.labelLarge
                )
            }
        }
    }
}
