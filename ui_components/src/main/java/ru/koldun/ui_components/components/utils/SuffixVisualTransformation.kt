package ru.koldun.ui_components.components.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class SuffixVisualTransformation(
    private val suffix: String
): VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val displayText = text.text + suffix
        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = offset
            override fun transformedToOriginal(offset: Int): Int {
                return offset.coerceAtMost(text.length)
            }
        }
        return TransformedText(AnnotatedString(displayText), offsetMapping)
    }
}