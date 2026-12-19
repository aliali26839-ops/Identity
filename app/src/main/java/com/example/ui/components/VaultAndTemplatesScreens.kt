package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.FamilyMemberEntity
import com.example.data.SavedDocumentEntity
import com.example.model.DocumentCategory
import com.example.model.DocumentSpec
import com.example.model.IraqiDocumentCatalog
import com.example.model.PresetTemplate
import com.example.ui.theme.DangerRed
import com.example.ui.theme.LocalAppVisualStyle
import com.example.util.VaultSecurityState
import com.google.firebase.auth.FirebaseUser
import java.io.File

private enum class VaultDockTab {
    NONE,
    FAMILY_FILTER,
    CATEGORY_FILTER
}

private enum class CustomSizesDockTab {
    CATALOG,
    CREATE_NEW
}

// =================================================================================================
// 1. DIGITAL VAULT STUDIO — Unified Canva/PicsArt Floating Dock + Animated Expandable Filter Drawer
// =================================================================================================
@Composable
fun DigitalVaultScreen(
    isDark: Boolean,
    familyMembers: List<FamilyMemberEntity>,
    savedDocs: List<SavedDocumentEntity>,
    allSpecs: List<DocumentSpec>,
    selectedMemberId: Long?,
    selectedCategory: DocumentCategory?,
    draftFrontPath: String?,
    draftBackPath: String?,
    vaultSecurityState: VaultSecurityState = VaultSecurityState(),
    currentUser: FirebaseUser? = null,
    onBack: () -> Unit,
    onSelectMember: (Long?) -> Unit,
    onSelectCategory: (DocumentCategory?) -> Unit,
    onAddFamilyMember: (String, String, Long) -> Unit,
    onDeleteFamilyMember: (FamilyMemberEntity) -> Unit,
    onRequestDraftImage: (Int) -> Unit,
    onClearDraftImages: () -> Unit,
    onSaveDocToVault: (FamilyMemberEntity, DocumentSpec, Boolean, String) -> Unit,
    onSendDocToSheet: (SavedDocumentEntity) -> Unit,
    onDeleteVaultDoc: (SavedDocumentEntity) -> Unit,
    onLockVaultNow: () -> Unit = {},
    onEnableOrChangeVaultPassword: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onToggleVaultBiometric: (Boolean) -> Unit = {},
    onUpdateVaultHint: (String) -> Unit = {},
    onDisableVaultLock: (String) -> Boolean = { false },
    onVerifyCurrentVaultPassword: (String) -> Boolean = { false },
    onAccountLinked: (FirebaseUser) -> Unit = {}
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current
    val textColor = style.ink
    val mutedColor = style.muted

    var showAddMemberDialog by remember { mutableStateOf(false) }
    var showAddDocDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }
    var activeFilterDrawer by remember { mutableStateOf(VaultDockTab.NONE) }

    val filteredDocs = remember(savedDocs, selectedMemberId, selectedCategory) {
        savedDocs.filter { doc ->
            val memberMatch = selectedMemberId == null || doc.memberId == selectedMemberId
            val catMatch = selectedCategory == null || doc.categoryName == selectedCategory.name
            memberMatch && catMatch
        }
    }

    val activeMemberName = remember(familyMembers, selectedMemberId) {
        familyMembers.firstOrNull { it.id == selectedMemberId }?.name
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Slim Modern Creative Header
            ModernCreativeHeader(
                title = "الحافظة الرقمية والعائلة",
                subtitle = if (vaultSecurityState.isLockEnabled) {
                    "${savedDocs.size} مستمسكات • محمية بكلمة مرور"
                } else {
                    "${savedDocs.size} مستمسكات محفوظة • ${familyMembers.size} أفراد"
                },
                onBack = onBack,
                trailingContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Lock Now quick button when vault lock is active
                        if (vaultSecurityState.isLockEnabled) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(Color.White.copy(alpha = 0.16f))
                                    .border(1.dp, style.valueLight.copy(alpha = 0.48f), RoundedCornerShape(13.dp))
                                    .bouncyClickable(onClick = onLockVaultNow)
                                    .testTag("vault_lock_now_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "قفل الحافظة الآن",
                                    tint = style.valueLight,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Vault Security Setup / Management Button (Password, Fingerprint, Hint)
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    if (vaultSecurityState.isLockEnabled) {
                                        style.valueLight.copy(alpha = 0.24f)
                                    } else {
                                        Color.White.copy(alpha = 0.16f)
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (vaultSecurityState.isLockEnabled) {
                                        style.valueLight.copy(alpha = 0.80f)
                                    } else {
                                        Color.White.copy(alpha = 0.28f)
                                    },
                                    RoundedCornerShape(13.dp)
                                )
                                .bouncyClickable { showSecurityDialog = true }
                                .testTag("vault_security_settings_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (vaultSecurityState.isLockEnabled) Icons.Default.Security else Icons.Default.Lock,
                                contentDescription = "إعدادات قفل الحافظة الرقمية",
                                tint = if (vaultSecurityState.isLockEnabled) style.valueLight else Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                .bouncyClickable { showAddMemberDialog = true }
                                .padding(horizontal = 11.dp)
                                .testTag("add_family_member_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = "إضافة فرد",
                                tint = style.valueInk,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "فرد",
                                color = style.valueInk,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            )

            // Active Filter Indicator Banner (only visible when a filter is active)
            AnimatedVisibility(
                visible = selectedMemberId != null || selectedCategory != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(style.primaryBright.copy(alpha = if (isDark) 0.16f else 0.10f))
                        .border(1.dp, style.primaryBright.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = buildString {
                            append("التصفية: ")
                            if (activeMemberName != null) append(activeMemberName)
                            if (activeMemberName != null && selectedCategory != null) append(" • ")
                            if (selectedCategory != null) append(selectedCategory.arabicTitle)
                        },
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "إلغاء",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.primaryBright,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .bouncyClickable {
                                onSelectMember(null)
                                onSelectCategory(null)
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Main Vault Workspace (Clean Empty Hero OR Staggered Document Cards)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                AnimatedContent(
                    targetState = Triple(selectedMemberId, selectedCategory, filteredDocs),
                    transitionSpec = {
                        (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                            (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
                    },
                    label = "vault_content_transition"
                ) { (_, _, docsToShow) ->
                    if (docsToShow.isEmpty()) {
                        VaultAnimatedEmptyHero(
                            hasFilterActive = selectedMemberId != null || selectedCategory != null,
                            onAddDocument = {
                                onClearDraftImages()
                                showAddDocDialog = true
                            },
                            onClearFilter = {
                                onSelectMember(null)
                                onSelectCategory(null)
                            }
                        )
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            docsToShow.forEachIndexed { idx, doc ->
                                StaggeredEntrance(index = idx.coerceAtMost(7)) {
                                    VaultDocumentCard(
                                        doc = doc,
                                        isDark = isDark,
                                        onAddToSheet = { onSendDocToSheet(doc) },
                                        onDelete = { onDeleteVaultDoc(doc) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }

            // Expandable Floating Filter Drawer (above the Bottom Dock)
            AnimatedVisibility(
                visible = activeFilterDrawer != VaultDockTab.NONE,
                enter = expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(220)),
                exit = shrinkVertically(shrinkTowards = Alignment.Bottom, animationSpec = tween(180)) + fadeOut(tween(150))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .shadow(12.dp, RoundedCornerShape(22.dp))
                        .clip(RoundedCornerShape(22.dp))
                        .background(style.cardSurface.copy(alpha = if (isDark) 0.95f else 0.98f))
                        .border(1.dp, style.cardBorder, RoundedCornerShape(22.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (activeFilterDrawer == VaultDockTab.FAMILY_FILTER) {
                                "تصفية حسب أفراد العائلة"
                            } else {
                                "تصفية حسب التصنيف الرسمي"
                            },
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = textColor
                        )
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(style.bgStart)
                                .border(0.8.dp, style.cardBorder, CircleShape)
                                .bouncyClickable { activeFilterDrawer = VaultDockTab.NONE },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق الفلتر",
                                tint = mutedColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    AnimatedContent(
                        targetState = activeFilterDrawer,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "vault_drawer_switch"
                    ) { drawer ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (drawer == VaultDockTab.FAMILY_FILTER) {
                                AnimatedFilterChip(
                                    label = "الكل (${savedDocs.size})",
                                    isSelected = selectedMemberId == null,
                                    onClick = { onSelectMember(null) }
                                )
                                familyMembers.forEach { member ->
                                    val count = savedDocs.count { it.memberId == member.id }
                                    AnimatedFilterChip(
                                        label = "${member.name} ($count)",
                                        isSelected = selectedMemberId == member.id,
                                        onClick = { onSelectMember(member.id) }
                                    )
                                }
                            } else if (drawer == VaultDockTab.CATEGORY_FILTER) {
                                AnimatedFilterChip(
                                    label = "جميع التصنيفات",
                                    isSelected = selectedCategory == null,
                                    onClick = { onSelectCategory(null) }
                                )
                                DocumentCategory.entries.forEach { cat ->
                                    AnimatedFilterChip(
                                        label = cat.arabicTitle,
                                        isSelected = selectedCategory == cat,
                                        onClick = { onSelectCategory(cat) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Canva / PicsArt Bottom Studio Dock (Family • Categories • Center Luminous + Scan CTA)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .shadow(14.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(style.cardSurface.copy(alpha = if (isDark) 0.95f else 0.98f))
                    .border(1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedStudioDockTool(
                    label = "العائلة",
                    icon = Icons.Default.Person,
                    isActive = activeFilterDrawer == VaultDockTab.FAMILY_FILTER || selectedMemberId != null,
                    badgeText = if (familyMembers.isNotEmpty()) "${familyMembers.size}" else null,
                    testTag = "vault_dock_family",
                    onClick = {
                        activeFilterDrawer = if (activeFilterDrawer == VaultDockTab.FAMILY_FILTER) {
                            VaultDockTab.NONE
                        } else {
                            VaultDockTab.FAMILY_FILTER
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                // Center Luminous Primary Scan & Save Document CTA
                Row(
                    modifier = Modifier
                        .weight(1.7f)
                        .height(50.dp)
                        .shadow(8.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                        .border(1.2.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                        .bouncyClickable(pressedScale = 0.94f) {
                            onClearDraftImages()
                            showAddDocDialog = true
                        }
                        .padding(horizontal = 12.dp)
                        .testTag("fab_add_vault_doc"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = null,
                        tint = style.valueInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "حفظ مستمسك",
                        color = style.valueInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }

                AnimatedStudioDockTool(
                    label = "التصنيفات",
                    icon = Icons.Default.FilterList,
                    isActive = activeFilterDrawer == VaultDockTab.CATEGORY_FILTER || selectedCategory != null,
                    badgeText = if (selectedCategory != null) "1" else null,
                    testTag = "vault_dock_categories",
                    onClick = {
                        activeFilterDrawer = if (activeFilterDrawer == VaultDockTab.CATEGORY_FILTER) {
                            VaultDockTab.NONE
                        } else {
                            VaultDockTab.CATEGORY_FILTER
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    if (showAddMemberDialog) {
        AddFamilyMemberDialog(
            isDark = isDark,
            existingMembers = familyMembers,
            onDismiss = { showAddMemberDialog = false },
            onAdd = { name, rel, color ->
                onAddFamilyMember(name, rel, color)
                showAddMemberDialog = false
            },
            onDeleteMember = onDeleteFamilyMember
        )
    }

    if (showAddDocDialog && familyMembers.isNotEmpty()) {
        AddVaultDocumentDialog(
            isDark = isDark,
            familyMembers = familyMembers,
            allSpecs = allSpecs,
            initialMemberId = selectedMemberId,
            draftFrontPath = draftFrontPath,
            draftBackPath = draftBackPath,
            onRequestImage = onRequestDraftImage,
            onSave = { member, spec, twoSided, notes ->
                onSaveDocToVault(member, spec, twoSided, notes)
                showAddDocDialog = false
            },
            onDismiss = { showAddDocDialog = false }
        )
    }

    if (showSecurityDialog) {
        VaultSecuritySettingsDialog(
            isDark = isDark,
            securityState = vaultSecurityState,
            currentUser = currentUser,
            onEnableOrChangePassword = onEnableOrChangeVaultPassword,
            onToggleBiometric = onToggleVaultBiometric,
            onUpdateHintOnly = onUpdateVaultHint,
            onDisableLock = onDisableVaultLock,
            onVerifyCurrentPassword = onVerifyCurrentVaultPassword,
            onAccountLinked = onAccountLinked,
            onDismiss = { showSecurityDialog = false }
        )
    }
}

@Composable
private fun VaultAnimatedEmptyHero(
    hasFilterActive: Boolean,
    onAddDocument: () -> Unit,
    onClearFilter: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val infiniteTransition = rememberInfiniteTransition(label = "vault_empty_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "vault_ring_pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .shadow(10.dp, RoundedCornerShape(28.dp))
            .clip(RoundedCornerShape(28.dp))
            .background(style.cardSurface.copy(alpha = 0.96f))
            .border(1.2.dp, style.cardBorder, RoundedCornerShape(28.dp))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.35f)
            val baseR = size.minDimension * 0.20f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(style.valueLight.copy(alpha = 0.20f), Color.Transparent),
                    center = center,
                    radius = baseR * 1.9f * pulse
                ),
                radius = baseR * 1.9f * pulse,
                center = center
            )
            drawCircle(
                color = style.primaryBright.copy(alpha = 0.20f),
                radius = baseR * 1.25f * pulse,
                center = center,
                style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.widthIn(max = 350.dp)
        ) {
            StaggeredEntrance(index = 0) {
                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .shadow(14.dp, RoundedCornerShape(26.dp))
                        .clip(RoundedCornerShape(26.dp))
                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                        .border(2.dp, style.valueLight.copy(alpha = 0.85f), RoundedCornerShape(26.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderSpecial,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            StaggeredEntrance(index = 1) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (hasFilterActive) "لا توجد مستمسكات مطابقة للتصفية" else "حافظتك الرقمية جاهزة",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "امسح مستمسكاتك وعائلتك مرة واحدة واحفظها مقصوصة بدقة لتستدعيها في أي ورقة طباعة خلال ثوانٍ.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = style.muted,
                        textAlign = TextAlign.Center,
                        lineHeight = 22.sp
                    )
                }
            }

            StaggeredEntrance(index = 2) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .shadow(10.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                        .border(1.dp, style.valueLight.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
                        .bouncyClickable(onClick = if (hasFilterActive) onClearFilter else onAddDocument)
                        .testTag("empty_vault_add_doc_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (hasFilterActive) Icons.Default.Close else Icons.Default.Add,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasFilterActive) "عرض جميع المستمسكات" else "إضافة ومسح مستمسك الآن",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun VaultDocumentCard(
    doc: SavedDocumentEntity,
    isDark: Boolean,
    onAddToSheet: () -> Unit,
    onDelete: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val textColor = style.ink
    val mutedColor = style.muted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isDark) 6.dp else 9.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(style.cardSurface)
            .border(1.1.dp, style.cardBorder, RoundedCornerShape(24.dp))
            .padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(style.primaryBright.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = style.primaryBright,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = doc.docTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${doc.memberName} • ${doc.widthMm.toInt()}×${doc.heightMm.toInt()} مم",
                        style = MaterialTheme.typography.bodySmall,
                        color = mutedColor
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DangerRed.copy(alpha = 0.12f))
                    .bouncyClickable(onClick = onDelete),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "حذف المستمسك",
                    tint = DangerRed,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        // Front & Back Thumbnail Previews
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (doc.frontImagePath != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(106.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = File(doc.frontImagePath),
                        contentDescription = "الوجه",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("الوجه", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
            if (doc.twoSided && doc.backImagePath != null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(106.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = File(doc.backImagePath),
                        contentDescription = "الظهر",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.62f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text("الظهر", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        if (doc.notes.isNotBlank()) {
            Text(
                text = "ملاحظة: ${doc.notes}",
                fontSize = 12.sp,
                color = mutedColor
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                .bouncyClickable(pressedScale = 0.96f, onClick = onAddToSheet),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Print, contentDescription = null, tint = style.valueLight, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("إدراج في ورقة الطباعة فوراً", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.5.sp)
        }
    }
}

@Composable
private fun AddFamilyMemberDialog(
    isDark: Boolean,
    existingMembers: List<FamilyMemberEntity>,
    onDismiss: () -> Unit,
    onAdd: (String, String, Long) -> Unit,
    onDeleteMember: (FamilyMemberEntity) -> Unit
) {
    val style = LocalAppVisualStyle.current
    var name by remember { mutableStateOf("") }
    var relation by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = style.surfaceModal,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, style.cardBorder, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "إدارة أفراد العائلة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) style.highlightAccent else style.primaryDeep
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الفرد (مثال: أحمد / الوالد)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = relation,
                    onValueChange = { relation = it },
                    label = { Text("صلة القرابة أو الوصف") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                        .bouncyClickable { if (name.isNotBlank()) onAdd(name, relation, 0xFF1F7A4D) },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.PersonAdd, contentDescription = null, tint = style.valueLight, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("إضافة فرد جديد", color = Color.White, fontWeight = FontWeight.ExtraBold)
                }

                if (existingMembers.size > 1) {
                    Text(
                        text = "الأفراد الحاليون:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = style.muted
                    )
                    existingMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(style.cardSurface)
                                .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${member.name} (${member.relationLabel})", color = style.ink, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "حذف الفرد",
                                tint = DangerRed,
                                modifier = Modifier
                                    .size(22.dp)
                                    .bouncyClickable { onDeleteMember(member) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddVaultDocumentDialog(
    isDark: Boolean,
    familyMembers: List<FamilyMemberEntity>,
    allSpecs: List<DocumentSpec>,
    initialMemberId: Long?,
    draftFrontPath: String?,
    draftBackPath: String?,
    onRequestImage: (Int) -> Unit,
    onSave: (FamilyMemberEntity, DocumentSpec, Boolean, String) -> Unit,
    onDismiss: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    var selectedMember by remember {
        mutableStateOf(familyMembers.find { it.id == initialMemberId } ?: familyMembers.first())
    }
    var selectedSpec by remember { mutableStateOf(allSpecs.first()) }
    var twoSided by remember(selectedSpec) { mutableStateOf(selectedSpec.defaultTwoSided) }
    var notes by remember { mutableStateOf("") }

    var showMemberMenu by remember { mutableStateOf(false) }
    var showSpecMenu by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = style.surfaceModal,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, style.cardBorder, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "مسح وحفظ مستمسك في الحافظة",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) style.highlightAccent else style.primaryDeep
                )

                // Member Selector
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(style.cardSurface)
                            .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                            .bouncyClickable { showMemberMenu = true }
                            .padding(13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("صاحب المستمسك: ${selectedMember.name}", color = style.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("تغيير ▼", color = style.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    DropdownMenu(
                        expanded = showMemberMenu,
                        onDismissRequest = { showMemberMenu = false }
                    ) {
                        familyMembers.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m.name) },
                                onClick = {
                                    selectedMember = m
                                    showMemberMenu = false
                                }
                            )
                        }
                    }
                }

                // Document Spec Selector
                Box {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(style.cardSurface)
                            .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                            .bouncyClickable { showSpecMenu = true }
                            .padding(13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${selectedSpec.title} (${selectedSpec.dimensionsLabel})",
                            color = style.ink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text("النوع ▼", color = style.primaryBright, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    DropdownMenu(
                        expanded = showSpecMenu,
                        onDismissRequest = { showSpecMenu = false },
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        allSpecs.forEach { spec ->
                            DropdownMenuItem(
                                text = { Text("${spec.title} — ${spec.dimensionsLabel}") },
                                onClick = {
                                    selectedSpec = spec
                                    twoSided = spec.defaultTwoSided
                                    showSpecMenu = false
                                }
                            )
                        }
                    }
                }

                // Two-Sided Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("مستند بوجهين (الوجه والظهر)", color = style.ink, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                    Switch(checked = twoSided, onCheckedChange = { twoSided = it })
                }

                // Capture Front & Back Slots
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VaultCaptureSlot(
                        label = "صورة الوجه",
                        imagePath = draftFrontPath,
                        modifier = Modifier.weight(1f),
                        onClick = { onRequestImage(0) }
                    )
                    if (twoSided) {
                        VaultCaptureSlot(
                            label = "صورة الظهر",
                            imagePath = draftBackPath,
                            modifier = Modifier.weight(1f),
                            onClick = { onRequestImage(1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظة أو رقم المستمسك (اختياري)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                            .bouncyClickable { onSave(selectedMember, selectedSpec, twoSided, notes) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = style.valueLight, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("حفظ في الحافظة", color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Box(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(style.bgStart)
                            .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                            .bouncyClickable(onClick = onDismiss)
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("إلغاء", color = style.ink, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultCaptureSlot(
    label: String,
    imagePath: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    Box(
        modifier = modifier
            .height(104.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(style.primaryBright.copy(alpha = 0.08f))
            .border(1.5.dp, style.primaryBright.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .bouncyClickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (imagePath != null) {
            AsyncImage(
                model = File(imagePath),
                contentDescription = label,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = style.primaryBright)
                Text("＋ $label", color = style.primaryBright, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            }
        }
    }
}

private enum class TemplateFilterTab(val label: String) {
    ALL("الكل"),
    PHOTOS("صور شخصية"),
    BUNDLES("معاملات رسمية")
}

// =================================================================================================
// 2. TEMPLATES STUDIO — Interactive Visual A4 Blueprint Gallery & Live Slot Inspector
// =================================================================================================
@Composable
fun TemplatesScreen(
    isDark: Boolean,
    familyMembers: List<FamilyMemberEntity>,
    onBack: () -> Unit,
    onApplyTemplate: (PresetTemplate, Long?) -> Unit
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current
    val textColor = style.ink
    val mutedColor = style.muted
    var selectedMemberId by remember { mutableStateOf<Long?>(familyMembers.firstOrNull()?.id) }
    var activeFilter by remember { mutableStateOf(TemplateFilterTab.ALL) }
    var inspectingBlueprint by remember { mutableStateOf<TemplatePreviewBlueprint?>(null) }

    val allBlueprints = remember {
        IraqiDocumentCatalog.presetTemplates.map { buildTemplatePreviewBlueprint(it) }
    }
    val visibleBlueprints = remember(allBlueprints, activeFilter) {
        when (activeFilter) {
            TemplateFilterTab.ALL -> allBlueprints
            TemplateFilterTab.PHOTOS -> allBlueprints.filter { it.isPhotoOnly }
            TemplateFilterTab.BUNDLES -> allBlueprints.filter { !it.isPhotoOnly }
        }
    }
    val selectedMemberLabel = remember(selectedMemberId, familyMembers) {
        familyMembers.find { it.id == selectedMemberId }?.name ?: "قالب فارغ (إضافة يدوية)"
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            ModernCreativeHeader(
                title = "قوالب المعاملات الجاهزة",
                subtitle = "اضغط على مخطط الورقة للمعاينة التفاعلية بالمليمتر",
                onBack = onBack
            )

            // Floating Auto-Fill Member Selector + Category Filter Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(style.cardSurface)
                    .border(1.dp, style.cardBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = style.valueDark,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "التعبئة التلقائية من الحافظة الرقمية:",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = textColor
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedFilterChip(
                        label = "قالب فارغ",
                        isSelected = selectedMemberId == null,
                        onClick = { selectedMemberId = null }
                    )
                    familyMembers.forEach { member ->
                        AnimatedFilterChip(
                            label = member.name,
                            isSelected = selectedMemberId == member.id,
                            onClick = { selectedMemberId = member.id }
                        )
                    }
                }

                // Quick Template Type Filter Pills
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TemplateFilterTab.entries.forEach { tab ->
                        val count = when (tab) {
                            TemplateFilterTab.ALL -> allBlueprints.size
                            TemplateFilterTab.PHOTOS -> allBlueprints.count { it.isPhotoOnly }
                            TemplateFilterTab.BUNDLES -> allBlueprints.count { !it.isPhotoOnly }
                        }
                        AnimatedFilterChip(
                            label = "${tab.label} ($count)",
                            isSelected = activeFilter == tab,
                            onClick = { activeFilter = tab }
                        )
                    }
                }
            }

            // Visual Interactive Template Blueprint Cards Gallery
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                visibleBlueprints.forEachIndexed { idx, blueprint ->
                    val template = blueprint.template
                    StaggeredEntrance(index = idx) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(if (isDark) 6.dp else 10.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(style.cardSurface)
                                .border(1.1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                .padding(13.dp)
                                .testTag("template_card_${template.id}"),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Live Real-Proportion Interactive A4 Blueprint Thumbnail
                            InteractiveTemplateA4Thumbnail(
                                blueprint = blueprint,
                                accentIndex = idx,
                                onInspectClick = { inspectingBlueprint = blueprint }
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(9.dp))
                                            .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = template.badgeText,
                                            color = style.valueInk,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = blueprint.summaryLabel,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isDark) style.highlightAccent else style.primaryBright,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = template.title,
                                    fontSize = 14.5.sp,
                                    lineHeight = 19.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = textColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Descriptive Content Chips showing exact documents/sizes inside the A4 blueprint
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    blueprint.contentPills.forEach { pillText ->
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isDark) {
                                                        style.primaryBright.copy(alpha = 0.16f)
                                                    } else {
                                                        style.primaryBright.copy(alpha = 0.10f)
                                                    }
                                                )
                                                .border(
                                                    0.8.dp,
                                                    style.primaryBright.copy(alpha = 0.28f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            Text(
                                                text = pillText,
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) style.highlightAccent else style.primaryDeep,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = template.subtitle,
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = mutedColor,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                // Action Row: Primary Apply CTA + Interactive Blueprint Preview Button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                                            .bouncyClickable(pressedScale = 0.95f) {
                                                onApplyTemplate(template, selectedMemberId)
                                            }
                                            .testTag("template_apply_${template.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Default.AutoAwesomeMotion,
                                            contentDescription = null,
                                            tint = style.valueLight,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "تجهيز الورقة",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.5.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(13.dp))
                                            .background(style.primaryBright.copy(alpha = 0.14f))
                                            .border(1.dp, style.primaryBright.copy(alpha = 0.35f), RoundedCornerShape(13.dp))
                                            .bouncyClickable(pressedScale = 0.90f) {
                                                inspectingBlueprint = blueprint
                                            }
                                            .testTag("template_inspect_${template.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Visibility,
                                            contentDescription = "معاينة تفاعلية لمخطط ${template.title}",
                                            tint = if (isDark) style.highlightAccent else style.primaryDeep,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Full-Screen Interactive A4 Blueprint Inspector Dialog
    inspectingBlueprint?.let { activeBlueprint ->
        InteractiveTemplateBlueprintDialog(
            blueprint = activeBlueprint,
            selectedMemberLabel = selectedMemberLabel,
            onDismiss = { inspectingBlueprint = null },
            onApplyTemplate = {
                inspectingBlueprint = null
                onApplyTemplate(activeBlueprint.template, selectedMemberId)
            }
        )
    }
}

// =================================================================================================
// 3. CUSTOM SIZES & DIMENSIONS STUDIO — Floating Dock Tabs + Live Interactive Millimeter Visualizer
// =================================================================================================
@Composable
fun CustomSizesScreen(
    isDark: Boolean,
    allSpecs: List<DocumentSpec>,
    onBack: () -> Unit,
    onAddCustomSpec: (String, Float, Float, DocumentCategory, Boolean) -> Unit,
    onDeleteCustomSpec: (DocumentSpec) -> Unit,
    onStartSheetWithSpec: (DocumentSpec) -> Unit
) {
    BackHandler(onBack = onBack)

    val style = LocalAppVisualStyle.current
    val textColor = style.ink
    val mutedColor = style.muted

    var activeDockTab by remember { mutableStateOf(CustomSizesDockTab.CATALOG) }
    var selectedCategory by remember { mutableStateOf<DocumentCategory?>(null) }

    var customTitle by remember { mutableStateOf("") }
    var customWidth by remember { mutableStateOf("85") }
    var customHeight by remember { mutableStateOf("55") }
    var customTwoSided by remember { mutableStateOf(true) }

    val filteredSpecs = remember(allSpecs, selectedCategory) {
        if (selectedCategory == null) allSpecs else allSpecs.filter { it.category == selectedCategory }
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .padding(bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ModernCreativeHeader(
                title = "المقاسات والتصنيفات الرسمية",
                subtitle = "${allSpecs.size} قياس قانوني ومخصص بالمليمتر",
                onBack = onBack
            )

            // Animated Switch between Official Catalog & Live Millimeter Size Builder
            AnimatedContent(
                targetState = activeDockTab,
                transitionSpec = {
                    val forward = targetState == CustomSizesDockTab.CREATE_NEW
                    (fadeIn(tween(240)) + slideInHorizontally(tween(260)) { if (forward) it / 5 else -it / 5 }) togetherWith
                        (fadeOut(tween(170)) + slideOutHorizontally(tween(200)) { if (forward) -it / 5 else it / 5 })
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                label = "custom_sizes_tab_content"
            ) { tab ->
                if (tab == CustomSizesDockTab.CATALOG) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Category Filter Strip
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AnimatedFilterChip(
                                label = "الكل (${allSpecs.size})",
                                isSelected = selectedCategory == null,
                                onClick = { selectedCategory = null }
                            )
                            DocumentCategory.entries.forEach { cat ->
                                val count = allSpecs.count { it.category == cat }
                                if (count > 0) {
                                    AnimatedFilterChip(
                                        label = "${cat.arabicTitle} ($count)",
                                        isSelected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat }
                                    )
                                }
                            }
                        }

                        // Official & Custom Specs List
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            filteredSpecs.forEachIndexed { idx, spec ->
                                StaggeredEntrance(index = idx.coerceAtMost(7)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(if (isDark) 4.dp else 7.dp, RoundedCornerShape(20.dp))
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(style.cardSurface)
                                            .border(1.dp, style.cardBorder, RoundedCornerShape(20.dp))
                                            .bouncyClickable(pressedScale = 0.96f) { onStartSheetWithSpec(spec) }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Mini Proportional Card Silhouette
                                        MiniDimensionGlyph(
                                            widthMm = spec.widthMm,
                                            heightMm = spec.heightMm,
                                            accentColor = Color(spec.category.badgeColorHex)
                                        )

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = spec.title,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = textColor,
                                                fontSize = 14.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${spec.dimensionsLabel} • ${if (spec.defaultTwoSided) "وجه وظهر" else "وجه واحد"}",
                                                fontSize = 11.5.sp,
                                                color = mutedColor
                                            )
                                        }

                                        if (spec.isCustom) {
                                            Box(
                                                modifier = Modifier
                                                    .size(38.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(DangerRed.copy(alpha = 0.12f))
                                                    .bouncyClickable { onDeleteCustomSpec(spec) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = "حذف المقاس",
                                                    tint = DangerRed,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(style.primaryBright.copy(alpha = 0.14f))
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "ترتيب ←",
                                                    color = if (isDark) style.highlightAccent else style.primaryDeep,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                } else {
                    // Dedicated Modern Live Millimeter Size Builder
                    val previewW = (customWidth.toFloatOrNull() ?: 85f).coerceIn(15f, 297f)
                    val previewH = (customHeight.toFloatOrNull() ?: 55f).coerceIn(15f, 297f)
                    val animRatio by animateFloatAsState(
                        targetValue = (previewW / previewH).coerceIn(0.42f, 2.3f),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "custom_size_ratio"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Live Proportional Millimeter Blueprint Stage
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(166.dp)
                                .shadow(10.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd)))
                                .border(1.2.dp, style.valueLight.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val maxW = size.width * 0.66f
                                val maxH = size.height * 0.68f
                                val rectW: Float
                                val rectH: Float
                                if (maxW / maxH > animRatio) {
                                    rectH = maxH
                                    rectW = maxH * animRatio
                                } else {
                                    rectW = maxW
                                    rectH = maxW / animRatio
                                }
                                val left = (size.width - rectW) / 2f
                                val top = (size.height - rectH) / 2f

                                // Glowing Preview Card
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.18f),
                                    topLeft = Offset(left, top),
                                    size = Size(rectW, rectH),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx())
                                )
                                drawRoundRect(
                                    color = style.valueLight,
                                    topLeft = Offset(left, top),
                                    size = Size(rectW, rectH),
                                    cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                // Dashed inner safe margin
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.45f),
                                    topLeft = Offset(left + 8.dp.toPx(), top + 8.dp.toPx()),
                                    size = Size((rectW - 16.dp.toPx()).coerceAtLeast(4f), (rectH - 16.dp.toPx()).coerceAtLeast(4f)),
                                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                                    )
                                )
                            }

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = customTitle.ifBlank { "معاينة المقاس المخصص" },
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(style.valueLight)
                                        .padding(horizontal = 9.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${previewW.toInt()} × ${previewH.toInt()} مم",
                                        color = style.valueInk,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        // Builder Form Card
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(8.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(style.cardSurface)
                                .border(1.1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("اسم المستمسك أو الهوية (مثال: هوية نقابة / باج)") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_spec_title_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = customWidth,
                                    onValueChange = { customWidth = it },
                                    label = { Text("العرض (مم)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = customHeight,
                                    onValueChange = { customHeight = it },
                                    label = { Text("الارتفاع (مم)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "مستند بوجهين افتراضياً",
                                    color = textColor,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Switch(checked = customTwoSided, onCheckedChange = { customTwoSided = it })
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .shadow(8.dp, RoundedCornerShape(16.dp))
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                    .bouncyClickable {
                                        val w = customWidth.toFloatOrNull() ?: 85f
                                        val h = customHeight.toFloatOrNull() ?: 55f
                                        onAddCustomSpec(customTitle, w, h, DocumentCategory.CUSTOM, customTwoSided)
                                        customTitle = ""
                                        activeDockTab = CustomSizesDockTab.CATALOG
                                    }
                                    .testTag("save_custom_spec_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = style.valueInk)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "حفظ القياس المخصص في القائمة",
                                    color = style.valueInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            // Floating Bottom Studio Dock (Catalog vs Add Custom Size)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .shadow(14.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(style.cardSurface.copy(alpha = if (isDark) 0.95f else 0.98f))
                    .border(1.dp, style.cardBorder, RoundedCornerShape(24.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedStudioDockTool(
                    label = "المقاسات الرسمية",
                    icon = Icons.Default.GridView,
                    isActive = activeDockTab == CustomSizesDockTab.CATALOG,
                    badgeText = "${allSpecs.size}",
                    testTag = "sizes_dock_catalog",
                    onClick = { activeDockTab = CustomSizesDockTab.CATALOG },
                    modifier = Modifier.weight(1f)
                )
                AnimatedStudioDockTool(
                    label = "إضافة قياس جديد",
                    icon = Icons.Default.Straighten,
                    isActive = activeDockTab == CustomSizesDockTab.CREATE_NEW,
                    testTag = "sizes_dock_create",
                    onClick = { activeDockTab = CustomSizesDockTab.CREATE_NEW },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MiniDimensionGlyph(
    widthMm: Float,
    heightMm: Float,
    accentColor: Color
) {
    val ratio = (widthMm / heightMm.coerceAtLeast(1f)).coerceIn(0.55f, 1.85f)
    Box(
        modifier = Modifier
            .size(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accentColor.copy(alpha = 0.14f))
            .border(1.dp, accentColor.copy(alpha = 0.30f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(28.dp)) {
            val rw: Float
            val rh: Float
            if (ratio >= 1f) {
                rw = size.width * 0.92f
                rh = rw / ratio
            } else {
                rh = size.height * 0.92f
                rw = rh * ratio
            }
            drawRoundRect(
                color = accentColor,
                topLeft = Offset((size.width - rw) / 2f, (size.height - rh) / 2f),
                size = Size(rw, rh),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}
