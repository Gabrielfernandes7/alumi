package com.project.alumi.core.navigation

sealed class AlumiDestination(val route: String) {
    data object Library : AlumiDestination("library")
    data object Reader : AlumiDestination("reader/{bookId}") {
        fun route(bookId: String) = "reader/$bookId"
    }
    data object ImportBook : AlumiDestination("import-book")
    data object Settings : AlumiDestination("settings")
    data object About : AlumiDestination("about")
}
