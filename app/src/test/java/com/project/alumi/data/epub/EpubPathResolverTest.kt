package com.project.alumi.data.epub

import org.junit.Assert.assertEquals
import org.junit.Test

class EpubPathResolverTest {
    @Test
    fun resolvesRelativeReferencesFromNestedXhtml() {
        assertEquals(
            "OPS/images/Chapter One+cover.png",
            EpubPathResolver.resolve("OPS/Text/chapter.xhtml", "../images/Chapter%20One%2Bcover.png")
        )
    }

    @Test
    fun removesQueryAndFragmentBeforeZipLookup() {
        assertEquals(
            "OPS/images/cover.svg",
            EpubPathResolver.resolve("OPS/Text/chapter.xhtml", "../images/cover.svg?cache=1#cover")
        )
    }

    @Test
    fun keepsZipEntryCaseSensitive() {
        assertEquals(
            "OPS/Images/Cover.JPG",
            EpubPathResolver.resolve("OPS/Text/chapter.xhtml", "../Images/Cover.JPG")
        )
    }

    @Test
    fun resolvesPackageRelativeAndRootReferences() {
        assertEquals("OPS/package.opf", EpubPathResolver.resolve("", "OPS/package.opf"))
        assertEquals("images/cover.png", EpubPathResolver.resolve("OPS/Text/chapter.xhtml", "/images/cover.png"))
    }
}
