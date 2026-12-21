package com.altcraft.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.*
import com.altcraft.kmp.inapp.InApp
import org.jetbrains.compose.resources.DrawableResource

@Composable
fun InAppScreen() {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        AltcraftLogoHeader()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Row(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    PlacementCell(
                        count = AppState.placementCount,
                        accessibilityId = "inapp_placements_button"
                    )
                }
                VerticalDivider()
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    TriggerCell(
                        title = "Modal",
                        icon = Res.drawable.ic_in_app_center,
                        trigger = "tr_modal",
                        accessibilityId = "inapp_modal_button"
                    )
                }
            }

            HorizontalDividerRow()

            Row(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    TriggerCell(
                        title = "Fullscreen",
                        icon = Res.drawable.ic_in_app_fullscreen,
                        trigger = "tr_fullscreen",
                        accessibilityId = "inapp_fullscreen_button"
                    )
                }
                VerticalDivider()
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    TriggerCell(
                        title = "Floating Bar",
                        icon = Res.drawable.ic_in_app_down,
                        trigger = "tr_floating_bar",
                        accessibilityId = "inapp_floating_bar_button"
                    )
                }
            }

            HorizontalDividerRow()

            Row(Modifier.weight(1f).fillMaxWidth()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    TriggerCell(
                        title = "SlideUp",
                        icon = Res.drawable.ic_in_app_top,
                        trigger = "tr_slide_up",
                        accessibilityId = "inapp_slide_up_button"
                    )
                }
                VerticalDivider()
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    TriggerCell(
                        title = "Custom",
                        icon = Res.drawable.ic_in_app_custom,
                        trigger = "tr_custom",
                        accessibilityId = "inapp_custom_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        modifier = Modifier
            .padding(vertical = 15.dp)
            .width(2.dp)
            .fillMaxHeight()
            .background(AppColors.LineLight)
    )
}

@Composable
private fun HorizontalDividerRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(2.dp)
    ) {
        Box(Modifier.weight(1f).fillMaxHeight().background(AppColors.LineLight))
        Spacer(Modifier.width(60.dp))
        Box(Modifier.weight(1f).fillMaxHeight().background(AppColors.LineLight))
    }
}

@Composable
private fun PlacementCell(count: Int, accessibilityId: String) {
    CellContent(
        title = "Placements",
        description = "Load placements"
    ) { iconSize ->
        Box(
            modifier = Modifier
                .size(iconSize)
                .qaSelector(accessibilityId)
                .clickable {
                    InApp.getPlacements()
                }
        ) {
            AssetImage(
                resource = Res.drawable.ic_in_app_download,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
            if (count > 0) {
                CountBadge(
                    count = count,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
private fun TriggerCell(
    title: String,
    icon: DrawableResource,
    trigger: String,
    accessibilityId: String
) {
    CellContent(title = title, description = trigger) { iconSize ->
        Box(
            modifier = Modifier
                .size(iconSize)
                .qaSelector(accessibilityId)
                .clickable {
                    InApp.trigger(trigger)
                }
        ) {
            AssetImage(
                resource = icon,
                modifier = Modifier.fillMaxSize().padding(8.dp)
            )
        }
    }
}

@Composable
private fun CellContent(
    title: String,
    description: String,
    image: @Composable (Dp) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val availableWidth = (maxWidth - 16.dp).coerceAtLeast(0.dp)
        val availableHeight = (maxHeight - 72.dp).coerceAtLeast(0.dp)
        val iconSize = minOf(120.dp, availableWidth, availableHeight)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            image(iconSize)
            Spacer(Modifier.height(12.dp))
            Text(
                text = description,
                fontSize = 11.sp,
                color = Color.Gray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun CountBadge(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(18.dp)
                .clip(CircleShape)
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = count.toString(),
                fontSize = 10.sp,
                lineHeight = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
