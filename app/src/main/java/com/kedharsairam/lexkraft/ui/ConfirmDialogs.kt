package com.kedharsairam.lexkraft.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.unit.sp
import com.kedharsairam.lexkraft.ui.theme.LocalInstrument
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator

@Composable
internal fun ResetProgressRow(onResetProgress: () -> Unit) {
    val t = LocalInstrument.current
    var confirm by remember { mutableStateOf(false) }
    val resetRowInteraction = remember { MutableInteractionSource() }
    val resetRowPressed by resetRowInteraction.collectIsPressedAsState()
    val resetRowScale by animateFloatAsState(
        targetValue = if (resetRowPressed) 0.98f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
        label = "resetRowPress",
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
    ) {
        Text("Reset progress", color = t.danger, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Text(
            text = "Delete all learning progress",
            color = t.inkMuted,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 2.dp),
        )
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .graphicsLayer {
                    scaleX = resetRowScale
                    scaleY = resetRowScale
                }
                .clip(RoundedCornerShape(999.dp))
                .border(1.dp, t.danger, RoundedCornerShape(999.dp))
                .clickable(interactionSource = resetRowInteraction, indication = null) { confirm = true },
            contentAlignment = Alignment.Center,
        ) {
            Text("Reset progress", color = t.danger, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
    if (confirm) {
        ConfirmDialog(
            title = "Reset all progress?",
            body = "This permanently deletes your learning progress on this device. This can't be undone.",
            confirmLabel = "Reset progress",
            confirmBrush = Brush.horizontalGradient(listOf(t.danger, t.danger)),
            onDismiss = { confirm = false },
            onConfirm = {
                confirm = false
                onResetProgress()
            },
        )
    }
}

@Composable
internal fun ExitConfirmDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    val t = LocalInstrument.current
    ConfirmDialog(
        title = "Exit LexKraft?",
        body = "Your progress and settings are saved on this device. " +
            "Closing the app will not delete anything.",
        confirmLabel = "Exit",
        confirmBrush = Brush.horizontalGradient(listOf(t.accent1, t.accent2)),
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    confirmBrush: Brush,
    cancelLabel: String? = "Cancel",
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val t = LocalInstrument.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = title,
                color = t.ink,
                fontSize = 17.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = body,
                color = t.inkMuted,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(20.dp))
            val cancelInteraction = remember { MutableInteractionSource() }
            val cancelPressed by cancelInteraction.collectIsPressedAsState()
            val cancelScale by animateFloatAsState(
                targetValue = if (cancelPressed) 0.98f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "cancelPress",
            )
            val confirmInteraction = remember { MutableInteractionSource() }
            val confirmPressed by confirmInteraction.collectIsPressedAsState()
            val confirmScale by animateFloatAsState(
                targetValue = if (confirmPressed) 0.98f else 1f,
                animationSpec = spring(dampingRatio = 0.55f, stiffness = 420f),
                label = "confirmPress",
            )
            if (cancelLabel != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .graphicsLayer {
                            scaleX = cancelScale
                            scaleY = cancelScale
                        }
                        .clip(RoundedCornerShape(999.dp))
                        .border(1.dp, t.rule, RoundedCornerShape(999.dp))
                        .clickable(interactionSource = cancelInteraction, indication = null) { onDismiss() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(cancelLabel, color = t.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(10.dp))
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .graphicsLayer {
                        scaleX = confirmScale
                        scaleY = confirmScale
                    }
                    .clip(RoundedCornerShape(999.dp))
                    .background(confirmBrush)
                    .clickable(interactionSource = confirmInteraction, indication = null) { onConfirm() },
                contentAlignment = Alignment.Center,
            ) {
                Text(confirmLabel, color = t.onAccent, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

/** Non-dismissable-while-running progress card for the update check. */
@Composable
internal fun CheckingUpdatesDialog(onDismiss: () -> Unit) {
    val t = LocalInstrument.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(t.card)
                .border(1.dp, t.rule, RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(36.dp),
                color = t.accent1,
                strokeWidth = 3.dp,
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Checking for updates...",
                color = t.ink,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Asking GitHub for the latest release.",
                color = t.inkMuted,
                fontSize = 12.5.sp,
                lineHeight = 17.sp,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Result card for a finished update check, in the shared dialog language. */
@Composable
internal fun UpdateInfoDialog(
    title: String,
    body: String,
    confirmLabel: String,
    showCancel: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    val t = LocalInstrument.current
    ConfirmDialog(
        title = title,
        body = body,
        confirmLabel = confirmLabel,
        confirmBrush = Brush.horizontalGradient(listOf(t.accent1, t.accent2)),
        cancelLabel = if (showCancel) "Cancel" else null,
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}
