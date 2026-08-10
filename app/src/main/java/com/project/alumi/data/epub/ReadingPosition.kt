package com.project.alumi.data.epub

data class ReadingPosition(
    val chapterPath: String,
    val scrollFraction: Float = 0f,
    val fragment: String? = null
)
