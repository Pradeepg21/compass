package com.satya.compass

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.satya.compass.ui.theme.CompassTheme
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompassTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CompassScreen()
                }
            }
        }
    }
}

@Composable
fun CompassScreen() {
    var azimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }
    var accuracy by remember { mutableStateOf("High") }
    val context = LocalContext.current
    val isPreview = LocalInspectionMode.current
    
    // Smooth transition for the needle
    val animatedAzimuth = remember { Animatable(azimuth) }
    
    LaunchedEffect(azimuth) {
        // Calculate the shortest rotation path
        var delta = azimuth - animatedAzimuth.value
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        
        animatedAzimuth.animateTo(
            targetValue = animatedAzimuth.value + delta,
            animationSpec = tween(durationMillis = 100, easing = FastOutSlowInEasing)
        )
    }

    if (!isPreview) {
        DisposableEffect(Unit) {
            val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            
            if (rotationSensor == null) {
                sensorAvailable = false
            }

            val sensorEventListener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    if (event?.sensor?.type == Sensor.TYPE_ROTATION_VECTOR) {
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        val orientationValues = FloatArray(3)
                        SensorManager.getOrientation(rotationMatrix, orientationValues)
                        
                        // Convert azimuth to degrees
                        val azimuthInDegrees = Math.toDegrees(orientationValues[0].toDouble()).toFloat()
                        azimuth = azimuthInDegrees
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, newAccuracy: Int) {
                    accuracy = when (newAccuracy) {
                        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "High"
                        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "Medium"
                        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "Low"
                        SensorManager.SENSOR_STATUS_UNRELIABLE -> "Unreliable"
                        else -> "Unknown"
                    }
                }
            }

            if (sensorAvailable) {
                sensorManager?.registerListener(
                    sensorEventListener,
                    rotationSensor,
                    SensorManager.SENSOR_DELAY_UI
                )
            }

            onDispose {
                sensorManager?.unregisterListener(sensorEventListener)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(1f))

        if (sensorAvailable) {
            Box(contentAlignment = Alignment.Center) {
                CompassRose(azimuth = -animatedAzimuth.value)
                
                Column(
                    modifier = Modifier.padding(top = 340.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${((azimuth + 360) % 360).roundToInt()}°",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 64.sp
                        )
                    )
                    Text(
                        text = "Accuracy: $accuracy",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (accuracy == "Low" || accuracy == "Unreliable") 
                            MaterialTheme.colorScheme.error 
                        else 
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            Text(
                text = "Orientation sensor not available on this device.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.error,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.weight(1f))
        
        Text(
            text = "Privacy Policy | Built with 💙 by Satya",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
    }
}

@Composable
fun CompassRose(azimuth: Float) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    
    Canvas(modifier = Modifier.size(320.dp).padding(10.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = (size.width / 2) - 10.dp.toPx()
        
        rotate(azimuth, pivot = center) {
            // Circle border
            drawCircle(
                color = primaryColor.copy(alpha = 0.2f),
                radius = radius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4.dp.toPx())
            )
            
            // Ticks and Labels
            for (i in 0 until 360 step 2) {
                val angleInRad = Math.toRadians(i.toDouble() - 90).toFloat()
                val isMajorTick = i % 30 == 0
                val isMediumTick = i % 10 == 0
                
                val lineLength = when {
                    isMajorTick -> 25.dp.toPx()
                    isMediumTick -> 15.dp.toPx()
                    else -> 8.dp.toPx()
                }
                
                val startX = center.x + (radius - lineLength) * Math.cos(angleInRad.toDouble()).toFloat()
                val startY = center.y + (radius - lineLength) * Math.sin(angleInRad.toDouble()).toFloat()
                val endX = center.x + radius * Math.cos(angleInRad.toDouble()).toFloat()
                val endY = center.y + radius * Math.sin(angleInRad.toDouble()).toFloat()
                
                drawLine(
                    color = if (isMajorTick) primaryColor else onSurfaceColor.copy(alpha = 0.4f),
                    start = Offset(startX, startY),
                    end = Offset(endX, endY),
                    strokeWidth = if (isMajorTick) 3.dp.toPx() else 1.dp.toPx()
                )

                // Add degree numbers for major ticks (except N, S, E, W)
                if (isMajorTick && i % 90 != 0) {
                    val textRadius = radius - 45.dp.toPx()
                    val textX = center.x + textRadius * Math.cos(angleInRad.toDouble()).toFloat()
                    val textY = center.y + textRadius * Math.sin(angleInRad.toDouble()).toFloat()
                    drawDegreeLabel(i.toString(), textX, textY, onSurfaceColor.copy(alpha = 0.6f))
                }
            }
            
            // Main directions
            drawDirectionLabel("N", center.x, center.y - radius + 45.dp.toPx(), Color.Red)
            drawDirectionLabel("S", center.x, center.y + radius - 45.dp.toPx(), onSurfaceColor)
            drawDirectionLabel("E", center.x + radius - 45.dp.toPx(), center.y, onSurfaceColor)
            drawDirectionLabel("W", center.x - radius + 45.dp.toPx(), center.y, onSurfaceColor)
        }
        
        // Needle
        drawNeedle(center, radius, primaryColor)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDegreeLabel(
    text: String, x: Float, y: Float, color: Color
) {
    val paint = android.graphics.Paint().apply {
        this.color = color.toArgb()
        this.textSize = 12.dp.toPx()
        this.textAlign = android.graphics.Paint.Align.CENTER
        this.isAntiAlias = true
    }
    drawIntoCanvas {
        val fontMetrics = paint.fontMetrics
        val yOffset = (fontMetrics.ascent + fontMetrics.descent) / 2
        it.nativeCanvas.drawText(text, x, y - yOffset, paint)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawDirectionLabel(
    text: String, x: Float, y: Float, color: Color
) {
    val paint = android.graphics.Paint().apply {
        this.color = color.toArgb()
        this.textSize = 28.dp.toPx()
        this.textAlign = android.graphics.Paint.Align.CENTER
        this.isFakeBoldText = true
        this.isAntiAlias = true
    }
    drawIntoCanvas {
        val fontMetrics = paint.fontMetrics
        val yOffset = (fontMetrics.ascent + fontMetrics.descent) / 2
        it.nativeCanvas.drawText(text, x, y - yOffset, paint)
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNeedle(
    center: Offset, radius: Float, color: Color
) {
    // A professional two-tone needle
    val northNeedlePath = androidx.compose.ui.graphics.Path().apply {
        moveTo(center.x, center.y - radius - 8.dp.toPx()) // Tip
        lineTo(center.x - 12.dp.toPx(), center.y) // Left hub
        lineTo(center.x + 12.dp.toPx(), center.y) // Right hub
        close()
    }
    
    val southNeedlePath = androidx.compose.ui.graphics.Path().apply {
        moveTo(center.x, center.y + radius - 8.dp.toPx()) // Bottom tip
        lineTo(center.x - 12.dp.toPx(), center.y) // Left hub
        lineTo(center.x + 12.dp.toPx(), center.y) // Right hub
        close()
    }
    
    drawPath(northNeedlePath, color)
    drawPath(southNeedlePath, Color(0xFFB0BEC5)) // Light Grey Blue
    
    // Hub center point
    drawCircle(
        color = color,
        radius = 4.dp.toPx(),
        center = center
    )
    drawCircle(
        color = Color.White,
        radius = 2.dp.toPx(),
        center = center
    )
}

@Preview(showBackground = true, name = "North (0°)")
@Composable
fun CompassPreviewNorth() {
    CompassTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CompassRose(azimuth = 0f)
            Text(text = "0°", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp), modifier = Modifier.padding(top = 300.dp))
        }
    }
}

@Preview(showBackground = true, name = "East (90°)")
@Composable
fun CompassPreviewEast() {
    CompassTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CompassRose(azimuth = -90f)
            Text(text = "90°", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp), modifier = Modifier.padding(top = 300.dp))
        }
    }
}

@Preview(showBackground = true, name = "South (180°)")
@Composable
fun CompassPreviewSouth() {
    CompassTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CompassRose(azimuth = -180f)
            Text(text = "180°", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp), modifier = Modifier.padding(top = 300.dp))
        }
    }
}
