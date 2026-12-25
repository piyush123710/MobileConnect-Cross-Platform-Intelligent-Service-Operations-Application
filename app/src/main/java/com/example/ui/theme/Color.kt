package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Light Precision Slate & Electric Cobalt Palette
val Slate950 = Color(0xFF0B1120)
val Slate900 = Color(0xFF0F172A)
val Slate800 = Color(0xFF1E293B)
val Slate700 = Color(0xFF334155)
val Slate600 = Color(0xFF475569)
val Slate500 = Color(0xFF64748B)
val Slate400 = Color(0xFF94A3B8)
val Slate300 = Color(0xFFCBD5E1)
val Slate200 = Color(0xFFE2E8F0)
val Slate100 = Color(0xFFF1F5F9)
val Slate50 = Color(0xFFF6F8FB)

val Cobalt700 = Color(0xFF1D4ED8)
val Cobalt600 = Color(0xFF2563EB)
val Cobalt500 = Color(0xFF3B82F6)
val Cobalt400 = Color(0xFF60A5FA)
val Cobalt100 = Color(0xFFDBEAFE)
val Cobalt50 = Color(0xFFEFF6FF)

val Cyan500 = Color(0xFF0EA5E9)
val Cyan400 = Color(0xFF38BDF8)

val Emerald600 = Color(0xFF059669)
val Emerald500 = Color(0xFF10B981)
val Emerald100 = Color(0xFFD1FAE5)
val Emerald900 = Color(0xFF064E3B)

val Amber600 = Color(0xFFD97706)
val Amber500 = Color(0xFFF59E0B)
val Amber100 = Color(0xFFFEF3C7)
val Amber900 = Color(0xFF78350F)

val Crimson600 = Color(0xFFDC2626)
val Crimson500 = Color(0xFFEF4444)
val Crimson100 = Color(0xFFFEE2E2)
val Crimson900 = Color(0xFF7F1D1D)

val Violet600 = Color(0xFF7C3AED)
val Violet100 = Color(0xFFEDE9FE)
val Violet900 = Color(0xFF4C1D95)

val DarkSurface = Color(0xFF11192C)
val DarkSurfaceElevated = Color(0xFF17223B)
val DarkBorder = Color(0xFF24324D)

@Immutable
data class OpsSemanticColors(
    val border: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val purple: Color,
    val purpleContainer: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val heroOnSurface: Color,
    val heroSubtitle: Color,
    val chartAndroid: Color,
    val chartIos: Color,
    val chartReactNative: Color,
    val chartFlutter: Color,
    val subtleText: Color,
)

val LightOpsColors = OpsSemanticColors(
    border = Slate200,
    success = Emerald600,
    successContainer = Emerald100,
    warning = Amber600,
    warningContainer = Amber100,
    danger = Crimson600,
    dangerContainer = Crimson100,
    info = Cobalt600,
    infoContainer = Cobalt100,
    purple = Violet600,
    purpleContainer = Violet100,
    heroScrimStart = Color(0xE80B1325),
    heroScrimEnd = Color(0x660B1325),
    heroOnSurface = Color(0xFFF8FAFC),
    heroSubtitle = Color(0xFFCBD5E1),
    chartAndroid = Cobalt600,
    chartIos = Slate800,
    chartReactNative = Cyan500,
    chartFlutter = Violet600,
    subtleText = Slate500,
)

val DarkOpsColors = OpsSemanticColors(
    border = DarkBorder,
    success = Emerald500,
    successContainer = Emerald900,
    warning = Amber500,
    warningContainer = Amber900,
    danger = Crimson500,
    dangerContainer = Crimson900,
    info = Cobalt400,
    infoContainer = Color(0xFF172C54),
    purple = Color(0xFFA78BFA),
    purpleContainer = Violet900,
    heroScrimStart = Color(0xED070D1B),
    heroScrimEnd = Color(0x700B1325),
    heroOnSurface = Color(0xFFF8FAFC),
    heroSubtitle = Color(0xFFCBD5E1),
    chartAndroid = Cobalt400,
    chartIos = Color(0xFF94A3B8),
    chartReactNative = Cyan400,
    chartFlutter = Color(0xFFA78BFA),
    subtleText = Slate400,
)

val LocalOpsColors = staticCompositionLocalOf { LightOpsColors }
