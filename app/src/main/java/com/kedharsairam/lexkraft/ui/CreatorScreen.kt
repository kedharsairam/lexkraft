package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.core.creator.CreatorProfile
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space

/**
 * First-run character setup for the story course (Obsidian grouped style).
 * Every question carries one plain line saying why we ask and what it
 * changes, set as a section footer exactly like native grouped forms.
 * Values feed the story placeholders at course load time.
 */
@Composable
fun CreatorScreen(
    initial: CreatorProfile?,
    onDone: (CreatorProfile) -> Unit,
) {
    val t = LocalInstrument.current
    var name by remember { mutableStateOf(initial?.name ?: "Alex") }
    var city by remember { mutableStateOf(initial?.city ?: "Berlin") }
    var reason by remember { mutableStateOf(initial?.reason ?: "Work") }
    var gender by remember { mutableStateOf(initial?.gender ?: "Female") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.s20),
    ) {
        Spacer(Modifier.height(26.dp))
        Text(
            text = "YOUR STORY",
            color = t.inkMuted,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Who are you in\nthis story?",
            color = t.ink,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.6).sp,
        )
        Text(
            text = "Each choice changes your episodes. One line under each says why we ask. Change anything later in Settings.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 10.dp),
        )

        SectionTitle("Your name")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(t.card),
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = t.accent1,
                    unfocusedBorderColor = t.rule,
                    focusedTextColor = t.ink,
                    unfocusedTextColor = t.ink,
                    focusedLabelColor = t.accent1,
                    unfocusedLabelColor = t.inkMuted,
                    focusedContainerColor = t.card,
                    unfocusedContainerColor = t.card,
                ),
            )
        }
        SectionFooter("Characters use this name in every episode. Spelling it aloud teaches German letter names.")

        SectionTitle("Your city")
        GroupedOptions(
            options = listOf("Berlin", "Munich", "Hamburg", "Vienna", "Zurich"),
            selected = city,
            onSelect = { city = it },
        )
        SectionFooter("Your scenes, offices and travel episodes happen there. City guides and places follow your choice.")

        SectionTitle("Why are you there?")
        GroupedOptions(
            options = listOf("Work", "Study", "Dream move", "Partner or family"),
            selected = reason,
            onSelect = { reason = it },
        )
        SectionFooter("Your goal shapes your episodes and your ending. Work and study get their own scenes.")

        SectionTitle("Gender")
        GroupedOptions(
            options = listOf("Female", "Male"),
            selected = gender,
            onSelect = { gender = it },
        )
        SectionFooter("Pronouns and word forms in your scenes follow this choice.")

        Spacer(Modifier.height(26.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.horizontalGradient(listOf(t.accent1, t.accent2)))
                .clickable {
                    onDone(
                        (initial ?: CreatorProfile()).copy(
                            name = name.trim().ifBlank { "Alex" },
                            city = city,
                            reason = reason,
                            gender = gender,
                        )
                    )
                }
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Begin the story",
                color = t.paper,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(36.dp))
    }
}

@Composable
private fun SectionTitle(text: String) {
    val t = LocalInstrument.current
    Text(
        text = text.uppercase(),
        color = t.inkMuted,
        fontSize = 12.sp,
        letterSpacing = 0.8.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(start = 4.dp, top = 22.dp, bottom = 2.dp),
    )
}

@Composable
private fun SectionFooter(text: String) {
    val t = LocalInstrument.current
    Text(
        text = text,
        color = t.inkMuted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 5.dp),
    )
}

@Composable
private fun GroupedOptions(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    val t = LocalInstrument.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(t.card),
    ) {
        options.forEachIndexed { index, option ->
            val isSelected = option == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (index > 0) Modifier.border(0.5.dp, t.rule) else Modifier
                    )
                    .heightIn(min = 48.dp)
                    .clickable { onSelect(option) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = option,
                    color = t.ink,
                    fontSize = 16.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.weight(1f),
                )
                if (isSelected) {
                    Text(
                        text = "✓",
                        color = t.accent1,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}
