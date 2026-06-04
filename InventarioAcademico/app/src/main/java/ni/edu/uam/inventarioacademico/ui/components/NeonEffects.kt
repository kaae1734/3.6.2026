package ni.edu.uam.inventarioacademico.ui.components

import androidx.compose.animation.core.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha

fun Modifier.neonFlicker(): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "neonFlicker")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3000
                1f at 0
                0.9f at 1000
                0.4f at 1050
                0.9f at 1100
                1f at 1150
                1f at 2000
                0.3f at 2050
                0.8f at 2100
                0.4f at 2150
                1f at 2200
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha"
    )
    this.alpha(alpha)
}
