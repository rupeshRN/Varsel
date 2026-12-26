package com.varsel.expensetracker.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.varsel.expensetracker.category.CategoryIconCatalog

/**
 * Shared category icon renderer that seamlessly displays either an emoji glyph
 * (when a category uses an emoji key or raw emoji) or its Material vector icon.
 */
@Composable
fun CategoryIconGlyph(
    categoryOrIconKey: String,
    contentDescription: String?,
    tint: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 20.dp,
    emojiFontSize: TextUnit? = null,
    fallbackIcon: ImageVector? = null
) {
    val emoji = CategoryIconCatalog.emojiFor(categoryOrIconKey)
    if (emoji != null) {
        val resolvedSize = emojiFontSize ?: (iconSize.value * 0.95f).sp
        val semanticModifier = if (!contentDescription.isNullOrBlank()) {
            modifier.semantics { this.contentDescription = contentDescription }
        } else {
            modifier
        }
        Text(
            text = emoji,
            fontSize = resolvedSize,
            lineHeight = resolvedSize,
            textAlign = TextAlign.Center,
            style = LocalTextStyle.current.merge(
                TextStyle(
                    fontSize = resolvedSize,
                    lineHeight = resolvedSize
                )
            ),
            modifier = semanticModifier
        )
    } else {
        Icon(
            imageVector = fallbackIcon ?: CategoryIconCatalog.iconFor(categoryOrIconKey),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier.size(iconSize)
        )
    }
}
