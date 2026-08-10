package com.project.alumi.core.navigation

sealed class AlumiDestination(val route: String, val label: String) {
    data object Library : AlumiDestination("library", "Library")
    data object Reader : AlumiDestination("reader/{bookId}", "Reader")
    data object ImportBook : AlumiDestination("import-book", "Import")
    data object Settings : AlumiDestination("settings", "Settings")
    data object About : AlumiDestination("about", "About")
}
