package com.example.ft.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Colores del splash de éxito
private val SuccessGreen = Color(0xFF00C853)
private val SuccessGreenDark = Color(0xFF009624)
private val SuccessGreenLight = Color(0xFFB9F6CA)
private val SuccessBackground = Color(0xFF0A0A0A)

@Composable
fun SuccessSplash(
    visible: Boolean,
    message: String = "Operación exitosa",
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(300))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SuccessBackground.copy(alpha = 0.85f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AnimatedCheckmark(visible = visible)

                    Spacer(modifier = Modifier.height(28.dp))

                    Text(
                        text = message,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "✓ Completado",
                        color = SuccessGreenLight,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }

    // Auto-dismiss después de 1.5 segundos
    LaunchedEffect(visible) {
        if (visible) {
            delay(1500)
            onDismiss()
        }
    }
}

@Composable
private fun AnimatedCheckmark(visible: Boolean) {
    // Animación del círculo de fondo
    val circleScale = remember { Animatable(0f) }

    // Animación del progreso del check
    val checkProgress = remember { Animatable(0f) }

    // Animación del anillo exterior
    val ringProgress = remember { Animatable(0f) }

    // Animación del pulso
    val pulseScale = remember { Animatable(1f) }

    LaunchedEffect(visible) {
        if (visible) {
            // Reset
            circleScale.snapTo(0f)
            checkProgress.snapTo(0f)
            ringProgress.snapTo(0f)
            pulseScale.snapTo(1f)

            // Animar anillo exterior
            ringProgress.animateTo(
                1f,
                animationSpec = tween(400, easing = FastOutSlowInEasing)
            )

            // Animar círculo de fondo
            circleScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )

            // Animar el checkmark
            checkProgress.animateTo(
                1f,
                animationSpec = tween(350, easing = FastOutSlowInEasing)
            )

            // Pulso
            delay(100)
            pulseScale.animateTo(
                1.15f,
                animationSpec = tween(150, easing = LinearEasing)
            )
            pulseScale.animateTo(
                1f,
                animationSpec = tween(150, easing = LinearEasing)
            )
        }
    }

    Box(
        modifier = Modifier
            .size(120.dp)
            .scale(pulseScale.value),
        contentAlignment = Alignment.Center
    ) {
        // Anillo exterior
        Canvas(modifier = Modifier.size(120.dp)) {
            val strokeWidth = 4.dp.toPx()
            drawArc(
                color = SuccessGreenLight.copy(alpha = 0.4f),
                startAngle = -90f,
                sweepAngle = 360f * ringProgress.value,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        // Círculo de fondo verde
        Box(
            modifier = Modifier
                .size((96 * circleScale.value).dp)
                .clip(CircleShape)
                .background(SuccessGreen),
            contentAlignment = Alignment.Center
        ) {
            // Checkmark
            Canvas(modifier = Modifier.size(48.dp)) {
                val progress = checkProgress.value
                val strokeWidth = 4.dp.toPx()
                val white = Color.White

                // Primera línea del check (la corta descendiente)
                val startPoint = Offset(size.width * 0.18f, size.height * 0.52f)
                val midPoint = Offset(size.width * 0.40f, size.height * 0.72f)
                val endPoint = Offset(size.width * 0.82f, size.height * 0.30f)

                if (progress <= 0.5f) {
                    // Dibujar primera línea (0 a 0.5)
                    val lineProgress = (progress / 0.5f).coerceIn(0f, 1f)
                    val currentEnd = Offset(
                        startPoint.x + (midPoint.x - startPoint.x) * lineProgress,
                        startPoint.y + (midPoint.y - startPoint.y) * lineProgress
                    )
                    drawLine(
                        color = white,
                        start = startPoint,
                        end = currentEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                } else {
                    // Dibujar primera línea completa
                    drawLine(
                        color = white,
                        start = startPoint,
                        end = midPoint,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )

                    // Dibujar segunda línea (0.5 a 1.0)
                    val lineProgress = ((progress - 0.5f) / 0.5f).coerceIn(0f, 1f)
                    val currentEnd = Offset(
                        midPoint.x + (endPoint.x - midPoint.x) * lineProgress,
                        midPoint.y + (endPoint.y - midPoint.y) * lineProgress
                    )
                    drawLine(
                        color = white,
                        start = midPoint,
                        end = currentEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
