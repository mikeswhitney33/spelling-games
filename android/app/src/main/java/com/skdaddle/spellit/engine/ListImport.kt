package com.skdaddle.spellit.engine

import com.skdaddle.spellit.model.WordEntry
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.nio.charset.Charset

/**
 * Turns pasted or uploaded text into word-list entries. Mirrors
 * ios/SpellIt/Engine/ListImport.swift; both are tested against
 * testdata/list-import-cases.json, so change them together.
 */
object ListImport {
    const val MAX_CHARS = 100_000
    const val MAX_WORDS = 500

    enum class SkipReason { NOT_A_WORD, NOT_ALLOWED, DUPLICATE }

    data class Skipped(val text: String, val reason: SkipReason)

    data class Result(
        val entries: List<WordEntry>,
        val skipped: List<Skipped>,
        /** Sentences left out because they don't use their word exactly once. */
        val droppedSentences: Int,
        /** True when the text held more than [MAX_WORDS] usable words. */
        val truncated: Boolean,
    )

    fun parse(text: String, existing: Set<String>, blocked: Set<String>): Result {
        val lines = normalize(text)
        val collector = Collector(existing, blocked)

        val header = lines.firstOrNull()?.let(::readHeader)
        if (header != null) {
            for (line in lines.drop(1)) header.read(line, collector)
            return collector.result()
        }

        val rows = lines.map { readLine(it) }
        // "cat dog fish" only means three words when nothing in the text is
        // laid out more clearly; otherwise it's a title or an instruction.
        val onlyPhrases = rows.none { it is Row.Entry || (it is Row.Words && it.cells.any(::isWord)) }
        for (row in rows) {
            when (row) {
                is Row.Entry -> collector.add(row.word, row.hint, row.sentence)
                is Row.Words -> row.cells.forEach { collector.add(it) }
                is Row.Phrase ->
                    if (onlyPhrases && row.splittable) {
                        row.text.split(" ").forEach { collector.add(it) }
                    } else {
                        collector.skip(row.text, SkipReason.NOT_A_WORD)
                    }
            }
        }
        return collector.result()
    }

    /** Decodes a text file, or returns null when it isn't text. */
    fun decode(bytes: ByteArray): String? {
        val text = when {
            bytes.startsWith(0xFF, 0xFE) || bytes.startsWith(0xFE, 0xFF) -> String(bytes, Charsets.UTF_16)
            else -> try {
                Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
            } catch (_: CharacterCodingException) {
                // Older Excel versions save CSVs in the Windows code page.
                String(bytes, Charset.forName("windows-1252"))
            }
        }
        val isBinary = text.startsWith("%PDF") || text.any { it.code < 32 && it !in "\t\n\r\u000B\u000C" }
        return if (isBinary) null else text
    }

    private fun ByteArray.startsWith(first: Int, second: Int) =
        size >= 2 && this[0] == first.toByte() && this[1] == second.toByte()

    // Reading lines

    private sealed interface Row {
        data class Entry(val word: String, val hint: String?, val sentence: String?) : Row
        data class Words(val cells: List<String>) : Row
        data class Phrase(val text: String, val splittable: Boolean = true) : Row
    }

    private fun normalize(text: String): List<String> =
        text
            .replace("\r\n", "\n")
            .replace(Regex("[\r\u000B\u000C\u2028\u2029]"), "\n")
            .replace(Regex("[\uFEFF\u200B\u00AD]"), "")
            .replace('\u00A0', ' ')
            .split("\n")
            .flatMap(::splitNumbered)
            .filter { line -> line.any { it.isLetterOrDigit() } }

    /** "1. cat 2. dog 3. sun" on one line is really three lines. */
    private fun splitNumbered(line: String): List<String> =
        if (Regex("^\\s*[0-9]{1,3}[.)]").containsMatchIn(line) && '\t' !in line) {
            line.split(Regex("\\s+(?=[0-9]{1,3}[.)]\\s*[A-Za-z])"))
        } else {
            listOf(line)
        }

    private fun readLine(raw: String): Row {
        val line = stripMarker(raw)
        if ('\t' in line) return readCells(line.split("\t").map(::unquote))

        val comma = line.indexOfFirst { it == ',' || it == ';' }
        val separator = Regex("\\s[-–—=]\\s|\\s?:\\s").find(line)
        if (separator != null && (comma < 0 || separator.range.first < comma)) {
            val left = cleanWord(line.substring(0, separator.range.first))
            val right = unquote(line.substring(separator.range.last + 1))
            val isLabel = left.lowercase() in LIST_LABELS || !isWord(left)
            when {
                // "Name: ______" and "Date: 12/26"
                right.none { it.isLetter() } -> return Row.Phrase(line, splittable = false)
                // "Spelling words: cat, dog, sun"
                isLabel && right.any { it == ',' || it == ';' } -> return readLine(right)
                isLabel -> return Row.Phrase(line)
                else -> return describe(left, listOf(right))
            }
        }

        if (comma >= 0) return readCells(splitCells(line, line[comma]))
        val columns = line.split(Regex(" {2,}"))
        if (columns.size > 1) return readCells(columns)
        return if (' ' in line) Row.Phrase(line) else Row.Words(listOf(cleanWord(line)))
    }

    private fun readCells(raw: List<String>): Row {
        val cells = raw.map { it.trim() }.filter { cell -> cell.any { it.isLetter() } }
        if (cells.isEmpty()) return Row.Words(emptyList())
        val first = cleanWord(stripMarker(cells[0]))
        val rest = cells.drop(1)
        // A clue or sentence reads as several words; a neighbouring list word
        // doesn't. "dog, ice cream, cat" stays a list.
        val describesFirst = rest.any { wordCount(it) >= 3 } ||
            (rest.size == 1 && wordCount(rest[0]) == 2)
        return if (isWord(first) && describesFirst) {
            describe(first, rest)
        } else {
            Row.Words(cells.map { cleanWord(stripMarker(it)) })
        }
    }

    /** Works out which of a word's extra cells is its sentence. */
    private fun describe(word: String, rest: List<String>): Row.Entry {
        val sentence = rest.indexOfLast { wordCount(it) >= 3 && sentenceUsesWordOnce(word, it) }
        val hint = rest.filterIndexed { index, _ -> index != sentence }.joinToString(", ")
        return Row.Entry(word, hint, rest.getOrNull(sentence))
    }

    /** Splits a CSV line, honouring quoted cells and doubled quotes. */
    private fun splitCells(line: String, delimiter: Char): List<String> {
        val cells = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                quoted && c == '"' && line.getOrNull(i + 1) == '"' -> {
                    cell.append('"')
                    i++
                }
                quoted && c == '"' -> quoted = false
                !quoted && c == '"' && cell.isBlank() && line.indexOf('"', i + 1) > 0 -> {
                    cell.clear()
                    quoted = true
                }
                !quoted && c == delimiter -> {
                    cells += cell.toString().trim()
                    cell.clear()
                }
                else -> cell.append(c)
            }
            i++
        }
        cells += cell.toString().trim()
        return cells
    }

    // Spreadsheets with a header row

    private class Header(
        private val delimiter: Char,
        private val word: Int,
        private val hint: Int?,
        private val sentence: Int?,
    ) {
        fun read(line: String, collector: Collector) {
            val cells = splitCells(line, delimiter)
            val cell = cells.getOrNull(word)?.ifEmpty { null } ?: return
            collector.add(
                cleanWord(stripMarker(cell)),
                hint?.let(cells::getOrNull),
                sentence?.let(cells::getOrNull),
            )
        }
    }

    private fun readHeader(line: String): Header? {
        val delimiter = line.firstOrNull { it == '\t' || it == ',' || it == ';' } ?: return null
        val names = splitCells(line, delimiter).map { it.lowercase() }
        fun column(options: Set<String>) = names.indexOfFirst { it in options }.takeIf { it >= 0 }
        val word = column(WORD_COLUMNS) ?: return null
        val hint = column(HINT_COLUMNS)
        val sentence = column(SENTENCE_COLUMNS)
        if (hint == null && sentence == null && column(NUMBER_COLUMNS) == null) return null
        return Header(delimiter, word, hint, sentence)
    }

    private val WORD_COLUMNS = setOf("word", "words", "spelling", "spelling word", "spelling words")
    private val HINT_COLUMNS = setOf("hint", "hints", "clue", "clues", "definition", "definitions", "meaning")
    private val SENTENCE_COLUMNS = setOf("sentence", "sentences", "example", "example sentence")
    private val NUMBER_COLUMNS = setOf("#", "no", "no.", "number")
    private val LIST_LABELS = setOf("word", "words", "list", "spelling")

    // Text helpers

    /** Drops a leading bullet or number: "- cat", "1. cat", "(2) cat", "3 cat". */
    private fun stripMarker(text: String): String =
        text.trim()
            .replace(Regex("^[-*•◦▪‣·–—☐□✓✔>]+\\s*"), "")
            .replace(Regex("^(\\([0-9]{1,3}\\)|[0-9]{1,3}[.):]|[0-9]{1,3}(?=\\s))\\s*"), "")

    private fun unquote(text: String): String {
        val trimmed = text.trim()
        return if (trimmed.length >= 2 && trimmed.first() == '"' && trimmed.last() == '"') {
            trimmed.substring(1, trimmed.length - 1).replace("\"\"", "\"")
        } else {
            trimmed
        }
    }

    private fun cleanWord(text: String): String = text.trim { !it.isLetterOrDigit() }

    fun isWord(text: String): Boolean =
        text.length in 2..20 && text.all { it in 'a'..'z' || it in 'A'..'Z' }

    private fun wordCount(text: String): Int =
        text.split(" ").count { part -> part.any { it.isLetter() } }

    private class Collector(private val existing: Set<String>, private val blocked: Set<String>) {
        private val entries = LinkedHashMap<String, WordEntry>()
        private val skipped = LinkedHashSet<Skipped>()
        private var droppedSentences = 0
        private var truncated = false

        fun skip(text: String, reason: SkipReason) {
            if (text.isNotEmpty()) skipped += Skipped(text, reason)
        }

        fun add(raw: String, hint: String? = null, sentence: String? = null) {
            val text = cleanWord(raw)
            val word = text.lowercase()
            when {
                !isWord(text) -> skip(text, SkipReason.NOT_A_WORD)
                word in blocked -> skip(word, SkipReason.NOT_ALLOWED)
                word in existing || word in entries -> skip(word, SkipReason.DUPLICATE)
                entries.size >= MAX_WORDS -> truncated = true
                else -> {
                    val cleanSentence = tidy(sentence)
                    val usable = cleanSentence?.takeIf { sentenceUsesWordOnce(word, it) }
                    if (cleanSentence != null && usable == null) droppedSentences++
                    entries[word] = WordEntry(word, tidy(hint), usable)
                }
            }
        }

        private fun tidy(text: String?): String? =
            text?.trim()?.replace(Regex("\\s+"), " ")?.takeIf { t -> t.any { it.isLetter() } }

        fun result() = Result(entries.values.toList(), skipped.toList(), droppedSentences, truncated)
    }
}

/**
 * Tokenizes exactly like Fix the Sentence, so "well-known" never counts
 * as "well".
 */
fun sentenceUsesWordOnce(word: String, sentence: String): Boolean {
    fun isWordChar(c: Char) = c.isLetter() || c == '\''
    val cores = sentence.split(" ").map { raw ->
        val prefix = raw.takeWhile { !isWordChar(it) }
        val suffix = raw.reversed().takeWhile { !isWordChar(it) }.reversed()
        raw.drop(prefix.length).dropLast(suffix.length)
    }
    return cores.count { it.lowercase() == word.lowercase() } == 1
}
