package com.skdaddle.spellit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skdaddle.spellit.data.PrivacyPolicy

/** The full policy as text, so reading it never sends a child to a website. */
@Composable
fun PrivacyPolicyScreen(onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Paper)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "back", tint = Palette.Ink)
            }
            Text("Privacy policy", style = headingStyle(24), color = Palette.Ink)
        }
        Text("Last updated ${PrivacyPolicy.UPDATED}", fontSize = 13.sp, color = Palette.MutedInk)
        Paragraph(PrivacyPolicy.INTRO)
        for (section in PrivacyPolicy.sections) {
            Text(
                section.title,
                style = headingStyle(19),
                color = Palette.Ink,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { heading() },
            )
            for (paragraph in section.paragraphs) Paragraph(paragraph)
        }
    }
}

@Composable
private fun Paragraph(text: String) {
    Text(text, fontSize = 16.sp, lineHeight = 23.sp, color = Palette.Ink)
}
