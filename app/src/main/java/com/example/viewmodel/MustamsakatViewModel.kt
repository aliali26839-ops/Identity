package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CloudVaultRecord
import com.example.data.CloudVaultRepository
import com.example.data.FamilyMemberEntity
import com.example.data.MustamsakatRepository
import com.example.data.SavedDocumentEntity
import com.example.model.ArrangementMode
import com.example.model.DocumentCategory
import com.example.model.DocumentFilter
import com.example.model.DocumentSpec
import com.example.model.IraqiDocumentCatalog
import com.example.model.NormalizedCropRect
import com.example.model.PageSizeSpec
import com.example.model.PresetTemplate
import com.example.model.ShadowStyle
import com.example.model.SheetEntry
import com.example.model.SheetPageConfig
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.BarAndValueAccentPalette
import com.example.util.DocumentFileImporter
import com.example.util.ExportFormat
import com.example.util.ExportManager
import com.example.util.ImageProcessor
import com.example.util.PendingPdfImport
import com.example.util.PhotoIsolationMode
import com.example.util.PhotoStudioAdjustmentState
import com.example.util.PortraitBeautyFilterPreset
import com.example.util.VaultSecurityManager
import com.example.util.VaultSecurityState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppScreen {
    HOME,
    SHEET_EDITOR,
    PHOTO_STUDIO,
    DIGITAL_VAULT,
    TEMPLATES,
    CUSTOM_SIZES,
    SETTINGS
}

enum class SheetWorkspaceMode(val arabicTitle: String) {
    DOCUMENT_SHEET("ورقة المستمسكات"),
    PERSONAL_PHOTO_REPEATER("ورقة صور المعاملات الشخصية"),
    TEMPLATE_SHEET("ورقة القالب الجاهز"),
    CUSTOM_SIZE_SHEET("ورقة المقاس المخصص")
}

data class WorkspaceSnapshot(
    val pageSize: PageSizeSpec = PageSizeSpec.A4,
    val sheetPages: List<SheetPageConfig> = listOf(SheetPageConfig(pageIndex = 0, pageSize = PageSizeSpec.A4)),
    val activePageIndex: Int = 0,
    val sheetEntries: List<SheetEntry> = emptyList(),
    val selectedEntryId: Long? = null,
    val selectedSide: Int = 0
)

data class CropModalState(
    val entryId: Long? = null, // null if scanning directly into Vault
    val vaultDocId: Long? = null,
    val sideIndex: Int = 0,
    val sourceImagePath: String,
    val sourceBitmap: Bitmap,
    val cropRect: NormalizedCropRect = NormalizedCropRect(0.06f, 0.06f, 0.88f, 0.88f),
    val rotationDegrees: Int = 0,
    val tiltDegrees: Float = 0f,
    val flipHorizontal: Boolean = false,
    val filter: DocumentFilter = DocumentFilter.ORIGINAL,
    val skinSmoothStrength: Float = 0.65f,
    val studioLightStrength: Float = 0.65f,
    val isPersonalPhoto: Boolean = false,
    val autoDetectedInitial: Boolean = false
)

data class PendingCaptureTarget(
    val entryId: Long? = null,
    val sideIndex: Int = 0,
    val promptNextSideWhenDone: Boolean = false,
    val forVaultDraft: Boolean = false,
    val forPhotoStudio: Boolean = false,
    val openCropOnLoaded: Boolean = false
)

data class PendingExternalImport(
    val uri: Uri,
    val fileName: String,
    val isPdf: Boolean
)

class MustamsakatViewModel(
    private val repository: MustamsakatRepository,
    private val cloudRepository: CloudVaultRepository? = null,
    initialHasCompletedOnboarding: Boolean = false
) : ViewModel() {

    private var nextEntryUid = 1L
    private var nextPageUid = 2L

    val familyMembers: StateFlow<List<FamilyMemberEntity>> = repository.familyMembers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedDocuments: StateFlow<List<SavedDocumentEntity>> = repository.savedDocuments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allDocumentSpecs: StateFlow<List<DocumentSpec>> = repository.allDocumentSpecs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), IraqiDocumentCatalog.builtInSpecs)

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private var screenBeforeSettings: AppScreen = AppScreen.HOME
    private var screenBeforeStudio: AppScreen = AppScreen.HOME

    private val _activeWorkspaceMode = MutableStateFlow(SheetWorkspaceMode.DOCUMENT_SHEET)
    val activeWorkspaceMode: StateFlow<SheetWorkspaceMode> = _activeWorkspaceMode.asStateFlow()

    // Separate workspace storage per option so switching options from Home never mixes sheets!
    private val workspaceSnapshots = mutableMapOf<SheetWorkspaceMode, WorkspaceSnapshot>()

    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _themePalette = MutableStateFlow(AppThemePalette.EMERALD)
    val themePalette: StateFlow<AppThemePalette> = _themePalette.asStateFlow()

    private val _barAccentPalette = MutableStateFlow(BarAndValueAccentPalette.MATCH_THEME_GOLD)
    val barAccentPalette: StateFlow<BarAndValueAccentPalette> = _barAccentPalette.asStateFlow()

    private val _customAvatarPath = MutableStateFlow<String?>(null)
    val customAvatarPath: StateFlow<String?> = _customAvatarPath.asStateFlow()

    private var hasInitializedTheme = false

    private val _showSettingsModal = MutableStateFlow(false)
    val showSettingsModal: StateFlow<Boolean> = _showSettingsModal.asStateFlow()

    private val _showAboutModal = MutableStateFlow(false)
    val showAboutModal: StateFlow<Boolean> = _showAboutModal.asStateFlow()

    private val _pageSize = MutableStateFlow(PageSizeSpec.A4)
    val pageSize: StateFlow<PageSizeSpec> = _pageSize.asStateFlow()

    private val _sheetPages = MutableStateFlow(
        listOf(SheetPageConfig(pageIndex = 0, pageSize = PageSizeSpec.A4))
    )
    val sheetPages: StateFlow<List<SheetPageConfig>> = _sheetPages.asStateFlow()

    private val _activePageIndex = MutableStateFlow(0)
    val activePageIndex: StateFlow<Int> = _activePageIndex.asStateFlow()

    private val _sheetEntries = MutableStateFlow<List<SheetEntry>>(emptyList())
    val sheetEntries: StateFlow<List<SheetEntry>> = _sheetEntries.asStateFlow()

    private val _selectedEntryId = MutableStateFlow<Long?>(null)
    val selectedEntryId: StateFlow<Long?> = _selectedEntryId.asStateFlow()

    private val _selectedSide = MutableStateFlow(0)
    val selectedSide: StateFlow<Int> = _selectedSide.asStateFlow()

    private val _cropModalState = MutableStateFlow<CropModalState?>(null)
    val cropModalState: StateFlow<CropModalState?> = _cropModalState.asStateFlow()

    // Photo Studio states
    private val _studioSourceBitmap = MutableStateFlow<Bitmap?>(null)
    val studioSourceBitmap: StateFlow<Bitmap?> = _studioSourceBitmap.asStateFlow()

    private val _studioState = MutableStateFlow(PhotoStudioAdjustmentState())
    val studioState: StateFlow<PhotoStudioAdjustmentState> = _studioState.asStateFlow()

    private val _studioTargetEntryId = MutableStateFlow<Long?>(null)
    val studioTargetEntryId: StateFlow<Long?> = _studioTargetEntryId.asStateFlow()

    private val _studioTargetSideIndex = MutableStateFlow(0)

    private val _pendingCaptureTarget = MutableStateFlow<PendingCaptureTarget?>(null)
    val pendingCaptureTarget: StateFlow<PendingCaptureTarget?> = _pendingCaptureTarget.asStateFlow()

    // Multi-page PDF picker & External "Open With / Share" import modals
    private val _pendingPdfImport = MutableStateFlow<PendingPdfImport?>(null)
    val pendingPdfImport: StateFlow<PendingPdfImport?> = _pendingPdfImport.asStateFlow()

    private val _pendingExternalImport = MutableStateFlow<PendingExternalImport?>(null)
    val pendingExternalImport: StateFlow<PendingExternalImport?> = _pendingExternalImport.asStateFlow()

    // Image source picker dialog (Camera vs Gallery vs PDF/Files vs Vault)
    private val _showSourcePickerDialog = MutableStateFlow(false)
    val showSourcePickerDialog: StateFlow<Boolean> = _showSourcePickerDialog.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    // Vault filter states
    private val _selectedVaultMemberId = MutableStateFlow<Long?>(null) // null = All
    val selectedVaultMemberId: StateFlow<Long?> = _selectedVaultMemberId.asStateFlow()

    private val _selectedVaultCategory = MutableStateFlow<DocumentCategory?>(null) // null = All
    val selectedVaultCategory: StateFlow<DocumentCategory?> = _selectedVaultCategory.asStateFlow()

    // Draft for adding a new document to Vault
    private val _vaultDraftFrontPath = MutableStateFlow<String?>(null)
    val vaultDraftFrontPath: StateFlow<String?> = _vaultDraftFrontPath.asStateFlow()

    private val _vaultDraftBackPath = MutableStateFlow<String?>(null)
    val vaultDraftBackPath: StateFlow<String?> = _vaultDraftBackPath.asStateFlow()

    // Google Auth & Cloud Sync states
    private val _currentUser = MutableStateFlow<FirebaseUser?>(
        runCatching { Firebase.auth.currentUser }.getOrNull()
    )
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    private val _cloudRecords = MutableStateFlow<List<CloudVaultRecord>>(emptyList())
    val cloudRecords: StateFlow<List<CloudVaultRecord>> = _cloudRecords.asStateFlow()

    private val _isCloudSyncing = MutableStateFlow(false)
    val isCloudSyncing: StateFlow<Boolean> = _isCloudSyncing.asStateFlow()

    private val _showAccountModal = MutableStateFlow(false)
    val showAccountModal: StateFlow<Boolean> = _showAccountModal.asStateFlow()

    private val _hasCompletedOnboarding = MutableStateFlow(
        initialHasCompletedOnboarding || _currentUser.value != null
    )
    val hasCompletedOnboarding: StateFlow<Boolean> = _hasCompletedOnboarding.asStateFlow()

    private val _isGuestMode = MutableStateFlow(
        initialHasCompletedOnboarding && _currentUser.value == null
    )
    val isGuestMode: StateFlow<Boolean> = _isGuestMode.asStateFlow()

    // Digital Vault Lock & Biometric Security State
    private val _vaultSecurityState = MutableStateFlow(VaultSecurityState())
    val vaultSecurityState: StateFlow<VaultSecurityState> = _vaultSecurityState.asStateFlow()

    private val _isVaultSessionUnlocked = MutableStateFlow(false)
    val isVaultSessionUnlocked: StateFlow<Boolean> = _isVaultSessionUnlocked.asStateFlow()

    private var cloudObservationJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureDefaultMembersSeeded()
        }
        _currentUser.value?.let { user ->
            onUserAuthenticated(user, silent = true)
        }
    }

    fun setAccountModalVisible(visible: Boolean) {
        _showAccountModal.value = visible
    }

    private fun markOnboardingCompleted(context: Context?) {
        _hasCompletedOnboarding.value = true
        context?.getSharedPreferences("mustamsakat_user_prefs", Context.MODE_PRIVATE)
            ?.edit()
            ?.putBoolean("has_completed_onboarding", true)
            ?.apply()
    }

    fun continueWithoutSignIn(context: Context? = null) {
        _isGuestMode.value = true
        markOnboardingCompleted(context)
        showToast("تم الدخول بدون حساب — يعمل التطبيق بكامل ميزاته محلياً")
    }

    fun openSignInScreen() {
        _isGuestMode.value = false
    }

    fun onUserAuthenticated(user: FirebaseUser, silent: Boolean = false, context: Context? = null) {
        _currentUser.value = user
        _isGuestMode.value = false
        markOnboardingCompleted(context)
        if (context != null && !user.email.isNullOrBlank()) {
            _vaultSecurityState.value = VaultSecurityManager.updateRecoveryEmail(context, user.email)
        }
        cloudObservationJob?.cancel()
        val cloudRepo = cloudRepository ?: return

        viewModelScope.launch {
            cloudRepo.saveUserProfile(
                uid = user.uid,
                displayName = user.displayName ?: "مستخدم",
                email = user.email ?: "",
                photoUrl = user.photoUrl?.toString()
            )
            if (!silent) {
                val welcomeName = user.displayName?.takeIf { it.isNotBlank() } ?: user.email ?: "بك"
                showToast("مرحباً $welcomeName — تم تسجيل الدخول بنجاح")
            }
            syncLocalVaultToCloudInternal(user.uid, showFeedback = false)
        }

        cloudObservationJob = viewModelScope.launch {
            cloudRepo.observeCloudVaultRecords(user.uid)
                .catch { _ -> }
                .collect { records ->
                    _cloudRecords.value = records
                }
        }
    }

    fun onUserSignedOut() {
        cloudObservationJob?.cancel()
        cloudObservationJob = null
        _cloudRecords.value = emptyList()
        _showAccountModal.value = false
        _currentUser.value = null
        _isGuestMode.value = true
        showToast("تم تسجيل الخروج — يمكنك متابعة العمل محلياً أو تسجيل الدخول مجدداً")
    }

    fun syncVaultWithCloudNow() {
        val user = _currentUser.value ?: return
        viewModelScope.launch {
            syncLocalVaultToCloudInternal(user.uid, showFeedback = true)
        }
    }

    private suspend fun syncLocalVaultToCloudInternal(uid: String, showFeedback: Boolean) {
        val cloudRepo = cloudRepository ?: return
        _isCloudSyncing.value = true
        val localDocs = savedDocuments.value
        var syncedCount = 0
        for (doc in localDocs) {
            val recordId = "local_doc_${doc.id}"
            val res = cloudRepo.createCloudVaultRecord(
                uid = uid,
                recordId = recordId,
                memberName = doc.memberName,
                docSpecId = doc.docSpecId,
                docTitle = doc.docTitle,
                categoryName = doc.categoryName,
                widthMm = doc.widthMm,
                heightMm = doc.heightMm,
                twoSided = doc.twoSided,
                notes = doc.notes
            )
            if (res.isSuccess) syncedCount++
        }
        _isCloudSyncing.value = false
        if (showFeedback) {
            showToast("تمت مزامنة الحافظة الرقمية مع سحابة Google بنجاح")
        }
    }

    fun navigateTo(screen: AppScreen) {
        if (_currentScreen.value == AppScreen.SHEET_EDITOR) {
            saveCurrentWorkspaceSnapshot()
        }
        if (_currentScreen.value == AppScreen.PHOTO_STUDIO && screen != AppScreen.PHOTO_STUDIO) {
            clearPhotoStudioSession()
        }
        if (_currentScreen.value == AppScreen.DIGITAL_VAULT && screen != AppScreen.DIGITAL_VAULT) {
            _isVaultSessionUnlocked.value = false
        }
        if (screen == AppScreen.SETTINGS && _currentScreen.value != AppScreen.SETTINGS) {
            screenBeforeSettings = _currentScreen.value
        }
        _currentScreen.value = screen
    }

    // --- Digital Vault Lock & Biometric Security Actions ---
    fun verifyVaultPassword(context: Context, candidate: String): Boolean {
        return VaultSecurityManager.verifyPassword(context, candidate)
    }

    fun unlockVaultWithPassword(context: Context, candidate: String): Boolean {
        val ok = VaultSecurityManager.verifyPassword(context, candidate)
        if (ok) {
            _isVaultSessionUnlocked.value = true
            showToast("تم فتح الحافظة الرقمية بنجاح")
        }
        return ok
    }

    fun unlockVaultWithBiometrics() {
        _isVaultSessionUnlocked.value = true
        showToast("تم فتح الحافظة بالبصمة بنجاح")
    }

    fun lockVaultNow() {
        _isVaultSessionUnlocked.value = false
        showToast("تم قفل الحافظة الرقمية")
    }

    fun enableOrUpdateVaultPassword(
        context: Context,
        password: String,
        hint: String,
        biometricEnabled: Boolean
    ) {
        val email = _currentUser.value?.email
        _vaultSecurityState.value = VaultSecurityManager.setVaultPassword(
            context = context,
            password = password,
            hint = hint,
            biometricEnabled = biometricEnabled,
            recoveryEmail = email
        )
        _isVaultSessionUnlocked.value = true
        showToast("تم حفظ كلمة مرور الحافظة الرقمية بنجاح")
    }

    fun resetVaultPasswordAfterEmailVerification(
        context: Context,
        newPassword: String,
        newHint: String
    ) {
        val currentBio = _vaultSecurityState.value.isBiometricEnabled
        val email = _currentUser.value?.email
        _vaultSecurityState.value = VaultSecurityManager.setVaultPassword(
            context = context,
            password = newPassword,
            hint = newHint,
            biometricEnabled = currentBio,
            recoveryEmail = email
        )
        _isVaultSessionUnlocked.value = true
        showToast("تم تغيير كلمة مرور الحافظة وفتحها بنجاح")
    }

    fun toggleVaultBiometric(context: Context, enabled: Boolean) {
        _vaultSecurityState.value = VaultSecurityManager.updateBiometricEnabled(context, enabled)
        showToast(
            if (enabled) "تم تفعيل الفتح ببصمة الإصبع للحافظة"
            else "تم إيقاف الفتح بالبصمة للحافظة"
        )
    }

    fun updateVaultPasswordHint(context: Context, hint: String) {
        _vaultSecurityState.value = VaultSecurityManager.updatePasswordHint(context, hint)
        showToast("تم تحديث تلميح كلمة المرور")
    }

    fun disableVaultLock(context: Context, currentPassword: String): Boolean {
        if (!VaultSecurityManager.verifyPassword(context, currentPassword)) {
            return false
        }
        _vaultSecurityState.value = VaultSecurityManager.disableVaultLock(context)
        _isVaultSessionUnlocked.value = true
        showToast("تم إيقاف قفل الحافظة الرقمية")
        return true
    }

    fun openSettingsScreen() {
        if (_currentScreen.value != AppScreen.SETTINGS) {
            screenBeforeSettings = _currentScreen.value
        }
        _showSettingsModal.value = false
        _currentScreen.value = AppScreen.SETTINGS
    }

    fun closeSettingsScreen() {
        _showSettingsModal.value = false
        val target = if (screenBeforeSettings == AppScreen.SETTINGS) AppScreen.HOME else screenBeforeSettings
        _currentScreen.value = target
    }

    fun toggleTheme() {
        _isDarkTheme.update { !it }
    }

    fun setDarkThemeMode(dark: Boolean) {
        _isDarkTheme.value = dark
        showToast(if (dark) "تم تفعيل الوضع الليلي" else "تم تفعيل الوضع النهاري")
    }

    fun setInitialDarkTheme(systemDark: Boolean) {
        if (!hasInitializedTheme) {
            hasInitializedTheme = true
            _isDarkTheme.value = systemDark
        }
    }

    fun loadUserPreferences(context: Context, systemDark: Boolean) {
        if (hasInitializedTheme) return
        hasInitializedTheme = true
        val prefs = context.getSharedPreferences("mustamsakat_user_prefs", Context.MODE_PRIVATE)
        _isDarkTheme.value = prefs.getBoolean("is_dark_theme", false)
        prefs.getString("theme_palette_id", null)?.let { id ->
            AppThemePalette.entries.find { it.id == id }?.let { _themePalette.value = it }
        }
        prefs.getString("bar_palette_id", null)?.let { id ->
            BarAndValueAccentPalette.entries.find { it.id == id }?.let { _barAccentPalette.value = it }
        }
        prefs.getString("custom_avatar_path", null)?.let { path ->
            if (java.io.File(path).exists()) {
                _customAvatarPath.value = path
            }
        }
        if (prefs.getBoolean("has_completed_onboarding", false) || _currentUser.value != null) {
            _hasCompletedOnboarding.value = true
            if (_currentUser.value == null) {
                _isGuestMode.value = true
            }
        }
        _vaultSecurityState.value = VaultSecurityManager.loadState(context)
        _currentUser.value?.email?.let { email ->
            if (_vaultSecurityState.value.recoveryEmail != email) {
                _vaultSecurityState.value = VaultSecurityManager.updateRecoveryEmail(context, email)
            }
        }
    }

    fun savePreferences(context: Context) {
        val prefs = context.getSharedPreferences("mustamsakat_user_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean("is_dark_theme", _isDarkTheme.value)
            .putString("theme_palette_id", _themePalette.value.id)
            .putString("bar_palette_id", _barAccentPalette.value.id)
            .putString("custom_avatar_path", _customAvatarPath.value)
            .putBoolean("has_completed_onboarding", _hasCompletedOnboarding.value)
            .apply()
    }

    fun onAccountAvatarPicked(context: Context, uri: Uri) {
        viewModelScope.launch {
            val bitmap = ImageProcessor.loadBitmapFromUri(context, uri)
            if (bitmap == null) {
                showToast("تعذّر تحميل صورة الحساب")
                return@launch
            }
            val savedPath = ImageProcessor.saveBitmapToInternalVault(context, bitmap)
            _customAvatarPath.value = savedPath
            savePreferences(context)
            showToast("تم تحديث صورة الحساب بنجاح")
        }
    }

    fun clearCustomAccountAvatar(context: Context) {
        _customAvatarPath.value = null
        savePreferences(context)
        showToast("تمت استعادة صورة الحساب الافتراضية")
    }

    fun setThemePalette(palette: AppThemePalette) {
        _themePalette.value = palette
        showToast("تم تطبيق ثيم «${palette.arabicName}»")
    }

    fun setBarAccentPalette(palette: BarAndValueAccentPalette) {
        _barAccentPalette.value = palette
        showToast("تم تطبيق تنسيق «${palette.arabicName}»")
    }

    fun setSettingsModalVisible(visible: Boolean) {
        _showSettingsModal.value = visible
    }

    fun setAboutModalVisible(visible: Boolean) {
        _showAboutModal.value = visible
    }

    fun showToast(message: String, durationMs: Long = 2800L) {
        viewModelScope.launch {
            _toastMessage.value = message
            if (durationMs > 0) {
                delay(durationMs)
                if (_toastMessage.value == message) {
                    _toastMessage.value = null
                }
            }
        }
    }

    private fun syncActivePageSelectionState(entryId: Long?, side: Int) {
        val activeIdx = _activePageIndex.value
        _sheetPages.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) {
                    it.copy(lastSelectedEntryId = entryId, lastSelectedSide = side)
                } else {
                    it
                }
            }
        }
    }

    fun setPageSize(size: PageSizeSpec) {
        _pageSize.value = size
        val activeIdx = _activePageIndex.value
        _sheetPages.update { list ->
            list.map { if (it.pageIndex == activeIdx) it.copy(pageSize = size) else it }
        }
        // Clear custom positions ONLY on the active page so slots fit the new page size
        _sheetEntries.update { list ->
            list.map { if (it.pageIndex == activeIdx) it.copy(customSlotPositionsMm = emptyMap()) else it }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun selectPage(index: Int) {
        val currentIdx = _activePageIndex.value
        val pages = _sheetPages.value
        if (pages.none { it.pageIndex == index }) return

        // 1. Save outgoing page's selection state before leaving it
        val updatedPages = pages.map { cfg ->
            if (cfg.pageIndex == currentIdx) {
                cfg.copy(
                    lastSelectedEntryId = _selectedEntryId.value,
                    lastSelectedSide = _selectedSide.value
                )
            } else {
                cfg
            }
        }
        _sheetPages.value = updatedPages

        val target = updatedPages.find { it.pageIndex == index } ?: return
        _activePageIndex.value = index
        _pageSize.value = target.pageSize

        // 2. Restore target page's isolated selection state (only if the entry belongs to this page)
        val restoredEntry = _sheetEntries.value.find {
            it.id == target.lastSelectedEntryId && it.pageIndex == index
        }
        _selectedEntryId.value = restoredEntry?.id
        _selectedSide.value = if (restoredEntry != null) target.lastSelectedSide.coerceIn(0, 1) else 0
        saveCurrentWorkspaceSnapshot()
    }

    fun addNewPage() {
        val currentIdx = _activePageIndex.value
        // Save outgoing page's state first
        val savedPages = _sheetPages.value.map { cfg ->
            if (cfg.pageIndex == currentIdx) {
                cfg.copy(
                    lastSelectedEntryId = _selectedEntryId.value,
                    lastSelectedSide = _selectedSide.value
                )
            } else {
                cfg
            }
        }
        val newIndex = savedPages.size
        val defaultSize = savedPages.lastOrNull()?.pageSize ?: PageSizeSpec.A4
        val newConfig = SheetPageConfig(
            pageIndex = newIndex,
            pageUid = ++nextPageUid,
            pageSize = defaultSize,
            isLandscape = false,
            showGridAndRulers = true,
            snapToGuides = true,
            lastSelectedEntryId = null,
            lastSelectedSide = 0
        )
        _sheetPages.value = savedPages + newConfig
        _activePageIndex.value = newIndex
        _pageSize.value = defaultSize
        _selectedEntryId.value = null
        _selectedSide.value = 0
        saveCurrentWorkspaceSnapshot()
        showToast("تمت إضافة صفحة ${newIndex + 1} مستقلة — جميع الصور والتعديلات فيها محفوظة منفصلاً")
    }

    fun duplicatePage(index: Int = _activePageIndex.value) {
        val currentIdx = _activePageIndex.value
        val savedPages = _sheetPages.value.map { cfg ->
            if (cfg.pageIndex == currentIdx) {
                cfg.copy(
                    lastSelectedEntryId = _selectedEntryId.value,
                    lastSelectedSide = _selectedSide.value
                )
            } else {
                cfg
            }
        }
        val sourcePage = savedPages.find { it.pageIndex == index } ?: return
        val newIndex = savedPages.size

        // Deep-copy all entries belonging to sourcePage with brand-new entry IDs so edits never overlap
        val sourceEntries = _sheetEntries.value.filter { it.pageIndex == index }
        var duplicatedSelectedId: Long? = null
        val clonedEntries = sourceEntries.map { entry ->
            val newId = ++nextEntryUid
            if (entry.id == sourcePage.lastSelectedEntryId) {
                duplicatedSelectedId = newId
            }
            entry.copy(
                id = newId,
                pageIndex = newIndex,
                customSlotPositionsMm = entry.customSlotPositionsMm.toMap()
            )
        }

        val duplicatedPageConfig = sourcePage.copy(
            pageIndex = newIndex,
            pageUid = ++nextPageUid,
            customTitle = null,
            lastSelectedEntryId = duplicatedSelectedId,
            lastSelectedSide = sourcePage.lastSelectedSide
        )

        _sheetPages.value = savedPages + duplicatedPageConfig
        _sheetEntries.update { it + clonedEntries }
        _activePageIndex.value = newIndex
        _pageSize.value = duplicatedPageConfig.pageSize
        _selectedEntryId.value = duplicatedSelectedId
        _selectedSide.value = sourcePage.lastSelectedSide
        saveCurrentWorkspaceSnapshot()
        showToast("تم نسخ صفحة ${index + 1} إلى صفحة ${newIndex + 1} بحالة مستقلة تماماً")
    }

    fun clearActivePage() {
        val activeIdx = _activePageIndex.value
        val hasItems = _sheetEntries.value.any { it.pageIndex == activeIdx }
        if (!hasItems) {
            showToast("صفحة ${activeIdx + 1} فارغة بالفعل")
            return
        }
        _sheetEntries.update { list -> list.filterNot { it.pageIndex == activeIdx } }
        _selectedEntryId.value = null
        _selectedSide.value = 0
        syncActivePageSelectionState(null, 0)
        saveCurrentWorkspaceSnapshot()
        showToast("تم تفريغ محتويات صفحة ${activeIdx + 1} فقط دون المساس ببقية الصفحات")
    }

    fun deletePage(index: Int) {
        val currentPages = _sheetPages.value
        if (currentPages.size <= 1) {
            showToast("يجب بقاء صفحة واحدة على الأقل")
            return
        }
        val remainingPages = currentPages
            .filterNot { it.pageIndex == index }
            .mapIndexed { newIdx, cfg -> cfg.copy(pageIndex = newIdx) }

        val remainingEntries = _sheetEntries.value
            .filterNot { it.pageIndex == index }
            .map { entry ->
                if (entry.pageIndex > index) entry.copy(pageIndex = entry.pageIndex - 1) else entry
            }

        _sheetPages.value = remainingPages
        _sheetEntries.value = remainingEntries
        val nextActive = index.coerceAtMost(remainingPages.lastIndex)
        val nextPageCfg = remainingPages[nextActive]
        _activePageIndex.value = nextActive
        _pageSize.value = nextPageCfg.pageSize

        val restoredEntry = remainingEntries.find {
            it.id == nextPageCfg.lastSelectedEntryId && it.pageIndex == nextActive
        }
        _selectedEntryId.value = restoredEntry?.id
        _selectedSide.value = if (restoredEntry != null) nextPageCfg.lastSelectedSide.coerceIn(0, 1) else 0
        saveCurrentWorkspaceSnapshot()
        showToast("تم حذف الصفحة ${index + 1} مع الحفاظ على حالة بقية الصفحات")
    }

    fun toggleActivePageOrientation() {
        val activeIdx = _activePageIndex.value
        _sheetPages.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) it.copy(isLandscape = !it.isLandscape) else it
            }
        }
        _sheetEntries.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) it.copy(customSlotPositionsMm = emptyMap()) else it
            }
        }
        saveCurrentWorkspaceSnapshot()
        val updated = _sheetPages.value.find { it.pageIndex == activeIdx }
        if (updated != null) {
            showToast("اتجاه صفحة ${activeIdx + 1}: ${updated.orientationLabel}")
        }
    }

    fun toggleActivePageRulers() {
        val activeIdx = _activePageIndex.value
        _sheetPages.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) it.copy(showGridAndRulers = !it.showGridAndRulers) else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun toggleActivePageSnap() {
        val activeIdx = _activePageIndex.value
        _sheetPages.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) it.copy(snapToGuides = !it.snapToGuides) else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun selectSlot(entryId: Long?, side: Int = 0) {
        if (entryId == null) {
            _selectedEntryId.value = null
            _selectedSide.value = 0
            syncActivePageSelectionState(null, 0)
            saveCurrentWorkspaceSnapshot()
            return
        }
        val entry = _sheetEntries.value.find { it.id == entryId } ?: return
        if (entry.pageIndex != _activePageIndex.value) {
            selectPage(entry.pageIndex)
        }
        _selectedEntryId.value = entry.id
        _selectedSide.value = side.coerceIn(0, 1)
        syncActivePageSelectionState(entry.id, _selectedSide.value)
        saveCurrentWorkspaceSnapshot()
    }

    fun setSelectedSide(side: Int) {
        val clamped = side.coerceIn(0, 1)
        _selectedSide.value = clamped
        syncActivePageSelectionState(_selectedEntryId.value, clamped)
        saveCurrentWorkspaceSnapshot()
    }

    private fun saveCurrentWorkspaceSnapshot() {
        val activeIdx = _activePageIndex.value
        val syncedPages = _sheetPages.value.map { cfg ->
            if (cfg.pageIndex == activeIdx) {
                cfg.copy(
                    lastSelectedEntryId = _selectedEntryId.value,
                    lastSelectedSide = _selectedSide.value
                )
            } else {
                cfg
            }
        }
        _sheetPages.value = syncedPages
        workspaceSnapshots[_activeWorkspaceMode.value] = WorkspaceSnapshot(
            pageSize = _pageSize.value,
            sheetPages = syncedPages,
            activePageIndex = activeIdx,
            sheetEntries = _sheetEntries.value,
            selectedEntryId = _selectedEntryId.value,
            selectedSide = _selectedSide.value
        )
    }

    private fun switchWorkspaceMode(targetMode: SheetWorkspaceMode, resetTarget: Boolean = false) {
        saveCurrentWorkspaceSnapshot()
        _activeWorkspaceMode.value = targetMode
        val existing = if (resetTarget) null else workspaceSnapshots[targetMode]
        if (existing != null) {
            _pageSize.value = existing.pageSize
            _sheetPages.value = existing.sheetPages
            _activePageIndex.value = existing.activePageIndex
            _sheetEntries.value = existing.sheetEntries
            _selectedEntryId.value = existing.selectedEntryId
            _selectedSide.value = existing.selectedSide
        } else {
            _pageSize.value = PageSizeSpec.A4
            _sheetPages.value = listOf(SheetPageConfig(pageIndex = 0, pageSize = PageSizeSpec.A4))
            _activePageIndex.value = 0
            _sheetEntries.value = emptyList()
            _selectedEntryId.value = null
            _selectedSide.value = 0
        }
    }

    /**
     * Opens the dedicated Document Sheet workspace ("إنشاء ورقة مستمسكات جديدة")
     * completely isolated from the Personal Photo Repeater workspace.
     */
    fun openDocumentSheetWorkspace() {
        switchWorkspaceMode(SheetWorkspaceMode.DOCUMENT_SHEET, resetTarget = false)
        _currentScreen.value = AppScreen.SHEET_EDITOR
    }

    /**
     * Opens the dedicated Personal Photo Repeater workspace ("طباعة وتكرار صور المعاملات الشخصية")
     * completely isolated from the Document Sheet workspace so previous documents never appear here.
     */
    fun openPersonalPhotoRepeaterWorkspace(defaultCopies: Int = 6) {
        switchWorkspaceMode(SheetWorkspaceMode.PERSONAL_PHOTO_REPEATER, resetTarget = false)
        _currentScreen.value = AppScreen.SHEET_EDITOR
        if (_sheetEntries.value.isEmpty()) {
            addPersonalPhotoEntry(defaultCopies = defaultCopies, autoPromptImage = true)
        }
    }

    /**
     * Opens a dedicated sheet for a specific official/custom document size selected from CustomSizesScreen.
     */
    fun openCustomSpecWorkspace(spec: DocumentSpec) {
        val isPersonalPhoto = spec.category == DocumentCategory.PERSONAL_PHOTOS
        val mode = if (isPersonalPhoto) {
            SheetWorkspaceMode.PERSONAL_PHOTO_REPEATER
        } else {
            SheetWorkspaceMode.CUSTOM_SIZE_SHEET
        }
        switchWorkspaceMode(mode, resetTarget = true)
        addDocumentEntry(
            twoSided = spec.defaultTwoSided,
            spec = spec,
            repeatCount = if (isPersonalPhoto) 6 else 1,
            autoPromptImage = false
        )
        _currentScreen.value = AppScreen.SHEET_EDITOR
    }

    /**
     * Resets/clears the currently active workspace sheet so the user can start fresh on a clean page.
     */
    fun resetActiveWorkspaceSheet() {
        val mode = _activeWorkspaceMode.value
        _pageSize.value = PageSizeSpec.A4
        _sheetPages.value = listOf(SheetPageConfig(pageIndex = 0, pageSize = PageSizeSpec.A4))
        _activePageIndex.value = 0
        _sheetEntries.value = emptyList()
        _selectedEntryId.value = null
        _selectedSide.value = 0
        if (mode == SheetWorkspaceMode.PERSONAL_PHOTO_REPEATER) {
            addPersonalPhotoEntry(defaultCopies = 6, autoPromptImage = false)
            showToast("تم تجهيز ورقة صور معاملات شخصية جديدة")
        } else {
            showToast("تم تجهيز ورقة مستمسكات جديدة فارغة")
        }
        saveCurrentWorkspaceSnapshot()
    }

    /**
     * Adds a new document entry to the active sheet and opens the image source picker for Side 0 (الوجه).
     */
    fun addDocumentEntry(
        twoSided: Boolean,
        spec: DocumentSpec = allDocumentSpecs.value.firstOrNull() ?: IraqiDocumentCatalog.builtInSpecs.first(),
        repeatCount: Int = 1,
        autoPromptImage: Boolean = true
    ): SheetEntry {
        val activePage = _activePageIndex.value
        val newEntry = SheetEntry(
            id = ++nextEntryUid,
            spec = spec,
            pageIndex = activePage,
            twoSided = twoSided,
            repeatCount = repeatCount.coerceIn(1, 60),
            rotated = false,
            mode = ArrangementMode.SIDE_BY_SIDE,
            cornerRadiusMm = if (spec.category == DocumentCategory.PERSONAL_PHOTOS) 1f else 3f,
            shadow = ShadowStyle.GRAY
        )
        _sheetEntries.update { it + newEntry }
        _selectedEntryId.value = newEntry.id
        _selectedSide.value = 0
        saveCurrentWorkspaceSnapshot()

        if (autoPromptImage) {
            requestImageForSlot(newEntry.id, 0, promptNextSideWhenDone = twoSided)
        }
        return newEntry
    }

    fun addPersonalPhotoEntry(defaultCopies: Int = 6, autoPromptImage: Boolean = true): SheetEntry {
        val photoSpec = allDocumentSpecs.value.find { it.id == "photo_id_35x45" }
            ?: IraqiDocumentCatalog.builtInSpecs.first { it.category == DocumentCategory.PERSONAL_PHOTOS }
        return addDocumentEntry(
            twoSided = false,
            spec = photoSpec,
            repeatCount = defaultCopies,
            autoPromptImage = autoPromptImage
        )
    }

    fun addSavedDocumentToSheet(savedDoc: SavedDocumentEntity) {
        val matchingSpec = allDocumentSpecs.value.find { it.id == savedDoc.docSpecId }
            ?: DocumentSpec(
                id = savedDoc.docSpecId,
                title = savedDoc.docTitle,
                widthMm = savedDoc.widthMm,
                heightMm = savedDoc.heightMm,
                category = runCatching { DocumentCategory.valueOf(savedDoc.categoryName) }
                    .getOrDefault(DocumentCategory.IDS),
                defaultTwoSided = savedDoc.twoSided
            )

        val newEntry = SheetEntry(
            id = ++nextEntryUid,
            spec = matchingSpec,
            pageIndex = _activePageIndex.value,
            twoSided = savedDoc.twoSided,
            repeatCount = if (matchingSpec.category == DocumentCategory.PERSONAL_PHOTOS) 6 else 1,
            rotated = false,
            mode = ArrangementMode.SIDE_BY_SIDE,
            cornerRadiusMm = if (matchingSpec.category == DocumentCategory.PERSONAL_PHOTOS) 1f else 3f,
            shadow = ShadowStyle.GRAY,
            frontImagePath = savedDoc.frontImagePath,
            backImagePath = savedDoc.backImagePath,
            memberName = savedDoc.memberName
        )
        _sheetEntries.update { it + newEntry }
        _selectedEntryId.value = newEntry.id
        _selectedSide.value = 0
        saveCurrentWorkspaceSnapshot()
        _currentScreen.value = AppScreen.SHEET_EDITOR
        showToast("تمت إضافة ${savedDoc.docTitle} (${savedDoc.memberName}) إلى ورقة ${_activePageIndex.value + 1}")
    }

    /**
     * Applies a one-tap Iraqi transaction preset template in its own dedicated TEMPLATE_SHEET workspace
     * so previous manual sheets are not mixed with the template.
     */
    fun applyPresetTemplate(template: PresetTemplate, memberId: Long?) {
        switchWorkspaceMode(SheetWorkspaceMode.TEMPLATE_SHEET, resetTarget = true)
        val specs = allDocumentSpecs.value
        val vaultDocs = savedDocuments.value.filter { memberId == null || it.memberId == memberId }

        val generatedEntries = template.docSpecIds.mapIndexed { index, (specId, twoSided) ->
            val spec = specs.find { it.id == specId } ?: IraqiDocumentCatalog.builtInSpecs.first()
            val matchingSaved = vaultDocs.firstOrNull { it.docSpecId == specId }
            val copies = if (template.docSpecIds.size == 1 || index == template.docSpecIds.lastIndex) {
                template.defaultRepeatCount
            } else {
                1
            }
            SheetEntry(
                id = ++nextEntryUid,
                spec = spec,
                pageIndex = 0,
                twoSided = twoSided,
                repeatCount = copies,
                rotated = false,
                mode = ArrangementMode.SIDE_BY_SIDE,
                cornerRadiusMm = if (spec.category == DocumentCategory.PERSONAL_PHOTOS) 1f else 3f,
                shadow = ShadowStyle.GRAY,
                frontImagePath = matchingSaved?.frontImagePath,
                backImagePath = if (twoSided) matchingSaved?.backImagePath else null,
                memberName = matchingSaved?.memberName
            )
        }

        _pageSize.value = template.preferredPageSize
        _sheetPages.value = listOf(SheetPageConfig(pageIndex = 0, pageSize = template.preferredPageSize))
        _activePageIndex.value = 0
        _sheetEntries.value = generatedEntries
        _selectedEntryId.value = generatedEntries.firstOrNull()?.id
        _selectedSide.value = 0
        saveCurrentWorkspaceSnapshot()
        _currentScreen.value = AppScreen.SHEET_EDITOR

        val autoFilledCount = generatedEntries.count { it.frontImagePath != null }
        if (autoFilledCount > 0) {
            showToast("تم تجهيز القالب مع تعبئة $autoFilledCount مستمسكات تلقائياً من الحافظة!")
        } else {
            showToast("تم إنشاء قالب «${template.title}» — اضغط على الخانة لإضافة الصورة")
        }
    }

    // Photo Studio Methods
    fun clearPhotoStudioSession() {
        _studioSourceBitmap.value = null
        _studioTargetEntryId.value = null
        _studioTargetSideIndex.value = 0
        _studioState.value = PhotoStudioAdjustmentState()
    }

    fun clearCurrentStudioPhoto() {
        _studioSourceBitmap.value = null
        _studioState.value = PhotoStudioAdjustmentState(
            targetSpecId = _studioState.value.targetSpecId,
            targetRepeatCopies = _studioState.value.targetRepeatCopies,
            showBiometricGuides = _studioState.value.showBiometricGuides
        )
        showToast("تمت إزالة الصورة — يمكنك اختيار صورة جديدة الآن")
    }

    fun openPhotoStudioFromHome() {
        screenBeforeStudio = AppScreen.HOME
        clearPhotoStudioSession()
        _currentScreen.value = AppScreen.PHOTO_STUDIO
        requestImageForPhotoStudio()
    }

    fun openPhotoStudioForSelectedSlot() {
        val id = _selectedEntryId.value ?: return
        val entry = _sheetEntries.value.find { it.id == id } ?: return
        val side = if (entry.twoSided) _selectedSide.value else 0
        val imgPath = entry.imageForSide(side)

        clearPhotoStudioSession()
        screenBeforeStudio = AppScreen.SHEET_EDITOR
        _studioTargetEntryId.value = entry.id
        _studioTargetSideIndex.value = side

        if (entry.spec.category == DocumentCategory.PERSONAL_PHOTOS) {
            _studioState.update {
                it.copy(
                    targetSpecId = entry.spec.id,
                    targetRepeatCopies = entry.repeatCount
                )
            }
        }

        _currentScreen.value = AppScreen.PHOTO_STUDIO

        if (imgPath != null) {
            viewModelScope.launch {
                val bmp = ImageProcessor.loadBitmapFromPath(imgPath)
                if (bmp != null) {
                    _studioSourceBitmap.value = bmp
                }
            }
        } else {
            requestImageForPhotoStudio()
        }
    }

    fun closePhotoStudio() {
        val target = if (screenBeforeStudio == AppScreen.PHOTO_STUDIO) AppScreen.HOME else screenBeforeStudio
        clearPhotoStudioSession()
        _currentScreen.value = target
    }

    fun requestImageForPhotoStudio() {
        _pendingCaptureTarget.value = PendingCaptureTarget(
            entryId = null,
            sideIndex = 0,
            promptNextSideWhenDone = false,
            forVaultDraft = false,
            forPhotoStudio = true
        )
        _showSourcePickerDialog.value = true
    }

    fun updateStudioState(newState: PhotoStudioAdjustmentState) {
        _studioState.value = newState.copy(selectedAttire = null)
    }

    fun applyStudioBeautyPreset(preset: PortraitBeautyFilterPreset) {
        _studioState.update { current ->
            when (preset) {
                PortraitBeautyFilterPreset.ORIGINAL -> current.copy(
                    activeBeautyPreset = preset,
                    skinSmoothness = 0f,
                    studioLighting = 0f,
                    hdSharpness = 0f,
                    faceBrightness = 0f,
                    shadowLift = 0f,
                    contrast = 0f,
                    saturation = 0f,
                    warmth = 0f
                )
                PortraitBeautyFilterPreset.SKIN_SMOOTHING -> current.copy(
                    activeBeautyPreset = preset,
                    skinSmoothness = 0.72f,
                    studioLighting = if (current.studioLighting > 0.1f) current.studioLighting else 0.18f,
                    hdSharpness = 0.42f,
                    faceBrightness = 0.10f,
                    shadowLift = 0.18f
                )
                PortraitBeautyFilterPreset.STUDIO_LIGHTING -> current.copy(
                    activeBeautyPreset = preset,
                    studioLighting = 0.76f,
                    skinSmoothness = if (current.skinSmoothness > 0.1f) current.skinSmoothness else 0.25f,
                    faceBrightness = 0.20f,
                    shadowLift = 0.42f,
                    contrast = 0.12f,
                    hdSharpness = 0.38f
                )
                PortraitBeautyFilterPreset.OFFICIAL_ID_COMBO -> current.copy(
                    activeBeautyPreset = preset,
                    skinSmoothness = 0.68f,
                    studioLighting = 0.70f,
                    hdSharpness = 0.62f,
                    faceBrightness = 0.20f,
                    shadowLift = 0.36f,
                    contrast = 0.14f,
                    saturation = 0.06f,
                    warmth = 0.04f
                )
                PortraitBeautyFilterPreset.WARM_STUDIO -> current.copy(
                    activeBeautyPreset = preset,
                    skinSmoothness = 0.56f,
                    studioLighting = 0.64f,
                    hdSharpness = 0.45f,
                    faceBrightness = 0.18f,
                    shadowLift = 0.32f,
                    warmth = 0.16f,
                    saturation = 0.10f
                )
                PortraitBeautyFilterPreset.CRISP_HD -> current.copy(
                    activeBeautyPreset = preset,
                    skinSmoothness = 0.35f,
                    studioLighting = 0.50f,
                    hdSharpness = 0.82f,
                    faceBrightness = 0.14f,
                    shadowLift = 0.28f,
                    contrast = 0.18f
                )
            }
        }
        showToast("تم تطبيق فلتر «${preset.arabicTitle}» لتجميل صورة الهوية")
    }

    fun applyMagicStudioRetouch() {
        applyStudioBeautyPreset(PortraitBeautyFilterPreset.OFFICIAL_ID_COMBO)
    }

    fun resetStudioAdjustments() {
        _studioState.update {
            PhotoStudioAdjustmentState(
                activeBeautyPreset = PortraitBeautyFilterPreset.ORIGINAL,
                skinSmoothness = 0f,
                studioLighting = 0f,
                hdSharpness = 0f,
                faceBrightness = 0f,
                shadowLift = 0f,
                contrast = 0f,
                saturation = 0f,
                warmth = 0f,
                targetSpecId = it.targetSpecId,
                targetRepeatCopies = it.targetRepeatCopies,
                showBiometricGuides = it.showBiometricGuides
            )
        }
        showToast("تمت إعادة ضبط الفلاتر والتعديلات إلى الصورة الأصلية")
    }

    fun sendStudioPortraitToRepeaterSheet(
        context: Context,
        finalBitmap: Bitmap,
        spec: DocumentSpec,
        repeatCopies: Int
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val savedPath = ImageProcessor.saveBitmapToInternalVault(context, finalBitmap, quality = 96)
            _isBusy.value = false

            // Clear studio session so re-entering Photo Studio starts completely fresh!
            clearPhotoStudioSession()

            // Switch to a clean Personal Photo Repeater workspace sheet with this edited photo!
            switchWorkspaceMode(SheetWorkspaceMode.PERSONAL_PHOTO_REPEATER, resetTarget = true)
            val newEntry = SheetEntry(
                id = ++nextEntryUid,
                spec = spec,
                pageIndex = 0,
                twoSided = false,
                repeatCount = repeatCopies.coerceIn(1, 60),
                rotated = false,
                mode = ArrangementMode.SIDE_BY_SIDE,
                cornerRadiusMm = 1f,
                shadow = ShadowStyle.GRAY,
                frontImagePath = savedPath
            )
            _sheetEntries.value = listOf(newEntry)
            _selectedEntryId.value = newEntry.id
            _selectedSide.value = 0
            saveCurrentWorkspaceSnapshot()
            _currentScreen.value = AppScreen.SHEET_EDITOR
            showToast("تم تجهيز ${repeatCopies} نسخ من الصورة الرسمية في ورقة الطباعة")
        }
    }

    fun applyStudioPortraitToActiveSlot(context: Context, finalBitmap: Bitmap) {
        val targetId = _studioTargetEntryId.value ?: return
        val targetSide = _studioTargetSideIndex.value
        viewModelScope.launch {
            _isBusy.value = true
            val savedPath = ImageProcessor.saveBitmapToInternalVault(context, finalBitmap, quality = 96)
            _isBusy.value = false
            updateEntryImage(targetId, targetSide, savedPath)
            saveCurrentWorkspaceSnapshot()
            clearPhotoStudioSession()
            _currentScreen.value = AppScreen.SHEET_EDITOR
            showToast("تم تطبيق الصورة المعدلة على الخانة بنجاح")
        }
    }

    fun saveStudioPortraitToDevice(context: Context, finalBitmap: Bitmap) {
        val preserveAlpha = _studioState.value.isolationMode == PhotoIsolationMode.TRANSPARENT_CUTOUT
        viewModelScope.launch {
            _isBusy.value = true
            val result = ExportManager.saveSinglePortraitBitmap(
                context = context,
                bitmap = finalBitmap,
                preserveTransparency = preserveAlpha
            )
            _isBusy.value = false
            showToast(result.message)
        }
    }

    fun requestImageForSlot(entryId: Long, sideIndex: Int, promptNextSideWhenDone: Boolean = false) {
        _selectedEntryId.value = entryId
        _selectedSide.value = sideIndex
        _pendingCaptureTarget.value = PendingCaptureTarget(
            entryId = entryId,
            sideIndex = sideIndex,
            promptNextSideWhenDone = promptNextSideWhenDone,
            forVaultDraft = false,
            forPhotoStudio = false
        )
        _showSourcePickerDialog.value = true
    }

    fun requestImageForVaultDraft(sideIndex: Int) {
        _pendingCaptureTarget.value = PendingCaptureTarget(
            entryId = null,
            sideIndex = sideIndex,
            promptNextSideWhenDone = false,
            forVaultDraft = true,
            forPhotoStudio = false
        )
        _showSourcePickerDialog.value = true
    }

    fun dismissSourcePickerDialog() {
        _showSourcePickerDialog.value = false
    }

    fun onImagePickedFromUri(context: Context, uri: Uri) {
        val target = _pendingCaptureTarget.value ?: return
        _showSourcePickerDialog.value = false

        viewModelScope.launch {
            _isBusy.value = true
            val isPdf = DocumentFileImporter.isPdfUri(context, uri)
            if (isPdf) {
                showToast("جارٍ قراءة ملف PDF…", 0L)
                val pageCount = DocumentFileImporter.getPdfPageCount(context, uri)
                if (pageCount <= 0) {
                    _isBusy.value = false
                    showToast("تعذّر فتح ملف PDF أو أن الملف محمي بكلمة مرور")
                    return@launch
                }
                if (pageCount > 1) {
                    val fileName = DocumentFileImporter.getDisplayFileName(context, uri)
                    val thumbs = DocumentFileImporter.renderPdfThumbnails(context, uri)
                    _isBusy.value = false
                    _toastMessage.value = null
                    if (thumbs.isNotEmpty()) {
                        _pendingPdfImport.value = PendingPdfImport(
                            uri = uri,
                            fileName = fileName,
                            pageCount = pageCount,
                            thumbnails = thumbs,
                            isExternalIntent = target.openCropOnLoaded
                        )
                        return@launch
                    }
                }
                val renderedPage = DocumentFileImporter.renderPdfPageToBitmap(context, uri, pageIndex = 0)
                if (renderedPage == null) {
                    _isBusy.value = false
                    showToast("تعذّر استخراج صفحة PDF للتعديل")
                    return@launch
                }
                processLoadedBitmapForTarget(context, renderedPage, target, fromPdf = true)
            } else {
                showToast("جارٍ معالجة الملف…", 0L)
                val bitmap = ImageProcessor.loadBitmapFromUri(context, uri)
                if (bitmap == null) {
                    _isBusy.value = false
                    showToast("هذه الصيغة غير مدعومة كصورة أو مستند PDF")
                    return@launch
                }
                processLoadedBitmapForTarget(context, bitmap, target, fromPdf = false)
            }
        }
    }

    private suspend fun processLoadedBitmapForTarget(
        context: Context,
        bitmap: Bitmap,
        target: PendingCaptureTarget,
        fromPdf: Boolean
    ) {
        val savedPath = ImageProcessor.saveBitmapToInternalVault(context, bitmap)
        _isBusy.value = false
        _toastMessage.value = null

        if (target.forPhotoStudio) {
            _studioSourceBitmap.value = bitmap
            showToast(
                if (fromPdf) "تم استيراد صفحة PDF بنجاح إلى استوديو التصفية والعزل"
                else "تم فتح الصورة في استوديو تصفية وتجميل الصور الشخصية"
            )
        } else if (target.forVaultDraft) {
            if (target.sideIndex == 0) {
                _vaultDraftFrontPath.value = savedPath
            } else {
                _vaultDraftBackPath.value = savedPath
            }
            val autoRect = ImageProcessor.detectDocumentEdges(bitmap)
            _cropModalState.value = CropModalState(
                entryId = null,
                sideIndex = target.sideIndex,
                sourceImagePath = savedPath,
                sourceBitmap = bitmap,
                cropRect = autoRect,
                autoDetectedInitial = true
            )
        } else if (target.entryId != null) {
            updateEntryImage(target.entryId, target.sideIndex, savedPath)
            saveCurrentWorkspaceSnapshot()
            val entry = _sheetEntries.value.find { it.id == target.entryId }
            val isPersonalPhoto = entry?.spec?.category == DocumentCategory.PERSONAL_PHOTOS
            if (isPersonalPhoto) {
                _cropModalState.value = CropModalState(
                    entryId = target.entryId,
                    sideIndex = target.sideIndex,
                    sourceImagePath = savedPath,
                    sourceBitmap = bitmap,
                    cropRect = NormalizedCropRect(0.03f, 0.03f, 0.94f, 0.94f),
                    filter = DocumentFilter.PORTRAIT_BEAUTY_COMBO,
                    skinSmoothStrength = 0.65f,
                    studioLightStrength = 0.65f,
                    isPersonalPhoto = true,
                    autoDetectedInitial = false
                )
                showToast("اختر فلاتر تجميل الهوية أو عدّل الميلان قبل اعتماد الصورة")
            } else if (target.openCropOnLoaded || fromPdf) {
                val initialRect = if (fromPdf) {
                    NormalizedCropRect(0.02f, 0.02f, 0.96f, 0.96f)
                } else {
                    ImageProcessor.detectDocumentEdges(bitmap)
                }
                _cropModalState.value = CropModalState(
                    entryId = target.entryId,
                    sideIndex = target.sideIndex,
                    sourceImagePath = savedPath,
                    sourceBitmap = bitmap,
                    cropRect = initialRect,
                    filter = DocumentFilter.ORIGINAL,
                    isPersonalPhoto = false,
                    autoDetectedInitial = !fromPdf
                )
                showToast("يمكنك قص المستند وتعديل الميلان والفلاتر ثم اعتماده")
            } else if (target.promptNextSideWhenDone && entry != null && entry.twoSided && target.sideIndex == 0 && entry.backImagePath == null) {
                delay(280)
                requestImageForSlot(entry.id, 1, promptNextSideWhenDone = false)
            }
        }
    }

    fun onPdfPageSelected(context: Context, pageIndex: Int) {
        val pendingPdf = _pendingPdfImport.value ?: return
        val target = _pendingCaptureTarget.value ?: return
        _pendingPdfImport.value = null
        viewModelScope.launch {
            _isBusy.value = true
            showToast("جارٍ استخراج صفحة ${pageIndex + 1} بدقة عالية…", 0L)
            val rendered = DocumentFileImporter.renderPdfPageToBitmap(context, pendingPdf.uri, pageIndex)
            if (rendered == null) {
                _isBusy.value = false
                showToast("تعذّر قراءة الصفحة المختارة من ملف PDF")
                return@launch
            }
            processLoadedBitmapForTarget(context, rendered, target, fromPdf = true)
        }
    }

    fun dismissPdfPagePicker() {
        _pendingPdfImport.value = null
    }

    fun onExternalFileReceived(context: Context, uri: Uri) {
        viewModelScope.launch {
            val isPdf = DocumentFileImporter.isPdfUri(context, uri)
            val fileName = DocumentFileImporter.getDisplayFileName(context, uri)
            // Ensure onboarding does not block opening an external shared/viewed file
            if (!_hasCompletedOnboarding.value && _currentUser.value == null) {
                _isGuestMode.value = true
                markOnboardingCompleted(context)
            }
            _pendingExternalImport.value = PendingExternalImport(
                uri = uri,
                fileName = fileName,
                isPdf = isPdf
            )
        }
    }

    fun dismissExternalImportDialog() {
        _pendingExternalImport.value = null
    }

    fun routeExternalImportToDocumentSheet(context: Context) {
        val incoming = _pendingExternalImport.value ?: return
        _pendingExternalImport.value = null
        switchWorkspaceMode(SheetWorkspaceMode.DOCUMENT_SHEET, resetTarget = false)
        val defaultSpec = if (incoming.isPdf) {
            allDocumentSpecs.value.find { it.widthMm >= 140f }
                ?: allDocumentSpecs.value.firstOrNull()
                ?: IraqiDocumentCatalog.builtInSpecs.first()
        } else {
            allDocumentSpecs.value.firstOrNull() ?: IraqiDocumentCatalog.builtInSpecs.first()
        }
        val entry = addDocumentEntry(
            twoSided = false,
            spec = defaultSpec,
            repeatCount = 1,
            autoPromptImage = false
        )
        _currentScreen.value = AppScreen.SHEET_EDITOR
        _pendingCaptureTarget.value = PendingCaptureTarget(
            entryId = entry.id,
            sideIndex = 0,
            promptNextSideWhenDone = false,
            forVaultDraft = false,
            forPhotoStudio = false,
            openCropOnLoaded = true
        )
        onImagePickedFromUri(context, incoming.uri)
    }

    fun routeExternalImportToPhotoStudio(context: Context) {
        val incoming = _pendingExternalImport.value ?: return
        _pendingExternalImport.value = null
        clearPhotoStudioSession()
        screenBeforeStudio = AppScreen.HOME
        _currentScreen.value = AppScreen.PHOTO_STUDIO
        _pendingCaptureTarget.value = PendingCaptureTarget(
            entryId = null,
            sideIndex = 0,
            promptNextSideWhenDone = false,
            forVaultDraft = false,
            forPhotoStudio = true,
            openCropOnLoaded = false
        )
        onImagePickedFromUri(context, incoming.uri)
    }

    fun fillPendingSlotFromVaultImage(imagePath: String) {
        val target = _pendingCaptureTarget.value ?: return
        _showSourcePickerDialog.value = false
        if (target.forPhotoStudio) {
            viewModelScope.launch {
                val bmp = ImageProcessor.loadBitmapFromPath(imagePath)
                if (bmp != null) {
                    _studioSourceBitmap.value = bmp
                    showToast("تم فتح الصورة من الحافظة في الاستوديو")
                }
            }
            return
        }
        if (target.entryId != null) {
            updateEntryImage(target.entryId, target.sideIndex, imagePath)
            saveCurrentWorkspaceSnapshot()
            val entry = _sheetEntries.value.find { it.id == target.entryId }
            if (target.promptNextSideWhenDone && entry != null && entry.twoSided && target.sideIndex == 0 && entry.backImagePath == null) {
                viewModelScope.launch {
                    delay(250)
                    requestImageForSlot(entry.id, 1, promptNextSideWhenDone = false)
                }
            }
        }
    }

    private fun updateEntryImage(entryId: Long, sideIndex: Int, path: String) {
        _sheetEntries.update { list ->
            list.map { entry ->
                if (entry.id == entryId) {
                    if (sideIndex == 0) {
                        entry.copy(
                            frontImagePath = path,
                            frontTiltDegrees = 0f,
                            frontFlipHorizontal = false,
                            frontRotationDegrees = 0
                        )
                    } else {
                        entry.copy(
                            backImagePath = path,
                            backTiltDegrees = 0f,
                            backFlipHorizontal = false,
                            backRotationDegrees = 0
                        )
                    }
                } else {
                    entry
                }
            }
        }
    }

    // Selected Entry Manipulation
    fun updateSlotPositionMm(
        entryId: Long,
        sideIndex: Int,
        copyIndex: Int,
        newXMm: Float,
        newYMm: Float
    ) {
        val key = SheetEntry.slotKey(sideIndex, copyIndex)

        _sheetEntries.update { list ->
            list.map { entry ->
                if (entry.id == entryId) {
                    val pageConfig = _sheetPages.value.find { it.pageIndex == entry.pageIndex }
                    val pageW = pageConfig?.effectiveWidthMm ?: _pageSize.value.widthMm
                    val pageH = pageConfig?.effectiveHeightMm ?: _pageSize.value.heightMm
                    val (w, h) = entry.effectiveDimensionsMm()
                    val clampedX = newXMm.coerceIn(0f, (pageW - w).coerceAtLeast(0f))
                    val clampedY = newYMm.coerceIn(0f, (pageH - h).coerceAtLeast(0f))
                    val updatedMap = entry.customSlotPositionsMm.toMutableMap().apply {
                        put(key, clampedX to clampedY)
                    }
                    entry.copy(customSlotPositionsMm = updatedMap)
                } else {
                    entry
                }
            }
        }
    }

    fun resetSelectedEntryPositions() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) it.copy(customSlotPositionsMm = emptyMap()) else it
            }
        }
        saveCurrentWorkspaceSnapshot()
        showToast("تمت إعادة المستند إلى موضعه التلقائي بالمليمتر")
    }

    fun resetAllCustomPositions() {
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.pageIndex == activeIdx) it.copy(customSlotPositionsMm = emptyMap()) else it
            }
        }
        saveCurrentWorkspaceSnapshot()
        showToast("تمت إعادة ترتيب مستمسكات صفحة ${activeIdx + 1} تلقائياً")
    }

    fun updateSelectedEntrySpec(newSpec: DocumentSpec) {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    val isPhoto = newSpec.category == DocumentCategory.PERSONAL_PHOTOS
                    it.copy(
                        spec = newSpec,
                        twoSided = if (isPhoto) false else it.twoSided,
                        cornerRadiusMm = if (isPhoto && it.cornerRadiusMm == 3f) 1f else it.cornerRadiusMm,
                        customSlotPositionsMm = emptyMap()
                    )
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun updateSelectedEntryRepeatCount(newCount: Int) {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        val clamped = newCount.coerceIn(1, 60)
        _sheetEntries.update { list ->
            list.map { if (it.id == id && it.pageIndex == activeIdx) it.copy(repeatCount = clamped) else it }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun toggleSelectedEntryTwoSided() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    val nextTwo = !it.twoSided
                    if (!nextTwo && _selectedSide.value == 1) _selectedSide.value = 0
                    it.copy(twoSided = nextTwo, customSlotPositionsMm = emptyMap())
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun rotateSelectedEntrySize() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    it.copy(rotated = !it.rotated, customSlotPositionsMm = emptyMap())
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun updateSelectedEntryTilt(tiltDegrees: Float) {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        val clamped = tiltDegrees.coerceIn(-45f, 45f)
        _sheetEntries.update { list ->
            list.map { entry ->
                if (entry.id == id && entry.pageIndex == activeIdx) {
                    val side = if (entry.twoSided) _selectedSide.value else 0
                    if (side == 0) entry.copy(frontTiltDegrees = clamped)
                    else entry.copy(backTiltDegrees = clamped)
                } else entry
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun toggleSelectedEntryFlipHorizontal() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map { entry ->
                if (entry.id == id && entry.pageIndex == activeIdx) {
                    val side = if (entry.twoSided) _selectedSide.value else 0
                    if (side == 0) entry.copy(frontFlipHorizontal = !entry.frontFlipHorizontal)
                    else entry.copy(backFlipHorizontal = !entry.backFlipHorizontal)
                } else entry
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun rotateSelectedEntryImage90() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map { entry ->
                if (entry.id == id && entry.pageIndex == activeIdx) {
                    val side = if (entry.twoSided) _selectedSide.value else 0
                    if (side == 0) entry.copy(frontRotationDegrees = (entry.frontRotationDegrees + 90) % 360)
                    else entry.copy(backRotationDegrees = (entry.backRotationDegrees + 90) % 360)
                } else entry
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun swapSelectedEntryFrontAndBack() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    it.copy(
                        frontImagePath = it.backImagePath,
                        backImagePath = it.frontImagePath,
                        frontTiltDegrees = it.backTiltDegrees,
                        backTiltDegrees = it.frontTiltDegrees,
                        frontFlipHorizontal = it.backFlipHorizontal,
                        backFlipHorizontal = it.frontFlipHorizontal,
                        frontRotationDegrees = it.backRotationDegrees,
                        backRotationDegrees = it.frontRotationDegrees
                    )
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun toggleSelectedEntryArrangementMode() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    val nextMode = if (it.mode == ArrangementMode.SIDE_BY_SIDE) {
                        ArrangementMode.STACKED
                    } else {
                        ArrangementMode.SIDE_BY_SIDE
                    }
                    it.copy(mode = nextMode, customSlotPositionsMm = emptyMap())
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun updateSelectedEntryCornerRadius(radiusMm: Float) {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map {
                if (it.id == id && it.pageIndex == activeIdx) {
                    it.copy(cornerRadiusMm = radiusMm.coerceIn(0f, 10f))
                } else it
            }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun updateSelectedEntryShadow(shadow: ShadowStyle) {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list ->
            list.map { if (it.id == id && it.pageIndex == activeIdx) it.copy(shadow = shadow) else it }
        }
        saveCurrentWorkspaceSnapshot()
    }

    fun deleteSelectedEntry() {
        val id = _selectedEntryId.value ?: return
        val activeIdx = _activePageIndex.value
        _sheetEntries.update { list -> list.filterNot { it.id == id && it.pageIndex == activeIdx } }
        _selectedEntryId.value = null
        syncActivePageSelectionState(null, 0)
        saveCurrentWorkspaceSnapshot()
        showToast("تم حذف المستند من صفحة ${activeIdx + 1}")
    }

    fun clearAllSheetEntries() {
        _sheetEntries.value = emptyList()
        _selectedEntryId.value = null
        showToast("تم تفريغ الورقة")
    }

    // Crop & Edge Detection Modal
    fun openCropModalForSelected(autoDetectEdges: Boolean) {
        val id = _selectedEntryId.value ?: return
        val entry = _sheetEntries.value.find { it.id == id } ?: return
        val side = if (entry.twoSided) _selectedSide.value else 0
        val imgPath = entry.imageForSide(side)
        if (imgPath == null) {
            showToast("أضف صورة أولاً")
            return
        }

        viewModelScope.launch {
            val bmp = ImageProcessor.loadBitmapFromPath(imgPath)
            if (bmp == null) {
                showToast("تعذّر قراءة الصورة")
                return@launch
            }
            val rect = if (autoDetectEdges) {
                val detected = ImageProcessor.detectDocumentEdges(bmp)
                if (detected.w > 0.96f && detected.h > 0.96f) {
                    showToast("لم تُكتشف حواف واضحة، عدّلها يدوياً")
                } else {
                    showToast("تم التعرّف التلقائي على حواف المستمسك")
                }
                detected
            } else {
                NormalizedCropRect(0.06f, 0.06f, 0.88f, 0.88f)
            }

            val isPersonalPhoto = entry.spec.category == DocumentCategory.PERSONAL_PHOTOS
            _cropModalState.value = CropModalState(
                entryId = entry.id,
                sideIndex = side,
                sourceImagePath = imgPath,
                sourceBitmap = bmp,
                cropRect = if (isPersonalPhoto && !autoDetectEdges) {
                    NormalizedCropRect(0.03f, 0.03f, 0.94f, 0.94f)
                } else {
                    rect
                },
                rotationDegrees = entry.rotationForSide(side),
                tiltDegrees = entry.tiltForSide(side),
                flipHorizontal = entry.flipForSide(side),
                filter = if (isPersonalPhoto) DocumentFilter.PORTRAIT_BEAUTY_COMBO else DocumentFilter.ORIGINAL,
                skinSmoothStrength = 0.65f,
                studioLightStrength = 0.65f,
                isPersonalPhoto = isPersonalPhoto,
                autoDetectedInitial = autoDetectEdges
            )
        }
    }

    fun updateCropRect(newRect: NormalizedCropRect) {
        _cropModalState.update { it?.copy(cropRect = newRect) }
    }

    fun triggerAutoEdgeDetectionInModal() {
        val current = _cropModalState.value ?: return
        viewModelScope.launch {
            val detected = ImageProcessor.detectDocumentEdges(current.sourceBitmap)
            if (detected.w > 0.96f && detected.h > 0.96f) {
                showToast("لم تُكتشف حواف واضحة، عدّلها يدوياً")
            } else {
                showToast("تم التعرّف التلقائي على حواف المستمسك")
            }
            _cropModalState.update { it?.copy(cropRect = detected) }
        }
    }

    fun rotateImageInCropModal() {
        _cropModalState.update { state ->
            state?.copy(rotationDegrees = (state.rotationDegrees + 90) % 360)
        }
    }

    fun updateTiltInCropModal(tiltDegrees: Float) {
        _cropModalState.update { state ->
            state?.copy(tiltDegrees = tiltDegrees.coerceIn(-45f, 45f))
        }
    }

    fun toggleFlipHorizontalInCropModal() {
        _cropModalState.update { state ->
            state?.copy(flipHorizontal = !state.flipHorizontal)
        }
    }

    fun updateFilterInCropModal(filter: DocumentFilter) {
        _cropModalState.update { state ->
            state?.copy(filter = filter)
        }
    }

    fun updateCropSkinSmoothStrength(strength: Float) {
        _cropModalState.update { state ->
            state?.copy(skinSmoothStrength = strength.coerceIn(0f, 1f))
        }
    }

    fun updateCropStudioLightStrength(strength: Float) {
        _cropModalState.update { state ->
            state?.copy(studioLightStrength = strength.coerceIn(0f, 1f))
        }
    }

    fun openPhotoStudioFromCropModal() {
        val state = _cropModalState.value ?: return
        _cropModalState.value = null
        if (state.entryId != null) {
            _selectedEntryId.value = state.entryId
            _selectedSide.value = state.sideIndex
            openPhotoStudioForSelectedSlot()
        } else {
            clearPhotoStudioSession()
            _studioSourceBitmap.value = state.sourceBitmap
            screenBeforeStudio = _currentScreen.value
            _currentScreen.value = AppScreen.PHOTO_STUDIO
        }
    }

    fun dismissCropModal() {
        _cropModalState.value = null
    }

    fun applyCropAndFilter(context: Context) {
        val state = _cropModalState.value ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val resultBitmap = ImageProcessor.cropAndFilterBitmap(
                source = state.sourceBitmap,
                cropRect = state.cropRect,
                rotationDegrees = state.rotationDegrees,
                tiltDegrees = state.tiltDegrees,
                flipHorizontal = state.flipHorizontal,
                filter = state.filter,
                skinSmoothStrength = state.skinSmoothStrength,
                studioLightStrength = state.studioLightStrength
            )
            val newPath = ImageProcessor.saveBitmapToInternalVault(context, resultBitmap)
            _isBusy.value = false
            _cropModalState.value = null

            if (state.entryId != null) {
                updateEntryImage(state.entryId, state.sideIndex, newPath)
                saveCurrentWorkspaceSnapshot()
                if (state.filter.isPortraitBeautyFilter) {
                    showToast("تم اعتماد الصورة الشخصية مع تطبيق «${state.filter.arabicLabel}» للمعاملة الرسمية")
                } else {
                    showToast("تم تطبيق القص والتحسين بنجاح")
                }
            } else {
                if (state.sideIndex == 0) {
                    _vaultDraftFrontPath.value = newPath
                } else {
                    _vaultDraftBackPath.value = newPath
                }
                showToast("تم قص وتحسين صورة الحافظة")
            }
        }
    }

    // Export & Print / Share
    fun exportCurrentSheet(context: Context, format: ExportFormat, shareImmediately: Boolean = false) {
        if (_isBusy.value) return
        viewModelScope.launch {
            _isBusy.value = true
            showToast("جارٍ تجهيز وحفظ جميع الأوراق…", 0L)
            val result = ExportManager.exportSheet(
                context = context,
                pageSize = _pageSize.value,
                entries = _sheetEntries.value,
                format = format,
                shareImmediately = shareImmediately,
                sheetPages = _sheetPages.value
            )
            _isBusy.value = false
            showToast(result.message, 3400L)
        }
    }

    // Vault & Family Management
    fun setSelectedVaultMember(memberId: Long?) {
        _selectedVaultMemberId.value = memberId
    }

    fun setSelectedVaultCategory(category: DocumentCategory?) {
        _selectedVaultCategory.value = category
    }

    fun clearVaultDraftImages() {
        _vaultDraftFrontPath.value = null
        _vaultDraftBackPath.value = null
    }

    fun addFamilyMember(name: String, relation: String, badgeColorHex: Long) {
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.addFamilyMember(name.trim(), relation.trim().ifEmpty { "فرد العائلة" }, badgeColorHex)
            _selectedVaultMemberId.value = newId
            showToast("تمت إضافة «$name» إلى أفراد العائلة")
        }
    }

    fun deleteFamilyMember(member: FamilyMemberEntity) {
        viewModelScope.launch {
            repository.deleteFamilyMember(member)
            if (_selectedVaultMemberId.value == member.id) {
                _selectedVaultMemberId.value = null
            }
            showToast("تم حذف سجل ${member.name}")
        }
    }

    fun saveNewDocumentToVault(
        member: FamilyMemberEntity,
        spec: DocumentSpec,
        twoSided: Boolean,
        notes: String
    ) {
        val front = _vaultDraftFrontPath.value
        if (front == null) {
            showToast("يرجى تصوير أو اختيار صورة الوجه أولاً")
            return
        }
        viewModelScope.launch {
            val entity = SavedDocumentEntity(
                memberId = member.id,
                memberName = member.name,
                docSpecId = spec.id,
                docTitle = spec.title,
                categoryName = spec.category.name,
                widthMm = spec.widthMm,
                heightMm = spec.heightMm,
                twoSided = twoSided,
                frontImagePath = front,
                backImagePath = if (twoSided) _vaultDraftBackPath.value else null,
                notes = notes.trim()
            )
            repository.saveDocumentToVault(entity)
            clearVaultDraftImages()
            _currentUser.value?.let { user ->
                syncLocalVaultToCloudInternal(user.uid, showFeedback = false)
            }
            showToast("تم حفظ «${spec.title}» في الحافظة الرقمية")
        }
    }

    fun saveSheetEntryDirectlyToVault(entry: SheetEntry, member: FamilyMemberEntity) {
        if (entry.frontImagePath == null && entry.backImagePath == null) {
            showToast("أضف صورة للمستند أولاً قبل حفظه في الحافظة")
            return
        }
        viewModelScope.launch {
            val entity = SavedDocumentEntity(
                memberId = member.id,
                memberName = member.name,
                docSpecId = entry.spec.id,
                docTitle = entry.spec.title,
                categoryName = entry.spec.category.name,
                widthMm = entry.spec.widthMm,
                heightMm = entry.spec.heightMm,
                twoSided = entry.twoSided,
                frontImagePath = entry.frontImagePath,
                backImagePath = entry.backImagePath
            )
            repository.saveDocumentToVault(entity)
            _currentUser.value?.let { user ->
                syncLocalVaultToCloudInternal(user.uid, showFeedback = false)
            }
            showToast("تم حفظ «${entry.spec.title}» في حافظة ${member.name}")
        }
    }

    fun deleteSavedVaultDocument(doc: SavedDocumentEntity) {
        viewModelScope.launch {
            repository.deleteSavedDocument(doc)
            _currentUser.value?.let { user ->
                cloudRepository?.deleteCloudVaultRecord(user.uid, "local_doc_${doc.id}")
            }
            showToast("تم حذف المستمسك من الحافظة")
        }
    }

    // Custom Document Size Management
    fun addCustomDocumentSpec(
        title: String,
        widthMm: Float,
        heightMm: Float,
        category: DocumentCategory,
        twoSided: Boolean
    ) {
        if (title.isBlank()) {
            showToast("أدخل اسم المستمسك أولاً")
            return
        }
        viewModelScope.launch {
            repository.addCustomSpec(
                title = title.trim(),
                widthMm = widthMm.coerceIn(20f, 400f),
                heightMm = heightMm.coerceIn(20f, 500f),
                category = category,
                twoSided = twoSided
            )
            showToast("تمت إضافة مقاس «$title» (${widthMm.toInt()}×${heightMm.toInt()} مم)")
        }
    }

    fun deleteCustomDocumentSpec(spec: DocumentSpec) {
        if (!spec.isCustom) return
        viewModelScope.launch {
            repository.deleteCustomSpecById(spec.id)
            showToast("تم حذف المقاس المخصص")
        }
    }

    class Factory(
        private val repository: MustamsakatRepository,
        private val cloudRepository: CloudVaultRepository? = null,
        private val initialHasCompletedOnboarding: Boolean = false
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MustamsakatViewModel(
                repository = repository,
                cloudRepository = cloudRepository,
                initialHasCompletedOnboarding = initialHasCompletedOnboarding
            ) as T
        }
    }
}
