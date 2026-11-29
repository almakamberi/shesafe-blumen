package com.blumen.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.theme.BlumenColors
import com.blumen.app.ui.theme.BlumenShape
import com.blumen.app.ui.theme.BlumenSpace

/** Screen title, same place and size on every tab. */
@Composable
fun ScreenTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.headlineSmall,
        modifier = modifier
            .padding(top = 16.dp)
            .semantics { heading() },
    )
}

/** Group label above a run of rows. Plain list subheader in muted grey, not a kicker. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = BlumenColors.InkMuted,
        modifier = modifier
            .padding(top = 8.dp, bottom = 4.dp)
            .semantics { heading() },
    )
}

/**
 * The house list row: 24 dp leading slot, 16 dp gap, headline + optional supporting line,
 * optional trailing content (chevron by default), hairline rule underneath.
 */
@Composable
fun ListRow(
    headline: String,
    leading: @Composable () -> Unit,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    supporting: AnnotatedString? = null,
    trailing: @Composable (() -> Unit)? = { Chevron() },
    role: Role = Role.Button,
) {
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = BlumenSpace.RowHeight)
                .then(if (onClick != null) Modifier.clickable(role = role, onClick = onClick) else Modifier)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) { leading() }
            Column(Modifier.weight(1f)) {
                Text(headline, style = MaterialTheme.typography.titleMedium)
                supporting?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = BlumenColors.InkMuted)
                }
            }
            trailing?.invoke()
        }
        HorizontalDivider(color = BlumenColors.Rule)
    }
}

@Composable
fun ListRow(
    headline: String,
    leading: @Composable () -> Unit,
    onClick: (() -> Unit)?,
    supporting: String?,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = { Chevron() },
) = ListRow(headline, leading, onClick, modifier, supporting?.let { AnnotatedString(it) }, trailing)

@Composable
fun Chevron() {
    Icon(
        Icons.AutoMirrored.Outlined.KeyboardArrowRight,
        contentDescription = null,
        tint = BlumenColors.InkMuted,
        // The glyph sits inset in its 24 dp box; shift it so its tip meets the right edge.
        modifier = Modifier.offset(x = 8.dp),
    )
}

@Composable
fun RowIcon(icon: ImageVector) {
    Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp).clearAndSetSemantics { })
}

/** Initials in a 24 dp square tile, white on raised black: people without photos. */
@Composable
fun Initials(name: String) {
    val letters = name.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Box(
        Modifier
            .size(24.dp)
            .background(BlumenColors.Raised, RoundedCornerShape(BlumenShape.Corner))
            .clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        // Decorative and fixed-size: the name beside it carries the meaning and scales with the user's text size.
        val size = with(LocalDensity.current) { 10.dp.toSp() }
        Text(letters, style = MaterialTheme.typography.labelMedium.copy(fontSize = size, lineHeight = size), maxLines = 1, softWrap = false)
    }
}

/** Rule that opens a list (rows draw their own rule underneath). */
@Composable
fun ListTop() = HorizontalDivider(color = BlumenColors.Rule)
