package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument

/** Floating bottom bar (Obsidian v5): four top-level destinations only. */
@Composable
fun BottomTabBar(
    selected: String,
    onHome: () -> Unit,
    onReview: () -> Unit,
    onPhrases: () -> Unit,
    onSettings: () -> Unit,
) {
    val t = LocalInstrument.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(t.card.copy(alpha = 0.94f))
            .border(1.dp, t.rule, RoundedCornerShape(26.dp))
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabItem("⌂", "Home", selected == "home", Modifier.weight(1f)) { onHome() }
        TabItem("↺", "Review", selected == "review", Modifier.weight(1f)) { onReview() }
        TabItem("Aa", "Phrases", selected == "phrases", Modifier.weight(1f)) { onPhrases() }
        Column(
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clickable { onSettings() }
                .padding(top = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GearIcon(20.dp, if (selected == "settings") t.accent1 else t.inkMuted, t.card)
            Text(
                text = "Settings",
                color = if (selected == "settings") t.ink else t.inkMuted,
                fontSize = 11.sp,
                fontWeight = if (selected == "settings") FontWeight.Bold else FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun TabItem(
    glyph: String,
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val t = LocalInstrument.current
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = glyph,
            color = if (selected) t.accent1 else t.inkMuted,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = label,
            color = if (selected) t.ink else t.inkMuted,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
        )
    }
}
