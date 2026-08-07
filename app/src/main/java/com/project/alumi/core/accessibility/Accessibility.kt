package com.project.alumi.core.accessibility

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

fun Modifier.readingContentSemantics(description: String): Modifier = semantics {
    contentDescription = description
}
