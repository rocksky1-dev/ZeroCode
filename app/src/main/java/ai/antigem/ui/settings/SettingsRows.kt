package ai.antigem.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.antigem.ui.components.bouncyVerticalScroll

/**
 * One row of a settings list: an icon in a soft 3D glass square, the title, an optional short value on the right
 * (with a status dot when [valueColor] is set) and a chevron. No description: the title says what it is.
 */
class SettingsRowItem(
    val icon: @Composable (Modifier) -> Unit,
    val tint: Color,
    val title: String,
    val value: String? = null,
    val valueColor: Color? = null,
    val onClick: () -> Unit
) {
    constructor(
        icon: ImageVector,
        tint: Color,
        title: String,
        value: String? = null,
        valueColor: Color? = null,
        onClick: () -> Unit
    ) : this(
        icon = { modifier -> Icon(icon, null, tint = tint, modifier = modifier) },
        tint = tint,
        title = title,
        value = value,
        valueColor = valueColor,
        onClick = onClick
    )
}

/** A page of settings rows: rounded 3D liquid-glass groups (no titles) like a phone's settings app; empty groups are skipped. */
@Composable
fun SettingsRowList(
    groups: List<List<SettingsRowItem>>,
    cardBg: Color,
    modifier: Modifier = Modifier,
    scrollState: ScrollState = rememberScrollState(),
    // above the groups, scrolling with them (the main page's search pill)
    header: (@Composable () -> Unit)? = null,
    // optional footer below all groups (e.g. Zero Code credit badge)
    footer: (@Composable () -> Unit)? = null
) {
    // iOS-style bounce, also when the page is short and cannot scroll
    Column(
        modifier.fillMaxSize()
            .bouncyVerticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        header?.invoke()
        groups.filter { it.isNotEmpty() }.forEach { SettingsRowGroup(it, cardBg) }
        footer?.invoke()
    }
}

/** Rows in one rounded iOS 27 3D glass card, with specular rim highlight and subtle depth shadow. */
@Composable
fun SettingsRowGroup(items: List<SettingsRowItem>, cardBg: Color) {
    val shape = RoundedCornerShape(20.dp)
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.28f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
            Color.White.copy(alpha = 0.06f)
        )
    )
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = shape,
                ambientColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        cardBg.copy(alpha = (cardBg.alpha + 0.08f).coerceAtMost(0.96f)),
                        cardBg
                    )
                )
            )
            .border(BorderStroke(1.dp, rimBrush), shape)
    ) {
        items.forEachIndexed { i, item ->
            SettingsRow(item)
            if (i < items.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 62.dp),
                    thickness = 0.6.dp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
                )
            }
        }
    }
}

@Composable
private fun SettingsRow(item: SettingsRowItem) {
    val onSurface = MaterialTheme.colorScheme.onSurface
    val iconShape = RoundedCornerShape(10.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = item.onClick)
            .heightIn(min = 56.dp)
            .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(iconShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            item.tint.copy(alpha = 0.28f),
                            item.tint.copy(alpha = 0.12f)
                        )
                    )
                )
                .border(
                    BorderStroke(
                        0.8.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.38f),
                                item.tint.copy(alpha = 0.22f)
                            )
                        )
                    ),
                    iconShape
                ),
            contentAlignment = Alignment.Center
        ) {
            item.icon(Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(
            item.title, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = onSurface,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
        )
        if (!item.value.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            if (item.valueColor != null) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(item.valueColor))
                Spacer(Modifier.width(5.dp))
            }
            Text(
                item.value, fontSize = 12.5.sp, color = onSurface.copy(alpha = 0.58f),
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 150.dp)
            )
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
            tint = onSurface.copy(alpha = 0.40f), modifier = Modifier.padding(start = 2.dp).size(20.dp)
        )
    }
}

/** Sleek Skyz Blue 3D glass credit card displayed at the bottom of Settings and About. */
@Composable
fun MadeByShivamFooter(modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(22.dp)
    val skyzGradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF0EA5E9).copy(alpha = 0.22f),
            Color(0xFF38BDF8).copy(alpha = 0.14f),
            Color(0xFF0284C7).copy(alpha = 0.24f)
        )
    )
    val rimGradient = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = 0.45f),
            Color(0xFF38BDF8).copy(alpha = 0.45f),
            Color.White.copy(alpha = 0.12f)
        )
    )
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 14.dp)
            .shadow(
                elevation = 10.dp,
                shape = shape,
                ambientColor = Color(0xFF0EA5E9).copy(alpha = 0.25f),
                spotColor = Color(0xFF38BDF8).copy(alpha = 0.30f)
            )
            .clip(shape)
            .background(skyzGradient)
            .border(BorderStroke(1.1.dp, rimGradient), shape)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Made By SHIVAM",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 15.5.sp,
                letterSpacing = 1.2.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = Color(0xFF0EA5E9),
                modifier = Modifier.size(16.dp)
            )
        }
        Text(
            text = "(RockSky1)",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            letterSpacing = 1.8.sp,
            color = Color(0xFF38BDF8),
            textAlign = TextAlign.Center
        )
    }
}
