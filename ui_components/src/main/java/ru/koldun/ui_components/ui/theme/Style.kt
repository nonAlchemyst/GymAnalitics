package ru.koldun.ui_components.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import ru.koldun.ui_components.R

val robotoFontFamily = FontFamily(
    Font(R.font.roboto_bold, FontWeight.W500),
    Font(R.font.roboto_regular, FontWeight.W400)
)

val defaultTextStyle = TextStyle(
    fontFamily = robotoFontFamily,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    fontWeight = FontWeight.W400
)

val highTextStyle = TextStyle(
    fontFamily = robotoFontFamily,
    fontSize = 24.sp,
    lineHeight = 32.sp,
    fontWeight = FontWeight.W400
)

val highBoldTextStyle = TextStyle(
    fontFamily = robotoFontFamily,
    fontSize = 24.sp,
    lineHeight = 32.sp,
    fontWeight = FontWeight.W500
)

val defaultBoldTextStyle = TextStyle(
    fontFamily = robotoFontFamily,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    fontWeight = FontWeight.W500
)