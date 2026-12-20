package com.example.core.localization

import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val layoutDirection: LayoutDirection
) {
    AR(
        code = "ar",
        nativeLabel = "العربية",
        layoutDirection = LayoutDirection.Rtl
    ),
    EN(
        code = "en",
        nativeLabel = "English",
        layoutDirection = LayoutDirection.Ltr
    );

    fun toggled(): AppLanguage = if (this == AR) EN else AR
}
