package com.cedarpath.ui.theme

import androidx.compose.ui.graphics.Color

// CedarPath colors: the green of the cedars, the brown of the trails and the blue of the sky.

// Light theme
val ForestGreen = Color(0xFF2E5E3E) // same green as the trail drawn on the map
val ForestGreenLight = Color(0xFFB7E0BF)
val TrailBrown = Color(0xFF7A5C3A)
val TrailBrownLight = Color(0xFFF2DDC4)
// Text written on the light containers above (for example the chosen hour in the clock).
// Without them Material3 uses its default dark purple.
val ForestGreenDeep = Color(0xFF0F2E19)
val TrailBrownDeep = Color(0xFF3A2812)
val SkyBlue = Color(0xFF3E6A8A)
val Sand = Color(0xFFF8F6F0) // background, warmer than pure white
// Light green-grey "containers": the bottom bar, the cards and the dialogs are drawn with them.
// Without them Material3 uses its default lavender colors.
val MossLight = Color(0xFFEEF1E8) // bottom bar
val MossMedium = Color(0xFFE8ECE2) // dialogs
val MossDark = Color(0xFFE0E6DA) // cards

// Dark theme: lighter versions so they stay readable on a dark background
val ForestGreenDark = Color(0xFF9CD3A6)
val TrailBrownDark = Color(0xFFE0C2A0)
val SkyBlueDark = Color(0xFFA6CBEA)

// Difficulty colors, like trail signs: green easy, orange medium, red hard.
val EasyGreen = Color(0xFF2E7D32)
val MediumOrange = Color(0xFFE65100)
val HardRed = Color(0xFFC62828)
