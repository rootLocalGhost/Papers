package com.example.papers.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.example.papers.theme.EmphasizedTypography
import com.example.papers.ui.components.DynamicAppIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    // Fan progress for background sheets: 0f (stacked behind main card) -> 1f (fanned outward to -7deg and +4deg)
    val fanProgress = remember { Animatable(0f) }

    // Fade and scale progress for rendered mountain/sun image frame: 0f -> 1f
    val imageFrameProgress = remember { Animatable(0f) }

    // Overall splash screen scale and alpha entry (start visible for seamless OS splash handoff)
    val overallScale = remember { Animatable(0.88f) }
    val overallAlpha = remember { Animatable(0.92f) }

    LaunchedEffect(Unit) {
        launch {
            overallAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 400)
            )
        }
        launch {
            overallScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
        launch {
            // Background document sheets fan outward from behind the main card
            fanProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.65f,
                    stiffness = 220f
                )
            )
        }
        launch {
            // Rendered mountain/sun frame smoothly fades and scales in
            imageFrameProgress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.75f,
                    stiffness = 250f
                )
            )
        }
        delay(1400)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .scale(overallScale.value)
                .alpha(overallAlpha.value)
        ) {
            DynamicAppIcon(
                modifier = Modifier.size(160.dp),
                animate = false,
                showContainer = true,
                backSheetRotationOverride = -7f * fanProgress.value,
                middleSheetRotationOverride = 4f * fanProgress.value,
                imageFrameAlphaOverride = imageFrameProgress.value,
                imageFrameScaleOverride = 0.5f + (0.5f * imageFrameProgress.value)
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Papers",
                style = EmphasizedTypography.displayMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Document to Image Converter",
                    style = EmphasizedTypography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
