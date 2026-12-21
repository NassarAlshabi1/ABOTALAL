package com.alqursan.mkcards.ui.theme

// مطابق لثوابت الثيم المستخرجة من بايت كود MKCards v2.0.1
// المصدر: mkcards/ui_flet/views/hotspot_add_cards/* و plans و card_designs
// (الألوان حرفياً من co_consts: #FBFCFE, #B8C4D2, #D9E1EA, #142238, AMBER_400, RED_500...)

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object MkColors {
    // أسطح النموذج (PlanOptionsForm) — من البايت كود
    val FieldSurfaceLight = Color(0xFFFBFCFE)
    val OutlineLight = Color(0xFFB8C4D2)
    val OutlineSoftLight = Color(0xFFD9E1EA)
    val Navy = Color(0xFF142238)          // شاشة تصاميم الكروت (الوضع الداكن)
    val Teal = Color(0xFF00897B)
    val Cyan = Color(0xFF00ACC1)
    val Blue = Color(0xFF1E88E5)
    val Indigo = Color(0xFF3949AB)
    val Green = Color(0xFF43A047)
    val Red = Color(0xFFE53935)
    val Pink = Color(0xFFD81B60)
    val DeepOrange = Color(0xFFF4511E)
    val Orange = Color(0xFFFB8C00)
    val Yellow = Color(0xFFFDD835)
    val Purple = Color(0xFF8E24AA)
    val Brown = Color(0xFF6D4C41)
    val Gray = Color(0xFF757575)
    val Paper = Color(0xFFFAFCFF)
    val White = Color(0xFFFFFFFF)
    // حالات مميزة (Material المستخدمة في Flet)
    val Amber = Color(0xFFFFC107)          // AMBER_400 — أيقونة الإيحاء hint_icon
    val AmberDark = Color(0xFFAF5B00)      // AMBER_700 — تنبيهات الباقات
    val DeleteRed = Color(0xFFF44336)      // RED_500 — زر حذف الباقة
    val BatchBadge = Color(0xFFD7F3FF)     // شارة الدفعة في جدول اليوزرمنجر
    val BadgePink = Color(0xFFE73C7E)
    val BadgeRose = Color(0xFFFF6B9A)
}

private val LightScheme: ColorScheme = lightColorScheme(
    primary = MkColors.Teal,
    secondary = MkColors.Cyan,
    tertiary = MkColors.Blue,
    surface = MkColors.FieldSurfaceLight,
    background = MkColors.Paper,
    outline = MkColors.OutlineLight,
    error = MkColors.Red,
)

private val DarkScheme: ColorScheme = darkColorScheme(
    primary = MkColors.Teal,
    secondary = MkColors.Cyan,
    tertiary = MkColors.Blue,
    surface = MkColors.Navy,
    background = Color(0xFF0F1A2B),
    outline = MkColors.OutlineSoftLight,
    error = MkColors.Red,
)

@Composable
fun MkCardsTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    androidx.compose.material3.MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        content = content,
    )
}
