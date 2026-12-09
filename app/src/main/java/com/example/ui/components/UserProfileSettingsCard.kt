package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.RiskProfile
import com.example.data.model.TradingAccount
import com.example.data.security.AegisSecurityGrid
import com.example.ui.theme.DeepCyanContainer
import com.example.ui.theme.DeepMintContainer
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateCardElevated
import com.example.ui.theme.SlateSurface
import com.example.ui.theme.SolarAmber
import com.example.ui.theme.SupersonicMint
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UserProfileSettingsCard(
    account: TradingAccount,
    userEmail: String?,
    aegisStrictMode: Boolean,
    isMutating: Boolean,
    onUpdateAccountProfile: (displayName: String, activeBotName: String, riskProfile: RiskProfile) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboard = LocalClipboardManager.current
    var settingsExpanded by rememberSaveable { mutableStateOf(true) }

    val currentRisk = remember(account.riskProfile) { RiskProfile.fromRaw(account.riskProfile) }
    var draftDisplayName by rememberSaveable(account.userId) { mutableStateOf(account.displayName) }
    var draftBotName by rememberSaveable(account.userId) { mutableStateOf(account.activeBotName) }
    var draftRiskProfileName by rememberSaveable(account.userId) { mutableStateOf(currentRisk.name) }

    LaunchedEffect(account.displayName, account.activeBotName, account.riskProfile) {
        draftDisplayName = account.displayName
        draftBotName = account.activeBotName
        draftRiskProfileName = RiskProfile.fromRaw(account.riskProfile).name
    }

    val draftRisk = remember(draftRiskProfileName) { RiskProfile.fromRaw(draftRiskProfileName) }
    val normalizedDraftName = draftDisplayName.trim().ifBlank { "Quant Trader" }.take(80)
    val normalizedDraftBot = draftBotName.trim().ifBlank { "Mach-3 Alpha Stack" }.take(60)
    val hasChanges = normalizedDraftName != account.displayName ||
        normalizedDraftBot != account.activeBotName ||
        draftRisk != currentRisk

    val initials = remember(account.displayName) {
        account.displayName
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "QT" }
    }
    val identityDigest = remember(account.userId, account.activeBotName) {
        AegisSecurityGrid.computeIdentityDigest(account.userId, account.activeBotName)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SlateSurface),
        border = BorderStroke(1.dp, SlateBorder),
        shape = MaterialTheme.shapes.large
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { settingsExpanded = !settingsExpanded }
                    .padding(vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(DeepCyanContainer)
                            .border(1.5.dp, ElectricCyan, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = ElectricCyan
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "USER PROFILE & ACCOUNT SETTINGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricCyan
                        )
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = userEmail?.takeIf { it.isNotBlank() }
                                ?: "Authenticated via Google Credential Manager",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                IconButton(
                    onClick = { settingsExpanded = !settingsExpanded },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("toggle_account_settings_button")
                ) {
                    Icon(
                        imageVector = if (settingsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (settingsExpanded) "Collapse account settings" else "Expand account settings",
                        tint = ElectricCyan
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ProfileIdentityPill(
                    icon = Icons.Rounded.VerifiedUser,
                    text = "Aegis ID $identityDigest",
                    tint = SupersonicMint
                )
                ProfileIdentityPill(
                    icon = Icons.Rounded.SmartToy,
                    text = "${account.activeSkillIds.size}/12 Skills • ${currentRisk.label}",
                    tint = ElectricCyan
                )
                Surface(
                    color = SlateCardElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier
                        .height(32.dp)
                        .clickable {
                            clipboard.setText(AnnotatedString(account.userId))
                            onShowMessage("Copied UID to clipboard")
                        }
                        .testTag("copy_uid_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = SolarAmber,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "UID ${account.userId.take(10)}...",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy user ID",
                            tint = ElectricCyan,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = settingsExpanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Surface(
                        color = SlateCardElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ManageAccounts,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Cloud Profile & Bot Desk Settings",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = draftDisplayName,
                                onValueChange = { if (it.length <= 80) draftDisplayName = it },
                                label = { Text("Trader Display Name") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = ElectricCyan
                                    )
                                },
                                singleLine = true,
                                supportingText = {
                                    Text("${draftDisplayName.length}/80 chars • Synced to Cloud Firestore")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedContainerColor = ObsidianVoid,
                                    unfocusedContainerColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_display_name_input")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            OutlinedTextField(
                                value = draftBotName,
                                onValueChange = { if (it.length <= 60) draftBotName = it },
                                label = { Text("Active Bot Desk Name") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.SmartToy,
                                        contentDescription = null,
                                        tint = SupersonicMint
                                    )
                                },
                                singleLine = true,
                                supportingText = {
                                    Text("${draftBotName.length}/60 chars • Used by Boss AI & Cloudflare Worker")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ElectricCyan,
                                    unfocusedBorderColor = SlateBorder,
                                    focusedContainerColor = ObsidianVoid,
                                    unfocusedContainerColor = ObsidianVoid
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_bot_name_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "DEFAULT RISK PROFILE",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RiskProfile.entries.forEach { profile ->
                                    val selected = profile == draftRisk
                                    FilterChip(
                                        selected = selected,
                                        onClick = { draftRiskProfileName = profile.name },
                                        label = {
                                            Text(
                                                text = "${profile.label} ${(profile.maxPositionPct * 100).toInt()}%",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        leadingIcon = if (selected) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        } else {
                                            null
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepCyanContainer,
                                            selectedLabelColor = ElectricCyan,
                                            selectedLeadingIconColor = ElectricCyan
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("profile_risk_${profile.name.lowercase(Locale.US)}")
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                color = DeepMintContainer.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SupersonicMint.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Session Security: Google Credential Manager • App Check Attested • Aegis ${if (aegisStrictMode) "STRICT" else "ADVISORY"} • Owner-only Firestore isolation",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SupersonicMint,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (hasChanges) {
                                    OutlinedButton(
                                        onClick = {
                                            draftDisplayName = account.displayName
                                            draftBotName = account.activeBotName
                                            draftRiskProfileName = currentRisk.name
                                        },
                                        border = BorderStroke(1.dp, SlateBorder),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .testTag("discard_profile_settings_button")
                                    ) {
                                        Text("Reset")
                                    }
                                }

                                Button(
                                    onClick = {
                                        onUpdateAccountProfile(
                                            normalizedDraftName,
                                            normalizedDraftBot,
                                            draftRisk
                                        )
                                    },
                                    enabled = hasChanges && !isMutating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ElectricCyan,
                                        contentColor = ObsidianVoid
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_profile_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Save,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (hasChanges) "Save Account Settings" else "Profile Synced",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileIdentityPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Surface(
        color = SlateCardElevated,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
        modifier = Modifier.height(32.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = tint
            )
        }
    }
}
