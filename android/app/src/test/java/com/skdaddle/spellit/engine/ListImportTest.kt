package com.skdaddle.spellit.engine

import com.skdaddle.spellit.data.WordData
import com.skdaddle.spellit.model.WordEntry
import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListImportTest {
    @Serializable
    private data class SkippedCase(val text: String, val reason: String)

    @Serializable
    private data class Case(
        val name: String,
        val text: String,
        val existing: List<String>,
        val entries: List<WordEntry>,
        val skipped: List<SkippedCase>,
        val droppedSentences: Int,
    )

    private val reasons = mapOf(
        "notAWord" to ListImport.SkipReason.NOT_A_WORD,
        "notAllowed" to ListImport.SkipReason.NOT_ALLOWED,
        "duplicate" to ListImport.SkipReason.DUPLICATE,
    )

    private fun parse(text: String, existing: Set<String> = emptySet()) =
        ListImport.parse(text, existing, WordData.blockedWords.toSet())

    /** The same cases run against the Swift importer in SpellItTests. */
    @Test
    fun matchesSharedCases() {
        val cases = Json.decodeFromString<List<Case>>(
            File("../../testdata/list-import-cases.json").readText(),
        )
        assertTrue(cases.isNotEmpty())
        for (case in cases) {
            val result = parse(case.text, case.existing.toSet())
            assertEquals(case.name, case.entries, result.entries)
            assertEquals(
                case.name,
                case.skipped.map { ListImport.Skipped(it.text, reasons.getValue(it.reason)) },
                result.skipped,
            )
            assertEquals(case.name, case.droppedSentences, result.droppedSentences)
        }
    }

    @Test
    fun stopsAtTheWordLimit() {
        val words = ('a'..'z').flatMap { a -> ('a'..'z').map { b -> "zz$a$b" } }
        val result = parse(words.joinToString("\n"))
        assertEquals(ListImport.MAX_WORDS, result.entries.size)
        assertTrue(result.truncated)
    }

    @Test
    fun decodesCommonTextFiles() {
        assertEquals("café", ListImport.decode("café".toByteArray()))
        assertEquals("café", ListImport.decode("café".toByteArray(charset("windows-1252"))))
        assertEquals("cat", ListImport.decode("cat".toByteArray(Charsets.UTF_16))?.trim('\uFEFF'))
        assertNull(ListImport.decode(byteArrayOf(0x50, 0x4B, 3, 4, 0, 0)))
        assertNull(ListImport.decode("%PDF-1.7".toByteArray()))
    }
}
