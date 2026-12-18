package ai.antigem.ui.donate

import ai.antigem.R
import ai.antigem.i18n.L
import ai.antigem.ui.settings.SettingsSection
import ai.antigem.ui.settings.search.SearchableSetting
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/** Settings → Donate: Skyz Blue iOS 27 3D glass UPI card for SHIVAM KUMAR + free ways to help. */
@Composable
internal fun DonatePage(cardBg: Color, cardBorder: BorderStroke) {
    val context = LocalContext.current
    val P = L.donate.page
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SearchableSetting(SettingsSection.DONATE, L.donate.page.buyMeAMomo, keywords = "donate sponsor support upi money tip shivam") {
            UpiHeroCard(
                cardBg = cardBg,
                onCopy = { Donate.copyUpiId(context) },
                onPay = { Donate.openUpi(context) }
            )
        }

        SectionLabel(P.freeWays)
        SearchableSetting(SettingsSection.DONATE, L.donate.page.tellFriend, hint = L.donate.page.tellFriendText, keywords = "share recommend") {
            OptionRow("📣", P.tellFriend, P.tellFriendText, cardBg, cardBorder) { Donate.shareApp(context) }
        }
        SearchableSetting(SettingsSection.DONATE, L.donate.page.reportBug, hint = L.donate.page.reportBugText, keywords = "issue github problem") {
            OptionRow("🐞", P.reportBug, P.reportBugText, cardBg, cardBorder) { Donate.open(context, Donate.ISSUES_URL) }
        }
        SearchableSetting(SettingsSection.DONATE, L.donate.page.madeWithHelp, hint = L.donate.page.madeWithHelpText, keywords = "contributors credits thanks github") {
            OptionRow("💛", P.madeWithHelp, P.madeWithHelpText, cardBg, cardBorder) { Donate.open(context, Donate.CONTRIBUTORS_URL) }
        }
    }
}

/** Skyz Blue iOS 27 3D liquid-glass UPI Donate Card showing SHIVAM KUMAR, shivamkr1@nyes & Copy button. */
@Composable
private fun UpiHeroCard(cardBg: Color, onCopy: () -> Unit, onPay: () -> Unit) {
    val motion = motionOn()
    val transition = rememberInfiniteTransition(label = "upiHero")
    val flow = transition.animateFloat(0f, 1f, infiniteRepeatable(tween(6000, easing = LinearEasing)), label = "border")
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(2000L)
            copied = false
        }
    }

    val borderColors = remember {
        listOf(Color(0xFF00D4FF), Color(0xFF0284C7), Color(0xFF38BDF8), Color(0xFF00D4FF))
    }

    Box(
        Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = Color(0xFF0EA5E9).copy(alpha = 0.28f),
                spotColor = Color(0xFF00D4FF).copy(alpha = 0.30f)
            )
            .drawBehind {
                val shift = if (motion) flow.value * size.width * 2f else 0f
                drawRoundRect(
                    brush = Brush.linearGradient(
                        borderColors,
                        start = Offset(shift, 0f),
                        end = Offset(shift + size.width, size.height),
                        tileMode = TileMode.Mirror
                    ),
                    cornerRadius = CornerRadius(24.dp.toPx())
                )
            }
            .padding(1.6.dp)
            .clip(RoundedCornerShape(22.5.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        cardBg.copy(alpha = (cardBg.alpha + 0.08f).coerceAtMost(0.97f)),
                        cardBg
                    )
                )
            )
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_chat_3d_glass),
                contentDescription = "Zero Code Support",
                modifier = Modifier.size(64.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "SUPPORT ZERO CODE",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.6.sp,
                color = Color(0xFF38BDF8)
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = Donate.UPI_NAME,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Support development directly via UPI",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(16.dp))

            // 3D Glass UPI ID Row with Copy Button
            val pillShape = RoundedCornerShape(16.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(pillShape)
                    .background(Color(0xFF0EA5E9).copy(alpha = 0.14f))
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                listOf(Color.White.copy(alpha = 0.42f), Color(0xFF38BDF8).copy(alpha = 0.45f))
                            )
                        ),
                        pillShape
                    )
                    .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "UPI ID",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Donate.UPI_ID,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                val copyShape = RoundedCornerShape(12.dp)
                Row(
                    modifier = Modifier
                        .clip(copyShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    if (copied) Color(0xFF10B981) else Color(0xFF0EA5E9),
                                    if (copied) Color(0xFF059669) else Color(0xFF0284C7)
                                )
                            )
                        )
                        .border(BorderStroke(0.8.dp, Color.White.copy(alpha = 0.45f)), copyShape)
                        .clickable {
                            copied = true
                            onCopy()
                        }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = "Copy UPI ID",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (copied) "Copied" else "Copy",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Primary Skyz Blue 3D Glass Pay Button
            val payShape = RoundedCornerShape(16.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 8.dp,
                        shape = payShape,
                        ambientColor = Color(0xFF0EA5E9).copy(alpha = 0.40f),
                        spotColor = Color(0xFF00D4FF).copy(alpha = 0.45f)
                    )
                    .clip(payShape)
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF00B8FF), Color(0xFF0EA5E9), Color(0xFF0284C7))
                        )
                    )
                    .border(
                        BorderStroke(
                            1.dp,
                            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), Color.White.copy(alpha = 0.15f)))
                        ),
                        payShape
                    )
                    .clickable(onClick = onPay)
                    .padding(vertical = 13.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Pay with UPI",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.4.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text.uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 10.dp, bottom = 2.dp)
    )
}

@Composable
private fun OptionRow(
    emoji: String,
    title: String,
    note: String,
    cardBg: Color,
    cardBorder: BorderStroke,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .pressBounce(interaction)
            .clip(shape)
            .background(cardBg)
            .border(cardBorder, shape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0EA5E9).copy(alpha = 0.24f), Color(0xFF00D4FF).copy(alpha = 0.14f))
                    )
                )
                .border(BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f)), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 20.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(note, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
