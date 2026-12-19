package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FaceRetouchingNatural
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Portrait
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.data.FamilyMemberEntity
import com.example.data.SavedDocumentEntity
import com.example.model.DocumentCategory
import com.example.model.DocumentSpec
import com.example.model.PageSizeSpec
import com.example.model.PlacedSlot
import com.example.model.ShadowStyle
import com.example.model.SheetEntry
import com.example.model.SheetPageConfig
import com.example.ui.theme.BgLightStart
import com.example.ui.theme.BorderDark
import com.example.ui.theme.BorderLight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.GlassDark
import com.example.ui.theme.GlassLight
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldInk
import com.example.ui.theme.GoldLight
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkLight
import com.example.ui.theme.LocalAppVisualStyle
import com.example.ui.theme.MintHighlight
import com.example.ui.theme.MutedDark
import com.example.ui.theme.MutedLight
import com.example.ui.theme.SurfaceDarkModal
import com.example.util.ExportFormat
import com.example.util.SheetLayoutEngine
import java.io.File
import java.util.Locale
import kotlin.math.abs
import kotlin.math.max

data class ActiveDragOverlayInfo(
    val entryId: Long,
    val sideIndex: Int,
    val copyIndex: Int,
    val title: String,
    val xMm: Float,
    val yMm: Float,
    val widthMm: Float,
    val heightMm: Float,
    val snappedVerticalGuideMm: Float? = null,
    val snappedHorizontalGuideMm: Float? = null
)

private enum class InspectorBarTab(
    val shortTitle: String,
    val title: String,
    val icon: ImageVector
) {
    SPEC("القياس", "القياس والنوع", Icons.Default.Straighten),
    REPEAT("التكرار", "التكرار والنسخ", Icons.Default.ContentCopy),
    IMAGE_CROP("الصورة", "الصورة والقص", Icons.Default.Crop),
    TILT("الميلان", "عجلة تعديل الميلان", Icons.Default.Straighten),
    LAYOUT("التدوير", "الترتيب والتدوير", Icons.AutoMirrored.Filled.RotateRight),
    STYLE_SAVE("المظهر", "المظهر والحفظ", Icons.Default.Tune)
}

private enum class StudioBottomDrawer {
    NONE,
    ADD_DOCUMENT,
    PAGES,
    PAPER_SIZE
}

private fun formatMm(value: Float): String {
    return if (abs(value - value.toInt()) < 0.08f) {
        "${value.toInt()}"
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}

@Composable
fun SheetEditorScreen(
    isDark: Boolean,
    pageSize: PageSizeSpec,
    sheetPages: List<SheetPageConfig>,
    activePageIndex: Int,
    entries: List<SheetEntry>,
    selectedEntryId: Long?,
    selectedSide: Int,
    allSpecs: List<DocumentSpec>,
    familyMembers: List<FamilyMemberEntity>,
    savedVaultDocs: List<SavedDocumentEntity>,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectPageSize: (PageSizeSpec) -> Unit,
    onSelectPage: (Int) -> Unit,
    onAddNewPage: () -> Unit,
    onDeletePage: (Int) -> Unit,
    onTogglePageOrientation: () -> Unit,
    onTogglePageRulers: () -> Unit,
    onAddTwoSided: () -> Unit,
    onAddOneSided: () -> Unit,
    onAddPersonalPhotos: () -> Unit,
    onAddFromVault: (SavedDocumentEntity) -> Unit,
    onOpenVaultScreen: () -> Unit,
    onSelectSlot: (Long?, Int) -> Unit,
    onRequestSlotImage: (Long, Int) -> Unit,
    onUpdateSlotPositionMm: (Long, Int, Int, Float, Float) -> Unit,
    onResetSelectedPositions: () -> Unit,
    onResetAllPositions: () -> Unit,
    onUpdateSelectedSpec: (DocumentSpec) -> Unit,
    onUpdateRepeatCount: (Int) -> Unit,
    onSelectSide: (Int) -> Unit,
    onOpenCrop: (Boolean) -> Unit,
    onRotateSize: () -> Unit,
    onSwapSides: () -> Unit,
    onToggleMode: () -> Unit,
    onDeleteSelected: () -> Unit,
    onSaveSelectedToVault: (SheetEntry, FamilyMemberEntity) -> Unit,
    onUpdateCornerRadius: (Float) -> Unit,
    onUpdateShadow: (ShadowStyle) -> Unit,
    onExport: (ExportFormat, Boolean) -> Unit,
    onOpenSettingsModal: () -> Unit = {},
    workspaceTitle: String = "ورقة المستمسكات",
    onResetWorkspaceSheet: () -> Unit = {},
    onOpenPhotoStudioForSelected: () -> Unit = {},
    onUpdateSelectedTilt: (Float) -> Unit = {},
    onToggleSelectedFlipHorizontal: () -> Unit = {},
    onRotateSelectedImage90: () -> Unit = {},
    onDuplicatePage: (Int) -> Unit = {},
    onClearActivePage: () -> Unit = {},
    onTogglePageSnap: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val style = LocalAppVisualStyle.current

    val renderedPages = remember(sheetPages, entries) {
        SheetLayoutEngine.computeMultiSheetPages(sheetPages, entries)
    }
    // Strictly isolate selection, custom positions, and rendered slots to the currently active page tab
    val selectedEntry = remember(entries, selectedEntryId, activePageIndex) {
        entries.find { it.id == selectedEntryId && it.pageIndex == activePageIndex }
    }
    val hasAnyCustomPositions = remember(entries, activePageIndex) {
        entries.any { it.pageIndex == activePageIndex && it.customSlotPositionsMm.isNotEmpty() }
    }
    val entryCountByPage = remember(entries) {
        entries.groupingBy { it.pageIndex }.eachCount()
    }
    val activePageHasEntries = remember(entryCountByPage, activePageIndex) {
        (entryCountByPage[activePageIndex] ?: 0) > 0
    }
    val activePageConfig = remember(sheetPages, activePageIndex, pageSize) {
        sheetPages.find { it.pageIndex == activePageIndex }
            ?: SheetPageConfig(pageIndex = 0, pageSize = pageSize)
    }
    val activeTabRenderedPages = remember(renderedPages, activePageIndex, activePageConfig) {
        renderedPages.filter { it.config.pageIndex == activePageIndex }.ifEmpty {
            listOf(
                com.example.model.RenderedSheetPage(
                    displayPageNumber = activePageIndex + 1,
                    config = activePageConfig,
                    slots = emptyList()
                )
            )
        }
    }

    var activeDragInfo by remember { mutableStateOf<ActiveDragOverlayInfo?>(null) }
    var activeDrawer by remember { mutableStateOf(StudioBottomDrawer.NONE) }
    var showExportModal by remember { mutableStateOf(false) }
    var showVaultQuickPickDialog by remember { mutableStateOf(false) }
    var isDraggingTiltWheel by remember { mutableStateOf(false) }

    // Ensure any active drag overlay is cleared when switching page tabs
    LaunchedEffect(activePageIndex) {
        activeDragInfo = null
    }
    // Close bottom drawer automatically when user selects an element on the paper
    LaunchedEffect(selectedEntryId) {
        if (selectedEntryId != null) {
            activeDrawer = StudioBottomDrawer.NONE
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Minimal Canva / PicsArt Studio Top Bar (keeps the canvas wide open!)
            EditorTopBar(
                isDark = isDark,
                workspaceTitle = workspaceTitle,
                activePageNumber = activePageIndex + 1,
                totalPageCount = sheetPages.size,
                pageSizeShortLabel = activePageConfig.pageSize.shortLabel,
                isPagesDrawerOpen = activeDrawer == StudioBottomDrawer.PAGES,
                onBack = {
                    if (activeDrawer != StudioBottomDrawer.NONE) {
                        activeDrawer = StudioBottomDrawer.NONE
                    } else {
                        onBack()
                    }
                },
                onTogglePagesDrawer = {
                    onSelectSlot(null, 0)
                    activeDrawer = if (activeDrawer == StudioBottomDrawer.PAGES) {
                        StudioBottomDrawer.NONE
                    } else {
                        StudioBottomDrawer.PAGES
                    }
                },
                onOpenExportModal = {
                    activeDrawer = StudioBottomDrawer.NONE
                    showExportModal = true
                },
                onOpenSettingsModal = {
                    activeDrawer = StudioBottomDrawer.NONE
                    onOpenSettingsModal()
                }
            )

            // 2. Live Millimeter Telemetry Banner (appears smoothly only when dragging or element selected)
            val highlightedSlot = remember(activeTabRenderedPages, selectedEntryId, selectedSide) {
                activeTabRenderedPages.flatMap { it.slots }.firstOrNull {
                    it.entry.id == selectedEntryId && (!it.entry.twoSided || it.sideIndex == selectedSide)
                }
            }
            AnimatedVisibility(
                visible = activeDragInfo != null || highlightedSlot != null,
                enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
                exit = fadeOut(tween(160)) + slideOutVertically { -it / 2 }
            ) {
                DragAndDropMillimeterHudBar(
                    isDark = isDark,
                    activePageConfig = activePageConfig,
                    activeDragInfo = activeDragInfo,
                    selectedSlot = highlightedSlot
                )
            }

            // 3. Maximized Creative Studio Canvas Workspace with Animated Page Transitions
            val bottomDockPadding = if (selectedEntry != null) 146.dp else 112.dp
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .drawBehind {
                        val stepPx = 20.dp.toPx()
                        val dotRadius = 1.15.dp.toPx()
                        val dotColor = if (isDark) style.highlightAccent.copy(alpha = 0.20f) else style.primaryDeep.copy(alpha = 0.13f)
                        var x = stepPx / 2f
                        while (x < size.width) {
                            var y = stepPx / 2f
                            while (y < size.height) {
                                drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
                                y += stepPx
                            }
                            x += stepPx
                        }
                    }
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null
                    ) {
                        if (selectedEntryId != null) onSelectSlot(null, 0)
                        if (activeDrawer != StudioBottomDrawer.NONE) activeDrawer = StudioBottomDrawer.NONE
                    }
                    .verticalScroll(rememberScrollState(), enabled = activeDragInfo == null)
                    .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = bottomDockPadding),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                AnimatedContent(
                    targetState = activePageConfig.pageUid,
                    transitionSpec = {
                        (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                            (fadeOut(tween(180)) + scaleOut(targetScale = 0.97f, animationSpec = tween(180)))
                    },
                    label = "sheet_page_canvas_transition"
                ) { _ ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        activeTabRenderedPages.forEachIndexed { subIdx, renderedPage ->
                            val pageConfig = renderedPage.config
                            val displayPageNum = if (activeTabRenderedPages.size > 1) {
                                renderedPage.displayPageNumber
                            } else {
                                pageConfig.pageIndex + 1
                            }
                            PhysicalPageCanvas(
                                pageNumber = displayPageNum,
                                pageConfig = pageConfig,
                                isActivePage = true,
                                slots = renderedPage.slots,
                                isEmptySheet = renderedPage.slots.isEmpty(),
                                selectedEntryId = selectedEntry?.id,
                                selectedSide = selectedSide,
                                isDark = isDark,
                                snapToGuides = pageConfig.snapToGuides,
                                isDraggingTiltWheel = isDraggingTiltWheel,
                                activeDragInfo = activeDragInfo,
                                onPageTap = {
                                    if (selectedEntryId != null) onSelectSlot(null, 0)
                                    if (activeDrawer != StudioBottomDrawer.NONE) activeDrawer = StudioBottomDrawer.NONE
                                },
                                onSlotClick = { slot ->
                                    activeDrawer = StudioBottomDrawer.NONE
                                    onSelectSlot(slot.entry.id, slot.sideIndex)
                                    if (slot.entry.imageForSide(slot.sideIndex) == null) {
                                        onRequestSlotImage(slot.entry.id, slot.sideIndex)
                                    }
                                },
                                onDragSlotProgress = { dragInfo ->
                                    activeDrawer = StudioBottomDrawer.NONE
                                    activeDragInfo = dragInfo
                                    onSelectSlot(dragInfo.entryId, dragInfo.sideIndex)
                                    onUpdateSlotPositionMm(
                                        dragInfo.entryId,
                                        dragInfo.sideIndex,
                                        dragInfo.copyIndex,
                                        dragInfo.xMm,
                                        dragInfo.yMm
                                    )
                                },
                                onDragSlotEnd = {
                                    activeDragInfo = null
                                }
                            )
                            if (subIdx < activeTabRenderedPages.lastIndex) {
                                Spacer(modifier = Modifier.height(14.dp))
                            }
                        }
                    }
                }

                // Compact Quick Page Pager Pill when multiple pages exist
                AnimatedVisibility(visible = sheetPages.size > 1) {
                    Column {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .shadow(6.dp, RoundedCornerShape(50))
                                .clip(RoundedCornerShape(50))
                                .background(style.cardSurface)
                                .border(1.dp, style.cardBorder, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val canGoPrev = activePageIndex > 0
                            val canGoNext = activePageIndex < sheetPages.lastIndex

                            SheetSmallButton(
                                text = "السابقة",
                                isDark = isDark,
                                isActive = canGoPrev,
                                onClick = {
                                    if (canGoPrev) onSelectPage(activePageIndex - 1)
                                },
                                modifier = Modifier.testTag("prev_page_tab_button")
                            )

                            Text(
                                text = "صفحة ${activePageIndex + 1} / ${sheetPages.size}",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.ink
                            )

                            SheetSmallButton(
                                text = "التالية",
                                isDark = isDark,
                                isActive = canGoNext,
                                onClick = {
                                    if (canGoNext) onSelectPage(activePageIndex + 1)
                                },
                                modifier = Modifier.testTag("next_page_tab_button")
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        // Subtle scrim when an expandable Canva bottom drawer is open
        AnimatedVisibility(
            visible = activeDrawer != StudioBottomDrawer.NONE && selectedEntry == null,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (isDark) 0.42f else 0.20f))
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = { activeDrawer = StudioBottomDrawer.NONE }
                    )
            )
        }

        // 4. Unified Animated Bottom Creative Dock (Morphs smoothly between Canvas Studio Dock & Element Edit Dock!)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            AnimatedContent(
                targetState = selectedEntry != null,
                transitionSpec = {
                    (slideInVertically(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    ) { it / 2 } + fadeIn(tween(220))) togetherWith
                        (slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(160)))
                },
                label = "studio_bottom_dock_morph"
            ) { hasSelection ->
                if (hasSelection && selectedEntry != null) {
                    CategorizedBottomEditBar(
                        entry = selectedEntry,
                        selectedSide = selectedSide,
                        allSpecs = allSpecs,
                        familyMembers = familyMembers,
                        isDark = isDark,
                        onClose = { onSelectSlot(null, 0) },
                        onSelectSpec = onUpdateSelectedSpec,
                        onUpdateRepeatCount = onUpdateRepeatCount,
                        onSelectSide = onSelectSide,
                        onCropManual = { onOpenCrop(false) },
                        onCropAuto = { onOpenCrop(true) },
                        onReplaceImage = {
                            val side = if (selectedEntry.twoSided) selectedSide else 0
                            onRequestSlotImage(selectedEntry.id, side)
                        },
                        onRotateSize = onRotateSize,
                        onSwapSides = onSwapSides,
                        onToggleMode = onToggleMode,
                        onResetPosition = onResetSelectedPositions,
                        onDelete = onDeleteSelected,
                        onSaveToVault = { member -> onSaveSelectedToVault(selectedEntry, member) },
                        onUpdateCornerRadius = onUpdateCornerRadius,
                        onUpdateShadow = onUpdateShadow,
                        onOpenPhotoStudio = onOpenPhotoStudioForSelected,
                        onUpdateTilt = onUpdateSelectedTilt,
                        onToggleFlipHorizontal = onToggleSelectedFlipHorizontal,
                        onRotateImage90 = onRotateSelectedImage90,
                        onTiltDragStateChange = { dragging -> isDraggingTiltWheel = dragging }
                    )
                } else {
                    CanvaStyleBottomCreativeDock(
                        isDark = isDark,
                        activeDrawer = activeDrawer,
                        sheetPages = sheetPages,
                        activePageConfig = activePageConfig,
                        entryCountByPage = entryCountByPage,
                        activePageHasEntries = activePageHasEntries,
                        hasVaultDocs = savedVaultDocs.isNotEmpty(),
                        snapEnabled = activePageConfig.snapToGuides,
                        hasCustomPositions = hasAnyCustomPositions,
                        onSetDrawer = { activeDrawer = it },
                        onSelectPage = { idx ->
                            activeDragInfo = null
                            onSelectPage(idx)
                        },
                        onAddNewPage = {
                            activeDragInfo = null
                            onAddNewPage()
                        },
                        onDuplicatePage = { idx ->
                            activeDragInfo = null
                            onDuplicatePage(idx)
                        },
                        onDeletePage = { idx ->
                            activeDragInfo = null
                            onDeletePage(idx)
                        },
                        onSelectPageSize = { spec ->
                            onSelectPageSize(spec)
                            activeDrawer = StudioBottomDrawer.NONE
                        },
                        onToggleOrientation = onTogglePageOrientation,
                        onToggleRulers = onTogglePageRulers,
                        onToggleSnap = onTogglePageSnap,
                        onResetAllPositions = onResetAllPositions,
                        onClearActivePage = {
                            activeDragInfo = null
                            onClearActivePage()
                        },
                        onAddTwoSided = {
                            activeDrawer = StudioBottomDrawer.NONE
                            onAddTwoSided()
                        },
                        onAddOneSided = {
                            activeDrawer = StudioBottomDrawer.NONE
                            onAddOneSided()
                        },
                        onAddPersonalPhotos = {
                            activeDrawer = StudioBottomDrawer.NONE
                            onAddPersonalPhotos()
                        },
                        onPickFromVault = {
                            activeDrawer = StudioBottomDrawer.NONE
                            if (savedVaultDocs.isNotEmpty()) {
                                showVaultQuickPickDialog = true
                            } else {
                                onOpenVaultScreen()
                            }
                        },
                        onResetWorkspaceSheet = {
                            activeDrawer = StudioBottomDrawer.NONE
                            onResetWorkspaceSheet()
                        }
                    )
                }
            }
        }
    }

    // Export & Save Modal triggered from the Top Bar Icon
    if (showExportModal) {
        ExportAndSaveSettingsModal(
            isDark = isDark,
            totalPageCount = renderedPages.size,
            onDismiss = { showExportModal = false },
            onExport = { format, shareNow ->
                showExportModal = false
                onExport(format, shareNow)
            }
        )
    }

    if (showVaultQuickPickDialog) {
        VaultQuickPickModal(
            isDark = isDark,
            savedDocs = savedVaultDocs,
            onDismiss = { showVaultQuickPickDialog = false },
            onSelectDoc = { doc ->
                showVaultQuickPickDialog = false
                onAddFromVault(doc)
            },
            onGoToVault = {
                showVaultQuickPickDialog = false
                onOpenVaultScreen()
            }
        )
    }
}

@Composable
private fun EditorTopBar(
    isDark: Boolean,
    workspaceTitle: String,
    activePageNumber: Int,
    totalPageCount: Int,
    pageSizeShortLabel: String,
    isPagesDrawerOpen: Boolean,
    onBack: () -> Unit,
    onTogglePagesDrawer: () -> Unit,
    onOpenExportModal: () -> Unit,
    onOpenSettingsModal: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val chevronRotation by animateFloatAsState(
        targetValue = if (isPagesDrawerOpen) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "top_pages_chevron"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .shadow(10.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(style.barGradientStart, style.barGradientEnd)
                )
            )
            .border(1.dp, style.valueLight.copy(alpha = 0.40f), RoundedCornerShape(22.dp))
            .padding(horizontal = 9.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Bouncy Back Button
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                .bouncyClickable(onClick = onBack)
                .testTag("editor_back_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "رجوع",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        // 2. Canva-style Clickable Title & Page Pill (opens Pages Carousel Drawer)
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .bouncyClickable(pressedScale = 0.96f, onClick = onTogglePagesDrawer)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = workspaceTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "صفحة $activePageNumber / $totalPageCount • $pageSizeShortLabel",
                    fontSize = 11.sp,
                    color = style.valueLight,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "عرض الصفحات",
                    tint = style.valueLight,
                    modifier = Modifier
                        .size(15.dp)
                        .rotate(chevronRotation)
                )
            }
        }

        // 3. Primary Canva-style Export / Save Pill
        Row(
            modifier = Modifier
                .height(42.dp)
                .shadow(5.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                .border(1.2.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(14.dp))
                .bouncyClickable(onClick = onOpenExportModal)
                .padding(horizontal = 12.dp)
                .testTag("top_export_menu_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.FileDownload,
                contentDescription = "حفظ الورقة والتحويل",
                tint = style.valueInk,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "تصدير",
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = style.valueInk
            )
        }
    }
}

private enum class AddMenuOptionIconType {
    TWO_SIDED_ID,
    ONE_SIDED_DOC,
    PERSONAL_PHOTOS_GRID,
    DIGITAL_VAULT_FOLDER,
    RESET_CLEAN_SHEET
}

@Composable
private fun AddDocumentLuxuryPopover(
    isDark: Boolean,
    hasVaultDocs: Boolean,
    onDismiss: () -> Unit,
    onAddTwoSided: () -> Unit,
    onAddOneSided: () -> Unit,
    onAddPersonalPhotos: () -> Unit,
    onPickFromVault: () -> Unit,
    onResetWorkspaceSheet: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val cardBg = if (isDark) SurfaceDarkModal else Color(0xFFFDFBF7)
    val itemSurface = if (isDark) Color.White.copy(alpha = 0.06f) else Color.White
    val itemBorder = if (isDark) style.cardBorder else style.primaryBright.copy(alpha = 0.20f)
    val titleColor = if (isDark) InkDark else InkLight
    val subColor = if (isDark) MutedDark else MutedLight

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(24.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(cardBg)
            .border(1.5.dp, style.valueLight.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
            .clickable(
                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        // 1. Luxury Gradient Header Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(style.barGradientStart, style.barGradientEnd)
                    )
                )
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = style.valueInk,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "إضافة مستمسك أو صورة للورقة",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر نوع الإضافة ليتم ترتيبها بالقياس الرسمي بالمليمتر",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = style.valueLight
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.16f))
                    .bouncyClickable(pressedScale = 0.86f, onClick = onDismiss),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "إغلاق القائمة",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // 2. Side-by-Side Hero Cards for Two-Sided vs One-Sided Document
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                // Card 1: مستند وجه وظهر
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(
                                        style.primaryDeep.copy(alpha = 0.55f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                } else {
                                    listOf(
                                        style.primaryBright.copy(alpha = 0.11f),
                                        Color.White
                                    )
                                }
                            )
                        )
                        .border(1.3.dp, style.primaryBright.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                        .bouncyClickable(pressedScale = 0.94f, onClick = onAddTwoSided)
                        .padding(horizontal = 10.dp, vertical = 11.dp)
                        .testTag("add_two_sided_menu_item"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        AddMenuCustomIconBadge(
                            iconType = AddMenuOptionIconType.TWO_SIDED_ID,
                            accentStart = style.barGradientStart,
                            accentEnd = style.primaryBright,
                            badgeColor = style.valueLight
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = "الوجه + الظهر",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.valueInk
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "مستند وجه وظهر",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                            maxLines = 1
                        )
                        Text(
                            text = "البطاقة الموحدة، السكن، التموينية",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = subColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Card 2: مستند بوجه واحد
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = if (isDark) {
                                    listOf(
                                        Color(0xFF1E3A5F).copy(alpha = 0.48f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                } else {
                                    listOf(
                                        Color(0xFFDBEAFE).copy(alpha = 0.65f),
                                        Color.White
                                    )
                                }
                            )
                        )
                        .border(1.3.dp, Color(0xFF3B82F6).copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                        .bouncyClickable(pressedScale = 0.94f, onClick = onAddOneSided)
                        .padding(horizontal = 10.dp, vertical = 11.dp)
                        .testTag("add_one_sided_menu_item"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        AddMenuCustomIconBadge(
                            iconType = AddMenuOptionIconType.ONE_SIDED_DOC,
                            accentStart = Color(0xFF1D4ED8),
                            accentEnd = Color(0xFF3B82F6),
                            badgeColor = Color(0xFF93C5FD)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2563EB).copy(alpha = if (isDark) 0.30f else 0.14f))
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = "وجه واحد",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isDark) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "مستند بوجه واحد",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = titleColor,
                            maxLines = 1
                        )
                        Text(
                            text = "جواز سفر، شهادة جنسية، تأييد",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = subColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 3. Full-Width Action Card: صور معاملات شخصية مكررة
            AddMenuFullWidthRowCard(
                iconType = AddMenuOptionIconType.PERSONAL_PHOTOS_GRID,
                accentStart = Color(0xFFBE123C),
                accentEnd = Color(0xFFE11D48),
                badgeColor = Color(0xFFFDA4AF),
                title = "صور معاملات شخصية مكررة",
                subtitle = "تكرار بالقياس الرسمي (3.5×4.5 • 4×6 • 3×4 سم)",
                pillText = "4 - 12 صورة",
                itemSurface = itemSurface,
                itemBorder = Color(0xFFE11D48).copy(alpha = 0.32f),
                titleColor = titleColor,
                subColor = subColor,
                isDark = isDark,
                testTag = "add_personal_photos_menu_item",
                onClick = onAddPersonalPhotos
            )

            // 4. Full-Width Action Card: الحافظة الرقمية
            AddMenuFullWidthRowCard(
                iconType = AddMenuOptionIconType.DIGITAL_VAULT_FOLDER,
                accentStart = Color(0xFFB45309),
                accentEnd = Color(0xFFD97706),
                badgeColor = Color(0xFFFDE68A),
                title = if (hasVaultDocs) "استدعاء من الحافظة الرقمية" else "فتح الحافظة الرقمية",
                subtitle = "إدراج مستمسكات العائلة المحفوظة جاهزة للطباعة فوراً",
                pillText = "الحافظة",
                itemSurface = itemSurface,
                itemBorder = Color(0xFFD97706).copy(alpha = 0.35f),
                titleColor = titleColor,
                subColor = subColor,
                isDark = isDark,
                testTag = "add_from_vault_menu_item",
                onClick = onPickFromVault
            )

            // 5. Full-Width Action Card: تفريغ وبدء ورقة جديدة
            AddMenuFullWidthRowCard(
                iconType = AddMenuOptionIconType.RESET_CLEAN_SHEET,
                accentStart = style.primaryDeep,
                accentEnd = style.primaryBright,
                badgeColor = style.valueLight,
                title = "تفريغ وبدء ورقة جديدة",
                subtitle = "مسح العناصر الحالية والبدء بورقة بيضاء نظيفة",
                pillText = "ورقة جديدة",
                itemSurface = itemSurface,
                itemBorder = itemBorder,
                titleColor = titleColor,
                subColor = subColor,
                isDark = isDark,
                testTag = "reset_workspace_sheet_menu_item",
                onClick = onResetWorkspaceSheet
            )
        }
    }
}

@Composable
private fun AddMenuFullWidthRowCard(
    iconType: AddMenuOptionIconType,
    accentStart: Color,
    accentEnd: Color,
    badgeColor: Color,
    title: String,
    subtitle: String,
    pillText: String,
    itemSurface: Color,
    itemBorder: Color,
    titleColor: Color,
    subColor: Color,
    isDark: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(itemSurface)
            .border(1.2.dp, itemBorder, RoundedCornerShape(16.dp))
            .bouncyClickable(pressedScale = 0.95f, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        AddMenuCustomIconBadge(
            iconType = iconType,
            accentStart = accentStart,
            accentEnd = accentEnd,
            badgeColor = badgeColor
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(9.dp))
                .background(accentEnd.copy(alpha = if (isDark) 0.25f else 0.12f))
                .border(0.8.dp, accentEnd.copy(alpha = 0.35f), RoundedCornerShape(9.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Text(
                text = pillText,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDark) badgeColor else accentStart
            )
        }
    }
}

@Composable
private fun AddMenuCustomIconBadge(
    iconType: AddMenuOptionIconType,
    accentStart: Color,
    accentEnd: Color,
    badgeColor: Color
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .shadow(4.dp, RoundedCornerShape(13.dp))
            .clip(RoundedCornerShape(13.dp))
            .background(Brush.linearGradient(listOf(accentStart, accentEnd)))
            .border(1.dp, badgeColor.copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = size.width
            val h = size.height

            when (iconType) {
                AddMenuOptionIconType.TWO_SIDED_ID -> {
                    // Back card (الظهر) tilted slightly in upper-right
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.32f),
                        topLeft = Offset(w * 0.22f, h * 0.08f),
                        size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawRoundRect(
                        color = badgeColor,
                        topLeft = Offset(w * 0.22f, h * 0.08f),
                        size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.46f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = 1.4.dp.toPx())
                    )
                    // Barcode strip on back card
                    drawLine(
                        color = badgeColor,
                        start = Offset(w * 0.32f, h * 0.22f),
                        end = Offset(w * 0.78f, h * 0.22f),
                        strokeWidth = 2.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )

                    // Front card (الوجه) in foreground
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.06f, h * 0.38f),
                        size = androidx.compose.ui.geometry.Size(w * 0.72f, h * 0.52f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    // Mini portrait avatar on front ID card
                    drawCircle(
                        color = accentStart,
                        radius = w * 0.09f,
                        center = Offset(w * 0.24f, h * 0.58f)
                    )
                    drawRoundRect(
                        color = accentStart,
                        topLeft = Offset(w * 0.14f, h * 0.69f),
                        size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.11f),
                        cornerRadius = CornerRadius(w * 0.05f, w * 0.05f)
                    )
                    // Golden chip & lines on front ID card
                    drawRoundRect(
                        color = Color(0xFFD97706),
                        topLeft = Offset(w * 0.42f, h * 0.49f),
                        size = androidx.compose.ui.geometry.Size(w * 0.26f, h * 0.08f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawLine(
                        color = accentStart.copy(alpha = 0.75f),
                        start = Offset(w * 0.42f, h * 0.66f),
                        end = Offset(w * 0.68f, h * 0.66f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = accentStart.copy(alpha = 0.55f),
                        start = Offset(w * 0.42f, h * 0.77f),
                        end = Offset(w * 0.60f, h * 0.77f),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }

                AddMenuOptionIconType.ONE_SIDED_DOC -> {
                    // Single Official Certificate / Document Sheet
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.16f, h * 0.08f),
                        size = androidx.compose.ui.geometry.Size(w * 0.68f, h * 0.84f),
                        cornerRadius = CornerRadius(w * 0.11f, w * 0.11f)
                    )
                    // Top official header band
                    drawRoundRect(
                        color = accentStart,
                        topLeft = Offset(w * 0.26f, h * 0.18f),
                        size = androidx.compose.ui.geometry.Size(w * 0.48f, h * 0.10f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    // Document lines
                    drawLine(
                        color = accentStart.copy(alpha = 0.75f),
                        start = Offset(w * 0.26f, h * 0.40f),
                        end = Offset(w * 0.72f, h * 0.40f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    drawLine(
                        color = accentStart.copy(alpha = 0.60f),
                        start = Offset(w * 0.26f, h * 0.54f),
                        end = Offset(w * 0.66f, h * 0.54f),
                        strokeWidth = 1.6.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                    // Official Seal Badge at bottom
                    drawCircle(
                        color = Color(0xFFD97706),
                        radius = w * 0.12f,
                        center = Offset(w * 0.62f, h * 0.73f)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = w * 0.05f,
                        center = Offset(w * 0.62f, h * 0.73f)
                    )
                }

                AddMenuOptionIconType.PERSONAL_PHOTOS_GRID -> {
                    // 2x2 Grid of Biometric Personal Photos
                    val cellW = w * 0.38f
                    val cellH = h * 0.40f
                    val positions = listOf(
                        Offset(w * 0.08f, h * 0.06f),
                        Offset(w * 0.54f, h * 0.06f),
                        Offset(w * 0.08f, h * 0.54f),
                        Offset(w * 0.54f, h * 0.54f)
                    )
                    positions.forEachIndexed { idx, pos ->
                        drawRoundRect(
                            color = if (idx == 0) badgeColor else Color.White,
                            topLeft = pos,
                            size = androidx.compose.ui.geometry.Size(cellW, cellH),
                            cornerRadius = CornerRadius(w * 0.07f, w * 0.07f)
                        )
                        // Mini head & shoulders inside each frame
                        val cx = pos.x + cellW * 0.5f
                        drawCircle(
                            color = accentStart,
                            radius = cellW * 0.19f,
                            center = Offset(cx, pos.y + cellH * 0.36f)
                        )
                        drawRoundRect(
                            color = accentStart,
                            topLeft = Offset(pos.x + cellW * 0.18f, pos.y + cellH * 0.62f),
                            size = androidx.compose.ui.geometry.Size(cellW * 0.64f, cellH * 0.28f),
                            cornerRadius = CornerRadius(4f, 4f)
                        )
                    }
                }

                AddMenuOptionIconType.DIGITAL_VAULT_FOLDER -> {
                    // Folder back tab
                    drawRoundRect(
                        color = badgeColor,
                        topLeft = Offset(w * 0.10f, h * 0.16f),
                        size = androidx.compose.ui.geometry.Size(w * 0.36f, h * 0.18f),
                        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
                    )
                    // Folder main body
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.10f, h * 0.26f),
                        size = androidx.compose.ui.geometry.Size(w * 0.80f, h * 0.60f),
                        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
                    )
                    // Security Star / Emblem inside vault folder
                    drawCircle(
                        color = accentStart,
                        radius = w * 0.18f,
                        center = Offset(w * 0.50f, h * 0.56f)
                    )
                    drawCircle(
                        color = badgeColor,
                        radius = w * 0.08f,
                        center = Offset(w * 0.50f, h * 0.56f)
                    )
                }

                AddMenuOptionIconType.RESET_CLEAN_SHEET -> {
                    // Clean A4 Sheet with Sparkle Reset Frame
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.18f, h * 0.10f),
                        size = androidx.compose.ui.geometry.Size(w * 0.64f, h * 0.80f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f)
                    )
                    drawCircle(
                        color = accentStart,
                        radius = w * 0.20f,
                        center = Offset(w * 0.50f, h * 0.50f),
                        style = Stroke(width = 2.dp.toPx())
                    )
                    drawCircle(
                        color = badgeColor,
                        radius = w * 0.08f,
                        center = Offset(w * 0.50f, h * 0.30f)
                    )
                }
            }
        }
    }
}

/**
 * Canva / PicsArt-inspired Floating Bottom Creative Studio Dock:
 * - Prominent rotating "+" FAB that opens the Add Document bottom sheet drawer
 * - Smooth animated tool icons (Pages, Paper Size, Orientation, Rulers, Smart Snap, Auto-Arrange, Clear)
 * - Expandable visual Pages Carousel & Paper Size drawers gliding smoothly above the dock
 */
@Composable
private fun CanvaStyleBottomCreativeDock(
    isDark: Boolean,
    activeDrawer: StudioBottomDrawer,
    sheetPages: List<SheetPageConfig>,
    activePageConfig: SheetPageConfig,
    entryCountByPage: Map<Int, Int>,
    activePageHasEntries: Boolean,
    hasVaultDocs: Boolean,
    snapEnabled: Boolean,
    hasCustomPositions: Boolean,
    onSetDrawer: (StudioBottomDrawer) -> Unit,
    onSelectPage: (Int) -> Unit,
    onAddNewPage: () -> Unit,
    onDuplicatePage: (Int) -> Unit,
    onDeletePage: (Int) -> Unit,
    onSelectPageSize: (PageSizeSpec) -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleRulers: () -> Unit,
    onToggleSnap: () -> Unit,
    onResetAllPositions: () -> Unit,
    onClearActivePage: () -> Unit,
    onAddTwoSided: () -> Unit,
    onAddOneSided: () -> Unit,
    onAddPersonalPhotos: () -> Unit,
    onPickFromVault: () -> Unit,
    onResetWorkspaceSheet: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sheet_pages_tabs_container"),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Smooth Expandable Canva-Style Bottom Sheet Drawer above the Dock
        AnimatedVisibility(
            visible = activeDrawer != StudioBottomDrawer.NONE,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) { it / 2 } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(150))
        ) {
            AnimatedContent(
                targetState = activeDrawer,
                transitionSpec = {
                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.96f, animationSpec = tween(200))) togetherWith
                        (fadeOut(tween(140)) + scaleOut(targetScale = 0.97f, animationSpec = tween(140)))
                },
                label = "studio_drawer_content"
            ) { drawer ->
                when (drawer) {
                    StudioBottomDrawer.ADD_DOCUMENT -> {
                        AddDocumentLuxuryPopover(
                            isDark = isDark,
                            hasVaultDocs = hasVaultDocs,
                            onDismiss = { onSetDrawer(StudioBottomDrawer.NONE) },
                            onAddTwoSided = onAddTwoSided,
                            onAddOneSided = onAddOneSided,
                            onAddPersonalPhotos = onAddPersonalPhotos,
                            onPickFromVault = onPickFromVault,
                            onResetWorkspaceSheet = onResetWorkspaceSheet
                        )
                    }

                    StudioBottomDrawer.PAGES -> {
                        CanvaPagesDrawerContent(
                            isDark = isDark,
                            sheetPages = sheetPages,
                            activePageConfig = activePageConfig,
                            entryCountByPage = entryCountByPage,
                            onSelectPage = onSelectPage,
                            onAddNewPage = onAddNewPage,
                            onDuplicatePage = onDuplicatePage,
                            onDeletePage = onDeletePage,
                            onClose = { onSetDrawer(StudioBottomDrawer.NONE) }
                        )
                    }

                    StudioBottomDrawer.PAPER_SIZE -> {
                        CanvaPaperSizeDrawerContent(
                            isDark = isDark,
                            activeSize = activePageConfig.pageSize,
                            onSelectSize = onSelectPageSize,
                            onClose = { onSetDrawer(StudioBottomDrawer.NONE) }
                        )
                    }

                    StudioBottomDrawer.NONE -> {}
                }
            }
        }

        // 2. Floating Canva / PicsArt Main Bottom Dock Row (Rotating + FAB + Animated Tool Dock)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Iconic Canva-style Floating "+" Button with 45° rotation to "×"
            StudioFloatingPlusFab(
                expanded = activeDrawer == StudioBottomDrawer.ADD_DOCUMENT,
                onClick = {
                    onSetDrawer(
                        if (activeDrawer == StudioBottomDrawer.ADD_DOCUMENT) {
                            StudioBottomDrawer.NONE
                        } else {
                            StudioBottomDrawer.ADD_DOCUMENT
                        }
                    )
                },
                modifier = Modifier.testTag("add_document_button")
            )

            // Sleek Floating Glass Creative Tool Dock
            Row(
                modifier = Modifier
                    .weight(1f)
                    .shadow(14.dp, RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp))
                    .background(style.surfaceModal.copy(alpha = if (isDark) 0.94f else 0.96f))
                    .border(
                        width = 1.2.dp,
                        color = style.cardBorder.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. Pages Deck Drawer
                AnimatedStudioDockTool(
                    label = "الصفحات",
                    icon = Icons.Default.Layers,
                    isActive = activeDrawer == StudioBottomDrawer.PAGES,
                    badgeText = "${sheetPages.size}",
                    testTag = "pages_drawer_button",
                    onClick = {
                        onSetDrawer(
                            if (activeDrawer == StudioBottomDrawer.PAGES) StudioBottomDrawer.NONE
                            else StudioBottomDrawer.PAGES
                        )
                    }
                )

                // 2. Paper Size Drawer (A4 / Letter)
                AnimatedStudioDockTool(
                    label = "المقاس",
                    icon = Icons.Default.AspectRatio,
                    isActive = activeDrawer == StudioBottomDrawer.PAPER_SIZE,
                    badgeText = activePageConfig.pageSize.shortLabel,
                    testTag = "page_size_button",
                    onClick = {
                        onSetDrawer(
                            if (activeDrawer == StudioBottomDrawer.PAPER_SIZE) StudioBottomDrawer.NONE
                            else StudioBottomDrawer.PAPER_SIZE
                        )
                    }
                )

                // 3. Orientation Toggle with Smooth 90° Icon Rotation
                AnimatedStudioDockTool(
                    label = activePageConfig.orientationLabel,
                    icon = Icons.Default.ScreenRotation,
                    isActive = activePageConfig.isLandscape,
                    iconRotationDeg = if (activePageConfig.isLandscape) 90f else 0f,
                    testTag = "page_orientation_button",
                    onClick = onToggleOrientation
                )

                // 4. Millimeter Rulers Toggle
                AnimatedStudioDockTool(
                    label = "المسطرة",
                    icon = Icons.Default.Straighten,
                    isActive = activePageConfig.showGridAndRulers,
                    testTag = "page_rulers_button",
                    onClick = onToggleRulers
                )

                // 5. Smart Snap Guides Toggle
                AnimatedStudioDockTool(
                    label = if (snapEnabled) "محاذاة" else "حر",
                    icon = Icons.Default.GridView,
                    isActive = snapEnabled,
                    testTag = "toggle_snap_guides_button",
                    onClick = onToggleSnap
                )

                // 6. Auto-Arrange (appears smoothly when custom positions exist)
                AnimatedVisibility(
                    visible = hasCustomPositions,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    AnimatedStudioDockTool(
                        label = "ترتيب",
                        icon = Icons.Default.RestartAlt,
                        isActive = false,
                        testTag = "reset_all_positions_button",
                        onClick = onResetAllPositions
                    )
                }

                // 7. Clear Active Sheet (appears smoothly when page has items)
                AnimatedVisibility(
                    visible = activePageHasEntries,
                    enter = fadeIn() + expandHorizontally(),
                    exit = fadeOut() + shrinkHorizontally()
                ) {
                    AnimatedStudioDockTool(
                        label = "تفريغ",
                        icon = Icons.Default.DeleteOutline,
                        isActive = false,
                        isDanger = true,
                        testTag = "clear_active_page_button",
                        onClick = onClearActivePage
                    )
                }
            }
        }
    }
}

/**
 * Canva-style Visual Pages Carousel Drawer sitting smoothly above the Bottom Dock.
 */
@Composable
private fun CanvaPagesDrawerContent(
    isDark: Boolean,
    sheetPages: List<SheetPageConfig>,
    activePageConfig: SheetPageConfig,
    entryCountByPage: Map<Int, Int>,
    onSelectPage: (Int) -> Unit,
    onAddNewPage: () -> Unit,
    onDuplicatePage: (Int) -> Unit,
    onDeletePage: (Int) -> Unit,
    onClose: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(style.surfaceModal.copy(alpha = 0.98f))
            .border(1.2.dp, style.valueLight.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Drawer Handle + Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Layers,
                        contentDescription = null,
                        tint = style.valueLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "إدارة صفحات المستند (${sheetPages.size})",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink
                    )
                    Text(
                        text = "تنقّل بين الصفحات أو أضف وانسخ بلمسة واحدة",
                        fontSize = 10.5.sp,
                        color = style.muted
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color.White.copy(alpha = 0.10f) else style.primaryDeep.copy(alpha = 0.08f))
                    .bouncyClickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "إغلاق",
                    tint = style.ink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        // Visual Thumbnail Page Cards Carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            sheetPages.forEach { pageCfg ->
                val isSelected = pageCfg.pageIndex == activePageConfig.pageIndex
                val countOnPage = entryCountByPage[pageCfg.pageIndex] ?: 0
                val cardScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.04f else 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "page_thumb_scale_${pageCfg.pageIndex}"
                )

                Column(
                    modifier = Modifier
                        .scale(cardScale)
                        .width(96.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                            } else {
                                Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = if (isSelected) style.valueLight else style.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .bouncyClickable { onSelectPage(pageCfg.pageIndex) }
                        .padding(8.dp)
                        .testTag("page_tab_${pageCfg.pageIndex}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Mini Paper Preview Silhouette
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(
                                    width = if (pageCfg.isLandscape) 56.dp else 44.dp,
                                    height = if (pageCfg.isLandscape) 42.dp else 56.dp
                                )
                                .shadow(3.dp, RoundedCornerShape(7.dp))
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color.White)
                                .border(1.dp, style.cardBorder, RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${pageCfg.pageIndex + 1}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = style.primaryDeep
                            )
                        }

                        if (sheetPages.size > 1) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color.White.copy(alpha = 0.22f) else DangerRed.copy(alpha = 0.14f))
                                    .bouncyClickable { onDeletePage(pageCfg.pageIndex) }
                                    .testTag("delete_page_${pageCfg.pageIndex}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "حذف صفحة ${pageCfg.pageIndex + 1}",
                                    tint = if (isSelected) Color(0xFFFFC4C4) else DangerRed,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "صفحة ${pageCfg.pageIndex + 1}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) Color.White else style.ink,
                        maxLines = 1
                    )
                    Text(
                        text = if (countOnPage == 0) pageCfg.pageSize.shortLabel else "${pageCfg.pageSize.shortLabel} • $countOnPage",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSelected) style.valueLight else style.muted,
                        maxLines = 1
                    )
                }
            }
        }

        // Quick Action Pills: Add New Page & Duplicate Current Page
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .shadow(4.dp, RoundedCornerShape(14.dp))
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                    .bouncyClickable(onClick = onAddNewPage)
                    .testTag("add_new_page_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NoteAdd,
                    contentDescription = "إضافة صفحة جديدة",
                    tint = style.valueInk,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "صفحة جديدة",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.valueInk
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isDark) Color.White.copy(alpha = 0.08f) else style.primaryBright.copy(alpha = 0.10f))
                    .border(1.dp, style.cardBorder, RoundedCornerShape(14.dp))
                    .bouncyClickable { onDuplicatePage(activePageConfig.pageIndex) }
                    .testTag("duplicate_page_button"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "نسخ الصفحة الحالية",
                    tint = style.primaryBright,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "نسخ الصفحة",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.ink
                )
            }
        }
    }
}

/**
 * Visual Paper Size Drawer (A4 / Letter) sitting smoothly above the Bottom Dock.
 */
@Composable
private fun CanvaPaperSizeDrawerContent(
    isDark: Boolean,
    activeSize: PageSizeSpec,
    onSelectSize: (PageSizeSpec) -> Unit,
    onClose: () -> Unit
) {
    val style = LocalAppVisualStyle.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(style.surfaceModal.copy(alpha = 0.98f))
            .border(1.2.dp, style.valueLight.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AspectRatio,
                    contentDescription = null,
                    tint = style.primaryBright,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "اختر مقاس ورقة الطباعة",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = style.ink
                )
            }
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color.White.copy(alpha = 0.10f) else style.primaryDeep.copy(alpha = 0.08f))
                    .bouncyClickable(onClick = onClose),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "إغلاق",
                    tint = style.ink,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PageSizeSpec.entries.forEach { spec ->
                val isSelected = spec == activeSize
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (isSelected) {
                                Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                            } else {
                                Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                            }
                        )
                        .border(
                            width = if (isSelected) 1.6.dp else 1.dp,
                            color = if (isSelected) style.valueLight else style.cardBorder,
                            shape = RoundedCornerShape(18.dp)
                        )
                        .bouncyClickable { onSelectSize(spec) }
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = spec.shortLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSelected) style.valueLight else style.primaryBright
                    )
                    Text(
                        text = spec.label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else style.ink,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun DragAndDropMillimeterHudBar(
    isDark: Boolean,
    activePageConfig: SheetPageConfig,
    activeDragInfo: ActiveDragOverlayInfo?,
    selectedSlot: PlacedSlot?
) {
    val style = LocalAppVisualStyle.current
    val currentW = activeDragInfo?.widthMm ?: selectedSlot?.widthMm ?: return
    val currentH = activeDragInfo?.heightMm ?: selectedSlot?.heightMm ?: return
    val currentX = activeDragInfo?.xMm ?: selectedSlot?.xMm ?: return
    val currentY = activeDragInfo?.yMm ?: selectedSlot?.yMm ?: return
    val currentTitle = activeDragInfo?.title ?: selectedSlot?.let {
        val sideStr = if (it.entry.twoSided) (if (it.sideIndex == 0) " • الوجه" else " • الظهر") else ""
        "${it.entry.spec.title}$sideStr"
    }

    val hudInfinite = rememberInfiniteTransition(label = "hud_live_dot")
    val dotPulse by hudInfinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(1150, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hud_dot_pulse"
    )

    val isDragging = activeDragInfo != null

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .shadow(if (isDragging) 8.dp else 4.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isDragging) {
                    Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                } else {
                    Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                }
            )
            .border(
                width = if (isDragging) 1.2.dp else 1.dp,
                color = if (isDragging) style.valueLight else style.cardBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .testTag("millimeter_drag_hud"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .scale(dotPulse)
                .clip(CircleShape)
                .background(if (isDragging) style.valueLight else style.primaryBright)
        )

        Text(
            text = currentTitle ?: "المستمسك",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.5.sp,
            color = if (isDragging) Color.White else style.ink,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        // Crisp Dimension Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isDragging) style.valueLight
                    else style.primaryBright.copy(alpha = if (isDark) 0.22f else 0.12f)
                )
                .padding(horizontal = 7.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = "${formatMm(currentW)}×${formatMm(currentH)} مم",
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isDragging) style.valueInk else if (isDark) style.highlightAccent else style.primaryDeep,
                maxLines = 1
            )
        }

        // Crisp Coordinate Pill
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isDragging) Color.White.copy(alpha = 0.18f)
                    else style.bgStart.copy(alpha = if (isDark) 0.45f else 0.72f)
                )
                .border(
                    0.8.dp,
                    if (isDragging) Color.White.copy(alpha = 0.35f) else style.cardBorder,
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 7.dp, vertical = 2.5.dp)
        ) {
            Text(
                text = "X:${formatMm(currentX)}  Y:${formatMm(currentY)}",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (isDragging) Color.White else style.muted,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategorizedBottomEditBar(
    entry: SheetEntry,
    selectedSide: Int,
    allSpecs: List<DocumentSpec>,
    familyMembers: List<FamilyMemberEntity>,
    isDark: Boolean,
    onClose: () -> Unit,
    onSelectSpec: (DocumentSpec) -> Unit,
    onUpdateRepeatCount: (Int) -> Unit,
    onSelectSide: (Int) -> Unit,
    onCropManual: () -> Unit,
    onCropAuto: () -> Unit,
    onReplaceImage: () -> Unit,
    onRotateSize: () -> Unit,
    onSwapSides: () -> Unit,
    onToggleMode: () -> Unit,
    onResetPosition: () -> Unit,
    onDelete: () -> Unit,
    onSaveToVault: (FamilyMemberEntity) -> Unit,
    onUpdateCornerRadius: (Float) -> Unit,
    onUpdateShadow: (ShadowStyle) -> Unit,
    onOpenPhotoStudio: () -> Unit = {},
    onUpdateTilt: (Float) -> Unit = {},
    onToggleFlipHorizontal: () -> Unit = {},
    onRotateImage90: () -> Unit = {},
    onTiltDragStateChange: (Boolean) -> Unit = {}
) {
    var activeTab by remember { mutableStateOf<InspectorBarTab?>(null) }
    val style = LocalAppVisualStyle.current

    val barInfinite = rememberInfiniteTransition(label = "edit_bar_live")
    val liveDotPulse by barInfinite.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "edit_bar_dot"
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Smooth Animated Floating Drawer Panel above the Dock
        AnimatedVisibility(
            visible = activeTab != null,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) { it / 2 } + fadeIn(tween(200)),
            exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(150))
        ) {
            val currentTab = activeTab
            if (currentTab != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = style.surfaceModal.copy(alpha = 0.98f),
                    shadowElevation = 20.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.2.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    style.valueLight.copy(alpha = 0.65f),
                                    style.cardBorder,
                                    style.primaryBright.copy(alpha = 0.55f)
                                )
                            ),
                            shape = RoundedCornerShape(24.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Drawer Header with Icon Medallion + Clean Title + Circular Close
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(
                                            Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = currentTab.icon,
                                        contentDescription = null,
                                        tint = style.valueLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = currentTab.title,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        color = style.ink,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = entry.spec.title,
                                        fontSize = 10.5.sp,
                                        color = style.muted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isDark) Color.White.copy(alpha = 0.10f) else style.primaryDeep.copy(alpha = 0.08f))
                                    .bouncyClickable(pressedScale = 0.86f) { activeTab = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "إخفاء الإعدادات",
                                    tint = style.ink,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        // Smooth Animated Switch between Tool Contents
                        AnimatedContent(
                            targetState = currentTab,
                            transitionSpec = {
                                (fadeIn(tween(200)) + scaleIn(initialScale = 0.96f, animationSpec = tween(220))) togetherWith
                                    (fadeOut(tween(140)) + scaleOut(targetScale = 0.97f, animationSpec = tween(140)))
                            },
                            label = "inspector_tab_content"
                        ) { tab ->
                            when (tab) {
                                InspectorBarTab.SPEC -> {
                                    SpecSelectionPopupContent(
                                        entry = entry,
                                        allSpecs = allSpecs,
                                        isDark = isDark,
                                        onSelectSpec = {
                                            onSelectSpec(it)
                                            activeTab = null
                                        }
                                    )
                                }

                                InspectorBarTab.REPEAT -> {
                                    RepeatCountPopupContent(
                                        entry = entry,
                                        isDark = isDark,
                                        onUpdateRepeatCount = onUpdateRepeatCount
                                    )
                                }

                                InspectorBarTab.IMAGE_CROP -> {
                                    ImageAndCropPopupContent(
                                        entry = entry,
                                        selectedSide = selectedSide,
                                        isDark = isDark,
                                        onSelectSide = onSelectSide,
                                        onCropManual = onCropManual,
                                        onCropAuto = onCropAuto,
                                        onReplaceImage = onReplaceImage,
                                        onOpenPhotoStudio = onOpenPhotoStudio
                                    )
                                }

                                InspectorBarTab.TILT -> {
                                    val activeSideIdx = if (entry.twoSided) selectedSide else 0
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (entry.twoSided) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                SheetSmallButton(
                                                    text = "الوجه",
                                                    isActive = selectedSide == 0,
                                                    isDark = isDark,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = { onSelectSide(0) }
                                                )
                                                SheetSmallButton(
                                                    text = "الظهر",
                                                    isActive = selectedSide == 1,
                                                    isDark = isDark,
                                                    modifier = Modifier.weight(1f),
                                                    onClick = { onSelectSide(1) }
                                                )
                                            }
                                        }
                                        ImageTiltWheelBar(
                                            tiltDegrees = entry.tiltForSide(activeSideIdx),
                                            flipHorizontal = entry.flipForSide(activeSideIdx),
                                            rotationDegrees = entry.rotationForSide(activeSideIdx),
                                            onTiltChange = onUpdateTilt,
                                            onToggleFlipHorizontal = onToggleFlipHorizontal,
                                            onRotate90 = onRotateImage90,
                                            onResetTilt = { onUpdateTilt(0f) },
                                            onDragStateChange = onTiltDragStateChange,
                                            darkSurfaceStyle = isDark
                                        )
                                    }
                                }

                                InspectorBarTab.LAYOUT -> {
                                    LayoutAndRotationPopupContent(
                                        entry = entry,
                                        isDark = isDark,
                                        onRotateSize = onRotateSize,
                                        onSwapSides = onSwapSides,
                                        onToggleMode = onToggleMode,
                                        onResetPosition = onResetPosition
                                    )
                                }

                                InspectorBarTab.STYLE_SAVE -> {
                                    StyleAndVaultPopupContent(
                                        entry = entry,
                                        familyMembers = familyMembers,
                                        isDark = isDark,
                                        onUpdateCornerRadius = onUpdateCornerRadius,
                                        onUpdateShadow = onUpdateShadow,
                                        onSaveToVault = onSaveToVault,
                                        onDelete = onDelete
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Clean, Organized Canva/PicsArt Floating Edit Dock (Zero Clutter, Zero Truncation!)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, RoundedCornerShape(26.dp))
                .clip(RoundedCornerShape(26.dp))
                .background(style.surfaceModal.copy(alpha = if (isDark) 0.96f else 0.98f))
                .border(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            style.primaryBright.copy(alpha = 0.55f),
                            style.cardBorder,
                            style.valueLight.copy(alpha = 0.55f)
                        )
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
                .testTag("bottom_edit_bar"),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Compact Organized Header Row: Live Dot + Title + Golden Size/Count Badge + Clean Icon Delete & Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .scale(liveDotPulse)
                            .clip(CircleShape)
                            .background(style.primaryBright)
                    )
                    Text(
                        text = entry.spec.title,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = style.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                            .padding(horizontal = 8.dp, vertical = 2.5.dp)
                    ) {
                        Text(
                            text = "${entry.spec.dimensionsLabel} • ×${entry.repeatCount}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = style.valueInk,
                            maxLines = 1
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Clean Circular Delete Action
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DangerRed.copy(alpha = if (isDark) 0.20f else 0.11f))
                            .border(0.9.dp, DangerRed.copy(alpha = 0.35f), CircleShape)
                            .bouncyClickable(pressedScale = 0.86f, onClick = onDelete)
                            .testTag("edit_bar_delete_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "حذف العنصر",
                            tint = DangerRed,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    // Clean Circular Close Action
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(if (isDark) Color.White.copy(alpha = 0.10f) else style.primaryDeep.copy(alpha = 0.08f))
                            .border(0.9.dp, style.cardBorder, CircleShape)
                            .bouncyClickable(pressedScale = 0.86f, onClick = onClose)
                            .testTag("edit_bar_close_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "إغلاق شريط التعديل",
                            tint = style.ink,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            HorizontalDivider(
                color = style.cardBorder.copy(alpha = 0.55f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            // Uniform Animated Canva/PicsArt Tool Dock (Short Crisp Labels, Spring Pop, Active Sliding Pill!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InspectorBarTab.entries.forEach { tab ->
                    val isSelected = activeTab == tab
                    val activeSideIdx = if (entry.twoSided) selectedSide else 0
                    val activeSideTilt = entry.tiltForSide(activeSideIdx)
                    val badge = when (tab) {
                        InspectorBarTab.REPEAT -> if (entry.repeatCount > 1) "×${entry.repeatCount}" else null
                        InspectorBarTab.TILT -> if (abs(activeSideTilt) >= 0.1f || entry.flipForSide(activeSideIdx) || entry.rotationForSide(activeSideIdx) % 360 != 0) {
                            "${kotlin.math.round(activeSideTilt).toInt()}°"
                        } else null
                        else -> null
                    }
                    val rot = if (tab == InspectorBarTab.LAYOUT && entry.rotated) 90f else 0f

                    AnimatedStudioDockTool(
                        label = tab.shortTitle,
                        icon = tab.icon,
                        isActive = isSelected,
                        badgeText = badge,
                        iconRotationDeg = rot,
                        testTag = "edit_bar_tab_${tab.name}",
                        onClick = {
                            activeTab = if (activeTab == tab) null else tab
                        }
                    )
                }

                // Direct Photo Retouch Studio Tool in the Dock
                AnimatedStudioDockTool(
                    label = "التصفية",
                    icon = Icons.Default.FaceRetouchingNatural,
                    isActive = false,
                    badgeText = "HD",
                    testTag = "open_photo_studio_from_editor_button",
                    onClick = onOpenPhotoStudio
                )
            }
        }
    }
}

@Composable
private fun SpecSelectionPopupContent(
    entry: SheetEntry,
    allSpecs: List<DocumentSpec>,
    isDark: Boolean,
    onSelectSpec: (DocumentSpec) -> Unit
) {
    val style = LocalAppVisualStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 220.dp)
            .verticalScroll(rememberScrollState())
            .testTag("doc_spec_selector"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        DocumentCategory.entries.forEach { category ->
            val catSpecs = allSpecs.filter { it.category == category }
            if (catSpecs.isNotEmpty()) {
                Text(
                    text = "— ${category.arabicTitle} —",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.5.sp,
                    color = if (isDark) style.valueLight else style.valueDark,
                    modifier = Modifier.padding(top = 4.dp)
                )
                catSpecs.forEach { spec ->
                    val isCurrent = spec.id == entry.spec.id
                    val rowScale by animateFloatAsState(
                        targetValue = if (isCurrent) 1.01f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "spec_row_${spec.id}"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(rowScale)
                            .clip(RoundedCornerShape(13.dp))
                            .background(
                                if (isCurrent) style.primaryBright.copy(alpha = if (isDark) 0.24f else 0.14f)
                                else style.cardSurface
                            )
                            .border(
                                width = if (isCurrent) 1.3.dp else 1.dp,
                                color = if (isCurrent) style.primaryBright else style.cardBorder,
                                shape = RoundedCornerShape(13.dp)
                            )
                            .bouncyClickable(pressedScale = 0.96f) { onSelectSpec(spec) }
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = spec.title,
                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = style.ink,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isCurrent) style.primaryBright
                                    else style.primaryBright.copy(alpha = 0.12f)
                                )
                                .padding(horizontal = 7.dp, vertical = 2.5.dp)
                        ) {
                            Text(
                                text = spec.dimensionsLabel,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.5.sp,
                                color = if (isCurrent) Color.White else if (isDark) style.highlightAccent else style.primaryDeep
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RepeatCountPopupContent(
    entry: SheetEntry,
    isDark: Boolean,
    onUpdateRepeatCount: (Int) -> Unit
) {
    val style = LocalAppVisualStyle.current
    val quickRepeatPresets = listOf(1, 2, 4, 6, 8, 9, 12, 16, 20)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "عدد النسخ بالقياس الرسمي:",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = style.ink
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SheetSmallButton(
                    text = "−",
                    isDark = isDark,
                    onClick = { onUpdateRepeatCount((entry.repeatCount - 1).coerceAtLeast(1)) }
                )
                AnimatedContent(
                    targetState = entry.repeatCount,
                    transitionSpec = {
                        (fadeIn(tween(160)) + scaleIn(initialScale = 0.85f, animationSpec = spring(Spring.DampingRatioMediumBouncy))) togetherWith
                            (fadeOut(tween(120)) + scaleOut(targetScale = 0.85f))
                    },
                    label = "repeat_count_anim"
                ) { count ->
                    Text(
                        text = "$count نسخة",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.5.sp,
                        color = if (isDark) style.valueLight else style.primaryDeep,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .testTag("repeat_count_label")
                    )
                }
                SheetSmallButton(
                    text = "+",
                    isDark = isDark,
                    onClick = { onUpdateRepeatCount((entry.repeatCount + 1).coerceAtMost(60)) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickRepeatPresets.forEach { presetCount ->
                val isCurrent = entry.repeatCount == presetCount
                val chipScale by animateFloatAsState(
                    targetValue = if (isCurrent) 1.06f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                    label = "repeat_chip_$presetCount"
                )
                Box(
                    modifier = Modifier
                        .scale(chipScale)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isCurrent) {
                                Brush.linearGradient(listOf(style.barGradientStart, style.barGradientEnd))
                            } else {
                                Brush.linearGradient(listOf(style.cardSurface, style.cardSurface))
                            }
                        )
                        .border(
                            width = if (isCurrent) 1.3.dp else 1.dp,
                            color = if (isCurrent) style.valueLight else style.cardBorder,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .bouncyClickable(pressedScale = 0.90f) { onUpdateRepeatCount(presetCount) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                        .testTag("repeat_preset_$presetCount"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$presetCount صور",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isCurrent) Color.White else style.ink
                    )
                }
            }
        }
    }
}

@Composable
private fun ImageAndCropPopupContent(
    entry: SheetEntry,
    selectedSide: Int,
    isDark: Boolean,
    onSelectSide: (Int) -> Unit,
    onCropManual: () -> Unit,
    onCropAuto: () -> Unit,
    onReplaceImage: () -> Unit,
    onOpenPhotoStudio: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (entry.twoSided) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SheetSmallButton(
                    text = "الوجه",
                    isActive = selectedSide == 0,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectSide(0) }
                )
                SheetSmallButton(
                    text = "الظهر",
                    isActive = selectedSide == 1,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectSide(1) }
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SheetSmallButton(
                text = "قص وفلاتر",
                icon = Icons.Default.Crop,
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onCropManual
            )
            SheetSmallButton(
                text = "تعرّف الحواف",
                icon = Icons.Default.AutoFixHigh,
                isDark = isDark,
                modifier = Modifier.weight(1.1f),
                onClick = onCropAuto
            )
            SheetSmallButton(
                text = "استبدال الصورة",
                icon = Icons.Default.Image,
                isDark = isDark,
                modifier = Modifier.weight(1.1f),
                onClick = onReplaceImage
            )
        }

        // Open Photo & Official Attire Studio Button with tactile bounce
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(4.dp, RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(style.valueLight, style.valueDark)))
                .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                .bouncyClickable(pressedScale = 0.95f, onClick = onOpenPhotoStudio)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.FaceRetouchingNatural,
                contentDescription = null,
                tint = style.valueInk,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "فتح في استوديو تصفية وتجميل الصور الشخصية HD",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = style.valueInk
            )
        }
    }
}

@Composable
private fun LayoutAndRotationPopupContent(
    entry: SheetEntry,
    isDark: Boolean,
    onRotateSize: () -> Unit,
    onSwapSides: () -> Unit,
    onToggleMode: () -> Unit,
    onResetPosition: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            SheetSmallButton(
                text = "تدوير الحجم 90°",
                icon = Icons.AutoMirrored.Filled.RotateRight,
                isActive = entry.rotated,
                isDark = isDark,
                modifier = Modifier.weight(1f),
                onClick = onRotateSize
            )
            SheetSmallButton(
                text = "إعادة لموضعه التلقائي",
                icon = Icons.Default.RestartAlt,
                isDark = isDark,
                modifier = Modifier.weight(1.2f),
                onClick = onResetPosition
            )
        }

        if (entry.twoSided) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SheetSmallButton(
                    text = "تبديل الوجه والظهر",
                    icon = Icons.Default.SwapHoriz,
                    isDark = isDark,
                    modifier = Modifier.weight(1f),
                    onClick = onSwapSides
                )
                SheetSmallButton(
                    text = "الترتيب: ${entry.mode.arabicLabel}",
                    icon = Icons.Default.ViewAgenda,
                    isDark = isDark,
                    modifier = Modifier.weight(1.1f),
                    onClick = onToggleMode
                )
            }
        }
    }
}

@Composable
private fun StyleAndVaultPopupContent(
    entry: SheetEntry,
    familyMembers: List<FamilyMemberEntity>,
    isDark: Boolean,
    onUpdateCornerRadius: (Float) -> Unit,
    onUpdateShadow: (ShadowStyle) -> Unit,
    onSaveToVault: (FamilyMemberEntity) -> Unit,
    onDelete: () -> Unit
) {
    val textColor = if (isDark) InkDark else InkLight
    var showShadowDropdown by remember { mutableStateOf(false) }
    var showSaveVaultMenu by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "انحناء الحواف (${entry.cornerRadiusMm.toInt()} مم)",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Slider(
                value = entry.cornerRadiusMm,
                onValueChange = onUpdateCornerRadius,
                valueRange = 0f..10f,
                steps = 19,
                colors = SliderDefaults.colors(
                    thumbColor = EmeraldMid,
                    activeTrackColor = EmeraldMid
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SheetSmallButton(
                    text = "الظل: ${entry.shadow.arabicLabel}",
                    isDark = isDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { showShadowDropdown = true }
                )
                DropdownMenu(
                    expanded = showShadowDropdown,
                    onDismissRequest = { showShadowDropdown = false }
                ) {
                    ShadowStyle.entries.forEach { st ->
                        DropdownMenuItem(
                            text = { Text(st.arabicLabel) },
                            onClick = {
                                onUpdateShadow(st)
                                showShadowDropdown = false
                            }
                        )
                    }
                }
            }

            Box(modifier = Modifier.weight(1.2f)) {
                SheetSmallButton(
                    text = "حفظ بالحافظة الرقمية",
                    icon = Icons.Default.BookmarkAdd,
                    isActive = true,
                    isDark = isDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        if (familyMembers.size <= 1) {
                            familyMembers.firstOrNull()?.let(onSaveToVault)
                        } else {
                            showSaveVaultMenu = true
                        }
                    }
                )
                DropdownMenu(
                    expanded = showSaveVaultMenu,
                    onDismissRequest = { showSaveVaultMenu = false }
                ) {
                    familyMembers.forEach { member ->
                        DropdownMenuItem(
                            text = { Text("حفظ في: ${member.name}") },
                            onClick = {
                                showSaveVaultMenu = false
                                onSaveToVault(member)
                            }
                        )
                    }
                }
            }

            SheetSmallButton(
                text = "حذف",
                icon = Icons.Default.DeleteOutline,
                isDanger = true,
                isDark = isDark,
                onClick = onDelete
            )
        }
    }
}

@Composable
private fun ExportAndSaveSettingsModal(
    isDark: Boolean,
    totalPageCount: Int,
    onDismiss: () -> Unit,
    onExport: (ExportFormat, Boolean) -> Unit
) {
    val textColor = if (isDark) InkDark else InkLight
    val mutedColor = if (isDark) MutedDark else MutedLight

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = if (isDark) SurfaceDarkModal else BgLightStart,
            shadowElevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 440.dp)
                .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "إعدادات حفظ الورقة والتحويل",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDark) MintHighlight else EmeraldDeep
                        )
                        Text(
                            text = if (totalPageCount > 1) {
                                "سيتم حفظ وتحويل جميع الأوراق ($totalPageCount أوراق) معاً"
                            } else {
                                "اختر دقة الصور وصيغة تحويل وحفظ الورقة"
                            },
                            fontSize = 12.sp,
                            color = mutedColor
                        )
                    }
                    SheetSmallButton(
                        text = "إغلاق",
                        icon = Icons.Default.Close,
                        isDark = isDark,
                        onClick = onDismiss
                    )
                }

                // Primary Direct Print / Share Button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(16.dp))
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.linearGradient(listOf(GoldLight, GoldDark)))
                        .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                        .bouncyClickable(pressedScale = 0.95f) { onExport(ExportFormat.PDF_600, true) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("share_print_pdf_chip"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Print,
                        contentDescription = "طباعة أو مشاركة PDF",
                        tint = GoldInk,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (totalPageCount > 1) {
                            "طباعة / مشاركة جميع الأوراق ($totalPageCount) بملف PDF"
                        } else {
                            "طباعة / مشاركة مباشرة بصيغة PDF"
                        },
                        color = GoldInk,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }

                HorizontalDivider(color = if (isDark) BorderDark else BorderLight)

                Text(
                    text = "تحويل وحفظ كملف PDF (يحفظ جميع الأوراق بملف واحد):",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = textColor
                )

                ExportFormat.entries.filter { it.isPdf }.forEach { format ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (format.isPrimaryGold) Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))
                                else Brush.linearGradient(
                                    listOf(
                                        if (isDark) GlassDark else Color.White,
                                        if (isDark) GlassDark else Color.White
                                    )
                                )
                            )
                            .border(
                                1.dp,
                                if (format.isPrimaryGold) GoldLight else if (isDark) BorderDark else BorderLight,
                                RoundedCornerShape(14.dp)
                            )
                            .bouncyClickable(pressedScale = 0.96f) { onExport(format, false) }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("export_chip_${format.key}"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = format.arabicLabel,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            color = if (format.isPrimaryGold) Color.White else textColor
                        )
                        Text(
                            text = "حفظ PDF ⬇",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (format.isPrimaryGold) GoldLight else EmeraldBright
                        )
                    }
                }

                Text(
                    text = "حفظ كصور (PNG / JPG بالدقة المطلوبة):",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = textColor
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExportFormat.entries.filter { !it.isPdf }.forEach { format ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isDark) GlassDark else Color.White)
                                .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(14.dp))
                                .bouncyClickable(pressedScale = 0.94f) { onExport(format, false) }
                                .padding(horizontal = 8.dp, vertical = 12.dp)
                                .testTag("export_chip_${format.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = format.arabicLabel,
                                color = textColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhysicalPageCanvas(
    pageNumber: Int,
    pageConfig: SheetPageConfig,
    isActivePage: Boolean,
    slots: List<PlacedSlot>,
    isEmptySheet: Boolean,
    selectedEntryId: Long?,
    selectedSide: Int,
    isDark: Boolean,
    snapToGuides: Boolean,
    isDraggingTiltWheel: Boolean = false,
    activeDragInfo: ActiveDragOverlayInfo?,
    onPageTap: () -> Unit,
    onSlotClick: (PlacedSlot) -> Unit,
    onDragSlotProgress: (ActiveDragOverlayInfo) -> Unit,
    onDragSlotEnd: () -> Unit
) {
    val pageW = pageConfig.effectiveWidthMm
    val pageH = pageConfig.effectiveHeightMm
    val aspect = pageW / pageH

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 540.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .shadow(if (isActivePage) 16.dp else 8.dp, RoundedCornerShape(6.dp))
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .border(
                        width = if (isActivePage) 2.dp else 1.dp,
                        color = if (isActivePage) EmeraldBright else Color(0x441F7A4D),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onPageTap
                    )
                    .testTag("sheet_page_$pageNumber")
            ) {
                val canvasWidthDp = maxWidth
                val dpPerMm: Dp = canvasWidthDp / pageW
                val density = LocalDensity.current
                val pxPerMm = with(density) { dpPerMm.toPx() }

                // Background Millimeter Rulers, Safe Printable Margin (8mm), and Dynamic Alignment Guides
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val mmPx = size.width / pageW

                    if (pageConfig.showGridAndRulers) {
                        // 1. Subtle 10mm grid lines
                        val gridColor = Color(0x161F7A4D)
                        var gx = 10f
                        while (gx < pageW) {
                            drawLine(
                                color = gridColor,
                                start = Offset(gx * mmPx, 0f),
                                end = Offset(gx * mmPx, size.height),
                                strokeWidth = 1f
                            )
                            gx += 10f
                        }
                        var gy = 10f
                        while (gy < pageH) {
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, gy * mmPx),
                                end = Offset(size.width, gy * mmPx),
                                strokeWidth = 1f
                            )
                            gy += 10f
                        }

                        // 2. Top & Left Millimeter Ruler Ticks (every 5mm & 10mm)
                        val rulerColor = Color(0x5514532D)
                        var rx = 0f
                        while (rx <= pageW) {
                            val isCm = (rx.toInt() % 10 == 0)
                            val tickLen = if (isCm) 5.5.dp.toPx() else 2.8.dp.toPx()
                            drawLine(
                                color = rulerColor,
                                start = Offset(rx * mmPx, 0f),
                                end = Offset(rx * mmPx, tickLen),
                                strokeWidth = if (isCm) 1.4f else 0.9f
                            )
                            rx += 5f
                        }
                        var ry = 0f
                        while (ry <= pageH) {
                            val isCm = (ry.toInt() % 10 == 0)
                            val tickLen = if (isCm) 5.5.dp.toPx() else 2.8.dp.toPx()
                            drawLine(
                                color = rulerColor,
                                start = Offset(0f, ry * mmPx),
                                end = Offset(tickLen, ry * mmPx),
                                strokeWidth = if (isCm) 1.4f else 0.9f
                            )
                            ry += 5f
                        }
                    }

                    // 3. Printable 8mm Margin Dashed Frame
                    val marginPx = SheetLayoutEngine.MARGIN_MM * mmPx
                    drawRect(
                        color = Color(0x281F7A4D),
                        topLeft = Offset(marginPx, marginPx),
                        size = androidx.compose.ui.geometry.Size(
                            width = (size.width - 2f * marginPx).coerceAtLeast(1f),
                            height = (size.height - 2f * marginPx).coerceAtLeast(1f)
                        ),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                        )
                    )

                    // 4. Active Drag Distance Hairlines & Snap Guides
                    if (activeDragInfo != null && slots.any { it.entry.id == activeDragInfo.entryId }) {
                        val xPx = activeDragInfo.xMm * mmPx
                        val yPx = activeDragInfo.yMm * mmPx
                        val wPx = activeDragInfo.widthMm * mmPx
                        val hPx = activeDragInfo.heightMm * mmPx
                        val centerX = xPx + wPx / 2f
                        val centerY = yPx + hPx / 2f

                        drawLine(
                            color = Color(0xFF1F7A4D),
                            start = Offset(0f, centerY),
                            end = Offset(xPx, centerY),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )
                        drawLine(
                            color = Color(0xFF1F7A4D),
                            start = Offset(centerX, 0f),
                            end = Offset(centerX, yPx),
                            strokeWidth = 1.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                        )

                        activeDragInfo.snappedVerticalGuideMm?.let { vMm ->
                            drawLine(
                                color = Color(0xFFD9A93A),
                                start = Offset(vMm * mmPx, 0f),
                                end = Offset(vMm * mmPx, size.height),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                        activeDragInfo.snappedHorizontalGuideMm?.let { hMm ->
                            drawLine(
                                color = Color(0xFFD9A93A),
                                start = Offset(0f, hMm * mmPx),
                                end = Offset(size.width, hMm * mmPx),
                                strokeWidth = 2.dp.toPx()
                            )
                        }
                    }
                }

                if (isEmptySheet) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(
                                text = "ورقة $pageNumber (${pageConfig.pageSize.shortLabel} • ${pageConfig.orientationLabel})\nاضغط على + بالأعلى لإضافة مستمسك في هذه الورقة ثم اسحبه بالمليمتر",
                                color = Color(0xFF6B8F7D),
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                slots.forEach { slot ->
                    val entry = slot.entry
                    val slotKeyStr = "${entry.id}_${slot.sideIndex}_${slot.copyIndex}"
                    val imagePath = entry.imageForSide(slot.sideIndex)
                    val isBeingDragged = activeDragInfo?.let {
                        it.entryId == entry.id && it.sideIndex == slot.sideIndex && it.copyIndex == slot.copyIndex
                    } == true
                    val isSelectedEntry = selectedEntryId == entry.id
                    val isSelectedSlot = isSelectedEntry && (!entry.twoSided || selectedSide == slot.sideIndex)

                    val slotX = dpPerMm * slot.xMm
                    val slotY = dpPerMm * slot.yMm
                    val slotW = dpPerMm * slot.widthMm
                    val slotH = dpPerMm * slot.heightMm
                    val cornerDp = (dpPerMm * entry.cornerRadiusMm).coerceAtLeast(1.dp)

                    val shadowElevation = when {
                        isBeingDragged -> 16.dp
                        entry.shadow == ShadowStyle.NONE -> 0.dp
                        entry.shadow == ShadowStyle.GRAY -> if (imagePath != null) 4.dp else 0.dp
                        entry.shadow == ShadowStyle.BLACK -> if (imagePath != null) 9.dp else 0.dp
                        else -> 0.dp
                    }

                    val currentSlot by rememberUpdatedState(slot)
                    val currentAllSlots by rememberUpdatedState(slots)
                    val currentSnapEnabled by rememberUpdatedState(snapToGuides)
                    val currentPxPerMm by rememberUpdatedState(pxPerMm)

                    val slotScale by animateFloatAsState(
                        targetValue = when {
                            isBeingDragged -> 1.035f
                            isSelectedSlot -> 1.015f
                            else -> 1f
                        },
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "slot_scale_$slotKeyStr"
                    )
                    val animatedBorderColor by animateColorAsState(
                        targetValue = when {
                            isBeingDragged -> GoldDark
                            isSelectedSlot -> Color(0xFF1F9D63)
                            isSelectedEntry -> Color(0x881F9D63)
                            else -> Color.Transparent
                        },
                        animationSpec = tween(200),
                        label = "slot_border_$slotKeyStr"
                    )

                    Box(
                        modifier = Modifier
                            .zIndex(if (isBeingDragged) 10f else if (isSelectedSlot) 5f else 1f)
                            .offset(x = slotX, y = slotY)
                            .size(width = slotW, height = slotH)
                            .graphicsLayer {
                                scaleX = slotScale
                                scaleY = slotScale
                            }
                            .shadow(shadowElevation, RoundedCornerShape(cornerDp))
                            .clip(RoundedCornerShape(cornerDp))
                            .background(if (imagePath != null) Color(0xFFF1F1F1) else Color(0xFFF4FAF7))
                            .then(
                                if (isBeingDragged || isSelectedEntry) {
                                    Modifier.border(
                                        width = if (isBeingDragged || isSelectedSlot) 2.5.dp else 1.5.dp,
                                        color = animatedBorderColor,
                                        shape = RoundedCornerShape(cornerDp)
                                    )
                                } else {
                                    Modifier
                                }
                            )
                            .pointerInput(slotKeyStr) {
                                var dragXMm = 0f
                                var dragYMm = 0f
                                detectDragGestures(
                                    onDragStart = {
                                        val s = currentSlot
                                        dragXMm = s.xMm
                                        dragYMm = s.yMm
                                        val sideTitle = if (s.entry.twoSided) {
                                            if (s.sideIndex == 0) " (الوجه)" else " (الظهر)"
                                        } else ""
                                        onDragSlotProgress(
                                            ActiveDragOverlayInfo(
                                                entryId = s.entry.id,
                                                sideIndex = s.sideIndex,
                                                copyIndex = s.copyIndex,
                                                title = "${s.entry.spec.title}$sideTitle",
                                                xMm = dragXMm,
                                                yMm = dragYMm,
                                                widthMm = s.widthMm,
                                                heightMm = s.heightMm
                                            )
                                        )
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val s = currentSlot
                                        val scale = currentPxPerMm.coerceAtLeast(0.5f)
                                        dragXMm = (dragXMm + dragAmount.x / scale)
                                            .coerceIn(0f, max(0f, pageW - s.widthMm))
                                        dragYMm = (dragYMm + dragAmount.y / scale)
                                            .coerceIn(0f, max(0f, pageH - s.heightMm))

                                        var finalXMm = dragXMm
                                        var finalYMm = dragYMm
                                        var vGuideMm: Float? = null
                                        var hGuideMm: Float? = null

                                        if (currentSnapEnabled) {
                                            val snapThresholdMm = 1.6f
                                            val pageCenterX = (pageW - s.widthMm) / 2f
                                            val pageCenterY = (pageH - s.heightMm) / 2f
                                            val leftMarginX = SheetLayoutEngine.MARGIN_MM
                                            val rightMarginX = pageW - SheetLayoutEngine.MARGIN_MM - s.widthMm
                                            val topMarginY = SheetLayoutEngine.MARGIN_MM

                                            when {
                                                abs(finalXMm - pageCenterX) <= snapThresholdMm -> {
                                                    finalXMm = pageCenterX
                                                    vGuideMm = pageW / 2f
                                                }
                                                abs(finalXMm - leftMarginX) <= snapThresholdMm -> {
                                                    finalXMm = leftMarginX
                                                    vGuideMm = leftMarginX
                                                }
                                                abs(finalXMm - rightMarginX) <= snapThresholdMm -> {
                                                    finalXMm = rightMarginX
                                                    vGuideMm = pageW - SheetLayoutEngine.MARGIN_MM
                                                }
                                                else -> {
                                                    val otherMatch = currentAllSlots.firstOrNull { other ->
                                                        (other.entry.id != s.entry.id || other.sideIndex != s.sideIndex || other.copyIndex != s.copyIndex) &&
                                                            abs(other.xMm - finalXMm) <= snapThresholdMm
                                                    }
                                                    if (otherMatch != null) {
                                                        finalXMm = otherMatch.xMm
                                                        vGuideMm = otherMatch.xMm
                                                    }
                                                }
                                            }

                                            when {
                                                abs(finalYMm - pageCenterY) <= snapThresholdMm -> {
                                                    finalYMm = pageCenterY
                                                    hGuideMm = pageH / 2f
                                                }
                                                abs(finalYMm - topMarginY) <= snapThresholdMm -> {
                                                    finalYMm = topMarginY
                                                    hGuideMm = topMarginY
                                                }
                                                else -> {
                                                    val otherMatchY = currentAllSlots.firstOrNull { other ->
                                                        (other.entry.id != s.entry.id || other.sideIndex != s.sideIndex || other.copyIndex != s.copyIndex) &&
                                                            abs(other.yMm - finalYMm) <= snapThresholdMm
                                                    }
                                                    if (otherMatchY != null) {
                                                        finalYMm = otherMatchY.yMm
                                                        hGuideMm = otherMatchY.yMm
                                                    }
                                                }
                                            }
                                        }

                                        val sideTitle = if (s.entry.twoSided) {
                                            if (s.sideIndex == 0) " (الوجه)" else " (الظهر)"
                                        } else ""
                                        onDragSlotProgress(
                                            ActiveDragOverlayInfo(
                                                entryId = s.entry.id,
                                                sideIndex = s.sideIndex,
                                                copyIndex = s.copyIndex,
                                                title = "${s.entry.spec.title}$sideTitle",
                                                xMm = finalXMm,
                                                yMm = finalYMm,
                                                widthMm = s.widthMm,
                                                heightMm = s.heightMm,
                                                snappedVerticalGuideMm = vGuideMm,
                                                snappedHorizontalGuideMm = hGuideMm
                                            )
                                        )
                                    },
                                    onDragEnd = { onDragSlotEnd() },
                                    onDragCancel = { onDragSlotEnd() }
                                )
                            }
                            .bouncyClickable(pressedScale = 0.96f) { onSlotClick(slot) }
                            .testTag("slot_${entry.id}_${slot.sideIndex}_${slot.copyIndex}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (imagePath != null) {
                            val sideTilt = entry.tiltForSide(slot.sideIndex)
                            val sideFlip = entry.flipForSide(slot.sideIndex)
                            val sideRot = entry.rotationForSide(slot.sideIndex)
                            AsyncImage(
                                model = File(imagePath),
                                contentDescription = "${entry.spec.title} - ${slot.copyIndex + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        rotationZ = sideRot.toFloat() + sideTilt
                                        val inscribedZoom = com.example.util.ImageProcessor.computeTiltInscribedScale(
                                            size.width,
                                            size.height,
                                            sideTilt
                                        )
                                        scaleX = inscribedZoom * (if (sideFlip) -1f else 1f)
                                        scaleY = inscribedZoom
                                    }
                            )

                            // Live golden leveling grid & floating degree pill while user drags the tilt wheel
                            if (isDraggingTiltWheel && isSelectedSlot) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val gridN = 6
                                    val dx = size.width / gridN.toFloat()
                                    val dy = size.height / gridN.toFloat()
                                    val gridColor = GoldLight.copy(alpha = 0.65f)
                                    for (i in 1 until gridN) {
                                        val sw = if (i == gridN / 2) 1.5.dp.toPx() else 0.9.dp.toPx()
                                        drawLine(gridColor, Offset(dx * i, 0f), Offset(dx * i, size.height), strokeWidth = sw)
                                        drawLine(gridColor, Offset(0f, dy * i), Offset(size.width, dy * i), strokeWidth = sw)
                                    }
                                }
                                val roundedTenth = kotlin.math.round(sideTilt * 10f) / 10f
                                val sign = if (roundedTenth > 0.05f) "+" else ""
                                val degText = if (abs(roundedTenth - kotlin.math.round(roundedTenth)) < 0.05f) {
                                    "$sign${kotlin.math.round(roundedTenth).toInt()}°"
                                } else {
                                    "$sign${String.format(Locale.US, "%.1f", roundedTenth)}°"
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = 6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.Black.copy(alpha = 0.78f))
                                        .border(1.dp, GoldLight.copy(alpha = 0.85f), RoundedCornerShape(50))
                                        .padding(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = degText,
                                        color = GoldLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                }
                            }
                        } else {
                            val cornerPx = with(density) { cornerDp.toPx() }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRoundRect(
                                    color = Color(0xFF7BB899),
                                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                                    style = Stroke(
                                        width = 2.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                    )
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(3.dp)
                                ) {
                                    val sideLabel = if (entry.twoSided) {
                                        if (slot.sideIndex == 0) "الوجه" else "الظهر"
                                    } else if (entry.repeatCount > 1) {
                                        "صورة ${slot.copyIndex + 1}"
                                    } else {
                                        "صورة"
                                    }
                                    Text(
                                        text = "＋ $sideLabel",
                                        color = EmeraldMid,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = if (slot.widthMm < 45f) 10.sp else 12.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    if (slot.heightMm >= 35f) {
                                        Text(
                                            text = "${formatMm(slot.widthMm)}×${formatMm(slot.heightMm)} مم",
                                            color = EmeraldMid.copy(alpha = 0.85f),
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Corner Millimeter Pill Badge shown when actively dragged
                        if (isBeingDragged) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 3.dp, start = 3.dp, end = 3.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xEB103B24))
                                        .border(0.8.dp, GoldLight, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "${formatMm(slot.widthMm)}×${formatMm(slot.heightMm)} مم • X:${formatMm(slot.xMm)} Y:${formatMm(slot.yMm)}",
                                        color = Color.White,
                                        fontSize = if (slot.widthMm < 45f) 7.sp else 8.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Floating Live Millimeter Callout Tag Above the Dragged Document
                    if (isBeingDragged) {
                        val badgeOffsetY = if (slot.yMm > 20f) {
                            (slotY - 26.dp).coerceAtLeast(2.dp)
                        } else {
                            slotY + slotH + 4.dp
                        }
                        Box(
                            modifier = Modifier
                                .zIndex(20f)
                                .offset(x = slotX.coerceAtLeast(4.dp), y = badgeOffsetY)
                                .shadow(8.dp, RoundedCornerShape(8.dp))
                                .clip(RoundedCornerShape(8.dp))
                                .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid)))
                                .border(1.dp, GoldLight, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = "الأبعاد: ${formatMm(slot.widthMm)}×${formatMm(slot.heightMm)} مم | الموقع: X=${formatMm(slot.xMm)} ، Y=${formatMm(slot.yMm)} مم",
                                    color = Color.White,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isActivePage) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(EmeraldBright)
                )
            }
            Text(
                text = "ورقة $pageNumber — ${pageConfig.pageSize.shortLabel} ${pageConfig.orientationLabel} (${pageW.toInt()}×${pageH.toInt()} مم)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isActivePage) FontWeight.ExtraBold else FontWeight.Medium,
                color = if (isActivePage) {
                    if (isDark) MintHighlight else EmeraldDeep
                } else {
                    if (isDark) MutedDark else MutedLight
                }
            )
        }
    }
}

@Composable
private fun SheetSmallButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    isActive: Boolean = false,
    isDanger: Boolean = false,
    isDark: Boolean = false,
    onClick: () -> Unit
) {
    val style = LocalAppVisualStyle.current
    val bg by animateColorAsState(
        targetValue = when {
            isDanger -> DangerRed.copy(alpha = if (isDark) 0.18f else 0.10f)
            isActive -> style.barGradientEnd
            isDark -> GlassDark
            else -> style.bgEnd.copy(alpha = 0.45f)
        },
        animationSpec = tween(200),
        label = "small_btn_bg_$text"
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            isDanger -> DangerRed
            isActive -> Color.White
            else -> style.ink
        },
        animationSpec = tween(200),
        label = "small_btn_fg_$text"
    )

    Row(
        modifier = modifier
            .heightIn(min = 38.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                width = 1.dp,
                color = when {
                    isDanger -> DangerRed.copy(alpha = 0.35f)
                    isActive -> style.valueLight.copy(alpha = 0.65f)
                    else -> style.cardBorder
                },
                shape = RoundedCornerShape(12.dp)
            )
            .bouncyClickable(pressedScale = 0.92f, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VaultQuickPickModal(
    isDark: Boolean,
    savedDocs: List<SavedDocumentEntity>,
    onDismiss: () -> Unit,
    onSelectDoc: (SavedDocumentEntity) -> Unit,
    onGoToVault: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (isDark) SurfaceDarkModal else BgLightStart,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp)
                .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "استدعاء مستمسك من الحافظة",
                        style = MaterialTheme.typography.titleLarge,
                        color = if (isDark) MintHighlight else EmeraldDeep
                    )
                    SheetSmallButton(text = "إغلاق", isDark = isDark, onClick = onDismiss)
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    savedDocs.forEach { doc ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isDark) GlassDark else Color.White)
                                .border(1.dp, if (isDark) BorderDark else BorderLight, RoundedCornerShape(16.dp))
                                .bouncyClickable(pressedScale = 0.96f) { onSelectDoc(doc) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (doc.frontImagePath != null) {
                                AsyncImage(
                                    model = File(doc.frontImagePath),
                                    contentDescription = doc.docTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(width = 60.dp, height = 42.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = doc.docTitle,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isDark) InkDark else InkLight
                                )
                                Text(
                                    text = "${doc.memberName} • ${doc.widthMm.toInt()}×${doc.heightMm.toInt()} مم",
                                    fontSize = 12.sp,
                                    color = if (isDark) MutedDark else MutedLight
                                )
                            }
                            Text(
                                text = "إضافة +",
                                fontWeight = FontWeight.ExtraBold,
                                color = EmeraldBright
                            )
                        }
                    }
                }

                SheetSmallButton(
                    text = "إدارة الحافظة الرقمية بالكامل",
                    icon = Icons.Default.FolderSpecial,
                    isActive = true,
                    isDark = isDark,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onGoToVault
                )
            }
        }
    }
}
