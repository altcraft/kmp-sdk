package com.altcraft.example

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.*
import com.altcraft.kmp.core.JsonCodec
import com.altcraft.kmp.profile.Profile
import com.altcraft.kmp.push.Push
import com.altcraft.kmp.target.Target
import org.jetbrains.compose.resources.DrawableResource

private data class HomeModule(
    val name: String,
    val icon: DrawableResource,
    val iconSize: Int,
    val provider: String,
    val priority: List<String>
)

@Composable
fun HomeScreen(platformContext: Any?) {
    var activePanel by remember { mutableStateOf<String?>(null) }
    var sid by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var profileFields by remember { mutableStateOf("") }

    fun togglePanel(panel: String) {
        activePanel = if (activePanel == panel) null else panel
    }

    fun runAndClose(action: () -> Unit) {
        if (AppState.ensureInitialized()) {
            action()
            activePanel = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 16.dp)
    ) {
        HomeHeader()

        SectionTitle("Actions:", bottomPadding = 0.dp)
        Spacer(Modifier.height(12.dp))

        HomeActionRow(
            onSubscribe = { togglePanel("subscribe") },
            onProfile = { togglePanel("profile") },
            onTarget = { togglePanel("target") },
            onClear = {
                activePanel = null
                AppState.clearEvents()
                AppState.clearSdk()
            }
        )

        when (activePanel) {
            "subscribe" -> SubscribePanel(runAndClose = ::runAndClose)

            "profile" -> ProfilePanel(
                profileFields = profileFields,
                onProfileFieldsChange = { profileFields = it },
                onClose = { activePanel = null }
            )

            "target" -> TargetPanel(
                sid = sid,
                name = name,
                onSidChange = { sid = it },
                onNameChange = { name = it },
                onClose = { activePanel = null }
            )

            else -> MainEventsSection()
        }
    }
}

@Composable
private fun HomeHeader() {
    val provider = AppState.provider
    val knownProvider = provider?.takeIf {
        it == PROVIDER_FCM || it == PROVIDER_HMS ||
            it == PROVIDER_RUSTORE || it == PROVIDER_APNS
    }
    val modules = if (isIosPlatform()) {
        listOf(
            HomeModule("apns", Res.drawable.ic_apns, 22, PROVIDER_APNS, listOf(PROVIDER_APNS, PROVIDER_FCM, PROVIDER_HMS)),
            HomeModule("fcm", Res.drawable.ic_fcm, 19, PROVIDER_FCM, listOf(PROVIDER_FCM, PROVIDER_HMS, PROVIDER_APNS)),
            HomeModule("hms", Res.drawable.ic_hms, 25, PROVIDER_HMS, listOf(PROVIDER_HMS, PROVIDER_FCM, PROVIDER_APNS))
        )
    } else {
        listOf(
            HomeModule("fcm", Res.drawable.ic_fcm, 19, PROVIDER_FCM, listOf(PROVIDER_FCM, PROVIDER_HMS, PROVIDER_RUSTORE)),
            HomeModule("hms", Res.drawable.ic_hms, 25, PROVIDER_HMS, listOf(PROVIDER_HMS, PROVIDER_FCM, PROVIDER_RUSTORE)),
            HomeModule("rustore", Res.drawable.ic_rus, 22, PROVIDER_RUSTORE, listOf(PROVIDER_RUSTORE, PROVIDER_FCM, PROVIDER_HMS))
        )
    }

    val tokenTitle = when (knownProvider) {
        PROVIDER_FCM -> "fcm token:"
        PROVIDER_HMS -> "hms token:"
        PROVIDER_RUSTORE -> "rustore token:"
        PROVIDER_APNS -> "apns token:"
        else -> "no providers:"
    }
    val tokenBody = AppState.token?.takeLast(10).orEmpty().ifBlank { "........" }
    val updateTime = formatDate(AppState.tokenUpdateTime)
    val tokenIcon = when (knownProvider) {
        PROVIDER_HMS -> Res.drawable.ic_hms_logo_2
        PROVIDER_RUSTORE -> Res.drawable.ic_rus
        PROVIDER_APNS -> Res.drawable.ic_apns
        else -> Res.drawable.ic_fcm
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(Color.White)
    ) {
        Column {
            Spacer(Modifier.height(16.dp))
            AssetImage(
                resource = Res.drawable.ic_altcraft,
                modifier = Modifier.padding(start = 16.dp).width(80.dp).height(20.dp)
            )
            Spacer(Modifier.height(11.dp))
            Row {
                Column(Modifier.padding(start = 10.dp)) {
                    modules.forEach { module ->
                        ModuleCard(
                            name = module.name,
                            icon = module.icon,
                            iconSize = module.iconSize.dp,
                            isOn = module.provider == knownProvider ||
                                knownProvider?.contains(module.provider.split('-').last()) == true,
                            onClick = {
                                if (AppState.ensureInitialized()) {
                                    AppState.providerPriority = module.priority
                                    AppState.persistConfig()
                                    Push.changePushProviderPriorityList(module.priority)
                                }
                            }
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(135.dp)
                            .horizontalScroll(rememberScrollState())
                    ) {
                        InfoItemCard(
                            title = tokenTitle,
                            body = tokenBody,
                            icon = tokenIcon
                        )
                        InfoItemCard(
                            title = "platform:",
                            body = "KMP",
                            icon = Res.drawable.ic_os,
                            iconSize = 28.dp
                        )
                        InfoItemCard(
                            title = "update time:",
                            body = updateTime,
                            icon = Res.drawable.ic_time_icon
                        )
                        InfoItemCard(
                            title = "version:",
                            body = "core: 0.1.0\npush: 0.1.0\ninapp: 0.1.0\ntarget: 0.1.0\nprofile: 0.1.0",
                            icon = Res.drawable.ic_info_setting2,
                            bodyMaxLines = 5,
                            bodyFontSize = 10
                        )
                    }

                    StatusCardsRow(
                        first = {
                            StatusCard(
                                icon = Res.drawable.ic_menu_example,
                                iconSize = 22.dp,
                                iconAlpha = 0.5f,
                                badge = AppState.inAppStatus == STATUS_SUBSCRIBED,
                                accessibilityId = "home_inapp_subscription_button",
                                onClick = {
                                    if (AppState.ensureInitialized()) {
                                        if (AppState.inAppStatus == STATUS_SUBSCRIBED) {
                                            AppState.inAppUnsubscribe()
                                        } else {
                                            AppState.inAppSubscribe()
                                        }
                                    }
                                }
                            )
                        },
                        second = {
                            StatusCard(
                                icon = Res.drawable.ic_bell_3,
                                iconSize = 20.dp,
                                iconAlpha = 0.7f,
                                badge = AppState.status == STATUS_SUBSCRIBED,
                                onClick = {
                                    if (AppState.ensureInitialized()) {
                                        if (AppState.status == STATUS_SUBSCRIBED) {
                                            AppState.pushUnsubscribe()
                                        } else {
                                            AppState.pushSubscribe()
                                        }
                                    }
                                }
                            )
                        },
                        third = {
                            StatusCard(
                                icon = Res.drawable.ic_fingerprint,
                                iconSize = 25.dp,
                                authDot = AppState.authenticated,
                                accessibilityId = "home_auth_button",
                                onClick = {
                                    if (AppState.authenticated) {
                                        AppState.logOut()
                                    } else {
                                        AppState.authenticate()
                                    }
                                }
                            )
                        },
                        fourth = {
                            StatusCard(
                                icon = Res.drawable.ic_github,
                                iconSize = 20.dp,
                                onClick = {}
                            )
                        }
                    )

                    StatusCardsRow(
                        first = { StatusCard(icon = null) },
                        second = { StatusCard(icon = null) },
                        third = { StatusCard(icon = null) },
                        fourth = {
                            StatusCard(
                                icon = Res.drawable.ic_altcraft_push_icon,
                                iconSize = 27.dp,
                                onClick = {}
                            )
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 15.dp, bottom = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Subscribe status:",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(Modifier.width(8.dp))
            StatusIndicator(status = AppState.status, radius = 15.dp)
        }
    }
}

@Composable
private fun SubscribePanel(
    runAndClose: (() -> Unit) -> Unit
) {
    SectionTitle("Subscribe to:")
    Row(
        modifier = Modifier.fillMaxWidth().height(130.dp).padding(horizontal = 10.dp)
    ) {
        VerticalLabel("push", AppColors.Success)
        Column(Modifier.weight(2f).fillMaxHeight()) {
            SubActionButton(
                text = "Subscribe",
                icon = "+",
                iconBackground = AppColors.Success.copy(alpha = 0.1f),
                onClick = { runAndClose { AppState.pushSubscribe() } }
            )
            SubActionButton(
                text = "Unsubscribe",
                icon = "×",
                onClick = { runAndClose { AppState.pushUnsubscribe() } }
            )
        }
        VerticalLabel("inapp", AppColors.Accent)
        Column(Modifier.weight(2f).fillMaxHeight()) {
            SubActionButton(
                text = "Subscribe",
                icon = "+",
                iconBackground = AppColors.Accent.copy(alpha = 0.1f),
                onClick = { runAndClose { AppState.inAppSubscribe() } }
            )
            SubActionButton(
                text = "Unsubscribe",
                icon = "×",
                onClick = { runAndClose { AppState.inAppUnsubscribe() } }
            )
        }
        Column(Modifier.width(88.5.dp).fillMaxHeight()) {
            SubActionButton(
                text = "Log In",
                icon = "→",
                iconSize = 23.dp,
                textSize = 10,
                iconBackground = Color.Black.copy(alpha = 0.7f),
                iconColor = Color.White,
                onClick = { runAndClose { AppState.authenticate() } }
            )
            SubActionButton(
                text = "Log Out",
                icon = "←",
                iconSize = 23.dp,
                textSize = 10,
                iconBackground = Color.Black.copy(alpha = 0.7f),
                iconColor = Color.White,
                onClick = { runAndClose { AppState.logOut() } }
            )
        }
    }
}

@Composable
private fun RowScope.VerticalLabel(text: String, color: Color) {
    Box(
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight()
            .padding(vertical = 2.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            text.forEach { char ->
                Text(char.toString(), fontSize = 10.sp, lineHeight = 10.sp, color = Color.Black)
            }
        }
    }
}

@Composable
private fun ColumnScope.SubActionButton(
    text: String,
    icon: String,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    textSize: Int = 8,
    iconBackground: Color = Color.Black.copy(alpha = 0.1f),
    iconColor: Color = Color.Black,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .padding(horizontal = 2.5.dp, vertical = 2.dp)
            .shadow(3.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(CircleShape)
                    .background(iconBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(icon, fontSize = 12.sp, color = iconColor)
            }
            Spacer(Modifier.height(2.dp))
            Text(text, fontSize = textSize.sp, color = Color.Black, maxLines = 1)
        }
    }
}

@Composable
private fun ProfilePanel(
    profileFields: String,
    onProfileFieldsChange: (String) -> Unit,
    onClose: () -> Unit
) {
    SectionTitle("Profile info:")
    Box(
        modifier = Modifier
            .padding(horizontal = 10.dp)
            .padding(start = 2.5.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(Color.White)
            .padding(8.dp)
    ) {
        Text("Profile data is null", fontSize = 12.sp, color = Color.Gray)
    }
    Spacer(Modifier.height(15.dp))
    SectionTitle("Update profile fields:")
    Box(
        modifier = Modifier
            .padding(horizontal = 15.dp)
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        HomeTextFieldRow(
            label = "json",
            value = profileFields,
            onValueChange = onProfileFieldsChange
        )
    }
    SectionInfo(
        text = "Click to update",
        background = AppColors.SuccessSoft.copy(alpha = 0.2f),
        icon = "↗",
        onClick = {
            val fields = JsonCodec.decodeObjectOrNull(profileFields)
            if (fields != null) {
                if (AppState.ensureInitialized()) {
                    Profile.updateProfileFields(fields)
                }
            } else {
                AppState.log("Profile fields JSON is invalid", isError = true)
            }
        }
    )
    SectionInfo(
        text = "Click to close",
        background = AppColors.Accent.copy(alpha = 0.2f),
        icon = "×",
        onClick = onClose
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun TargetPanel(
    sid: String,
    name: String,
    onSidChange: (String) -> Unit,
    onNameChange: (String) -> Unit,
    onClose: () -> Unit
) {
    SectionTitle("Mobile Event:")
    Box(
        modifier = Modifier
            .padding(horizontal = 15.dp)
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Column {
            HomeTextFieldRow("sid", sid, onSidChange)
            Box(
                modifier = Modifier
                    .padding(vertical = 6.dp)
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AppColors.LineLight)
            )
            HomeTextFieldRow("name", name, onNameChange)
        }
    }
    SectionInfo(
        text = "Click to send",
        background = AppColors.SuccessSoft.copy(alpha = 0.2f),
        icon = "↗",
        onClick = {
            if (sid.isNotBlank() && name.isNotBlank() && AppState.ensureInitialized()) {
                Target.sendTarget(sid.trim(), name.trim())
            }
        }
    )
    SectionInfo(
        text = "Click to close",
        background = AppColors.Accent.copy(alpha = 0.2f),
        icon = "×",
        onClick = onClose
    )
}

@Composable
private fun HomeTextFieldRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            modifier = Modifier.width(38.dp),
            fontSize = 10.sp,
            color = Color.Black
        )
        LineTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            hint = "Enter value"
        )
    }
}

@Composable
private fun MainEventsSection() {
    SectionTitle("Main events:")
    val recent = AppState.events.takeLast(5).reversed()
    if (recent.isEmpty()) {
        Text(
            text = "No events yet",
            modifier = Modifier.padding(start = 15.dp),
            fontSize = 14.sp,
            color = AppColors.Grey
        )
    } else {
        Column(
            modifier = Modifier
                .padding(horizontal = 5.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(15.dp))
                .background(Color.White)
                .padding(start = 5.dp, end = 5.dp, top = 5.dp)
        ) {
            recent.forEachIndexed { index, event ->
                EventCard(
                    event = event,
                    isFirst = index == 0,
                    isLast = index == recent.lastIndex
                )
            }
        }
    }
}

private fun formatDate(timestamp: String?): String {
    if (timestamp.isNullOrBlank()) return "—"
    val datePart = timestamp.substringBefore(' ')
    val parts = datePart.split('-')
    if (parts.size < 3) return datePart
    return "${parts[2]}.${parts[1]}.${parts[0]}"
}
