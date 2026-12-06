package com.project.alumi.core.ui

import androidx.compose.ui.unit.dp

object AlumiSpacing {
    val ExtraSmall = 4.dp
    val Small = 8.dp
    val Medium = 16.dp
    val Large = 24.dp
    val ExtraLarge = 32.dp
    val Huge = 48.dp
}

object AlumiLayout {
    /** Comfortable width for forms, settings and messages on large screens. */
    val MaxContentWidth = 640.dp

    /** The shelf stops growing past this width and stays centered. */
    val MaxShelfWidth = 1120.dp

    /** Smallest cover width before the shelf adds a column. */
    val MinCoverWidth = 128.dp

    /** Space kept free under scrolling content so the FAB never covers the last item. */
    val FabClearance = 96.dp

    val MinTouchTarget = 48.dp
}

object AlumiMotion {
    const val EnterMillis = 220
    const val ExitMillis = 160
}
