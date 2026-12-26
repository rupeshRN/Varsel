package com.varsel.expensetracker.ui.reports.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.varsel.expensetracker.ui.components.CategoryIconGlyph
import com.varsel.expensetracker.ui.design.CategoryPalette

@Composable
fun ReportCategoryIcon(
    category: String,
    modifier: Modifier = Modifier
) {
    val categoryColor = remember(category) {
        CategoryPalette.colorFor(category)
    }

    Surface(
        modifier = modifier.size(40.dp),
        shape = CircleShape,
        color = categoryColor.copy(alpha = 0.16f),
        border = androidx.compose.foundation.BorderStroke(1.dp, categoryColor.copy(alpha = 0.3f))
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            CategoryIconGlyph(
                categoryOrIconKey = category,
                contentDescription = category,
                tint = categoryColor,
                iconSize = 20.dp
            )
        }
    }
}
