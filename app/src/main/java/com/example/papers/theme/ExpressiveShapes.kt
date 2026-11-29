package com.example.papers.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Official Material 3 Expressive 10-step shape scale:
 * 0 (None) / 4 (XS) / 8 (S) / 12 (M) / 16 (L) / 20 (LargeIncreased) /
 * 28 (XL) / 32 (ExtraLargeIncreased) / 48 (XXL) / Full (CircleShape)
 */
val ExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object ExpressiveShapeTokens {
    val LargeIncreased = RoundedCornerShape(20.dp)
    val ExtraLargeIncreased = RoundedCornerShape(32.dp)
    val ExtraExtraLarge = RoundedCornerShape(48.dp)
    val Full = CircleShape
}

// Semantic shape aliases
val ExpressivePillShape = CircleShape
val ExpressiveCardShape = RoundedCornerShape(28.dp)
val ExpressiveTileShape = RoundedCornerShape(20.dp)

/**
 * 4-Sided Scalloped Cookie Shape (for small brand/media icon containers only;
 * never use on text-heavy containers).
 */
class ExpressiveCookieShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path().apply {
            val w = size.width
            val h = size.height
            val radius = min(w, h) * 0.35f
            addRoundRect(
                RoundRect(
                    rect = Rect(0f, 0f, w, h),
                    cornerRadius = CornerRadius(radius)
                )
            )
        }
        return Outline.Generic(path)
    }
}

/**
 * 4-Leaf Clover Organic Shape (for decorative ambient brand moments only).
 */
class ExpressiveCloverShape : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = min(w, h) * 0.44f

        val path = Path().apply {
            addOval(Rect(cx - r, 0f, cx + r, 2 * r))
            addOval(Rect(cx - r, h - 2 * r, cx + r, h))
            addOval(Rect(0f, cy - r, 2 * r, cy + r))
            addOval(Rect(w - 2 * r, cy - r, w, cy + r))
        }
        return Outline.Generic(path)
    }
}

/**
 * Expressive Softburst / Sunny Shape (Multi-point scalloped starburst).
 */
class ExpressiveSoftburstShape(private val points: Int = 8) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val path = Path()
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val outerRadius = min(w, h) / 2f
        val innerRadius = outerRadius * 0.82f

        val step = Math.PI / points
        var angle = -Math.PI / 2

        path.moveTo(
            (cx + outerRadius * cos(angle)).toFloat(),
            (cy + outerRadius * sin(angle)).toFloat()
        )

        for (i in 0 until points) {
            angle += step
            path.lineTo(
                (cx + innerRadius * cos(angle)).toFloat(),
                (cy + innerRadius * sin(angle)).toFloat()
            )
            angle += step
            path.lineTo(
                (cx + outerRadius * cos(angle)).toFloat(),
                (cy + outerRadius * sin(angle)).toFloat()
            )
        }
        path.close()
        return Outline.Generic(path)
    }
}
