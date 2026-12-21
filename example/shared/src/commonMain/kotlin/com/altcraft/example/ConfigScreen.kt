package com.altcraft.example

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altcraft.example.resources.*
import org.jetbrains.compose.resources.DrawableResource

private data class ProviderDef(
    val displayName: String,
    val icon: DrawableResource,
    val constName: String
)

@Composable
fun ConfigScreen(platformContext: Any?) {
    val providers = if (isIosPlatform()) {
        listOf(
            ProviderDef("APNs", Res.drawable.ic_apns, PROVIDER_APNS),
            ProviderDef("FCM", Res.drawable.ic_fcm, PROVIDER_FCM),
            ProviderDef("HMS", Res.drawable.ic_hms, PROVIDER_HMS)
        )
    } else {
        listOf(
            ProviderDef("FCM", Res.drawable.ic_fcm, PROVIDER_FCM),
            ProviderDef("HMS", Res.drawable.ic_hms, PROVIDER_HMS),
            ProviderDef("Rustore", Res.drawable.ic_rus, PROVIDER_RUSTORE)
        )
    }

    val providerList = remember {
        mutableStateListOf<String>().apply {
            addAll(AppState.providerPriority)
        }
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AltcraftLogoHeader()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ConfigSectionHeader(
                title = "Config setting:",
                onRemove = {
                    AppState.clearConfig()
                    providerList.clear()
                },
                onAdd = {
                    if (AppState.apiUrl.isBlank()) {
                        AppState.log("API URL is not set", isError = true)
                    } else {
                        AppState.providerPriority = providerList.toList()
                        AppState.persistConfig()
                        AppState.initialize(platformContext)
                    }
                },
                removeAccessibilityId = "config_clear_button",
                addAccessibilityId = "config_save_button"
            )
            EditRow(
                "API url",
                AppState.apiUrl,
                { AppState.updateApiUrl(it) },
                horizontalPadding = 0.dp,
                accessibilityId = "config_api_url_input"
            )
            EditRow(
                "RToken",
                AppState.rToken,
                { AppState.updateRToken(it) },
                horizontalPadding = 0.dp,
                accessibilityId = "config_rtoken_input"
            )
            ProviderSelectionBox(
                providers = providers,
                selected = providerList
            )

            Spacer(Modifier.height(24.dp))

            ConfigSectionHeader(
                title = "JWT setting:",
                onRemove = { AppState.clearJwt() },
                onAdd = { AppState.saveJwt() },
                removeAccessibilityId = "jwt_clear_button",
                addAccessibilityId = "jwt_save_button"
            )
            EditRow(
                "Anon.JWT",
                AppState.jwtAnon,
                { AppState.updateJwtAnon(it) },
                hint = jwtHint(AppState.jwtAnon),
                horizontalPadding = 0.dp,
                accessibilityId = "jwt_anon_input"
            )
            EditRow(
                "Reg.JWT",
                AppState.jwtReg,
                { AppState.updateJwtReg(it) },
                hint = jwtHint(AppState.jwtReg),
                horizontalPadding = 0.dp,
                accessibilityId = "jwt_reg_input"
            )

            Spacer(Modifier.height(24.dp))

            ConfigSectionHeader(
                title = "Subscribe setting:",
                onRemove = { AppState.resetSubscribeSettings() },
                onAdd = {
                    AppState.persistSubscribeSettings()
                    AppState.log("Subscribe settings saved")
                }
            )
            SwitchRow("sync", "It is necessary to give a synchronous response", AppState.subscribeSync) {
                AppState.subscribeSync = it
                AppState.persistSubscribeSettings()
            }
            SwitchRow("replace", "Suspends other subscriptions in the database", AppState.subscribeReplace) {
                AppState.subscribeReplace = it
                AppState.persistSubscribeSettings()
            }
            SwitchRow("skipTriggers", "An instruction to ignore company triggers", AppState.subscribeSkipTriggers) {
                AppState.subscribeSkipTriggers = it
                AppState.persistSubscribeSettings()
            }

            Text(
                text = "Fields & Cats values:",
                modifier = Modifier.padding(top = 14.dp, bottom = 8.dp),
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            FieldsSection("C.Fields", AppState.customFields) {
                AppState.persistSubscribeSettings()
            }
            Spacer(Modifier.height(10.dp))
            FieldsSection("P.Fields", AppState.profileFields) {
                AppState.persistSubscribeSettings()
            }
            Spacer(Modifier.height(10.dp))
            CatsSection(AppState.cats) {
                AppState.persistSubscribeSettings()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProviderSelectionBox(
    providers: List<ProviderDef>,
    selected: MutableList<String>
) {
    Column(Modifier.padding(top = 10.dp)) {
        Text("Providers", fontSize = 8.sp, color = Color.Gray)
        Spacer(Modifier.height(6.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(1.dp, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(10.dp)
        ) {
            if (selected.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selected.forEach { name ->
                        val def = providers.firstOrNull { it.constName == name }
                            ?: ProviderDef(name, Res.drawable.ic_menu_config, name)
                        ProviderChip(def) { selected.remove(name) }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            Row {
                providers.forEachIndexed { index, def ->
                    if (index > 0) Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .shadow(1.dp, RoundedCornerShape(8.dp))
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .clickable {
                                if (!selected.contains(def.constName)) {
                                    selected.add(def.constName)
                                }
                            }
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AssetImage(def.icon, Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = def.displayName,
                            modifier = Modifier.width(54.dp),
                            fontSize = 12.sp,
                            color = Color.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProviderChip(def: ProviderDef, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .height(28.dp)
            .shadow(1.dp, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AssetImage(def.icon, Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(def.displayName, fontSize = 12.sp, color = Color.Black)
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(14.dp).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
            Text("×", fontSize = 14.sp, color = Color.Black)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FieldsSection(
    label: String,
    fields: MutableMap<String, String>,
    onChanged: () -> Unit
) {
    var entry by remember { mutableStateOf("") }
    var key by remember { mutableStateOf("") }
    var value by remember { mutableStateOf("") }

    Column {
        EditRow(label, entry, { entry = it }, hint = "Key=Value", horizontalPadding = 0.dp)
        if (fields.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                fields.keys.forEach { name ->
                    FieldChip(name) {
                        fields.remove(name)
                        onChanged()
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .padding(top = 6.dp)
                .fillMaxWidth()
                .border(1.dp, AppColors.LineLight, RoundedCornerShape(10.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LineTextField(
                value = key,
                onValueChange = { key = it },
                modifier = Modifier.weight(1f),
                hint = "Key"
            )
            LineTextField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.weight(1f),
                hint = "Value"
            )
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AppColors.SuccessSoft.copy(alpha = 0.4f))
                    .clickable {
                        if (key.isNotBlank() && value.isNotBlank()) {
                            fields[key.trim()] = value.trim()
                            key = ""
                            value = ""
                            onChanged()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 14.sp, color = Color.Black)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CatsSection(
    cats: MutableList<String>,
    onChanged: () -> Unit
) {
    var input by remember { mutableStateOf("") }

    Column {
        EditRow("Cats", input, { input = it }, hint = "Category name", horizontalPadding = 0.dp)
        if (cats.isNotEmpty()) {
            FlowRow(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(12.dp))
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cats.forEach { name ->
                    FieldChip(name) {
                        cats.remove(name)
                        onChanged()
                    }
                }
            }
        }
        Row(
            modifier = Modifier.padding(top = 6.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Color.Gray, RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                LineTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier.fillMaxWidth(),
                    hint = "Category name"
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(AppColors.SuccessSoft.copy(alpha = 0.4f))
                    .clickable {
                        if (input.isNotBlank()) {
                            cats.add(input.trim())
                            input = ""
                            onChanged()
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("+", fontSize = 14.sp, color = Color.Black)
            }
        }
    }
}

@Composable
private fun FieldChip(name: String, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .height(26.dp)
            .border(1.dp, AppColors.LineLight, RoundedCornerShape(13.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(name, fontSize = 10.sp, color = Color.Black)
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(13.dp).clickable(onClick = onRemove), contentAlignment = Alignment.Center) {
            Text("×", fontSize = 13.sp, color = Color.Black)
        }
    }
}

private fun jwtHint(jwt: String): String? {
    if (jwt.length < 40) return null
    return "${jwt.take(17)}...${jwt.takeLast(17)}"
}
