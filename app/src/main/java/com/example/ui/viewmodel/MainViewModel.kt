package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.device.DeviceInspectionResult
import com.example.core.device.SamsungDeviceInspector
import com.example.core.i18n.AppLanguage
import com.example.core.samsung.SamsungThemeProjectGenerator
import com.example.data.model.Announcement
import com.example.data.model.BrandConfig
import com.example.data.model.DeviceEntry
import com.example.data.model.DownloadRecord
import com.example.data.model.SeedCatalog
import com.example.data.model.ThemePackage
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.repository.BaselRepository
import com.example.data.repository.DownloadEngine
import com.example.data.repository.UserPreferencesRepository
import com.example.data.repository.UserSettings
import com.example.ui.theme.ThemeAppearance
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: BaselRepository,
    private val downloadEngine: DownloadEngine,
    private val preferencesRepository: UserPreferencesRepository,
    private val appContext: Context,
    val currentUserId: String
) : ViewModel() {

    val isBootstrappedOwner: Boolean = repository.isCurrentUserOwnerOrAdmin()

    val deviceInspection: DeviceInspectionResult = SamsungDeviceInspector.inspect(appContext)

    val userSettings: StateFlow<UserSettings> = preferencesRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserSettings()
        )

    val ownProfile: StateFlow<UserProfile?> = repository.observeOwnProfile(currentUserId)
        .catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing profile", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val themesState: StateFlow<UiState<List<ThemePackage>>> =
        repository.observeThemes(isBootstrappedOwner)
            .toUiStateFlow("themes") { list ->
                if (list.isEmpty() && !isBootstrappedOwner) SeedCatalog.baselineThemes else list
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val devicesState: StateFlow<UiState<List<DeviceEntry>>> =
        repository.observeDevices(isBootstrappedOwner)
            .toUiStateFlow("devices") { list ->
                if (list.isEmpty() && !isBootstrappedOwner) SeedCatalog.baselineDevices else list
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements(isBootstrappedOwner)
            .toUiStateFlow("announcements") { list ->
                if (list.isEmpty() && !isBootstrappedOwner) SeedCatalog.baselineAnnouncements else list
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val brandConfig: StateFlow<BrandConfig> = repository.observeBrandConfig()
        .catch { error ->
            val firestoreError = unwrapFirestoreException(error)
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing brand config", firestoreError ?: error)
            emit(SeedCatalog.defaultBrandConfig)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SeedCatalog.defaultBrandConfig
        )

    val downloadsState: StateFlow<UiState<List<DownloadRecord>>> =
        repository.observeUserDownloads(currentUserId)
            .toUiStateFlow("downloads") { it }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        if (isBootstrappedOwner) {
            repository.observeAllUsersForAdmin()
                .toUiStateFlow("admin_users") { it }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        } else {
            flowOf<UiState<List<UserProfile>>>(UiState.Success(emptyList()))
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Success(emptyList())
                )
        }

    private val _downloadProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadProgress: StateFlow<Map<String, Float>> = _downloadProgress.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(
                deviceModel = "${deviceInspection.manufacturer} ${deviceInspection.model}",
                androidVersion = deviceInspection.androidVersionLabel
            )
            if (isBootstrappedOwner) {
                repository.seedBaselineCatalogIfEmpty()
            }
        }
    }

    fun clearStatusBanner() {
        _statusBanner.value = null
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferencesRepository.setLanguage(language) }
    }

    fun setAppearance(appearance: ThemeAppearance) {
        viewModelScope.launch { preferencesRepository.setAppearance(appearance) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setNotificationsEnabled(enabled) }
    }

    fun setWifiOnlyDownloads(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setWifiOnlyDownloads(enabled) }
    }

    fun downloadOrBuildTheme(theme: ThemePackage) {
        viewModelScope.launch {
            _downloadProgress.value = _downloadProgress.value + (theme.id to 0.05f)
            val result = downloadEngine.downloadOrExportTheme(
                uid = currentUserId,
                theme = theme,
                wifiOnly = userSettings.value.wifiOnlyDownloads,
                onProgress = { progress ->
                    _downloadProgress.value = _downloadProgress.value + (theme.id to progress)
                }
            )
            _downloadProgress.value = _downloadProgress.value - theme.id
            result.onSuccess { record ->
                _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                    "تم تجهيز الحزمة والتحقق من SHA-256: ${record.fileName}"
                } else {
                    "Package ready & SHA-256 verified: ${record.fileName}"
                }
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Download failed"
            }
        }
    }

    fun verifyDownloadIntegrity(record: DownloadRecord) {
        viewModelScope.launch {
            downloadEngine.verifyLocalIntegrity(currentUserId, record)
                .onSuccess { valid ->
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        if (valid) "تم التحقق: بصمة SHA-256 مطابقة وسليمة" else "فشل التحقق من سلامة الملف"
                    } else {
                        if (valid) "SHA-256 integrity verified successfully" else "File integrity check failed"
                    }
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Verification failed"
                }
        }
    }

    fun shareDownloadedBundle(record: DownloadRecord) {
        val file = downloadEngine.getLocalFile(record.fileName)
        if (!SamsungThemeProjectGenerator.sharePackageFile(appContext, file)) {
            _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                "الملف غير موجود محلياً، يرجى إعادة التنزيل."
            } else {
                "Local bundle missing; please re-download."
            }
        }
    }

    fun deleteDownloadRecord(record: DownloadRecord) {
        viewModelScope.launch {
            downloadEngine.getLocalFile(record.fileName).delete()
            repository.deleteDownloadRecord(currentUserId, record.id)
        }
    }

    fun generateAndSharePartnerPortfolioPdf() {
        viewModelScope.launch {
            val themes = (themesState.value as? UiState.Success)?.data
                ?.ifEmpty { SeedCatalog.baselineThemes }
                ?: SeedCatalog.baselineThemes
            runCatching {
                SamsungThemeProjectGenerator.generatePartnerPortfolioPdf(
                    context = appContext,
                    themes = themes,
                    brandConfig = brandConfig.value
                )
            }.onSuccess { bundle ->
                _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                    "تم إنشاء ملف أعمال الشريك PDF (${bundle.fileName})"
                } else {
                    "Generated Partner Portfolio PDF (${bundle.fileName})"
                }
                SamsungThemeProjectGenerator.sharePackageFile(appContext, bundle.file)
            }.onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "PDF generation failed"
            }
        }
    }

    // --- Owner Admin Actions ---
    fun seedBaselineCatalog() {
        viewModelScope.launch {
            repository.seedBaselineCatalogIfEmpty()
                .onSuccess {
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        "تمت مزامنة الكتالوج الأساسي بنجاح"
                    } else {
                        "Baseline catalog synced successfully"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun saveTheme(theme: ThemePackage, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveTheme(theme, existingId)
                .onSuccess {
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        "تم حفظ الثيم في قاعدة البيانات"
                    } else {
                        "Theme saved to cloud catalog"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun deleteTheme(themeId: String) {
        viewModelScope.launch {
            repository.deleteTheme(themeId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun saveDevice(device: DeviceEntry, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveDevice(device, existingId)
                .onSuccess {
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        "تم حفظ بيانات الجهاز"
                    } else {
                        "Device compatibility entry saved"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun deleteDevice(deviceId: String) {
        viewModelScope.launch {
            repository.deleteDevice(deviceId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun saveAnnouncement(announcement: Announcement, existingId: String? = null) {
        viewModelScope.launch {
            repository.saveAnnouncement(announcement, existingId)
                .onSuccess {
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        "تم نشر الإعلان"
                    } else {
                        "Announcement published"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun deleteAnnouncement(announcementId: String) {
        viewModelScope.launch {
            repository.deleteAnnouncement(announcementId)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun saveBrandConfig(config: BrandConfig) {
        viewModelScope.launch {
            repository.saveBrandConfig(config)
                .onSuccess {
                    _statusBanner.value = if (userSettings.value.language == AppLanguage.AR) {
                        "تم تحديث بيانات المطور والتعريب"
                    } else {
                        "Developer branding & contact updated"
                    }
                }
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    fun updateUserStatus(targetUid: String, role: String, blocked: Boolean) {
        viewModelScope.launch {
            repository.updateUserStatus(targetUid, role, blocked)
                .onFailure { _statusBanner.value = it.localizedMessage }
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(label: String, transform: (T) -> T): Flow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(transform(it)) }
            .catch { error ->
                val firestoreError = unwrapFirestoreException(error)
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing $label", root)
                emit(UiState.Error(root.localizedMessage ?: "Failed to load $label"))
            }

    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "MainVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
