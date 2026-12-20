package ai.antigem.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ai.antigem.R
import ai.antigem.i18n.L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentSelectorBottomSheet(
    onPickImage: () -> Unit,
    onTakePhoto: () -> Unit,
    onPickFile: () -> Unit,
    onPickFromFiles: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val skyBlue = Color(0xFF0EA5E9)
    val skyLight = Color(0xFF38BDF8)
    val cardShape = RoundedCornerShape(28.dp)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.Transparent,
        scrimColor = Color.Black.copy(alpha = 0.42f),
        tonalElevation = 0.dp,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 18.dp, top = 4.dp)
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = cardShape,
                color = Color.Transparent,
                border = BorderStroke(
                    1.2.dp,
                    Brush.verticalGradient(
                        if (isDark) listOf(
                            Color.White.copy(alpha = 0.28f),
                            skyLight.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.10f)
                        ) else listOf(
                            Color.White.copy(alpha = 0.96f),
                            skyLight.copy(alpha = 0.40f),
                            Color.White.copy(alpha = 0.65f)
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(
                        elevation = 22.dp,
                        shape = cardShape,
                        ambientColor = skyBlue.copy(alpha = if (isDark) 0.34f else 0.20f),
                        spotColor = skyLight.copy(alpha = if (isDark) 0.45f else 0.26f)
                    )
                    .background(
                        brush = Brush.verticalGradient(
                            if (isDark) listOf(
                                Color(0xF2081525),
                                Color(0xEE040C17)
                            ) else listOf(
                                Color(0xF7F8FCFF),
                                Color(0xF0E6F3FF)
                            )
                        ),
                        shape = cardShape
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                ) {
                    // Sleek glowing glass grab pill
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = 10.dp)
                            .width(38.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    if (isDark) listOf(Color.White.copy(alpha = 0.20f), skyLight.copy(alpha = 0.55f), Color.White.copy(alpha = 0.20f))
                                    else listOf(skyBlue.copy(alpha = 0.22f), skyBlue.copy(alpha = 0.55f), skyBlue.copy(alpha = 0.22f))
                                )
                            )
                    )

                    AttachmentGlassRow(
                        iconRes = R.drawable.ic_attach_camera_glass,
                        title = L.components.attachmentSelectorBottom.cameraPhoto,
                        isDark = isDark,
                        onClick = {
                            onDismiss()
                            onTakePhoto()
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    AttachmentGlassRow(
                        iconRes = R.drawable.ic_attach_photos_glass,
                        title = L.components.attachmentSelectorBottom.photoImage,
                        isDark = isDark,
                        onClick = {
                            onDismiss()
                            onPickImage()
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    AttachmentGlassRow(
                        iconRes = R.drawable.ic_attach_files_glass,
                        title = L.components.attachmentSelectorBottom.documentFile,
                        isDark = isDark,
                        onClick = {
                            onDismiss()
                            onPickFile()
                        }
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    AttachmentGlassRow(
                        iconRes = R.drawable.ic_attach_project_glass,
                        title = L.components.attachmentSelectorBottom.fromFiles,
                        isDark = isDark,
                        onClick = {
                            onDismiss()
                            onPickFromFiles()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentGlassRow(
    iconRes: Int,
    title: String,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val rowShape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(rowShape)
            .background(
                if (isDark) Color.White.copy(alpha = 0.06f)
                else Color.White.copy(alpha = 0.72f)
            )
            .border(
                width = 0.8.dp,
                color = if (isDark) Color(0xFF38BDF8).copy(alpha = 0.16f) else Color(0xFF0EA5E9).copy(alpha = 0.14f),
                shape = rowShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(id = iconRes),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
        )

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = title,
            fontSize = 15.5.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDark) Color(0xFFF0F9FF) else Color(0xFF0F172A)
        )
    }
}
