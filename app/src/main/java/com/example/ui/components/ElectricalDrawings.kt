package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ElectricalCategoryIcon(category: String, modifier: Modifier = Modifier) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val onSurface = MaterialTheme.colorScheme.onSurface

    Box(modifier = modifier.size(48.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val centerX = width / 2
            val centerY = height / 2

            when (category.lowercase()) {
                "switches" -> {
                    // Modern modular white switch plate with a red/grey toggle
                    drawRoundRect(
                        color = Color.LightGray,
                        topLeft = Offset(width * 0.15f, height * 0.15f),
                        size = Size(width * 0.7f, height * 0.7f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(width * 0.22f, height * 0.22f),
                        size = Size(width * 0.56f, height * 0.56f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Toggle switch button (in ON state)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(width * 0.38f, height * 0.28f),
                        size = Size(width * 0.24f, height * 0.44f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Indicator dot
                    drawCircle(
                        color = Color.White,
                        radius = width * 0.04f,
                        center = Offset(centerX, height * 0.38f)
                    )
                }
                "led bulbs" -> {
                    // Bulb base
                    drawRect(
                        color = Color.Gray,
                        topLeft = Offset(width * 0.4f, height * 0.65f),
                        size = Size(width * 0.2f, height * 0.15f)
                    )
                    drawRoundRect(
                        color = Color.DarkGray,
                        topLeft = Offset(width * 0.45f, height * 0.78f),
                        size = Size(width * 0.1f, height * 0.08f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Glass dome (glowing)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(tertiaryColor, Color.Transparent),
                            center = Offset(centerX, centerY - height * 0.05f),
                            radius = width * 0.45f
                        ),
                        radius = width * 0.45f,
                        center = Offset(centerX, centerY - height * 0.05f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = width * 0.28f,
                        center = Offset(centerX, centerY - height * 0.08f)
                    )
                    // Bulb filament lines
                    drawPath(
                        path = Path().apply {
                            moveTo(width * 0.45f, height * 0.55f)
                            lineTo(width * 0.48f, height * 0.42f)
                            lineTo(width * 0.52f, height * 0.42f)
                            lineTo(width * 0.55f, height * 0.55f)
                        },
                        color = tertiaryColor,
                        style = Stroke(width = 4f)
                    )
                }
                "led panels" -> {
                    // Square recessed panel glowing downwards
                    drawRoundRect(
                        color = Color.LightGray,
                        topLeft = Offset(width * 0.1f, height * 0.25f),
                        size = Size(width * 0.8f, height * 0.5f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.White, Color(0xFFFFFDE7))
                        ),
                        topLeft = Offset(width * 0.16f, height * 0.3f),
                        size = Size(width * 0.68f, height * 0.4f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Light beam lines
                    drawLine(
                        color = tertiaryColor.copy(alpha = 0.5f),
                        start = Offset(width * 0.25f, height * 0.7f),
                        end = Offset(width * 0.15f, height * 0.95f),
                        strokeWidth = 6f
                    )
                    drawLine(
                        color = tertiaryColor.copy(alpha = 0.5f),
                        start = Offset(width * 0.5f, height * 0.7f),
                        end = Offset(width * 0.5f, height * 0.98f),
                        strokeWidth = 6f
                    )
                    drawLine(
                        color = tertiaryColor.copy(alpha = 0.5f),
                        start = Offset(width * 0.75f, height * 0.7f),
                        end = Offset(width * 0.85f, height * 0.95f),
                        strokeWidth = 6f
                    )
                }
                "fans" -> {
                    // Center rotor and three aerodynamic fan blades rotating
                    drawCircle(
                        color = Color.LightGray,
                        radius = width * 0.12f,
                        center = Offset(centerX, centerY)
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = width * 0.06f,
                        center = Offset(centerX, centerY)
                    )
                    // Blades
                    rotate(degrees = 30f, pivot = Offset(centerX, centerY)) {
                        for (i in 0..2) {
                            rotate(degrees = i * 120f, pivot = Offset(centerX, centerY)) {
                                drawRoundRect(
                                    color = Color.Gray,
                                    topLeft = Offset(centerX - width * 0.08f, height * 0.05f),
                                    size = Size(width * 0.16f, height * 0.38f),
                                    cornerRadius = CornerRadius(12f, 12f)
                                )
                                drawLine(
                                    color = primaryColor,
                                    start = Offset(centerX, height * 0.1f),
                                    end = Offset(centerX, height * 0.35f),
                                    strokeWidth = 4f
                                )
                            }
                        }
                    }
                }
                "mcb" -> {
                    // Miniature Circuit Breaker DIN module with toggle lever
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(width * 0.25f, height * 0.1f),
                        size = Size(width * 0.5f, height * 0.8f),
                        cornerRadius = CornerRadius(8f, 8f),
                        style = Stroke(width = 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFEEEEEE),
                        topLeft = Offset(width * 0.28f, height * 0.13f),
                        size = Size(width * 0.44f, height * 0.74f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // MCB Red Toggle Lever (trip position UP / ON)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(width * 0.42f, height * 0.25f),
                        size = Size(width * 0.16f, height * 0.3f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Green ON indicator strip
                    drawRect(
                        color = Color(0xFF4CAF50),
                        topLeft = Offset(width * 0.38f, height * 0.65f),
                        size = Size(width * 0.24f, height * 0.08f)
                    )
                }
                "wires" -> {
                    // Coil of wires in bright primary colors
                    val colors = listOf(primaryColor, Color.Blue, tertiaryColor)
                    for (i in 0..2) {
                        drawCircle(
                            color = colors[i],
                            radius = width * (0.35f - i * 0.08f),
                            center = Offset(centerX, centerY),
                            style = Stroke(width = 8f)
                        )
                    }
                    // Exposed copper tip
                    drawLine(
                        color = Color(0xFFD84315), // Copper color
                        start = Offset(width * 0.75f, centerY - height * 0.25f),
                        end = Offset(width * 0.9f, centerY - height * 0.4f),
                        strokeWidth = 10f
                    )
                }
                "cables" -> {
                    // Thick insulated black cable with multi-colored insulated copper cores showing
                    drawRoundRect(
                        color = Color.DarkGray,
                        topLeft = Offset(width * 0.1f, height * 0.38f),
                        size = Size(width * 0.55f, height * 0.24f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    // Inner cores
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(width * 0.65f, height * 0.38f),
                        size = Size(width * 0.15f, height * 0.07f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = Color.Blue,
                        topLeft = Offset(width * 0.65f, height * 0.465f),
                        size = Size(width * 0.15f, height * 0.07f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    drawRoundRect(
                        color = tertiaryColor,
                        topLeft = Offset(width * 0.65f, height * 0.55f),
                        size = Size(width * 0.15f, height * 0.07f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                    // Copper tips
                    drawRect(
                        color = Color(0xFFFF7043),
                        topLeft = Offset(width * 0.8f, height * 0.38f),
                        size = Size(width * 0.1f, height * 0.07f)
                    )
                    drawRect(
                        color = Color(0xFFFF7043),
                        topLeft = Offset(width * 0.8f, height * 0.465f),
                        size = Size(width * 0.1f, height * 0.07f)
                    )
                    drawRect(
                        color = Color(0xFFFF7043),
                        topLeft = Offset(width * 0.8f, height * 0.55f),
                        size = Size(width * 0.1f, height * 0.07f)
                    )
                }
                "extension boards" -> {
                    // Power strip extension block with multiple pin sockets
                    drawRoundRect(
                        color = Color(0xFFF0F0F0),
                        topLeft = Offset(width * 0.1f, height * 0.3f),
                        size = Size(width * 0.8f, height * 0.4f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Sockets
                    for (i in 0..2) {
                        val startX = width * (0.18f + i * 0.22f)
                        drawCircle(
                            color = Color.Gray,
                            radius = 6f,
                            center = Offset(startX + width * 0.06f, height * 0.42f)
                        )
                        drawCircle(
                            color = Color.Gray,
                            radius = 4f,
                            center = Offset(startX, height * 0.55f)
                        )
                        drawCircle(
                            color = Color.Gray,
                            radius = 4f,
                            center = Offset(startX + width * 0.12f, height * 0.55f)
                        )
                    }
                    // Red Master Switch (with glow dot)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(width * 0.82f, height * 0.38f),
                        size = Size(width * 0.08f, height * 0.24f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
                "sockets" -> {
                    // Classic 5-pin wall outlet
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(width * 0.15f, height * 0.15f),
                        size = Size(width * 0.7f, height * 0.7f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 4f)
                    )
                    // Outer socket ring
                    drawCircle(
                        color = Color(0xFFEEEEEE),
                        radius = width * 0.28f,
                        center = Offset(centerX, centerY)
                    )
                    // Pins
                    // Top grounding pin
                    drawCircle(color = Color.DarkGray, radius = 7f, center = Offset(centerX, centerY - height * 0.12f))
                    // Left neutral, Right live
                    drawCircle(color = Color.DarkGray, radius = 5f, center = Offset(centerX - width * 0.14f, centerY + height * 0.06f))
                    drawCircle(color = Color.DarkGray, radius = 5f, center = Offset(centerX + width * 0.14f, centerY + height * 0.06f))
                    // Inner smaller live/neutral sockets (Indian standard multi-socket)
                    drawCircle(color = Color.DarkGray, radius = 4f, center = Offset(centerX - width * 0.08f, centerY + height * 0.15f))
                    drawCircle(color = Color.DarkGray, radius = 4f, center = Offset(centerX + width * 0.08f, centerY + height * 0.15f))
                }
                "pvc pipes" -> {
                    // PVC conduits overlapping with standard fitting sleeve
                    drawRoundRect(
                        color = Color(0xFFB0BEC5), // grey PVC
                        topLeft = Offset(width * 0.05f, height * 0.25f),
                        size = Size(width * 0.9f, height * 0.22f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFF90A4AE),
                        topLeft = Offset(width * 0.2f, height * 0.5f),
                        size = Size(width * 0.75f, height * 0.22f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Sleeve ring
                    drawRoundRect(
                        color = Color(0xFF78909C),
                        topLeft = Offset(width * 0.45f, height * 0.18f),
                        size = Size(width * 0.12f, height * 0.36f),
                        cornerRadius = CornerRadius(2f, 2f)
                    )
                }
                "electrical tools" -> {
                    // Neon screwdriver tester
                    rotate(degrees = 45f, pivot = Offset(centerX, centerY)) {
                        // Metal shank
                        drawRect(
                            color = Color.LightGray,
                            topLeft = Offset(centerX - 4f, height * 0.05f),
                            size = Size(8f, height * 0.45f)
                        )
                        // Flat head blade tip
                        drawRect(
                            color = Color.Gray,
                            topLeft = Offset(centerX - 6f, height * 0.02f),
                            size = Size(12f, height * 0.03f)
                        )
                        // Insulated body (translucent red)
                        drawRoundRect(
                            color = primaryColor.copy(alpha = 0.85f),
                            topLeft = Offset(centerX - 16f, height * 0.45f),
                            size = Size(32f, height * 0.45f),
                            cornerRadius = CornerRadius(8f, 8f)
                        )
                        // Neon bulb inside (glowing)
                        drawCircle(
                            color = tertiaryColor,
                            radius = 6f,
                            center = Offset(centerX, height * 0.65f)
                        )
                    }
                }
                "circuit breakers" -> {
                    // High capacity industrial circuit breaker lever block
                    drawRoundRect(
                        color = Color(0xFF3E2723), // Heavy duty dark brown/grey housing
                        topLeft = Offset(width * 0.15f, height * 0.15f),
                        size = Size(width * 0.7f, height * 0.7f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                    // Lever pathway
                    drawRoundRect(
                        color = Color.Black,
                        topLeft = Offset(width * 0.4f, height * 0.25f),
                        size = Size(width * 0.2f, height * 0.5f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // High-amp lever switch (RED - ON position)
                    drawRoundRect(
                        color = primaryColor,
                        topLeft = Offset(width * 0.34f, height * 0.25f),
                        size = Size(width * 0.32f, height * 0.22f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Spark logo sign (lightning bolt)
                    drawPath(
                        path = Path().apply {
                            moveTo(width * 0.28f, height * 0.5f)
                            lineTo(width * 0.24f, height * 0.65f)
                            lineTo(width * 0.3f, height * 0.65f)
                            lineTo(width * 0.26f, height * 0.8f)
                        },
                        color = tertiaryColor,
                        style = Stroke(width = 4f)
                    )
                }
                "industrial products" -> {
                    // Motor Starter control box with Red (Stop) and Green (Start) buttons
                    drawRoundRect(
                        color = Color.LightGray,
                        topLeft = Offset(width * 0.2f, height * 0.1f),
                        size = Size(width * 0.6f, height * 0.8f),
                        cornerRadius = CornerRadius(10f, 10f),
                        style = Stroke(width = 4f)
                    )
                    drawRoundRect(
                        color = Color(0xFFE0E0E0),
                        topLeft = Offset(width * 0.23f, height * 0.13f),
                        size = Size(width * 0.54f, height * 0.74f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    // Start Button (Green)
                    drawCircle(
                        color = Color(0xFF4CAF50),
                        radius = width * 0.13f,
                        center = Offset(centerX, height * 0.35f)
                    )
                    // Stop Button (Red)
                    drawCircle(
                        color = primaryColor,
                        radius = width * 0.13f,
                        center = Offset(centerX, height * 0.65f)
                    )
                }
                "home appliances" -> {
                    // Vertical wall water heater geyser cylinder
                    drawRoundRect(
                        color = Color(0xFFEEEEEE),
                        topLeft = Offset(width * 0.25f, height * 0.15f),
                        size = Size(width * 0.5f, height * 0.7f),
                        cornerRadius = CornerRadius(20f, 20f)
                    )
                    // Metal band
                    drawRect(
                        color = Color.Gray,
                        topLeft = Offset(width * 0.25f, height * 0.45f),
                        size = Size(width * 0.5f, height * 0.08f)
                    )
                    // Temperature indicator dial with red/blue LED dot
                    drawCircle(
                        color = Color.DarkGray,
                        radius = 8f,
                        center = Offset(centerX, height * 0.65f)
                    )
                    drawCircle(
                        color = Color.Blue,
                        radius = 3f,
                        center = Offset(centerX - 10f, height * 0.65f)
                    )
                    drawCircle(
                        color = primaryColor,
                        radius = 3f,
                        center = Offset(centerX + 10f, height * 0.65f)
                    )
                    // Water pipes at bottom
                    drawRect(color = Color.Blue, topLeft = Offset(width * 0.35f, height * 0.85f), size = Size(width * 0.06f, height * 0.12f))
                    drawRect(color = primaryColor, topLeft = Offset(width * 0.59f, height * 0.85f), size = Size(width * 0.06f, height * 0.12f))
                }
                "solar products" -> {
                    // Solar PV panel grid inclined
                    drawRoundRect(
                        color = Color.Gray,
                        topLeft = Offset(width * 0.15f, height * 0.15f),
                        size = Size(width * 0.7f, height * 0.7f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = 4f)
                    )
                    // Deep blue silicon cells
                    drawRect(
                        color = Color(0xFF0D47A1),
                        topLeft = Offset(width * 0.18f, height * 0.18f),
                        size = Size(width * 0.64f, height * 0.64f)
                    )
                    // Grid lines (vertical and horizontal)
                    for (i in 1..3) {
                        val spacing = width * (0.18f + i * 0.16f)
                        // Vertical
                        drawLine(color = Color.White.copy(alpha = 0.7f), start = Offset(spacing, height * 0.18f), end = Offset(spacing, height * 0.82f), strokeWidth = 2f)
                        // Horizontal
                        drawLine(color = Color.White.copy(alpha = 0.7f), start = Offset(width * 0.18f, spacing), end = Offset(width * 0.82f, spacing), strokeWidth = 2f)
                    }
                    // Yellow sun beams
                    drawPath(
                        path = Path().apply {
                            moveTo(width * 0.1f, height * 0.05f)
                            lineTo(width * 0.25f, height * 0.2f)
                            moveTo(width * 0.35f, height * 0.02f)
                            lineTo(width * 0.42f, height * 0.15f)
                        },
                        color = tertiaryColor,
                        style = Stroke(width = 3f)
                    )
                }
                else -> {
                    // Fallback generic electrical lightning bolt
                    drawPath(
                        path = Path().apply {
                            moveTo(centerX + width * 0.1f, height * 0.15f)
                            lineTo(centerX - width * 0.25f, height * 0.55f)
                            lineTo(centerX, height * 0.55f)
                            lineTo(centerX - width * 0.1f, height * 0.85f)
                            lineTo(centerX + width * 0.25f, height * 0.45f)
                            lineTo(centerX, height * 0.45f)
                            close()
                        },
                        color = tertiaryColor
                    )
                    drawPath(
                        path = Path().apply {
                            moveTo(centerX + width * 0.1f, height * 0.15f)
                            lineTo(centerX - width * 0.25f, height * 0.55f)
                            lineTo(centerX, height * 0.55f)
                            lineTo(centerX - width * 0.1f, height * 0.85f)
                            lineTo(centerX + width * 0.25f, height * 0.45f)
                            lineTo(centerX, height * 0.45f)
                            close()
                        },
                        color = primaryColor,
                        style = Stroke(width = 4f)
                    )
                }
            }
        }
    }
}
