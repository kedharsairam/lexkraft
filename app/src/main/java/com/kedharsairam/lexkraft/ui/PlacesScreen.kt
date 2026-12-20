package com.kedharsairam.lexkraft.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.audio.Speaker
import com.kedharsairam.lexkraft.core.content.CourseDoc
import com.kedharsairam.lexkraft.core.content.TableBlock
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.Space
import org.json.JSONObject

private data class HeritagePlace(val germanName: String, val officialName: String, val meta: String)

/**
 * Place discoveries: your story city first, with every episode
 * that names it, then the German-speaking heritage places under
 * their German names (the curated names from the bundled
 * heritage data). Tap a place to hear its German name.
 */
@Composable
fun PlacesScreen(course: CourseDoc, speaker: Speaker?, homeCity: String?, onBack: () -> Unit) {
    val t = LocalInstrument.current
    val context = LocalContext.current
    val cityEpisodes = remember(course, homeCity) {
        if (homeCity.isNullOrBlank()) {
            emptyList<Int>() to ""
        } else {
            val hits = buildList {
                course.units.forEach { unit ->
                    unit.leaves.forEach { leaf ->
                        leaf.blocks.filterIsInstance<TableBlock>().forEach { block ->
                            if (!block.dialog) return@forEach
                            val hasSpeakerCol = block.header.firstOrNull()?.isBlank() == true
                            val targetCol = if (hasSpeakerCol) 1 else 0
                            block.rows.forEach { row ->
                                val german = row.getOrNull(targetCol)?.trim().orEmpty()
                                    .replace("`", "").replace("**", "")
                                if (homeCity in german) add(unit.number to german)
                            }
                        }
                    }
                }
            }
            hits.map { it.first }.distinct().sorted() to hits.firstOrNull()?.second.orEmpty()
        }
    }
    val heritagePlaces = remember {
        runCatching {
            val raw = context.assets.open("data/unesco.json").bufferedReader().use { it.readText() }
            val arr = JSONObject(raw).getJSONArray("sites")
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val germanName = o.optString("germanName")
                    if (germanName.isNotBlank()) {
                        add(
                            HeritagePlace(
                                germanName = germanName,
                                officialName = o.optString("name"),
                                meta = "${o.optString("countries")} · ${o.optInt("year")}",
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(t.paper)
            .systemBarsPadding()
            .padding(horizontal = Space.s20),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .clickable { onBack() }
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("‹", color = t.ink, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Settings", color = t.accent1, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = "YOUR CITY AND BEYOND",
            color = t.accent1,
            fontSize = 12.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = "Place discoveries",
            color = t.ink,
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = "Your city as the story names it, then the heritage places worth knowing by their German names. Tap to hear.",
            color = t.inkMuted,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            modifier = Modifier.padding(top = 6.dp),
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(bottom = 96.dp),
        ) {
            if (!homeCity.isNullOrBlank() && cityEpisodes.first.isNotEmpty()) {
                item(key = "city") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(t.card)
                            .border(1.dp, t.accent1, RoundedCornerShape(16.dp))
                            .clickable { speaker?.speak(homeCity) }
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                    ) {
                        Text(homeCity, color = t.ink, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = cityEpisodes.first.joinToString(", ") { "Episode $it" },
                            color = t.accent1,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 3.dp),
                        )
                        if (cityEpisodes.second.isNotBlank()) {
                            Text(
                                cityEpisodes.second,
                                color = t.inkMuted,
                                fontSize = 13.5.sp,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(top = 5.dp),
                            )
                        }
                        Text(
                            text = "Your city in the story",
                            color = t.inkMuted,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 5.dp),
                        )
                    }
                }
            }
            item(key = "heritage-header") {
                Text(
                    text = "HERITAGE PLACES IN GERMAN",
                    color = t.accent1,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 10.dp),
                )
            }
            items(heritagePlaces, key = { it.germanName }) { place ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(t.card)
                        .border(1.dp, t.rule, RoundedCornerShape(16.dp))
                        .clickable { speaker?.speak(place.germanName) }
                        .padding(horizontal = 16.dp, vertical = 13.dp),
                ) {
                    Text(place.germanName, color = t.ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text(
                        place.meta,
                        color = t.accent1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 3.dp),
                    )
                    if (place.officialName.isNotBlank() && place.officialName != place.germanName) {
                        Text(
                            place.officialName,
                            color = t.inkMuted,
                            fontSize = 12.5.sp,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                }
            }
        }
    }
}
