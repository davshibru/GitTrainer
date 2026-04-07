package com.spatialforge.gittrainer.shared.gitengine

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HashGeneratorTest {
    @Test
    fun `same input produces same sha1 hash`() {
        val input = "commit\nmessage=Initial commit\nauthor=David"

        val firstHash = HashGenerator.sha1(input)
        val secondHash = HashGenerator.sha1(input)

        assertEquals(firstHash, secondHash)
    }

    @Test
    fun `sha1 matches known test vector`() {
        val hash = HashGenerator.sha1("hello")

        assertEquals("aaf4c61ddcc5e8a2dabede0f3b482cd9aea9434d", hash)
    }
}
