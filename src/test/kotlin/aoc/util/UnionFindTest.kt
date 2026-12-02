package aoc.util

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UnionFindTest {
    @Test
    fun `union find tracks distinct elements components and connectivity`() {
        val sets = UnionFind(listOf("a", "b", "c", "d", "a"))
        assertEquals(4, sets.size)
        assertEquals(4, sets.componentCount)
        assertEquals(1, sets.componentSize("a"))
        assertTrue(sets.connected("a", "a"))
        assertFalse(sets.connected("a", "b"))
        assertTrue(sets.union("a", "b"))
        assertTrue(sets.union("c", "d"))
        assertTrue(sets.union("b", "d"))
        assertEquals(1, sets.componentCount)
        assertEquals(4, sets.componentSize("c"))
        assertEquals(sets.find("a"), sets.find("d"))
        assertFalse(sets.union("a", "d"))
        assertFalse(sets.union("c", "c"))
        assertEquals(1, sets.componentCount)
    }

    @Test
    fun `union find supports explicit insertion and rejects unknown elements`() {
        val sets = UnionFind<Int>()
        assertEquals(0, sets.size)
        assertEquals(0, sets.componentCount)
        assertTrue(sets.add(1))
        assertFalse(sets.add(1))
        assertEquals(1, sets.componentCount)
        assertFailsWith<IllegalArgumentException> { sets.find(2) }
        assertFailsWith<IllegalArgumentException> { sets.union(1, 2) }
        assertFailsWith<IllegalArgumentException> { sets.componentSize(2) }
        assertFailsWith<IllegalArgumentException> { sets.connected(1, 2) }
        assertEquals(1, sets.size)
        assertEquals(1, sets.componentSize(1))
    }

    @Test
    fun `union find handles long merge sequences without recursive traversal`() {
        val sets = UnionFind(0..20_000)
        for (node in 1..20_000) sets.union(node - 1, node)
        assertEquals(1, sets.componentCount)
        assertEquals(20_001, sets.componentSize(20_000))
        for (node in 0..20_000) assertTrue(sets.connected(0, node))
    }
}
