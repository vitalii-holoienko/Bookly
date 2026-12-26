package io.github.vitaliiholoienko.booklytics.data

import org.junit.Assert.assertEquals
import org.junit.Test

class InterleaveTest {

    @Test
    fun `takes one item from each list in turn`() {
        val result = listOf(listOf("a1", "a2", "a3"), listOf("b1"), listOf("c1", "c2")).interleave()
        assertEquals(listOf("a1", "b1", "c1", "a2", "c2", "a3"), result)
    }

    @Test
    fun `empty input gives empty output`() {
        assertEquals(emptyList<String>(), emptyList<List<String>>().interleave())
    }
}
