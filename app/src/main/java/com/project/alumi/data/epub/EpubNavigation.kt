package com.project.alumi.data.epub

data class EpubNavigation(
    val entries: List<EpubTocEntry> = emptyList()
) {
    fun flattenedEntries(): List<FlattenedTocEntry> = buildList {
        fun append(entries: List<EpubTocEntry>, depth: Int) {
            entries.forEach { entry ->
                add(FlattenedTocEntry(entry, depth))
                append(entry.children, depth + 1)
            }
        }
        append(entries, 0)
    }
}

data class EpubTocEntry(
    val title: String,
    val targetPath: String,
    val fragment: String? = null,
    val children: List<EpubTocEntry> = emptyList()
)

data class FlattenedTocEntry(
    val entry: EpubTocEntry,
    val depth: Int
)
