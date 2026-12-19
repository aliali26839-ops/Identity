package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.content.IntentCompat
import androidx.fragment.app.FragmentActivity
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.CloudVaultRepository
import com.example.data.MustamsakatRepository
import com.example.model.DocumentCategory
import com.example.ui.components.CropAndFilterModal
import com.example.ui.components.CustomSizesScreen
import com.example.ui.components.DigitalVaultScreen
import com.example.ui.components.ExternalImportDestinationDialog
import com.example.ui.components.GoogleAccountModal
import com.example.ui.components.GoogleAuthGateScreen
import com.example.ui.components.HawiyatiSplashOverlay
import com.example.ui.components.HomeScreen
import com.example.ui.components.ImageSourcePickerModal
import com.example.ui.components.MustamsakatBackground
import com.example.ui.components.PdfPagePickerDialog
import com.example.ui.components.PhotoStudioScreen
import com.example.ui.components.SettingsScreen
import com.example.ui.components.SheetEditorScreen
import com.example.ui.components.TemplatesScreen
import com.example.ui.components.VaultLockGateScreen
import com.example.ui.components.signOutGoogleUser
import com.example.ui.theme.InkLight
import com.example.ui.theme.MyApplicationTheme
import com.example.util.ImageProcessor
import com.example.viewmodel.AppScreen
import com.example.viewmodel.MustamsakatViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val incomingExternalUriFlow = MutableStateFlow<Uri?>(null)

    private fun extractIncomingUri(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.data ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            Intent.ACTION_SEND -> {
                IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                    ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            }
            Intent.ACTION_SEND_MULTIPLE -> {
                IntentCompat.getParcelableArrayListExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
                    ?.firstOrNull()
                    ?: intent.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.uri
            }
            else -> null
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractIncomingUri(intent)?.let { uri ->
            incomingExternalUriFlow.value = uri
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_MyApplication)
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            splashScreen.setOnExitAnimationListener { splashScreenView ->
                splashScreenView.remove()
            }
        }
        enableEdgeToEdge()
        extractIncomingUri(intent)?.let { uri ->
            incomingExternalUriFlow.value = uri
        }
        val database = AppDatabase.getInstance(applicationContext)
        val repository = MustamsakatRepository(database.mustamsakatDao())
        val cloudRepository = CloudVaultRepository(applicationContext)
        val initialHasCompletedOnboarding = applicationContext
            .getSharedPreferences("mustamsakat_user_prefs", MODE_PRIVATE)
            .getBoolean("has_completed_onboarding", false)

        setContent {
            val sysDark = isSystemInDarkTheme()
            val vm: MustamsakatViewModel = viewModel(
                factory = MustamsakatViewModel.Factory(
                    repository = repository,
                    cloudRepository = cloudRepository,
                    initialHasCompletedOnboarding = initialHasCompletedOnboarding
                )
            )
            LaunchedEffect(Unit) {
                vm.loadUserPreferences(applicationContext, sysDark)
            }

            val incomingUri by incomingExternalUriFlow.collectAsStateWithLifecycle()
            LaunchedEffect(incomingUri) {
                val uri = incomingUri ?: return@LaunchedEffect
                incomingExternalUriFlow.value = null
                vm.onExternalFileReceived(applicationContext, uri)
            }

            val isDark by vm.isDarkTheme.collectAsStateWithLifecycle()
            val themePalette by vm.themePalette.collectAsStateWithLifecycle()
            val barAccentPalette by vm.barAccentPalette.collectAsStateWithLifecycle()

            MyApplicationTheme(
                darkTheme = isDark,
                themePalette = themePalette,
                barAccentPalette = barAccentPalette
            ) {
                MustamsakatAppRoot(viewModel = vm, isDark = isDark)
            }
        }
    }
}

@Composable
fun MustamsakatAppRoot(
    viewModel: MustamsakatViewModel,
    isDark: Boolean
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val customAvatarPath by viewModel.customAvatarPath.collectAsStateWithLifecycle()
    val isGuestMode by viewModel.isGuestMode.collectAsStateWithLifecycle()
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsStateWithLifecycle()
    val vaultSecurityState by viewModel.vaultSecurityState.collectAsStateWithLifecycle()
    val isVaultSessionUnlocked by viewModel.isVaultSessionUnlocked.collectAsStateWithLifecycle()
    val isVaultLocked = vaultSecurityState.isLockEnabled && !isVaultSessionUnlocked
    val cloudRecords by viewModel.cloudRecords.collectAsStateWithLifecycle()
    val isCloudSyncing by viewModel.isCloudSyncing.collectAsStateWithLifecycle()
    val showAccountModal by viewModel.showAccountModal.collectAsStateWithLifecycle()
    val showSettingsModal by viewModel.showSettingsModal.collectAsStateWithLifecycle()
    val themePalette by viewModel.themePalette.collectAsStateWithLifecycle()
    val barAccentPalette by viewModel.barAccentPalette.collectAsStateWithLifecycle()

    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val activeWorkspaceMode by viewModel.activeWorkspaceMode.collectAsStateWithLifecycle()
    val pageSize by viewModel.pageSize.collectAsStateWithLifecycle()
    val sheetPages by viewModel.sheetPages.collectAsStateWithLifecycle()
    val activePageIndex by viewModel.activePageIndex.collectAsStateWithLifecycle()
    val sheetEntries by viewModel.sheetEntries.collectAsStateWithLifecycle()
    val selectedEntryId by viewModel.selectedEntryId.collectAsStateWithLifecycle()
    val selectedSide by viewModel.selectedSide.collectAsStateWithLifecycle()
    val allSpecs by viewModel.allDocumentSpecs.collectAsStateWithLifecycle()
    val familyMembers by viewModel.familyMembers.collectAsStateWithLifecycle()
    val savedDocuments by viewModel.savedDocuments.collectAsStateWithLifecycle()
    val cropModalState by viewModel.cropModalState.collectAsStateWithLifecycle()
    val showSourcePicker by viewModel.showSourcePickerDialog.collectAsStateWithLifecycle()
    val pendingTarget by viewModel.pendingCaptureTarget.collectAsStateWithLifecycle()
    val pendingPdfImport by viewModel.pendingPdfImport.collectAsStateWithLifecycle()
    val pendingExternalImport by viewModel.pendingExternalImport.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val studioSourceBitmap by viewModel.studioSourceBitmap.collectAsStateWithLifecycle()
    val studioState by viewModel.studioState.collectAsStateWithLifecycle()
    val studioTargetEntryId by viewModel.studioTargetEntryId.collectAsStateWithLifecycle()

    val selectedVaultMemberId by viewModel.selectedVaultMemberId.collectAsStateWithLifecycle()
    val selectedVaultCategory by viewModel.selectedVaultCategory.collectAsStateWithLifecycle()
    val vaultDraftFront by viewModel.vaultDraftFrontPath.collectAsStateWithLifecycle()
    val vaultDraftBack by viewModel.vaultDraftBackPath.collectAsStateWithLifecycle()

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var showLaunchSplash by rememberSaveable { mutableStateOf(true) }

    // Zero-permission Android Photo Picker for documents
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImagePickedFromUri(context, uri)
        }
    }

    // Zero-permission Storage Access Framework picker for PDF & All File Formats
    val anyFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onImagePickedFromUri(context, uri)
        }
    }

    // Zero-permission Android Photo Picker for Account Profile Avatar (صورة الحساب)
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.onAccountAvatarPicked(context, uri)
        }
    }

    // Native Camera TakePicture Launcher
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val capturedUri = pendingCameraUri
        if (success && capturedUri != null) {
            viewModel.onImagePickedFromUri(context, capturedUri)
        }
    }

    fun launchCameraCapture() {
        runCatching {
            val file = ImageProcessor.createTempCameraFile(context)
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }.onFailure {
            viewModel.showToast("تعذّر تشغيل الكاميرا، اختر صورة من المعرض")
        }
    }

    // Runtime Camera Permission Launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted: Boolean ->
        if (granted) {
            launchCameraCapture()
        } else {
            viewModel.showToast("يرجى منح صلاحية الكاميرا للتصوير المباشر أو اختر من المعرض")
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = Color.Transparent
    ) { innerPadding ->
        MustamsakatBackground(isDark = isDark) {
            Box(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = (currentUser == null && !isGuestMode && !hasCompletedOnboarding),
                    transitionSpec = {
                        (fadeIn(tween(320)) + scaleIn(initialScale = 0.96f, animationSpec = tween(320))) togetherWith
                            (fadeOut(tween(240)) + scaleOut(targetScale = 1.03f, animationSpec = tween(240)))
                    },
                    modifier = Modifier.fillMaxSize(),
                    label = "auth_gate_transition"
                ) { showAuthGate ->
                    if (showAuthGate) {
                        GoogleAuthGateScreen(
                            isDark = isDark,
                            isTimerActive = !showLaunchSplash,
                            onSignedIn = { user ->
                                viewModel.onUserAuthenticated(user, silent = false, context = context)
                            },
                            onSkipSignIn = {
                                viewModel.continueWithoutSignIn(context)
                            }
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                        AnimatedContent(
                            targetState = currentScreen,
                            transitionSpec = {
                                val enteringHome = targetState == AppScreen.HOME
                                val slideTween = tween<androidx.compose.ui.unit.IntOffset>(
                                    durationMillis = 320,
                                    easing = FastOutSlowInEasing
                                )
                                val fadeTween = tween<Float>(durationMillis = 260)
                                if (enteringHome) {
                                    (slideInHorizontally(slideTween) { -it / 4 } +
                                        fadeIn(fadeTween) +
                                        scaleIn(initialScale = 0.96f, animationSpec = fadeTween)) togetherWith
                                        (slideOutHorizontally(slideTween) { it / 3 } +
                                            fadeOut(tween(200)))
                                } else {
                                    (slideInHorizontally(slideTween) { it / 3 } +
                                        fadeIn(fadeTween) +
                                        scaleIn(initialScale = 0.96f, animationSpec = fadeTween)) togetherWith
                                        (slideOutHorizontally(slideTween) { -it / 5 } +
                                            fadeOut(tween(200)) +
                                            scaleOut(targetScale = 0.97f, animationSpec = tween(220)))
                                }
                            },
                            label = "screen_transition"
                        ) { targetScreen ->
                            when (targetScreen) {
                                AppScreen.HOME -> {
                            HomeScreen(
                                isDark = isDark,
                                currentUser = currentUser,
                                customAvatarPath = customAvatarPath,
                                savedDocCount = savedDocuments.size,
                                familyCount = familyMembers.size,
                                onOpenSettingsScreen = viewModel::openSettingsScreen,
                                onOpenNewSheet = viewModel::openDocumentSheetWorkspace,
                                onOpenPhotoRepeater = {
                                    viewModel.openPersonalPhotoRepeaterWorkspace(defaultCopies = 6)
                                },
                                onOpenPhotoStudio = viewModel::openPhotoStudioFromHome,
                                onOpenTemplates = { viewModel.navigateTo(AppScreen.TEMPLATES) },
                                onOpenVault = { viewModel.navigateTo(AppScreen.DIGITAL_VAULT) },
                                onOpenCustomSizes = { viewModel.navigateTo(AppScreen.CUSTOM_SIZES) }
                            )
                        }

                        AppScreen.SHEET_EDITOR -> {
                            SheetEditorScreen(
                                isDark = isDark,
                                workspaceTitle = activeWorkspaceMode.arabicTitle,
                                pageSize = pageSize,
                                sheetPages = sheetPages,
                                activePageIndex = activePageIndex,
                                entries = sheetEntries,
                                selectedEntryId = selectedEntryId,
                                selectedSide = selectedSide,
                                allSpecs = allSpecs,
                                familyMembers = familyMembers,
                                savedVaultDocs = if (isVaultLocked) emptyList() else savedDocuments,
                                onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                onResetWorkspaceSheet = viewModel::resetActiveWorkspaceSheet,
                                onOpenPhotoStudioForSelected = viewModel::openPhotoStudioForSelectedSlot,
                                onUpdateSelectedTilt = viewModel::updateSelectedEntryTilt,
                                onToggleSelectedFlipHorizontal = viewModel::toggleSelectedEntryFlipHorizontal,
                                onRotateSelectedImage90 = viewModel::rotateSelectedEntryImage90,
                                onToggleTheme = {
                                    viewModel.toggleTheme()
                                    viewModel.savePreferences(context)
                                },
                                onSelectPageSize = viewModel::setPageSize,
                                onSelectPage = viewModel::selectPage,
                                onAddNewPage = viewModel::addNewPage,
                                onDuplicatePage = viewModel::duplicatePage,
                                onClearActivePage = viewModel::clearActivePage,
                                onDeletePage = viewModel::deletePage,
                                onTogglePageOrientation = viewModel::toggleActivePageOrientation,
                                onTogglePageRulers = viewModel::toggleActivePageRulers,
                                onTogglePageSnap = viewModel::toggleActivePageSnap,
                                onAddTwoSided = { viewModel.addDocumentEntry(twoSided = true) },
                                onAddOneSided = { viewModel.addDocumentEntry(twoSided = false) },
                                onAddPersonalPhotos = { viewModel.addPersonalPhotoEntry(defaultCopies = 6) },
                                onAddFromVault = viewModel::addSavedDocumentToSheet,
                                onOpenVaultScreen = { viewModel.navigateTo(AppScreen.DIGITAL_VAULT) },
                                onSelectSlot = viewModel::selectSlot,
                                onRequestSlotImage = { entryId, side ->
                                    viewModel.requestImageForSlot(entryId, side, promptNextSideWhenDone = false)
                                },
                                onUpdateSlotPositionMm = viewModel::updateSlotPositionMm,
                                onResetSelectedPositions = viewModel::resetSelectedEntryPositions,
                                onResetAllPositions = viewModel::resetAllCustomPositions,
                                onUpdateSelectedSpec = viewModel::updateSelectedEntrySpec,
                                onUpdateRepeatCount = viewModel::updateSelectedEntryRepeatCount,
                                onSelectSide = viewModel::setSelectedSide,
                                onOpenCrop = viewModel::openCropModalForSelected,
                                onRotateSize = viewModel::rotateSelectedEntrySize,
                                onSwapSides = viewModel::swapSelectedEntryFrontAndBack,
                                onToggleMode = viewModel::toggleSelectedEntryArrangementMode,
                                onDeleteSelected = viewModel::deleteSelectedEntry,
                                onSaveSelectedToVault = viewModel::saveSheetEntryDirectlyToVault,
                                onUpdateCornerRadius = viewModel::updateSelectedEntryCornerRadius,
                                onUpdateShadow = viewModel::updateSelectedEntryShadow,
                                onExport = { format, shareNow ->
                                    viewModel.exportCurrentSheet(context, format, shareNow)
                                },
                                onOpenSettingsModal = viewModel::openSettingsScreen
                            )
                        }

                        AppScreen.PHOTO_STUDIO -> {
                            PhotoStudioScreen(
                                isDark = isDark,
                                sourceBitmap = studioSourceBitmap,
                                studioState = studioState,
                                hasActiveTargetEntry = studioTargetEntryId != null,
                                personalPhotoSpecs = allSpecs.filter {
                                    it.category == DocumentCategory.PERSONAL_PHOTOS
                                },
                                onBack = viewModel::closePhotoStudio,
                                onPickPhotoFromDevice = viewModel::requestImageForPhotoStudio,
                                onClearCurrentPhoto = viewModel::clearCurrentStudioPhoto,
                                onUpdateStudioState = viewModel::updateStudioState,
                                onSelectBeautyPreset = viewModel::applyStudioBeautyPreset,
                                onApplyMagicRetouch = viewModel::applyMagicStudioRetouch,
                                onResetAllAdjustments = viewModel::resetStudioAdjustments,
                                onSendToPhotoRepeaterSheet = { bmp, spec, copies ->
                                    viewModel.sendStudioPortraitToRepeaterSheet(context, bmp, spec, copies)
                                },
                                onApplyToActiveSheetEntry = { bmp ->
                                    viewModel.applyStudioPortraitToActiveSlot(context, bmp)
                                },
                                onSaveHdPortraitToGallery = { bmp ->
                                    viewModel.saveStudioPortraitToDevice(context, bmp)
                                }
                            )
                        }

                        AppScreen.DIGITAL_VAULT -> {
                            AnimatedContent(
                                targetState = isVaultLocked,
                                transitionSpec = {
                                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260))) togetherWith
                                        (fadeOut(tween(200)) + scaleOut(targetScale = 1.03f, animationSpec = tween(200)))
                                },
                                label = "vault_lock_transition"
                            ) { locked ->
                                if (locked) {
                                    VaultLockGateScreen(
                                        isDark = isDark,
                                        securityState = vaultSecurityState,
                                        currentUser = currentUser,
                                        savedDocCount = savedDocuments.size,
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                        onVerifyPassword = { candidate ->
                                            viewModel.unlockVaultWithPassword(context, candidate)
                                        },
                                        onBiometricUnlocked = viewModel::unlockVaultWithBiometrics,
                                        onResetPasswordAfterEmailVerification = { newPass, newHint ->
                                            viewModel.resetVaultPasswordAfterEmailVerification(context, newPass, newHint)
                                        },
                                        onAccountLinked = { user ->
                                            viewModel.onUserAuthenticated(user, silent = false, context = context)
                                        }
                                    )
                                } else {
                                    DigitalVaultScreen(
                                        isDark = isDark,
                                        familyMembers = familyMembers,
                                        savedDocs = savedDocuments,
                                        allSpecs = allSpecs,
                                        selectedMemberId = selectedVaultMemberId,
                                        selectedCategory = selectedVaultCategory,
                                        draftFrontPath = vaultDraftFront,
                                        draftBackPath = vaultDraftBack,
                                        vaultSecurityState = vaultSecurityState,
                                        currentUser = currentUser,
                                        onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                        onSelectMember = viewModel::setSelectedVaultMember,
                                        onSelectCategory = viewModel::setSelectedVaultCategory,
                                        onAddFamilyMember = viewModel::addFamilyMember,
                                        onDeleteFamilyMember = viewModel::deleteFamilyMember,
                                        onRequestDraftImage = viewModel::requestImageForVaultDraft,
                                        onClearDraftImages = viewModel::clearVaultDraftImages,
                                        onSaveDocToVault = viewModel::saveNewDocumentToVault,
                                        onSendDocToSheet = viewModel::addSavedDocumentToSheet,
                                        onDeleteVaultDoc = viewModel::deleteSavedVaultDocument,
                                        onLockVaultNow = viewModel::lockVaultNow,
                                        onEnableOrChangeVaultPassword = { pass, hint, bio ->
                                            viewModel.enableOrUpdateVaultPassword(context, pass, hint, bio)
                                        },
                                        onToggleVaultBiometric = { enabled ->
                                            viewModel.toggleVaultBiometric(context, enabled)
                                        },
                                        onUpdateVaultHint = { hint ->
                                            viewModel.updateVaultPasswordHint(context, hint)
                                        },
                                        onDisableVaultLock = { currentPass ->
                                            viewModel.disableVaultLock(context, currentPass)
                                        },
                                        onVerifyCurrentVaultPassword = { candidate ->
                                            viewModel.verifyVaultPassword(context, candidate)
                                        },
                                        onAccountLinked = { user ->
                                            viewModel.onUserAuthenticated(user, silent = false, context = context)
                                        }
                                    )
                                }
                            }
                        }

                        AppScreen.TEMPLATES -> {
                            TemplatesScreen(
                                isDark = isDark,
                                familyMembers = familyMembers,
                                onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                onApplyTemplate = viewModel::applyPresetTemplate
                            )
                        }

                        AppScreen.CUSTOM_SIZES -> {
                            CustomSizesScreen(
                                isDark = isDark,
                                allSpecs = allSpecs,
                                onBack = { viewModel.navigateTo(AppScreen.HOME) },
                                onAddCustomSpec = viewModel::addCustomDocumentSpec,
                                onDeleteCustomSpec = viewModel::deleteCustomDocumentSpec,
                                onStartSheetWithSpec = viewModel::openCustomSpecWorkspace
                            )
                        }

                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                isDark = isDark,
                                currentThemePalette = themePalette,
                                currentBarPalette = barAccentPalette,
                                currentUser = currentUser,
                                customAvatarPath = customAvatarPath,
                                cloudSyncedCount = cloudRecords.size,
                                localVaultCount = savedDocuments.size,
                                isCloudSyncing = isCloudSyncing,
                                vaultSecurityState = vaultSecurityState,
                                onBack = viewModel::closeSettingsScreen,
                                onSetDarkMode = { dark ->
                                    viewModel.setDarkThemeMode(dark)
                                    viewModel.savePreferences(context)
                                },
                                onSelectThemePalette = { palette ->
                                    viewModel.setThemePalette(palette)
                                    viewModel.savePreferences(context)
                                },
                                onSelectBarPalette = { palette ->
                                    viewModel.setBarAccentPalette(palette)
                                    viewModel.savePreferences(context)
                                },
                                onPickAccountAvatar = {
                                    avatarPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onResetAccountAvatar = {
                                    viewModel.clearCustomAccountAvatar(context)
                                },
                                onSignedIn = { user ->
                                    viewModel.onUserAuthenticated(user, silent = false, context = context)
                                },
                                onSyncCloudNow = viewModel::syncVaultWithCloudNow,
                                onSignOut = {
                                    val credentialManager = CredentialManager.create(context)
                                    coroutineScope.launch {
                                        signOutGoogleUser(credentialManager) {
                                            viewModel.onUserSignedOut()
                                        }
                                    }
                                },
                                onEnableOrChangeVaultPassword = { pass, hint, bio ->
                                    viewModel.enableOrUpdateVaultPassword(context, pass, hint, bio)
                                },
                                onToggleVaultBiometric = { enabled ->
                                    viewModel.toggleVaultBiometric(context, enabled)
                                },
                                onUpdateVaultHint = { hint ->
                                    viewModel.updateVaultPasswordHint(context, hint)
                                },
                                onDisableVaultLock = { currentPass ->
                                    viewModel.disableVaultLock(context, currentPass)
                                },
                                onVerifyCurrentVaultPassword = { candidate ->
                                    viewModel.verifyVaultPassword(context, candidate)
                                }
                            )
                        }
                            }
                        }
                        }
                    }
                }

                // Interactive Crop & Edge Detection & Portrait Beauty Filter Full-Screen Overlay
                // Placed inside MainActivity's Scaffold so WindowInsets.safeDrawing protects top & bottom buttons on all devices!
                AnimatedVisibility(
                    visible = cropModalState != null,
                    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.96f, animationSpec = tween(260)),
                    exit = fadeOut(tween(180)) + scaleOut(targetScale = 0.96f, animationSpec = tween(200))
                ) {
                    val activeCropState = cropModalState
                    if (activeCropState != null) {
                        CropAndFilterModal(
                            state = activeCropState,
                            safeContentPadding = innerPadding,
                            onUpdateCropRect = viewModel::updateCropRect,
                            onAutoDetectEdges = viewModel::triggerAutoEdgeDetectionInModal,
                            onRotateImage = viewModel::rotateImageInCropModal,
                            onUpdateTilt = viewModel::updateTiltInCropModal,
                            onToggleFlipHorizontal = viewModel::toggleFlipHorizontalInCropModal,
                            onSelectFilter = viewModel::updateFilterInCropModal,
                            onUpdateSkinSmoothStrength = viewModel::updateCropSkinSmoothStrength,
                            onUpdateStudioLightStrength = viewModel::updateCropStudioLightStrength,
                            onOpenFullPhotoStudio = viewModel::openPhotoStudioFromCropModal,
                            onApply = { viewModel.applyCropAndFilter(context) },
                            onCancel = viewModel::dismissCropModal
                        )
                    }
                }

                // Floating Top Toast Banner (renders above all screens and overlays with spring pop)
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = slideInVertically(
                        animationSpec = androidx.compose.animation.core.spring(
                            dampingRatio = androidx.compose.animation.core.Spring.DampingRatioMediumBouncy,
                            stiffness = androidx.compose.animation.core.Spring.StiffnessMedium
                        )
                    ) { -it } + fadeIn(tween(200)) + scaleIn(initialScale = 0.90f, animationSpec = tween(220)),
                    exit = slideOutVertically(tween(200)) { -it } + fadeOut(tween(180)) + scaleOut(targetScale = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(innerPadding)
                        .padding(top = 12.dp, start = 20.dp, end = 20.dp)
                ) {
                    val toastStyle = com.example.ui.theme.LocalAppVisualStyle.current
                    Box(
                        modifier = Modifier
                            .widthIn(max = 420.dp)
                            .shadow(16.dp, RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .background(
                                androidx.compose.ui.graphics.Brush.linearGradient(
                                    listOf(toastStyle.barGradientStart, toastStyle.barGradientEnd)
                                )
                            )
                            .border(
                                width = 1.2.dp,
                                color = toastStyle.valueLight.copy(alpha = 0.72f),
                                shape = RoundedCornerShape(50)
                            )
                            .padding(horizontal = 20.dp, vertical = 11.dp)
                    ) {
                        Text(
                            text = toastMessage ?: "",
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Epic Launch Splash Animation showcasing the «هويتي» icon & brand name
                if (showLaunchSplash) {
                    HawiyatiSplashOverlay(
                        onFinished = { showLaunchSplash = false }
                    )
                }
            }
        }
    }

    // Image Source Picker Modal (Camera / Gallery / Digital Vault)
    if (showSourcePicker && pendingTarget != null) {
        ImageSourcePickerModal(
            isDark = isDark,
            sideIndex = pendingTarget!!.sideIndex,
            savedVaultDocs = if (isVaultLocked) emptyList() else savedDocuments,
            showVaultOption = !pendingTarget!!.forVaultDraft && !isVaultLocked,
            onPickCamera = {
                viewModel.dismissSourcePickerDialog()
                val hasCamPermission = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamPermission) {
                    launchCameraCapture()
                } else {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            onPickGallery = {
                viewModel.dismissSourcePickerDialog()
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickAnyFile = {
                viewModel.dismissSourcePickerDialog()
                anyFilePickerLauncher.launch(arrayOf("application/pdf", "image/*", "*/*"))
            },
            onPickVaultImage = { path ->
                viewModel.fillPendingSlotFromVaultImage(path)
            },
            onDismiss = viewModel::dismissSourcePickerDialog
        )
    }

    // Multi-page PDF Page Picker Dialog
    val activePdfImport = pendingPdfImport
    if (activePdfImport != null) {
        PdfPagePickerDialog(
            isDark = isDark,
            pendingPdf = activePdfImport,
            onSelectPage = { pageIndex ->
                viewModel.onPdfPageSelected(context, pageIndex)
            },
            onDismiss = viewModel::dismissPdfPagePicker
        )
    }

    // External "Open With / Share" PDF & All-Formats Destination Chooser Dialog
    val activeExternalImport = pendingExternalImport
    if (activeExternalImport != null) {
        ExternalImportDestinationDialog(
            fileName = activeExternalImport.fileName,
            isPdf = activeExternalImport.isPdf,
            onEditOnDocumentSheet = {
                viewModel.routeExternalImportToDocumentSheet(context)
            },
            onEditInPhotoStudio = {
                viewModel.routeExternalImportToPhotoStudio(context)
            },
            onDismiss = viewModel::dismissExternalImportDialog
        )
    }

    // Google Account & Cloud Sync Modal
    if (showAccountModal && currentUser != null) {
        GoogleAccountModal(
            user = currentUser!!,
            cloudSyncedCount = cloudRecords.size,
            localVaultCount = savedDocuments.size,
            isDark = isDark,
            isSyncing = isCloudSyncing,
            onSyncNow = viewModel::syncVaultWithCloudNow,
            onSignOut = {
                val credentialManager = CredentialManager.create(context)
                coroutineScope.launch {
                    signOutGoogleUser(credentialManager) {
                        viewModel.onUserSignedOut()
                    }
                }
            },
            onDismiss = { viewModel.setAccountModalVisible(false) }
        )
    }
}
