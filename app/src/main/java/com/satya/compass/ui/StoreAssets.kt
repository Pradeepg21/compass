package com.satya.compass.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.satya.compass.CompassRose
import com.satya.compass.ui.theme.CompassTheme

/**
 * Use these previews to generate your Play Store assets.
 * 1. Open the 'Preview' tab in Android Studio.
 * 2. Take a screenshot of the specific preview.
 * 3. Crop to the bounds of the preview.
 */

@Preview(showBackground = true, widthDp = 512, heightDp = 512, name = "Play Store Icon (512x512)")
@Composable
fun AppIconLargePreview() {
    CompassTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .size(512.dp)
                .background(Color(0xFF1A237E)),
            contentAlignment = Alignment.Center
        ) {
            // Draw a slightly larger version of the compass for the icon
            Box(modifier = Modifier.size(400.dp)) {
                CompassRose(azimuth = 0f)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 1024, heightDp = 500, name = "Feature Graphic (1024x500)")
@Composable
fun FeatureGraphicPreview() {
    CompassTheme(darkTheme = false) {
        Box(
            modifier = Modifier
                .size(width = 1024.dp, height = 500.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF1A237E), Color(0xFF0D47A1))
                    )
                )
        ) {
            // Background Decorative Compass
            Box(
                modifier = Modifier
                    .size(600.dp)
                    .offset(x = 550.dp, y = (-50).dp)
                    .alpha(0.1f)
            ) {
                CompassRose(azimuth = -30f)
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 80.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "COMPASS",
                    fontSize = 100.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 8.sp
                )
                Text(
                    text = "PRECISE • SMOOTH • PROFESSIONAL",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            // Floating Compass Illustration on the right
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 120.dp)
                    .size(320.dp)
            ) {
                CompassRose(azimuth = 0f)
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Screenshot 1 - Main")
@Composable
fun Screenshot1() {
    ScreenshotTemplate(
        title = "Precise & Professional",
        subtitle = "High-accuracy orientation tracking",
        azimuth = 0f
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Screenshot 2 - Smooth")
@Composable
fun Screenshot2() {
    ScreenshotTemplate(
        title = "Smooth Navigation",
        subtitle = "Fluid animations for every turn",
        azimuth = -45f
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 640, name = "Screenshot 3 - Privacy")
@Composable
fun Screenshot3() {
    ScreenshotTemplate(
        title = "Privacy First",
        subtitle = "No tracking. No data collection.",
        azimuth = -120f
    )
}

@Composable
fun ScreenshotTemplate(title: String, subtitle: String, azimuth: Float) {
    CompassTheme(darkTheme = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF1A237E)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(60.dp))
            Text(
                text = title,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                text = subtitle,
                fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(40.dp))
            
            // App UI Container (Simulating the phone screen)
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight(0.9f)
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(24.dp)),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(contentAlignment = Alignment.Center) {
                    CompassRose(azimuth = azimuth)
                }
            }
        }
    }
}

