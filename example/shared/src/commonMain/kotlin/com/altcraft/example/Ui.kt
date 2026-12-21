package com.altcraft.example

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.Res
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.example.resources.*
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI

object AppColors {
    val Success = Color(0xFF33FF5F)
    val SuccessSoft = Color(0xFFADF7BD)
    val Error = Color(0xFFFF6E7F)
    val Suspended = Color(0xFFFFD700)
    val Accent = Color(0xFF8DBFFC)
    val Line = Color(0xFFE2E8F0)
    val LineLight = Color(0xFFE0E0E0)
    val TextSecondary = Color(0xFF475569)
    val TextDark = Color(0xFF0F172A)
    val LogBlue = Color(0xFF3678E2)
    val Grey = Color(0xFF999999)
}

fun Modifier.qaSelector(selector: String?): Modifier =
    if (selector == null) {
        this
    } else {
        testTag(selector).semantics {
            contentDescription = selector
        }
    }

@Composable
fun AssetImage(
    resource: DrawableResource,
    modifier: Modifier,
    contentScale: ContentScale = ContentScale.Fit
) {
    Image(
        painter = painterResource(resource),
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale
    )
}

@Composable
fun AltcraftLogoHeader() {
    val shape = RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .shadow(3.dp, shape)
            .background(Color.White, shape)
            .padding(start = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        AssetImage(
            resource = Res.drawable.ic_altcraft,
            modifier = Modifier.width(80.dp).height(20.dp)
        )
    }
}

@Composable
fun SectionTitle(text: String, bottomPadding: Dp = 10.dp) {
    Text(
        text = text,
        modifier = Modifier.padding(start = 15.dp, top = 20.dp, bottom = bottomPadding),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )
}

@Composable
fun SectionInfo(
    text: String,
    background: Color,
    icon: String? = null,
    onClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 15.dp, vertical = 6.dp)
            .height(25.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(background)
            .clickable(enabled = onClick != null) { onClick?.invoke() }
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Text(
                text = icon,
                fontSize = 12.sp,
                color = Color.Black.copy(alpha = 0.5f)
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color.Gray,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LineTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    hint: String? = null,
    fontSize: Int = 12,
    accessibilityId: String? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.then(Modifier.qaSelector(accessibilityId)),
        singleLine = true,
        textStyle = TextStyle(fontSize = fontSize.sp, color = Color.Black),
        cursorBrush = SolidColor(Color.Black),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty() && hint != null) {
                    Text(
                        text = hint,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
                inner()
            }
        }
    )
}

@Composable
fun EditRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    hint: String? = null,
    labelWidth: Dp = 80.dp,
    horizontalPadding: Dp = 15.dp,
    showDivider: Boolean = true,
    accessibilityId: String? = null
) {
    Column(
        modifier = Modifier.padding(horizontal = horizontalPadding, vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.width(labelWidth),
                fontSize = 10.sp,
                color = Color.Black
            )
            LineTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                hint = hint,
                accessibilityId = accessibilityId
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = 1.dp,
                color = AppColors.LineLight
            )
        }
    }
}

@Composable
fun ConfigSectionHeader(
    title: String,
    onRemove: () -> Unit,
    onAdd: () -> Unit,
    removeAccessibilityId: String? = null,
    addAccessibilityId: String? = null
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            modifier = Modifier.weight(1f),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.05f))
                .qaSelector(removeAccessibilityId)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Text("−", fontSize = 18.sp, color = Color.Black)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(AppColors.SuccessSoft.copy(alpha = 0.4f))
                .qaSelector(addAccessibilityId)
                .clickable(onClick = onAdd),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", fontSize = 16.sp, color = Color.Black)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
            .height(2.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        AppColors.Accent.copy(alpha = 0.4f),
                        Color.Black.copy(alpha = 0.1f),
                        AppColors.SuccessSoft.copy(alpha = 0.4f)
                    )
                )
            )
    )
}

@Composable
fun SettingSectionHeader(
    title: String,
    onRemove: () -> Unit,
    onAdd: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier.padding(horizontal = 15.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                modifier = Modifier.weight(1f),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.05f))
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Text("−", fontSize = 18.sp, color = Color.Black)
            }
            Spacer(Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(AppColors.SuccessSoft.copy(alpha = 0.4f))
                    .clickable(onClick = onAdd),
                contentAlignment = Alignment.Center
            ) {
                Text("✓", fontSize = 16.sp, color = Color.Black)
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 15.dp)
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            AppColors.Accent.copy(alpha = 0.4f),
                            Color.Black.copy(alpha = 0.1f),
                            AppColors.SuccessSoft.copy(alpha = 0.4f)
                        )
                    )
                )
        )
    }
}

@Composable
fun SwitchPill(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val borderColor = if (checked) AppColors.SuccessSoft else AppColors.Accent
    Box(
        modifier = Modifier
            .width(60.dp)
            .height(32.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .border(1.5.dp, borderColor, RoundedCornerShape(50))
            .clickable { onCheckedChange(!checked) }
            .padding(2.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(Color.Black)
                .border(1.5.dp, borderColor, CircleShape)
        )
    }
}

@Composable
fun SwitchRow(
    label: String,
    hint: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SwitchPill(checked = checked, onCheckedChange = onCheckedChange)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(text = hint, fontSize = 9.5.sp, color = Color.Gray)
        }
    }
}

@Composable
fun StatusIndicator(status: String, radius: Dp) {
    val shape = CircleShape
    val brush = when (status) {
        STATUS_SUBSCRIBED -> Brush.linearGradient(
            listOf(AppColors.SuccessSoft, AppColors.Success)
        )
        STATUS_SUSPENDED -> Brush.linearGradient(
            listOf(AppColors.Suspended, AppColors.Error)
        )
        else -> null
    }
    Box(
        modifier = Modifier
            .size(radius)
            .clip(shape)
            .then(
                if (brush != null) {
                    Modifier.background(brush, shape)
                } else {
                    Modifier.background(AppColors.Error, shape)
                }
            )
            .border(1.dp, Color.Black.copy(alpha = 0.1f), shape)
    )
}

@Composable
fun EventCard(event: UiEvent, isFirst: Boolean, isLast: Boolean) {
    val parts = event.timestamp.trim().split(Regex("\\s+"))
    val date = parts.firstOrNull().orEmpty().ifBlank { "--" }
    val time = parts.drop(1).joinToString(" ").ifBlank { "--" }
    val isProviderSet = event.message.startsWith("push provider set") ||
        event.event?.startsWith("push provider set") == true
    val httpCode = event.httpCode()
    val dotColor = when {
        isProviderSet -> AppColors.Success
        event.isError -> AppColors.Error
        httpCode != null && (httpCode in 200..299 || httpCode == 304) -> AppColors.Success
        httpCode != null -> AppColors.Error
        else -> Color.Black
    }
    val badge = when {
        isProviderSet -> event.tokenLastThree()
        httpCode != null -> httpCode.toString()
        else -> null
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(54.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.width(14.dp).height(54.dp),
                contentAlignment = Alignment.Center
            ) {
                if (!isFirst) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .width(1.dp)
                            .height(27.dp)
                            .background(AppColors.Line)
                    )
                }
                if (!isLast) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .width(1.dp)
                            .height(27.dp)
                            .background(AppColors.Line)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(
                modifier = Modifier.width(82.dp).padding(start = 5.dp)
            ) {
                Text(
                    text = date,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = time,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextDark,
                    maxLines = 1,
                    softWrap = false
                )
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = event.function.ifEmpty { "event" },
                    fontSize = 10.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    text = event.message.ifEmpty { "SDK event" },
                    fontSize = 9.sp,
                    lineHeight = 12.sp,
                    color = AppColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(dotColor.copy(alpha = 0.2f))
                        .padding(horizontal = 6.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badge,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )
                }
            } else {
                Text("›", fontSize = 20.sp, color = AppColors.TextSecondary)
            }
        }
        if (!isLast) {
            Box(
                modifier = Modifier
                    .padding(start = 92.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AppColors.Line.copy(alpha = 0.7f))
            )
        }
    }
}

private fun UiEvent.httpCode(): Int? {
    val value = JsonCodec.decodeObjectOrNull(valueJson) ?: return null
    return when (val code = value["http_code"]) {
        is Number -> code.toInt()
        is String -> code.toIntOrNull()
        else -> null
    }
}

private fun UiEvent.tokenLastThree(): String? {
    val value = JsonCodec.decodeObjectOrNull(valueJson)
    val token = value?.get("token")?.toString()
        ?: message.substringAfter("token:", "").substringBefore(';').trim().ifBlank { null }
    return token?.takeLast(3)?.ifBlank { null }
}

@Composable
fun LogEventRow(event: UiEvent) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 4.dp)
    ) {
        Text(
            text = event.timestamp.ifBlank { "—" },
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.LogBlue
        )
        Spacer(Modifier.height(5.dp))
        Text(
            text = event.message.ifBlank { "No message" },
            fontSize = 10.sp,
            color = Color.Black
        )
    }
}

enum class ComposeActionIcon {
    Subscribe,
    Profile,
    Target,
    Clear
}

@Composable
fun ComposeActionButton(
    label: String,
    icon: ComposeActionIcon,
    onClick: () -> Unit,
    enabled: Boolean = true,
    accessibilityId: String? = null
) {
    Column(
        modifier = Modifier
            .width(90.dp)
            .padding(vertical = 8.dp)
            .qaSelector(accessibilityId)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(8.dp, CircleShape)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(4.dp, CircleShape)
                    .background(Color.Black, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(18.dp)) {
                    drawComposeAction(icon)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            modifier = Modifier.width(70.dp),
            fontSize = 10.sp,
            lineHeight = 10.sp,
            color = Color.Black,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawComposeAction(
    icon: ComposeActionIcon
) {
    val center = Offset(size.width / 2f, size.height / 2f)
    val scale = size.width / 18f
    val strokeWidth = 3f * scale
    when (icon) {
        ComposeActionIcon.Subscribe -> {
            drawLine(
                color = AppColors.Success,
                start = Offset(center.x - 6f * scale, center.y),
                end = Offset(center.x + 6f * scale, center.y),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = AppColors.Success,
                start = Offset(center.x, center.y - 6f * scale),
                end = Offset(center.x, center.y + 6f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        ComposeActionIcon.Profile -> {
            drawCircle(
                color = Color.White,
                radius = 3.5f * scale,
                center = Offset(center.x, center.y - 5f * scale)
            )
            drawLine(
                color = AppColors.Accent,
                start = Offset(center.x - 6f * scale, center.y + 2f * scale),
                end = Offset(center.x, center.y + 7f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = AppColors.Accent,
                start = Offset(center.x, center.y + 7f * scale),
                end = Offset(center.x + 6f * scale, center.y + 2f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }

        ComposeActionIcon.Target -> {
            val rect = Rect(
                center = center,
                radius = 7.5f * scale
            )
            drawArc(
                color = AppColors.Accent,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = rect.topLeft,
                size = rect.size,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = Color.White,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = rect.topLeft,
                size = rect.size,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }

        ComposeActionIcon.Clear -> {
            drawLine(
                color = AppColors.Accent,
                start = Offset(center.x - 5f * scale, center.y + 5f * scale),
                end = Offset(center.x + 5f * scale, center.y - 5f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color.White,
                start = Offset(center.x - 5f * scale, center.y - 5f * scale),
                end = Offset(center.x + 5f * scale, center.y + 5f * scale),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun ModuleCard(
    name: String,
    icon: DrawableResource,
    iconSize: Dp,
    isOn: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(90.dp)
            .height(66.dp)
            .padding(top = 7.dp, start = 3.dp)
            .shadow(2.dp, RoundedCornerShape(15.dp))
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(top = 5.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .padding(start = 5.dp)
                    .size(37.dp)
                    .clip(CircleShape)
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                AssetImage(icon, Modifier.size(iconSize))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = name,
                    fontSize = 9.sp,
                    lineHeight = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1
                )
                Spacer(Modifier.height(7.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isOn) "on" else "off",
                        modifier = Modifier.weight(1f),
                        fontSize = 9.sp,
                        lineHeight = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        maxLines = 1
                    )
                    StatusIndicator(
                        status = if (isOn) STATUS_SUBSCRIBED else STATUS_UNSUBSCRIBED,
                        radius = 7.dp
                    )
                }
            }
        }
    }
}

@Composable
fun InfoItemCard(
    title: String,
    body: String,
    icon: DrawableResource,
    iconSize: Dp = 20.dp,
    bodyMaxLines: Int = 2,
    bodyFontSize: Int = 12
) {
    Box(
        modifier = Modifier
            .width(137.dp)
            .height(135.dp)
            .padding(top = 7.dp, start = 8.dp, end = 7.dp, bottom = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .shadow(2.dp, RoundedCornerShape(15.dp))
                .clip(RoundedCornerShape(15.dp))
                .background(Color.White)
        ) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier.padding(start = 5.dp, top = 5.dp, end = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(35.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        AssetImage(icon, Modifier.size(iconSize))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = title,
                        modifier = Modifier.weight(1f),
                        fontSize = 11.sp,
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.height(5.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = body,
                        modifier = Modifier.offset(x = 2.dp, y = (-10).dp),
                        fontSize = bodyFontSize.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        textAlign = TextAlign.Center,
                        maxLines = bodyMaxLines,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun StatusCard(
    icon: DrawableResource?,
    iconSize: Dp = 20.dp,
    iconAlpha: Float = 1f,
    badge: Boolean = false,
    authDot: Boolean = false,
    accessibilityId: String? = null,
    onClick: (() -> Unit)? = null
) {
    if (icon == null) {
        Spacer(Modifier.fillMaxSize())
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(3.dp)
            .shadow(2.dp, RoundedCornerShape(15.dp))
            .clip(RoundedCornerShape(15.dp))
            .background(Color.White)
            .qaSelector(accessibilityId)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.size(iconSize), contentAlignment = Alignment.Center) {
            if (authDot) {
                Box(
                    modifier = Modifier
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(AppColors.SuccessSoft.copy(alpha = 0.5f))
                )
            }
            AssetImage(
                icon,
                Modifier.size(iconSize),
                contentScale = ContentScale.Fit
            )
            if (badge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(y = (-2).dp)
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(Modifier.size(6.5.dp)) {
                            val stroke = 1.3.dp.toPx()
                            drawLine(
                                color = Color.White,
                                start = Offset(size.width * 0.12f, size.height * 0.52f),
                                end = Offset(size.width * 0.42f, size.height * 0.82f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(size.width * 0.42f, size.height * 0.82f),
                                end = Offset(size.width * 0.88f, size.height * 0.18f),
                                strokeWidth = stroke,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatusCardsRow(
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
    third: @Composable () -> Unit,
    fourth: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(65.dp)
            .padding(start = 7.dp, top = 3.dp, end = 5.dp)
    ) {
        Row(Modifier.weight(200f)) {
            Box(Modifier.weight(1f)) { first() }
            Box(Modifier.weight(1f)) { second() }
        }
        Row(Modifier.weight(185f)) {
            Box(Modifier.weight(1f)) { third() }
            Box(Modifier.weight(1f)) { fourth() }
        }
    }
}

@Composable
fun HomeActionRow(
    onSubscribe: () -> Unit,
    onProfile: () -> Unit,
    onTarget: () -> Unit,
    onClear: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        ComposeActionButton("Subscribe", ComposeActionIcon.Subscribe, onSubscribe)
        ComposeActionButton("Profile", ComposeActionIcon.Profile, onProfile)
        ComposeActionButton("Target", ComposeActionIcon.Target, onTarget)
        ComposeActionButton(
            "Clear",
            ComposeActionIcon.Clear,
            onClear,
            accessibilityId = "home_clear_config_button"
        )
    }
}
