package com.skdaddle.spellit.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skdaddle.spellit.model.GradeBand

private val heroTiles = listOf(
    Triple("S", Palette.CoralSoft, -6f), Triple("P", Palette.SunSoft, 3f),
    Triple("E", Palette.LeafSoft, -2f), Triple("L", Palette.SkySoft, 6f),
    Triple("L", Color.White, -3f), Triple("I", Palette.SunSoft, 2f),
    Triple("N", Palette.CoralSoft, -3f), Triple("G", Palette.LeafSoft, 6f),
)

@Composable
fun HomeScreen(
    onOpenGame: (Game) -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Paper)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Filled.Settings, contentDescription = "Word lists", tint = Palette.Ink)
            }
        }

        // Hero
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Always one row: the tiles get smaller on narrow phones.
            BoxWithConstraints {
                val gap = 5.dp
                val side = minOf(TileSize.SM.side, (maxWidth - gap * (heroTiles.size - 1)) / heroTiles.size)
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    for ((letter, color, tilt) in heroTiles) {
                        Tile(
                            letter = letter,
                            size = TileSize.of(side),
                            fill = color,
                            modifier = Modifier.rotate(tilt),
                        )
                    }
                }
            }
            Text(
                "Practice that feels like recess.",
                style = headingStyle(28),
                color = Palette.Ink,
                textAlign = TextAlign.Center,
            )
            Text(
                "Twelve quick games, four levels — from first words like cat to champion stumpers like mischievous.",
                fontSize = 15.sp,
                color = Palette.MutedInk,
                textAlign = TextAlign.Center,
            )
        }

        // Games grid, two columns
        Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
            for (rowGames in Game.entries.chunked(2)) {
                Row(
                    Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    for (game in rowGames) {
                        GameTile(
                            game = game,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onOpenGame(game) },
                        )
                    }
                    if (rowGames.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        // Levels
        Column(
            Modifier
                .fillMaxWidth()
                .background(Palette.SecondaryBg, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("A level for every speller", style = headingStyle(20), color = Palette.Ink)
            Text(
                "Change your level any time from inside a game — your pick is remembered.",
                fontSize = 13.sp,
                color = Palette.MutedInk,
            )
            for (band in GradeBand.entries) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .width(48.dp)
                            .height(34.dp)
                            .background(Palette.SunSoft, RoundedCornerShape(10.dp))
                            .border(2.5.dp, Palette.Ink, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(band.short, style = headingStyle(14), color = Palette.Ink)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(band.label, style = headingStyle(15), color = Palette.Ink)
                        Text(band.blurb, fontSize = 12.sp, color = Palette.MutedInk)
                    }
                }
            }
        }
    }
}

/** A game on the home screen: a picture of how it plays, its name, one line. */
@Composable
private fun GameTile(
    game: Game,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (pressed) 3f else 0f,
        animationSpec = tween(durationMillis = 120),
        label = "gameTilePress",
    )
    Box(modifier.offset { IntOffset(0, press.dp.roundToPx()) }) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .background(Palette.Ink, shape),
        )
        Column(
            Modifier
                .fillMaxSize()
                .border(2.5.dp, Palette.Ink, shape)
                // Kept inside the outline, so no white shows between it and the shadow.
                .padding(1.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(Color.White)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = onClick,
                ),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(game.accentSoft),
                contentAlignment = Alignment.Center,
            ) {
                GamePicture(game, Modifier.padding(horizontal = 8.dp))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(Palette.Ink),
            )
            Column(
                Modifier.padding(start = 12.dp, end = 12.dp, top = 9.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                OneLineText(game.title, 16, 13, FontWeight.Bold, Palette.Ink)
                OneLineText(game.tagline, 13, 10, FontWeight.Medium, Palette.CaptionInk)
            }
        }
    }
}

/**
 * One line that follows the system text size as far as it fits, then shrinks
 * instead of wrapping. [minSize] is the smallest it gets, whatever that setting.
 */
@Composable
private fun OneLineText(text: String, size: Int, minSize: Int, weight: FontWeight, color: Color) {
    val floor = minOf(minSize / LocalDensity.current.fontScale, size.toFloat())
    BasicText(
        text,
        style = headingStyle(size, weight).copy(color = color),
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(minFontSize = floor.sp, maxFontSize = size.sp),
    )
}
