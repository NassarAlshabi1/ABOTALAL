package com.example

import com.example.domain.cards.ParallelCard
import com.example.domain.cards.SequentialExtensionResult
import com.example.domain.cards.SequentialExtensionSpec
import com.example.domain.cards.replaceCollidingSequential
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SequentialExtensionTest {

    private fun cards(vararg names: String): List<ParallelCard> =
        names.map { ParallelCard(it, "pw-$it", "pkg") }

    private fun spec(
        next: Long,
        passwordFor: (String) -> String = { "pw-$it" },
    ) = SequentialExtensionSpec(
        prefix = "A", suffix = "Z", nextCandidate = next,
        passwordFor = passwordFor,
    )

    @Test
    fun `no collision returns identical list`() {
        val input = cards("A100Z", "A101Z")
        val result = replaceCollidingSequential(
            input, setOf("A999Z"), spec(next = 102), maxNameLength = 30
        )
        assertTrue(result is SequentialExtensionResult.Success)
        result as SequentialExtensionResult.Success
        assertEquals(0, result.replacedCount)
        assertEquals(input, result.cards)
    }

    @Test
    fun `collision inside range replaced past nominal end in place`() {
        // A101Z already on the router (unused card): replaced by the
        // next free number after the generated range, same index.
        val result = replaceCollidingSequential(
            cards("A100Z", "A101Z", "A102Z"),
            existingNames = setOf("A101Z"),
            spec = spec(next = 103),
            maxNameLength = 30,
        )
        assertTrue(result is SequentialExtensionResult.Success)
        result as SequentialExtensionResult.Success
        assertEquals(1, result.replacedCount)
        assertEquals(
            listOf("A100Z", "A103Z", "A102Z"),
            result.cards.map { it.username }
        )
        assertEquals("pw-A103Z", result.cards[1].password)
        assertEquals("pkg", result.cards[1].profile)
    }

    @Test
    fun `replacement skips existing block beyond the end and batch names`() {
        val result = replaceCollidingSequential(
            cards("A100Z", "A101Z"),
            existingNames = setOf("A100Z", "A101Z", "A102Z", "A103Z"),
            spec = spec(next = 102),
            maxNameLength = 30,
        )
        assertTrue(result is SequentialExtensionResult.Success)
        result as SequentialExtensionResult.Success
        assertEquals(
            listOf("A104Z", "A105Z"),
            result.cards.map { it.username }
        )
    }

    @Test
    fun `password schemes ride the spec`() {
        val sameAsUsername = replaceCollidingSequential(
            cards("A100Z"), setOf("A100Z"),
            spec(next = 101, passwordFor = { it }), maxNameLength = 30,
        ) as SequentialExtensionResult.Success
        assertEquals("A101Z", sameAsUsername.cards[0].password)

        val empty = replaceCollidingSequential(
            cards("A100Z"), setOf("A100Z"),
            spec(next = 101, passwordFor = { "" }), maxNameLength = 30,
        ) as SequentialExtensionResult.Success
        assertEquals("", empty.cards[0].password)
    }

    @Test
    fun `name length limit fails explicitly`() {
        // Crossing a digit boundary with a long prefix exceeds the cap.
        val longSpec = SequentialExtensionSpec(
            prefix = "P".repeat(28), suffix = "", nextCandidate = 1000,
            passwordFor = { "x" },
        )
        val result = replaceCollidingSequential(
            listOf(ParallelCard("P".repeat(28) + "999", "x", "pkg")),
            existingNames = setOf("P".repeat(28) + "999"),
            spec = longSpec,
            maxNameLength = 30,
        )
        assertTrue(result is SequentialExtensionResult.Failure)
    }

    @Test
    fun `number range limit fails explicitly`() {
        val result = replaceCollidingSequential(
            cards("A100Z"), setOf("A100Z"),
            spec(next = Int.MAX_VALUE.toLong() + 1), maxNameLength = 30,
        )
        assertTrue(result is SequentialExtensionResult.Failure)
    }
}
