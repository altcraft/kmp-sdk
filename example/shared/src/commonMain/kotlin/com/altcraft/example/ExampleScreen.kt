package com.altcraft.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.*
import com.altcraft.kmp.push.Push

private const val EXAMPLE_TITLE = "Altcraft"
private const val EXAMPLE_BODY = "Welcome to the Altcraft Notification Builder!"

@Composable
fun ExampleScreen() {
    var title by remember { mutableStateOf(EXAMPLE_TITLE) }
    var body by remember { mutableStateOf(EXAMPLE_BODY) }
    var smallUrl by remember { mutableStateOf("") }
    var largeUrl by remember { mutableStateOf("") }
    val buttons = remember { mutableStateListOf<String>() }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AltcraftLogoHeader()
        Spacer(Modifier.height(35.dp))
        NotificationPreview(title = title, body = body, buttons = buttons)
        Spacer(Modifier.height(25.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 12.dp, bottom = 24.dp)
        ) {
            SettingSectionHeader(
                title = "Text setting:",
                onRemove = {
                    title = EXAMPLE_TITLE
                    body = EXAMPLE_BODY
                },
                onAdd = { AppState.log("Notification text saved") }
            )
            Spacer(Modifier.height(10.dp))
            EditRow("Title", title, { title = it }, hint = EXAMPLE_TITLE)
            Spacer(Modifier.height(7.dp))
            EditRow("Body", body, { body = it }, hint = EXAMPLE_BODY)

            Spacer(Modifier.height(16.dp))

            SettingSectionHeader(
                title = "Image setting:",
                onRemove = {
                    smallUrl = ""
                    largeUrl = ""
                },
                onAdd = { AppState.log("Notification images saved") }
            )
            Spacer(Modifier.height(10.dp))
            EditRow("Small URL", smallUrl, { smallUrl = it }, hint = "Enter small image URL")
            Spacer(Modifier.height(7.dp))
            EditRow("Large URL", largeUrl, { largeUrl = it }, hint = "Enter large image URL")

            Spacer(Modifier.height(16.dp))

            SettingSectionHeader(
                title = "Buttons setting:",
                onRemove = { buttons.clear() },
                onAdd = {
                    if (buttons.size < 3) {
                        buttons.add("")
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            if (buttons.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    buttons.forEachIndexed { index, label ->
                        if (index > 0) Spacer(Modifier.width(8.dp))
                        EditableButtonItem(
                            label = label,
                            onLabelChange = { value ->
                                if (index < buttons.size) {
                                    buttons[index] = value
                                }
                            },
                            onRemove = {
                                if (index < buttons.size) {
                                    buttons.removeAt(index)
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            SendPushPill(
                onSend = {
                    if (AppState.ensureInitialized()) {
                        Push.takePush(
                            mapOf(
                                "_title" to title,
                                "_body" to body,
                                "_buttons" to buttons.joinToString(
                                    prefix = "[",
                                    postfix = "]",
                                    separator = ","
                                ) { "{\"label\":\"$it\",\"link\":\"\",\"action\":\"open app\"}" },
                                "_ac_push" to "Altcraft"
                            )
                        )
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

@Composable
private fun NotificationPreview(
    title: String,
    body: String,
    buttons: List<String>
) {
    val time = remember { currentTimestamp().substringAfter(' ').take(5) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .shadow(5.dp, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .background(Color.White)
    ) {
        Column {
            Row(
                modifier = Modifier.padding(start = 20.dp, top = 15.dp, end = 15.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(35.dp)
                        .shadow(3.dp, CircleShape)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    AssetImage(
                        resource = Res.drawable.ic_altcraft_push_icon,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AltcraftMSDKv2",
                            modifier = Modifier.weight(1f, fill = false),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Gray,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = time,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.Gray
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = title.ifBlank { EXAMPLE_TITLE },
                            modifier = Modifier.weight(1f),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "›",
                            modifier = Modifier
                                .rotate(45f)
                                .padding(top = 6.dp),
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = body.ifBlank { EXAMPLE_BODY },
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(15.dp))

            if (buttons.isNotEmpty()) {
                NotificationButtonRow(buttons)
            }
        }
    }
}

@Composable
private fun NotificationButtonRow(buttons: List<String>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        buttons.forEachIndexed { index, label ->
            Text(
                text = label,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (index < buttons.lastIndex) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(12.dp)
                        .background(Color.Gray.copy(alpha = 0.4f))
                )
            }
        }
    }
}

@Composable
private fun RowScope.EditableButtonItem(
    label: String,
    onLabelChange: (String) -> Unit,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .shadow(3.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LineTextField(
                value = label,
                onValueChange = onLabelChange,
                modifier = Modifier.weight(1f),
                hint = "Button text",
                fontSize = 14
            )
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clickable(onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Text("×", fontSize = 16.sp, color = Color.Black)
            }
        }
    }
}

@Composable
private fun SendPushPill(onSend: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 15.dp)
            .height(30.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(AppColors.Accent.copy(alpha = 0.2f))
            .clickable(onClick = onSend),
        contentAlignment = Alignment.Center
    ) {
        Text("Send push", fontSize = 12.sp, color = Color.Gray)
    }
}
