package com.kedharsairam.lexkraft.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import com.kedharsairam.lexkraft.ui.theme.LocalReducedMotion

@Composable
internal fun TrailSection(
    units: List<com.kedharsairam.lexkraft.core.content.UnitDoc>,
    done: Set<String>,
    totalUnits: Int,
    t: com.kedharsairam.lexkraft.ui.theme.Instrument,
    onOpenUnit: (unitIndex: Int, leafIndex: Int) -> Unit,
) {
    // Left rail trail: fixed track at node centres, equal 84dp
    // pitch. Solid through completed units and proportionally
    // into the current unit's segment; dotted beyond.
    val doneCounts = units.map { u ->
        (1..u.leaves.size).count { done.contains("${u.id}:$it") }
    }
    val firstIncompleteIdx = units.indexOfFirst { doneCounts[units.indexOf(it)] < it.leaves.size }
    val centersDp = mutableListOf<Float>()
    run {
        var y = 0f
        var lastSt: String? = null
        for (u in units) {
            if (u.station != lastSt) {
                y += 36f
                lastSt = u.station
            }
            centersDp.add(y + 42f)
            y += 84f
        }
        centersDp.add(y + 42f)
    }
    val pointYDp: Float = when {
        units.isEmpty() -> centersDp[0]
        firstIncompleteIdx < 0 -> centersDp[centersDp.lastIndex - 1]
        else -> {
            val c = centersDp[firstIncompleteIdx]
            val next = centersDp[firstIncompleteIdx + 1]
            val frac = doneCounts[firstIncompleteIdx].toFloat() / units[firstIncompleteIdx].leaves.size.toFloat()
            c + frac * (next - c)
        }
    }
    Box {
        Canvas(Modifier.matchParentSize()) {
            // Designed timeline: the progress line runs down
            // the left side and the unit circles sit to its
            // right, beside the line, never centred on it or
            // overlapped by it. Rail at x=12dp: a uniform
            // 12dp gap from line stroke to every disc edge
            // (left edge 26dp; the current node's ring sits
            // on its disc, so no node protrudes closer).
            // Solid from the first node centre to the
            // progress point, dotted beyond to the last.
            val x = 12.dp.toPx()
            val first = centersDp.first().dp.toPx()
            val last = centersDp.last().dp.toPx()
            val point = pointYDp.dp.toPx()
            if (point > first) {
                drawLine(t.accent1, Offset(x, first), Offset(x, point), strokeWidth = 3.dp.toPx(), cap = StrokeCap.Round)
            }
            var dy = maxOf(point, first)
            while (dy <= last) {
                drawCircle(t.inkMuted.copy(alpha = 0.55f), radius = 1.6.dp.toPx(), center = Offset(x, dy))
                dy += 11.dp.toPx()
            }
            drawCircle(t.paper, radius = 5.dp.toPx(), center = Offset(x, point))
            drawCircle(t.accent1, radius = 5.dp.toPx(), center = Offset(x, point), style = Stroke(width = 2.dp.toPx()))
            drawCircle(t.accent1, radius = 2.5.dp.toPx(), center = Offset(x, point))
        }
        Column {
            var lastStation: String? = null
            units.forEachIndexed { index, unit ->
                if (unit.station != lastStation) {
                    lastStation = unit.station
                    // Station titles align to the circles'
                    // left edge (26dp), clear of the rail at
                    // x=12dp, the line never crosses the text
                    // at station boundaries.
                    Box(
                        Modifier.padding(start = 26.dp).height(36.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(
                            text = "STATION ${unit.station}",
                            color = t.accent1,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                        )
                    }
                }
                val totalLeaves = unit.leaves.size
                val doneCount = doneCounts[index]
                val nextLeaf = (1..totalLeaves).firstOrNull { !done.contains("${unit.id}:$it") } ?: totalLeaves
                val state = when {
                    doneCount == totalLeaves -> NodeState.Done
                    index == firstIncompleteIdx -> NodeState.Now
                    else -> NodeState.Todo
                }
                TrailRow(
                    entranceIndex = index,
                    number = unit.number,
                    title = unit.title,
                    meta = "${unit.targetMinutes} min · $doneCount/$totalLeaves",
                    state = state,
                    kicker = if (index == firstIncompleteIdx) "UP NEXT" else null,
                    onClick = { onOpenUnit(index, nextLeaf) },
                )
            }
            if (units.isNotEmpty() && units.size < totalUnits) {
                TrailRow(
                    entranceIndex = units.size,
                    number = units.size + 1,
                    title = "Next station",
                    meta = "not yet authored",
                    state = NodeState.Todo,
                    kicker = null,
                    onClick = null,
                )
            }
        }
    }
}

private enum class NodeState { Done, Now, Todo }

@Composable
private fun TrailRow(
    entranceIndex: Int,
    number: Int,
    title: String,
    meta: String,
    state: NodeState,
    kicker: String?,
    onClick: (() -> Unit)?,
) {
    val t = LocalInstrument.current
    val reducedMotion = LocalReducedMotion.current
    val enter = remember(number) { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(number) {
        if (!reducedMotion) {
            kotlinx.coroutines.delay(minOf(entranceIndex * 30, 300).toLong())
            enter.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .graphicsLayer {
                alpha = enter.value
                translationY = (1f - enter.value) * 14.dp.toPx()
            }
            .then(
                if (onClick != null) {
                    Modifier.semantics(mergeDescendants = true) {
                        contentDescription = "$title. $meta"
                    }
                } else {
                    Modifier
                }
            )
            .let { if (onClick != null) it.clickable { onClick() } else it },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width(22.dp))
        TrailNode(number, state)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            if (kicker != null) {
                Text(
                    text = kicker,
                    color = t.accent1,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(2.dp))
            }
            Text(
                text = title,
                color = t.ink,
                fontSize = 16.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = meta,
                color = t.inkMuted,
                fontSize = 12.sp,
                style = androidx.compose.ui.text.TextStyle(
                    textDirection = androidx.compose.ui.text.style.TextDirection.Ltr
                ),
            )
        }
    }
}

@Composable
private fun TrailNode(
    number: Int,
    state: NodeState,
) {
    val t = LocalInstrument.current
    Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) {
        when (state) {
            NodeState.Done -> Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(t.accent1, t.accent2))),
                contentAlignment = Alignment.Center,
            ) {
                CheckMarkIcon(24.dp, t.onAccent)
            }
            NodeState.Now -> Box(
                // Ring sits on the disc's own edge (56dp, same as
                // every other node) so all circles present the same
                // left edge to the rail at a uniform gap.
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(t.accent1, t.accent2)))
                    .border(2.dp, t.accent1.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    color = t.onAccent,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
            NodeState.Todo -> Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(t.card)
                    .border(2.dp, t.rule, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    color = t.inkMuted,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}
