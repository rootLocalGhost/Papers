package com.example.papers.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Modern Stacked Papers + Rendered Image Frame Logo for Papers App.
 * Renders the exact SVG vector geometry with gradient background, rotated background document sheets,
 * rendered mountain/sun frame, and document paragraph lines.
 */
@Composable
fun DynamicAppIcon(
    modifier: Modifier = Modifier,
    animate: Boolean = false,
    showContainer: Boolean = true,
    backSheetRotationOverride: Float? = null,
    middleSheetRotationOverride: Float? = null,
    imageFrameAlphaOverride: Float? = null,
    imageFrameScaleOverride: Float? = null
) {
    val infiniteTransition = rememberInfiniteTransition(label = "logo_ambient")
    val ambientProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ambient_progress"
    )

    // Calculate rotation & scale values based on overrides or ambient animation
    val backSheetRot = backSheetRotationOverride ?: if (animate) (-7f * ambientProgress) else -7f
    val middleSheetRot = middleSheetRotationOverride ?: if (animate) (4f * ambientProgress) else 4f
    val imgAlpha = imageFrameAlphaOverride ?: 1f
    val imgScale = imageFrameScaleOverride ?: 1f

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val scaleX = size.width / 512f
            val scaleY = size.height / 512f

            withTransform({
                scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
            }) {
                // 1. Outer Container Box (Teal-to-Emerald Gradient)
                if (showContainer) {
                    val bgBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0D9488), Color(0xFF059669)),
                        start = Offset(0f, 0f),
                        end = Offset(512f, 512f)
                    )
                    drawRoundRect(
                        brush = bgBrush,
                        topLeft = Offset(24f, 24f),
                        size = Size(464f, 464f),
                        cornerRadius = CornerRadius(112f, 112f)
                    )

                    // Inner Highlight Border Line (opacity 0.18)
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.18f),
                        topLeft = Offset(28f, 28f),
                        size = Size(456f, 456f),
                        cornerRadius = CornerRadius(108f, 108f),
                        style = Stroke(width = 4f)
                    )
                }

                // 2. Sheet 1 (Back document sheet, rotated -7 deg, opacity 0.35)
                withTransform({
                    rotate(degrees = backSheetRot, pivot = Offset(256f, 270f))
                }) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.35f),
                        topLeft = Offset(148f, 128f),
                        size = Size(184f, 236f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                }

                // 3. Sheet 2 (Middle document sheet, rotated 4 deg, opacity 0.60)
                withTransform({
                    rotate(degrees = middleSheetRot, pivot = Offset(256f, 270f))
                }) {
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.60f),
                        topLeft = Offset(164f, 132f),
                        size = Size(184f, 236f),
                        cornerRadius = CornerRadius(24f, 24f)
                    )
                }

                // 4. Sheet 3 (Front main document sheet, straight 0 deg)
                val sheetFrontBrush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFECFDF5)),
                    startY = 144f,
                    endY = 384f
                )
                drawRoundRect(
                    brush = sheetFrontBrush,
                    topLeft = Offset(160f, 144f),
                    size = Size(192f, 240f),
                    cornerRadius = CornerRadius(26f, 26f)
                )

                // 5. Rendered Mountain / Sun Image Frame (Smooth fade & scale animation)
                withTransform({
                    scale(scaleX = imgScale, scaleY = imgScale, pivot = Offset(256f, 226f))
                }) {
                    // Image Accent Background
                    val imgAccentBrush = Brush.linearGradient(
                        colors = listOf(Color(0xFF0EA5E9), Color(0xFF10B981)),
                        start = Offset(180f, 164f),
                        end = Offset(332f, 288f)
                    )
                    drawRoundRect(
                        brush = imgAccentBrush,
                        topLeft = Offset(180f, 164f),
                        size = Size(152f, 124f),
                        cornerRadius = CornerRadius(16f, 16f),
                        alpha = imgAlpha
                    )

                    // Sun Circle (#FEF08A)
                    drawCircle(
                        color = Color(0xFFFEF08A),
                        radius = 14f,
                        center = Offset(298f, 196f),
                        alpha = imgAlpha
                    )

                    // Left Mountain Peak (Opacity 0.55)
                    val leftPeakPath = Path().apply {
                        moveTo(180f, 272f)
                        lineTo(236f, 212f)
                        lineTo(284f, 264f)
                        lineTo(284f, 288f)
                        lineTo(196f, 288f)
                        cubicTo(187f, 288f, 180f, 281f, 180f, 272f)
                        close()
                    }
                    drawPath(
                        path = leftPeakPath,
                        color = Color.White.copy(alpha = 0.55f * imgAlpha)
                    )

                    // Right Mountain Peak (Opacity 0.95)
                    val rightPeakPath = Path().apply {
                        moveTo(224f, 288f)
                        lineTo(274f, 226f)
                        lineTo(332f, 276f)
                        cubicTo(332f, 283f, 325f, 288f, 316f, 288f)
                        close()
                    }
                    drawPath(
                        path = rightPeakPath,
                        color = Color.White.copy(alpha = 0.95f * imgAlpha)
                    )
                }

                // 6. Text / Paragraph Lines (Teal #0D9488 with opacities)
                drawRoundRect(
                    color = Color(0xFF0D9488).copy(alpha = 0.85f),
                    topLeft = Offset(180f, 308f),
                    size = Size(104f, 14f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = Color(0xFF0D9488).copy(alpha = 0.35f),
                    topLeft = Offset(180f, 334f),
                    size = Size(152f, 14f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
                drawRoundRect(
                    color = Color(0xFF0D9488).copy(alpha = 0.35f),
                    topLeft = Offset(180f, 356f),
                    size = Size(120f, 14f),
                    cornerRadius = CornerRadius(7f, 7f)
                )
            }
        }
    }
}
