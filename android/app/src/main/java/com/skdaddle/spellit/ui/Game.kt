package com.skdaddle.spellit.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class Game(
    val id: String,
    val title: String,
    val tagline: String,
    val instructions: String,
) {
    DAILY_BEE(
        "dailyBee", "Daily Bee", "10 new words a day",
        "Ten words, a mix of every challenge — one fresh round each day.",
    ),
    WORD_SCRAMBLE(
        "wordScramble", "Word Scramble", "Unmix the letters",
        "Tap the tiles in the right order to unscramble the word.",
    ),
    MISSING_LETTERS(
        "missingLetters", "Missing Letters", "Fill in the gaps",
        "Some letters are missing. Tap letters from the bank to finish the word.",
    ),
    LISTEN_AND_SPELL(
        "listenAndSpell", "Listen & Spell", "Hear it, spell it",
        "Press the speaker, listen closely, then type the word you hear.",
    ),
    SPOT_THE_WORD(
        "spotTheWord", "Spot the Word", "Find the real one",
        "Read the clue, then tap the one spelling that's really right.",
    ),
    FLASH_SPELL(
        "flashSpell", "Flash Spell", "See it, then spell it",
        "Look closely while the word is showing — then spell it from memory.",
    ),
    FIX_THE_SENTENCE(
        "fixTheSentence", "Fix the Sentence", "Find it, fix it",
        "One word is spelled wrong. Tap it, then type the correct spelling.",
    ),
    ENDING_MACHINE(
        "endingMachine", "Ending Machine", "Add -ing, -ed and more",
        "Add the ending to the word — watch for letters that double, drop, or change!",
    ),
    MINI_CROSSWORD(
        "miniCrossword", "Mini Crossword", "Five words, one grid",
        "Use the clues to fill the grid — words cross and share letters.",
    ),
    WORD_SEARCH(
        "wordSearch", "Word Search", "Find the hidden words",
        "Tap the first letter of a hidden word, then its last letter.",
    ),
    MEMORY_MATCH(
        "memoryMatch", "Memory Match", "Pair word and meaning",
        "Flip two cards at a time to match each word with its clue.",
    ),
    BALLOON_POP(
        "balloonPop", "Balloon Pop", "Save the balloons",
        "Pick letters to spell the hidden word — every wrong guess pops a balloon.",
    );

    val accent: Color
        get() = when (this) {
            DAILY_BEE, MISSING_LETTERS, ENDING_MACHINE -> Palette.Sun
            WORD_SCRAMBLE, FLASH_SPELL -> Palette.Coral
            LISTEN_AND_SPELL, FIX_THE_SENTENCE, MEMORY_MATCH -> Palette.Sky
            SPOT_THE_WORD, MINI_CROSSWORD -> Palette.Leaf
            WORD_SEARCH, BALLOON_POP -> Palette.Grape
        }

    val accentSoft: Color
        get() = when (this) {
            DAILY_BEE, MISSING_LETTERS, ENDING_MACHINE -> Palette.SunSoft
            WORD_SCRAMBLE, FLASH_SPELL -> Palette.CoralSoft
            LISTEN_AND_SPELL, FIX_THE_SENTENCE, MEMORY_MATCH -> Palette.SkySoft
            SPOT_THE_WORD, MINI_CROSSWORD -> Palette.LeafSoft
            WORD_SEARCH, BALLOON_POP -> Palette.GrapeSoft
        }

    val icon: ImageVector
        get() = when (this) {
            DAILY_BEE -> Icons.Filled.LocalFireDepartment
            WORD_SCRAMBLE -> Icons.Filled.Shuffle
            MISSING_LETTERS -> Icons.Filled.Extension
            LISTEN_AND_SPELL -> Icons.AutoMirrored.Filled.VolumeUp
            SPOT_THE_WORD -> Icons.Filled.Search
            FLASH_SPELL -> Icons.Filled.Visibility
            FIX_THE_SENTENCE -> Icons.Filled.Edit
            ENDING_MACHINE -> Icons.Filled.Settings
            MINI_CROSSWORD -> Icons.Filled.GridOn
            WORD_SEARCH -> Icons.Filled.Explore
            MEMORY_MATCH -> Icons.Filled.Psychology
            BALLOON_POP -> Icons.Filled.Celebration
        }

    companion object {
        fun fromId(id: String?): Game? = entries.firstOrNull { it.id == id }
    }
}
