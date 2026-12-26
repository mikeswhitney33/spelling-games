package com.skdaddle.spellit.ui

import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skdaddle.spellit.data.WordData
import com.skdaddle.spellit.engine.BankStore
import com.skdaddle.spellit.engine.ListImport
import com.skdaddle.spellit.model.WordEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val DEFAULT_NAME = "My new list"

/** File providers label CSVs inconsistently, so the reader checks the content. */
private val FILE_TYPES = arrayOf(
    "text/*",
    "application/csv",
    "application/vnd.ms-excel",
    "application/octet-stream",
)

/**
 * Paste or upload words, see what will be added, then save. With a [bankId]
 * the words join that list; without one they start a new list.
 */
@Composable
fun ImportScreen(
    store: BankStore,
    bankId: String?,
    onBack: () -> Unit,
    onImported: (String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val bank = store.customBanks.firstOrNull { it.id == bankId }

    var name by rememberSaveable { mutableStateOf(DEFAULT_NAME) }
    var text by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    // Saving pops this screen; a second tap mid-animation must not save twice.
    var saved by remember { mutableStateOf(false) }

    // Fixed on entry so the preview doesn't empty itself while the screen closes.
    val existing = remember { bank?.entries.orEmpty() }
    val result = remember(text) {
        ListImport.parse(
            text = text,
            existing = existing.map { it.word.lowercase() }.toSet(),
            blocked = WordData.blockedWords.toSet(),
        )
    }

    fun append(added: String) {
        val joined = if (text.isBlank()) added else text.trimEnd() + "\n" + added
        if (joined.length > ListImport.MAX_CHARS) {
            error = "That's too much text for one list. Try a shorter one."
        } else {
            text = joined
            error = null
        }
    }

    val pickFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            when (val file = withContext(Dispatchers.IO) { readFile(context, uri) }) {
                is PickedFile.Loaded -> {
                    append(file.text)
                    if (error == null && name == DEFAULT_NAME && file.name.isNotBlank()) name = file.name
                }
                is PickedFile.Failed -> error = file.message
            }
        }
    }

    val count = result.entries.size
    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Paper)
            .imePadding(),
    ) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back", tint = Palette.Ink)
                }
                Text(
                    if (bank == null) "Paste or upload a list" else "Add to ${bank.displayName}",
                    style = headingStyle(24),
                    color = Palette.Ink,
                )
            }

            if (bank == null) {
                SectionTitle("List name")
                EditorField(value = name, placeholder = "List name") { name = it }
            }

            SectionTitle("Words")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ChunkyButton(
                    text = "Paste",
                    bordered = true,
                    onClick = {
                        val pasted = readClipboard(context)
                        if (pasted.isNullOrBlank()) {
                            error = "There's no text to paste yet. Copy a list first."
                        } else {
                            append(pasted)
                        }
                    },
                )
                ChunkyButton(text = "Choose a file", bordered = true, onClick = { pickFile.launch(FILE_TYPES) })
            }
            WordsField(text) {
                text = it.take(ListImport.MAX_CHARS)
                error = null
            }
            error?.let {
                Text(it, style = headingStyle(13, FontWeight.Medium), color = Palette.Coral)
            }
            Text(
                "Put each word on its own line, or use commas. To add a hint or a sentence, write: friend, someone you like, My friend is nice. Files can be .txt, .csv or .tsv.",
                fontSize = 12.sp,
                color = Palette.MutedInk,
            )

            for (note in importNotes(result)) {
                Text(note, fontSize = 13.sp, color = Palette.MutedInk)
            }

            if (count > 0) {
                SectionTitle("Ready to add ($count)")
                for (entry in result.entries) PreviewRow(entry)
            }
        }
        // Stays above the keyboard instead of scrolling away with the preview.
        ChunkyButton(
            text = if (count == 1) "Add 1 word" else "Add $count words",
            enabled = count > 0 && !saved,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            onClick = {
                saved = true
                val id = if (bank == null) {
                    store.createBank(name = name.trim().ifEmpty { DEFAULT_NAME }, entries = result.entries).id
                } else {
                    store.addWords(result.entries, bank.id)
                    bank.id
                }
                onImported(id)
            },
        )
    }
}

@Composable
private fun WordsField(value: String, onChange: (String) -> Unit) {
    var field by remember { mutableStateOf(TextFieldValue(value, TextRange(value.length))) }
    // Text that arrived by paste or file: keep typing after it, not before it.
    if (field.text != value) field = TextFieldValue(value, TextRange(value.length))
    val shape = RoundedCornerShape(12.dp)
    BasicTextField(
        value = field,
        onValueChange = {
            field = it
            if (it.text != value) onChange(it.text)
        },
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.None,
            autoCorrectEnabled = false,
        ),
        textStyle = TextStyle(fontSize = 15.sp, color = Palette.Ink),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 140.dp, max = 260.dp)
            .background(Color.White, shape)
            .border(2.dp, Palette.SoftBorder, shape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        decorationBox = { inner ->
            if (value.isEmpty()) {
                Text("friend\nbecause\nschool", fontSize = 15.sp, color = Palette.MutedInk.copy(alpha = 0.7f))
            }
            inner()
        },
    )
}

@Composable
private fun PreviewRow(entry: WordEntry) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White, shape)
            .border(2.dp, Palette.SoftBorder, shape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(entry.word, style = headingStyle(15), color = Palette.Ink)
        entry.hint?.let { Text(it, fontSize = 12.sp, color = Palette.MutedInk) }
        entry.sentence?.let {
            Text(it, fontSize = 12.sp, fontStyle = FontStyle.Italic, color = Palette.MutedInk)
        }
    }
}

/** Says what was left out and why, so nothing disappears silently. */
private fun importNotes(result: ListImport.Result): List<String> = buildList {
    fun note(reason: ListImport.SkipReason, lead: String) {
        val texts = result.skipped.filter { it.reason == reason }.map { "“${it.text.take(40)}”" }
        if (texts.isEmpty()) return
        val more = if (texts.size > 5) " and ${texts.size - 5} more" else ""
        add("$lead ${texts.take(5).joinToString(", ")}$more")
    }
    note(ListImport.SkipReason.NOT_A_WORD, "Left out (words are 2–20 letters, no spaces or symbols):")
    note(ListImport.SkipReason.NOT_ALLOWED, "Left out (let's pick different words):")
    note(ListImport.SkipReason.DUPLICATE, "Already in the list:")
    if (result.droppedSentences > 0) {
        add("Sentences left out because they don't use their word exactly once: ${result.droppedSentences}")
    }
    if (result.truncated) add("Only the first ${ListImport.MAX_WORDS} words will be added.")
}

private fun readClipboard(context: Context): String? {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    return clipboard?.primaryClip?.takeIf { it.itemCount > 0 }
        ?.getItemAt(0)?.coerceToText(context)?.toString()
}

private sealed interface PickedFile {
    data class Loaded(val name: String, val text: String) : PickedFile
    data class Failed(val message: String) : PickedFile
}

private fun readFile(context: Context, uri: Uri): PickedFile {
    val unreadable = PickedFile.Failed("That file couldn't be read. Try a .txt or .csv file, or paste the words.")
    return try {
        // Bytes outnumber characters, so leave room for UTF-16 files.
        val limit = ListImport.MAX_CHARS * 2 + 2
        val bytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArray(limit + 1)
            var size = 0
            while (size < buffer.size) {
                val read = input.read(buffer, size, buffer.size - size)
                if (read < 0) break
                size += read
            }
            buffer.copyOf(size)
        } ?: return unreadable
        if (bytes.size > limit) return PickedFile.Failed("That file is too big for one list. Try a shorter one.")
        val text = ListImport.decode(bytes) ?: return unreadable
        PickedFile.Loaded(displayName(context, uri), text)
    } catch (_: Exception) {
        // Providers throw their own unchecked errors for missing or offline files.
        unreadable
    }
}

/** The file's name without its extension. */
private fun displayName(context: Context, uri: Uri): String =
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
        ?.use { if (it.moveToFirst()) it.getString(0) else null }
        .orEmpty()
        .substringBeforeLast('.')
