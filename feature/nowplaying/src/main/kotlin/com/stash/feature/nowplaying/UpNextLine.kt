package com.stash.feature.nowplaying

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.stash.feature.nowplaying.ui.LocalNpSpacing
import com.stash.feature.nowplaying.ui.npInk

@Composable
internal fun UpNextLine(
    peek: UpNextPeek?,
    inRoom: Boolean,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalNpSpacing.current
    val height = spacing.upNextHeight.dp

    if (peek == null) {
        Box(modifier = modifier.fillMaxWidth().height(height))
        return
    }

    val description = upNextDescription(peek, inRoom)
    val ink = npInk()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = spacing.upNextSidePadding.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(ink.copy(alpha = 0.07f))
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                    append("Up next")
                }
                append(" · ")
                append(upNextDetail(peek))
            },
            style = MaterialTheme.typography.labelMedium,
            color = ink.copy(alpha = 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .clearAndSetSemantics { }
                .padding(horizontal = spacing.upNextSidePadding.dp),
        )
    }
}