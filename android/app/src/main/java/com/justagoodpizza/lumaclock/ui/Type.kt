package com.justagoodpizza.lumaclock.ui

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.justagoodpizza.lumaclock.R

/**
 * Nunito stands in for SF Rounded, the iOS app's font: the closest bundled rounded face.
 * Weights match the ones the iOS views actually use (medium through black).
 */
val LumaRoundedFamily = FontFamily(
    Font(R.font.nunito_medium, FontWeight.Medium),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
    Font(R.font.nunito_black, FontWeight.Black)
)