package com.build.habit.ui.theme

import androidx.compose.ui.graphics.Color

// Soft Pastel Palette for HabitFlow

// Background colors
val BackgroundCream = Color(0xFFFFFBF5)
val SurfaceWhite = Color(0xFFFFFEFC)

// Primary accent - Mint Green
val MintGreen = Color(0xFFB8E0D2)
val MintGreenLight = Color(0xFFD4EFE6)
val MintGreenLighter = Color(0xFFF0F9F6)  // Very light for selected cards
val MintGreenDark = Color(0xFF5DBE9A)  // Used for highlighted icons

// Secondary accent - Soft Peach
val SoftPeach = Color(0xFFFFD6BA)
val SoftPeachLight = Color(0xFFFFE8D6)
val SoftPeachDark = Color(0xFFE8B896)

// Tertiary accent - Pale Lavender
val PaleLavender = Color(0xFFE2D1F0)
val PaleLavenderLight = Color(0xFFF0E8F7)
val PaleLavenderDark = Color(0xFFC9B5D9)

// Text colors
val TextPrimary = Color(0xFF4A4A4A)
val TextSecondary = Color(0xFF7A7A7A)
val TextOnPrimary = Color(0xFF3D3D3D)

// Heatmap colors - Gray to Green gradient based on completion percentage
val HeatmapEmpty = Color(0xFFEEEEEE)       // 0% completion - Gray
val HeatmapLight = Color(0xFFD4EFE6)       // 1-33% completion - Light green
val HeatmapMedium = Color(0xFFA8D5BA)      // 34-66% completion - Medium green
val HeatmapDark = Color(0xFF7BC49A)        // 67-99% completion - Dark green
val HeatmapFull = Color(0xFF5DBE9A)        // 100% completion - Full green
val HeatmapFilled = Color(0xFFA8D5BA)      // Legacy - for per-habit view

// State colors
val SuccessGreen = Color(0xFFA8D5BA)
val ErrorRed = Color(0xFFE8A0A0)

// Progress bar gradient colors (Purple to Green)
val ProgressPurple = Color(0xFFE2D1F0)      // 0% - Pale lavender/purple
val ProgressPurpleBlue = Color(0xFFD1DAF0)  // 25% - Purple-blue blend
val ProgressBlueGreen = Color(0xFFD1EFE8)   // 50% - Blue-green blend
val ProgressLightGreen = Color(0xFFA8D5BA)  // 75% - Light green
val ProgressFullGreen = Color(0xFF5DBE9A)   // 100% - Vibrant green

// Drag highlight
val DragHighlight = Color(0xFFE2D1F0)      // Lavender highlight for dragging

// ============ Dark Theme Colors ============

// Dark background colors
val DarkBackground = Color(0xFF121212)
val DarkSurface = Color(0xFF1E1E1E)
val DarkSurfaceVariant = Color(0xFF2D2D2D)

// Dark theme accent - Mint Green (slightly desaturated for dark mode)
val DarkMintGreen = Color(0xFF7DBAA8)
val DarkMintGreenLight = Color(0xFF3D5A50)
val DarkMintGreenLighter = Color(0xFF243530)
val DarkNavBarBackground = Color(0xFF1A2A28)  // Subtle teal tint for nav bar

// Dark theme secondary - Soft Peach
val DarkSoftPeach = Color(0xFFD9A88A)
val DarkSoftPeachLight = Color(0xFF4A3A30)

// Dark theme tertiary - Pale Lavender
val DarkPaleLavender = Color(0xFFB39DCC)
val DarkPaleLavenderLight = Color(0xFF3A3345)

// Dark text colors
val DarkTextPrimary = Color(0xFFE8E8E8)
val DarkTextSecondary = Color(0xFFB0B0B0)
val DarkTextOnPrimary = Color(0xFF1A1A1A)

// Dark heatmap colors
val DarkHeatmapEmpty = Color(0xFF2D2D2D)
val DarkHeatmapLight = Color(0xFF3D5A50)
val DarkHeatmapMedium = Color(0xFF5A8A70)
val DarkHeatmapDark = Color(0xFF6AAA88)
val DarkHeatmapFull = Color(0xFF7DBAA8)

// Dark state colors
val DarkSuccessGreen = Color(0xFF6AAA88)
val DarkErrorRed = Color(0xFFCF6679)

// Dark drag highlight
val DarkDragHighlight = Color(0xFF5A4A6A)
