package com.wave.app.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

internal fun cleanAmountInput(input: String): String {
    val unified = input.replace('.', ',').filter { it.isDigit() || it == ',' }
    val commaIndex = unified.indexOf(',')
    if (commaIndex == -1) return unified.trimStart('0').ifEmpty { if (unified.isEmpty()) "" else "0" }
    val wholePart = unified.substring(0, commaIndex).trimStart('0').ifEmpty { "0" }
    val decimalPart = unified.substring(commaIndex + 1).replace(",", "").take(2)
    return "$wholePart,$decimalPart"
}

internal object ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val commaIndex = raw.indexOf(',').let { if (it == -1) raw.length else it }
        val wholePart = raw.substring(0, commaIndex)
        val formatted = StringBuilder()
        val originalToTransformed = IntArray(raw.length + 1)
        wholePart.forEachIndexed { index, digit ->
            val digitsLeft = wholePart.length - index
            if (index > 0 && digitsLeft % 3 == 0) formatted.append('.')
            originalToTransformed[index] = formatted.length
            formatted.append(digit)
        }
        for (index in commaIndex until raw.length) {
            originalToTransformed[index] = formatted.length
            formatted.append(raw[index])
        }
        originalToTransformed[raw.length] = formatted.length

        val transformedToOriginal = IntArray(formatted.length + 1)
        var originalIndex = 0
        for (transformedIndex in 0..formatted.length) {
            while (originalIndex < raw.length && originalToTransformed[originalIndex + 1] <= transformedIndex) {
                originalIndex++
            }
            transformedToOriginal[transformedIndex] = originalIndex
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = originalToTransformed[offset.coerceIn(0, raw.length)]
            override fun transformedToOriginal(offset: Int) = transformedToOriginal[offset.coerceIn(0, formatted.length)]
        }
        return TransformedText(AnnotatedString(formatted.toString()), mapping)
    }
}
