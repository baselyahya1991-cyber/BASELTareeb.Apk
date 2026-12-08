package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.model.Announcement
import com.example.data.model.BrandConfig
import com.example.data.model.DeviceEntry
import com.example.data.model.DownloadRecord
import com.example.data.model.DownloadStatus
import com.example.data.model.SeedCatalog
import com.example.data.model.ThemePackage
import com.example.data.model.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class BaselRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isCurrentUserOwnerOrAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(SeedCatalog.OWNER_EMAIL, ignoreCase = true)
    }

    private fun <T> Flow<T>.handleSnapshotErrors(path: String, op: OperationType = OperationType.LIST): Flow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser != null) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- User Registration & Profile ---
    suspend fun ensureUserProfile(deviceModel: String, androidVersion: String): Result<UserProfile> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            val user = auth.currentUser!!
            val docRef = db.collection("users").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to (user.displayName?.takeIf { it.isNotBlank() } ?: "BASEL User"),
                    "email" to (user.email ?: ""),
                    "role" to "USER",
                    "blocked" to false,
                    "deviceModel" to deviceModel.take(100),
                    "androidVersion" to androidVersion.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                docRef.update(
                    mapOf(
                        "deviceModel" to deviceModel.take(100),
                        "androidVersion" to androidVersion.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            val updated = docRef.get().await()
                .toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: UserProfile(id = uid, userId = uid, email = user.email ?: "")
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeOwnProfile(uid: String): Flow<UserProfile?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { it.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
            .handleSnapshotErrors("users/$uid", OperationType.GET)

    // --- Themes ---
    fun observeThemes(isOwner: Boolean): Flow<List<ThemePackage>> = flow {
        requireUserId()
        val query = if (isOwner) {
            db.collection("themes")
        } else {
            db.collection("themes").whereEqualTo("published", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ThemePackage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<ThemePackage> { it.featured }.thenByDescending { it.downloadCount })
                }
                .handleSnapshotErrors("themes")
        )
    }

    suspend fun incrementThemeDownloadCount(themeId: String): Result<Unit> {
        val path = "themes/$themeId"
        return try {
            requireUserId()
            require(themeId.isNotBlank())
            db.collection("themes").document(themeId).update(
                mapOf(
                    "downloadCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Devices ---
    fun observeDevices(isOwner: Boolean): Flow<List<DeviceEntry>> = flow {
        requireUserId()
        val query = if (isOwner) {
            db.collection("devices")
        } else {
            db.collection("devices").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DeviceEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.family }
                }
                .handleSnapshotErrors("devices")
        )
    }

    // --- Announcements ---
    fun observeAnnouncements(isOwner: Boolean): Flow<List<Announcement>> = flow {
        requireUserId()
        val query = if (isOwner) {
            db.collection("announcements")
        } else {
            db.collection("announcements").whereEqualTo("active", true)
        }
        emitAll(
            query.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors("announcements")
        )
    }

    // --- Brand Config ---
    fun observeBrandConfig(): Flow<BrandConfig> = flow {
        requireUserId()
        emitAll(
            db.collection("app_config").document("brand_settings")
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(BrandConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?: SeedCatalog.defaultBrandConfig
                    } else {
                        SeedCatalog.defaultBrandConfig
                    }
                }
                .handleSnapshotErrors("app_config/brand_settings", OperationType.GET)
        )
    }

    // --- User Downloads ---
    fun observeUserDownloads(uid: String): Flow<List<DownloadRecord>> =
        db.collection("users").document(uid).collection("downloads")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(DownloadRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.updatedAt?.seconds ?: 0L }
            }
            .handleSnapshotErrors("users/$uid/downloads")

    suspend fun createDownloadRecord(
        uid: String,
        downloadId: String,
        theme: ThemePackage,
        fileName: String,
        sizeBytes: Long,
        sha256Expected: String,
        status: DownloadStatus
    ): Result<Unit> {
        val path = "users/$uid/downloads/$downloadId"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "themeId" to theme.id,
                "themeTitle" to theme.titleEn.ifBlank { theme.titleAr },
                "version" to theme.version,
                "fileName" to fileName,
                "sizeBytes" to sizeBytes.coerceAtLeast(0L),
                "downloadedBytes" to 0L,
                "sha256Expected" to sha256Expected.takeIf { it.isNotBlank() },
                "verified" to false,
                "status" to status.name,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            db.collection("users").document(uid).collection("downloads").document(downloadId)
                .set(payload.filterValues { it != null } as Map<String, Any>)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateDownloadRecord(
        uid: String,
        downloadId: String,
        downloadedBytes: Long,
        sha256Actual: String?,
        verified: Boolean,
        status: DownloadStatus,
        errorMessage: String? = null
    ): Result<Unit> {
        val path = "users/$uid/downloads/$downloadId"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            val updates = mutableMapOf<String, Any?>(
                "downloadedBytes" to downloadedBytes.coerceAtLeast(0L),
                "sha256Actual" to sha256Actual?.takeIf { it.isNotBlank() },
                "verified" to verified,
                "status" to status.name,
                "errorMessage" to errorMessage?.take(380),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            @Suppress("UNCHECKED_CAST")
            db.collection("users").document(uid).collection("downloads").document(downloadId)
                .update(updates.filterValues { it != null } as Map<String, Any>)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDownloadRecord(uid: String, downloadId: String): Result<Unit> {
        val path = "users/$uid/downloads/$downloadId"
        return try {
            val currentUid = requireUserId()
            check(currentUid == uid)
            db.collection("users").document(uid).collection("downloads").document(downloadId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin / Owner Operations ---
    fun observeAllUsersForAdmin(): Flow<List<UserProfile>> = flow {
        requireUserId()
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .handleSnapshotErrors("users")
        )
    }

    suspend fun seedBaselineCatalogIfEmpty(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val themesSnap = db.collection("themes").limit(1).get().await()
            if (themesSnap.isEmpty) {
                SeedCatalog.baselineThemes.forEach { theme ->
                    db.collection("themes").document(theme.id)
                        .set(theme.toCreateMap(uid))
                        .await()
                }
            }
            val devicesSnap = db.collection("devices").limit(1).get().await()
            if (devicesSnap.isEmpty) {
                SeedCatalog.baselineDevices.forEach { device ->
                    db.collection("devices").document(device.id)
                        .set(device.toCreateMap())
                        .await()
                }
            }
            val annSnap = db.collection("announcements").limit(1).get().await()
            if (annSnap.isEmpty) {
                SeedCatalog.baselineAnnouncements.forEach { ann ->
                    db.collection("announcements").document(ann.id)
                        .set(ann.toCreateMap(uid))
                        .await()
                }
            }
            val brandRef = db.collection("app_config").document("brand_settings")
            if (!brandRef.get().await().exists()) {
                brandRef.set(SeedCatalog.defaultBrandConfig.toSaveMap()).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "seed_catalog")
            Result.failure(e)
        }
    }

    suspend fun saveTheme(theme: ThemePackage, existingId: String? = null): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "theme_${System.currentTimeMillis()}"
        val path = "themes/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("themes").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(theme.toCreateMap(uid)).await()
            } else {
                val updates = theme.toCreateMap(uid).toMutableMap().apply {
                    remove("createdBy")
                    remove("createdAt")
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTheme(themeId: String): Result<Unit> {
        val path = "themes/$themeId"
        return try {
            requireUserId()
            db.collection("themes").document(themeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveDevice(device: DeviceEntry, existingId: String? = null): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "device_${System.currentTimeMillis()}"
        val path = "devices/$docId"
        return try {
            requireUserId()
            val docRef = db.collection("devices").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(device.toCreateMap()).await()
            } else {
                val updates = device.toCreateMap().toMutableMap().apply { remove("createdAt") }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDevice(deviceId: String): Result<Unit> {
        val path = "devices/$deviceId"
        return try {
            requireUserId()
            db.collection("devices").document(deviceId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveAnnouncement(announcement: Announcement, existingId: String? = null): Result<Unit> {
        val docId = existingId?.takeIf { it.isNotBlank() }
            ?: "ann_${System.currentTimeMillis()}"
        val path = "announcements/$docId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("announcements").document(docId)
            if (existingId.isNullOrBlank()) {
                docRef.set(announcement.toCreateMap(uid)).await()
            } else {
                val updates = announcement.toCreateMap(uid).toMutableMap().apply {
                    remove("createdBy")
                    remove("createdAt")
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteAnnouncement(announcementId: String): Result<Unit> {
        val path = "announcements/$announcementId"
        return try {
            requireUserId()
            db.collection("announcements").document(announcementId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveBrandConfig(config: BrandConfig): Result<Unit> {
        val path = "app_config/brand_settings"
        return try {
            requireUserId()
            db.collection("app_config").document("brand_settings")
                .set(config.toSaveMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateUserStatus(targetUid: String, role: String, blocked: Boolean): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            db.collection("users").document(targetUid).update(
                mapOf(
                    "role" to role,
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
