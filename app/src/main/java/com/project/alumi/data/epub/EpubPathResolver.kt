package com.project.alumi.data.epub 

import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/** Resolves EPUB URL references into case-sensitive OCF ZIP entry paths. */
object EpubPathResolver {
    fun resolve(basePath: String, reference: String): String {
        val pathReference = reference.substringBefore('#').substringBefore('?')
        val joined = if (pathReference.startsWith('/')) {
            pathReference.removePrefix("/")
        } else {
            val baseDirectory = basePath.substringBeforeLast('/', "")
            if (baseDirectory.isBlank()) pathReference else "$baseDirectory/$pathReference"
        }
        return normalize(decode(joined))
    }

    private fun decode(value: String): String = runCatching {
        URLDecoder.decode(value.replace("+", "%2B"), StandardCharsets.UTF_8.name())
    }.getOrDefault(value)

    private fun normalize(path: String): String {
        val parts = mutableListOf<String>()
        path.split('/').forEach { part ->
            when (part) {
                "", "." -> Unit
                ".." -> if (parts.isNotEmpty()) parts.removeAt(parts.lastIndex)
                else -> parts += part
            }
        }
        return parts.joinToString("/")
    }
}
