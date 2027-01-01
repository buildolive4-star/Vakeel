package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

enum class FirestoreOperationType {
    CREATE, UPDATE, DELETE, LIST, GET, WRITE
}

data class CloudSyncStatus(
    val isConnected: Boolean = false,
    val isPublicCatalogSynced: Boolean = false,
    val firebaseEmail: String = "",
    val firebaseUid: String = "",
    val isCloudAdmin: Boolean = false,
    val lastSyncedAtMillis: Long = 0L,
    val lastError: String? = null
)

class FirestoreCloudSync(
    private val appContext: Context,
    private val dao: VakilsearchDao
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val publicRegistrations = mutableListOf<ListenerRegistration>()
    private val privateRegistrations = mutableListOf<ListenerRegistration>()
    private var startedForUid: String? = null
    private var startedAsAdmin: Boolean = false

    private val _status = MutableStateFlow(CloudSyncStatus())
    val status: StateFlow<CloudSyncStatus> = _status.asStateFlow()

    private val firestore: FirebaseFirestore? by lazy {
        runCatching {
            val dbId = appContext.getString(R.string.firestore_database_id).trim()
            require(dbId.isNotEmpty()) { "firestore_database_id resource is empty" }
            FirebaseFirestore.getInstance(dbId)
        }.onFailure { err ->
            Log.e(TAG, "Failed to initialize named Firestore database", err)
        }.getOrNull()
    }

    private val authListener = FirebaseAuth.AuthStateListener { auth ->
        val user = auth.currentUser
        if (user == null) {
            stopPrivateListeners()
            _status.value = _status.value.copy(
                isConnected = false,
                firebaseEmail = "",
                firebaseUid = "",
                isCloudAdmin = false
            )
            scope.launch {
                attachPublicCatalogListeners(forceRestart = false)
            }
        } else {
            scope.launch {
                attachPublicCatalogListeners(forceRestart = false)
                attachListenersForCurrentUser(forceRestart = false)
            }
        }
    }

    fun start() {
        runCatching {
            scope.launch { attachPublicCatalogListeners(forceRestart = false) }
            Firebase.auth.addAuthStateListener(authListener)
            if (Firebase.auth.currentUser != null) {
                scope.launch { attachListenersForCurrentUser(forceRestart = false) }
            }
        }.onFailure { err ->
            Log.e(TAG, "FirebaseAuth listener setup failed", err)
        }
    }

    fun stop() {
        runCatching { Firebase.auth.removeAuthStateListener(authListener) }
        stopAllListeners()
    }

    fun isCloudWriteReady(): Boolean = firestore != null && Firebase.auth.currentUser != null

    fun currentFirebaseUid(): String? = runCatching { Firebase.auth.currentUser?.uid }.getOrNull()

    private suspend fun resolveIsCloudAdmin(db: FirebaseFirestore, uid: String, email: String): Boolean {
        if (AdminPolicy.isMainAdminEmail(email)) return true
        return runCatching {
            val doc = db.collection("admins").document(uid).get().await()
            val role = doc.getString("role")
            role == "ADMIN" || role == "CO_ADMIN"
        }.getOrDefault(false)
    }

    suspend fun attachPublicCatalogListeners(forceRestart: Boolean = false) {
        val db = firestore ?: return
        if (!forceRestart && publicRegistrations.isNotEmpty()) {
            return
        }
        stopPublicListeners()

        // 1. App Content Config (Home headlines, banners, Academy poster/title, Button controls)
        publicRegistrations += db.collection("app_config").document("content")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.GET, "app_config/content")
                    return@addSnapshotListener
                }
                if (snap != null && snap.exists()) {
                    scope.launch {
                        snap.toAppContentConfig()?.let { cfg ->
                            dao.upsertContentConfig(cfg)
                            markPublicSynced()
                        }
                    }
                }
            }

        // 2. App Pricing Config (Audio/Video fees, Razorpay, portal URLs)
        publicRegistrations += db.collection("app_config").document("pricing")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.GET, "app_config/pricing")
                    return@addSnapshotListener
                }
                if (snap != null && snap.exists()) {
                    scope.launch {
                        val existing = dao.getPricingConfig() ?: AppPricingConfig()
                        val merged = snap.toAppPricingConfig(existing)
                        dao.upsertPricingConfig(merged)
                        markPublicSynced()
                    }
                }
            }

        // 3. Managed Services catalog
        publicRegistrations += db.collection("managed_services")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "managed_services")
                    return@addSnapshotListener
                }
                if (snap != null && !snap.isEmpty) {
                    scope.launch {
                        val remoteList = snap.documents.mapNotNull { it.toManagedService() }
                        val remoteIds = remoteList.map { it.id }.toSet()
                        remoteList.forEach { dao.upsertManagedService(it) }
                        if (!snap.metadata.isFromCache || remoteIds.isNotEmpty()) {
                            val localIds = dao.getAllManagedServiceIds()
                            localIds.filter { it !in remoteIds }.forEach { dao.deleteManagedServiceById(it) }
                        }
                        markPublicSynced()
                    }
                }
            }

        // 4. Dynamic Resources (Courses, FIR Portals, National Legal Services, Home Banners, Court Portals)
        publicRegistrations += db.collection("dynamic_resources")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "dynamic_resources")
                    return@addSnapshotListener
                }
                if (snap != null) {
                    scope.launch {
                        val remoteList = snap.documents.mapNotNull { it.toDynamicResource() }
                        val remoteIds = remoteList.map { it.id }.toSet()
                        remoteList.forEach { dao.upsertDynamicResource(it) }
                        if (!snap.metadata.isFromCache || remoteIds.isNotEmpty()) {
                            val localIds = dao.getAllDynamicResourceIds()
                            localIds.filter { it !in remoteIds }.forEach { dao.deleteDynamicResourceById(it) }
                        }
                        markPublicSynced()
                    }
                }
            }

        // 5. Client Reviews
        publicRegistrations += db.collection("client_reviews")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "client_reviews")
                    return@addSnapshotListener
                }
                if (snap != null && !snap.isEmpty) {
                    scope.launch {
                        snap.documents.mapNotNull { it.toClientReview() }.forEach { dao.insertReview(it) }
                        markPublicSynced()
                    }
                }
            }

        // 6. Partner Digital Visiting Cards
        publicRegistrations += db.collection("visiting_cards")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "visiting_cards")
                    return@addSnapshotListener
                }
                if (snap != null) {
                    scope.launch {
                        snap.documentChanges
                            .filter { it.type == DocumentChange.Type.REMOVED }
                            .forEach { dao.deleteVisitingCardById(it.document.id) }
                        snap.documents.mapNotNull { it.toVisitingCard() }.forEach { dao.upsertVisitingCard(it) }
                        markPublicSynced()
                    }
                }
            }

        // 7. Admin Bulk Broadcast Notifications (Partners / Users / All)
        publicRegistrations += db.collection("broadcast_notifications")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "broadcast_notifications")
                    return@addSnapshotListener
                }
                if (snap != null) {
                    scope.launch {
                        val remoteList = snap.documents.mapNotNull { it.toBroadcastNotification() }
                        val remoteIds = remoteList.map { it.id }.toSet()
                        remoteList.forEach { dao.upsertBroadcastNotification(it) }
                        if (!snap.metadata.isFromCache || remoteIds.isNotEmpty()) {
                            val localIds = dao.getAllBroadcastNotificationIds()
                            localIds.filter { it !in remoteIds }.forEach { dao.deleteBroadcastNotificationById(it) }
                        }
                        markPublicSynced()
                    }
                }
            }
    }

    suspend fun attachListenersForCurrentUser(forceRestart: Boolean = false) {
        if (forceRestart) {
            attachPublicCatalogListeners(forceRestart = true)
        }
        val db = firestore ?: return
        val user = runCatching { Firebase.auth.currentUser }.getOrNull() ?: return
        val email = user.email.orEmpty().trim().lowercase()
        val isAdmin = resolveIsCloudAdmin(db, user.uid, email)

        if (!forceRestart && startedForUid == user.uid && startedAsAdmin == isAdmin && privateRegistrations.isNotEmpty()) {
            return
        }
        stopPrivateListeners()
        startedForUid = user.uid
        startedAsAdmin = isAdmin
        _status.value = _status.value.copy(
            isConnected = true,
            isPublicCatalogSynced = true,
            firebaseEmail = email,
            firebaseUid = user.uid,
            isCloudAdmin = isAdmin,
            lastSyncedAtMillis = System.currentTimeMillis(),
            lastError = null
        )

        // 1. Admin-only private API keys (only admins listen)
        if (isAdmin) {
            privateRegistrations += db.collection("admin_secrets").document("integrations")
                .addSnapshotListener { snap, err ->
                    if (err != null) {
                        recordListenerError(err, FirestoreOperationType.GET, "admin_secrets/integrations")
                        return@addSnapshotListener
                    }
                    if (snap != null && snap.exists()) {
                        scope.launch {
                            val existing = dao.getPricingConfig() ?: AppPricingConfig()
                            dao.upsertPricingConfig(
                                existing.copy(
                                    courtsApiKey = snap.getString("courtsApiKey") ?: existing.courtsApiKey,
                                    esahayakStampApiKey = snap.getString("esahayakStampApiKey") ?: existing.esahayakStampApiKey,
                                    updatedAtMillis = snap.getLong("updatedAtMillis") ?: existing.updatedAtMillis
                                )
                            )
                            markSynced()
                        }
                    }
                }
        }

        // 2. Verified & Pending Professionals (Advocates, CA, CS)
        privateRegistrations += db.collection("professionals")
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    recordListenerError(err, FirestoreOperationType.LIST, "professionals")
                    return@addSnapshotListener
                }
                if (snap != null && !snap.isEmpty) {
                    scope.launch {
                        val remoteList = snap.documents.mapNotNull { it.toProfessional() }
                        val remoteIds = remoteList.map { it.id }.toSet()
                        remoteList.forEach { dao.upsertProfessional(it) }
                        if (!snap.metadata.isFromCache || remoteIds.isNotEmpty()) {
                            val localIds = dao.getAllProfessionalIds()
                            localIds.filter { it !in remoteIds }.forEach { dao.deleteProfessionalById(it) }
                        }
                        markSynced()
                    }
                }
            }

        // 3. Service Applications (all for Admin, own userId for regular Users)
        val appsQuery = if (isAdmin) {
            db.collection("service_applications")
        } else {
            db.collection("service_applications").whereEqualTo("userId", user.uid)
        }
        privateRegistrations += appsQuery.addSnapshotListener { snap, err ->
            if (err != null) {
                recordListenerError(err, FirestoreOperationType.LIST, "service_applications")
                return@addSnapshotListener
            }
            if (snap != null) {
                scope.launch {
                    snap.documentChanges
                        .filter { it.type == DocumentChange.Type.REMOVED }
                        .forEach { dao.deleteApplicationById(it.document.id) }
                    snap.documents.mapNotNull { it.toServiceApplication() }.forEach { dao.insertApplication(it) }
                    markSynced()
                }
            }
        }

        // 4. Expert Consultations (all for Admin, own userId for regular Users)
        val consultQuery = if (isAdmin) {
            db.collection("expert_consultations")
        } else {
            db.collection("expert_consultations").whereEqualTo("userId", user.uid)
        }
        privateRegistrations += consultQuery.addSnapshotListener { snap, err ->
            if (err != null) {
                recordListenerError(err, FirestoreOperationType.LIST, "expert_consultations")
                return@addSnapshotListener
            }
            if (snap != null) {
                scope.launch {
                    snap.documentChanges
                        .filter { it.type == DocumentChange.Type.REMOVED }
                        .forEach { dao.deleteConsultationById(it.document.id) }
                    snap.documents.mapNotNull { it.toExpertConsultation() }.forEach { dao.insertConsultation(it) }
                    markSynced()
                }
            }
        }

        // Seed Firestore on first Main Admin connection if cloud catalog is empty
        if (isAdmin) {
            seedCloudIfEmpty(db)
        }
    }

    private suspend fun seedCloudIfEmpty(db: FirebaseFirestore) {
        try {
            val contentSnap = db.collection("app_config").document("content").get().await()
            if (!contentSnap.exists()) {
                dao.getContentConfig()?.let { pushContentConfig(it) }
            }
            val pricingSnap = db.collection("app_config").document("pricing").get().await()
            if (!pricingSnap.exists()) {
                dao.getPricingConfig()?.let { pushPricingConfig(it) }
            }
            val servicesSnap = db.collection("managed_services").limit(1).get().await()
            if (servicesSnap.isEmpty) {
                dao.getAllManagedServicesOnce().forEach { pushManagedService(it) }
            }
            val prosSnap = db.collection("professionals").limit(1).get().await()
            if (prosSnap.isEmpty) {
                dao.getAllProfessionalsOnce().forEach { pushProfessional(it) }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Initial cloud seed check skipped: ${e.message}")
        }
    }

    suspend fun pushAllLocalAdminCatalogToCloud(): Result<Int> = try {
        val db = firestore ?: return Result.failure(IllegalStateException("Firestore unavailable"))
        val user = Firebase.auth.currentUser
            ?: return Result.failure(IllegalStateException("Sign in with Google first to sync to cloud."))
        val isAdmin = resolveIsCloudAdmin(db, user.uid, user.email.orEmpty().trim().lowercase())
        require(isAdmin) { "Only authorized Main Admin Google accounts can publish catalog changes." }

        var count = 0
        dao.getContentConfig()?.let { pushContentConfig(it).getOrThrow(); count++ }
        dao.getPricingConfig()?.let { pushPricingConfig(it).getOrThrow(); count++ }
        dao.getAllManagedServicesOnce().forEach { pushManagedService(it).getOrThrow(); count++ }
        dao.getAllProfessionalsOnce().forEach { pushProfessional(it).getOrThrow(); count++ }
        dao.getAllDynamicResourcesOnce().forEach { pushDynamicResource(it).getOrThrow(); count++ }
        dao.getAllVisitingCardsOnce().forEach { pushVisitingCard(it).getOrThrow(); count++ }
        dao.getAllBroadcastNotificationsOnce().forEach { pushBroadcastNotification(it).getOrThrow(); count++ }
        markSynced()
        Result.success(count)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, FirestoreOperationType.WRITE, "admin_bulk_sync")
    }

    // --- CLOUD WRITE HELPERS (ADMIN & USER) ---

    suspend fun pushContentConfig(config: AppContentConfig): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            val data = mapOf(
                "heroHeadline" to config.heroHeadline.take(100),
                "heroHighlightWord" to config.heroHighlightWord.take(60),
                "heroSubtitle" to config.heroSubtitle.take(200),
                "priorityTag" to config.priorityTag.take(40),
                "priorityTitle" to config.priorityTitle.take(100),
                "prioritySubtitle" to config.prioritySubtitle.take(160),
                "servicesHubTitle" to config.servicesHubTitle.take(100),
                "servicesHubSubtitle" to config.servicesHubSubtitle.take(160),
                "liveAnnouncement" to config.liveAnnouncement.take(240),
                "academyBannerPath" to config.academyBannerPath.take(250_000),
                "academyTitle" to config.academyTitle.take(80),
                "academySubtitle" to config.academySubtitle.take(160),
                "buttonConfigJson" to config.buttonConfigJson.take(16_000),
                "updatedAtMillis" to config.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("content").set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "app_config/content")
        }
    }

    suspend fun pushPricingConfig(config: AppPricingConfig): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            val publicData = mapOf(
                "audioCallFeeInr" to config.audioCallFeeInr.coerceIn(1L, 100_000L),
                "videoCallFeeInr" to config.videoCallFeeInr.coerceIn(1L, 100_000L),
                "rentAgreementApiBaseUrl" to config.rentAgreementApiBaseUrl.take(300),
                "courtsApiBaseUrl" to config.courtsApiBaseUrl.take(300),
                "razorpayKeyId" to config.razorpayKeyId.take(100),
                "razorpayPaymentLinkUrl" to config.razorpayPaymentLinkUrl.take(300),
                "updatedAtMillis" to config.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("app_config").document("pricing").set(publicData).await()

            val secretsData = mapOf(
                "courtsApiKey" to config.courtsApiKey.take(300),
                "esahayakStampApiKey" to config.esahayakStampApiKey.take(300),
                "updatedAtMillis" to config.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("admin_secrets").document("integrations").set(secretsData).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "app_config/pricing")
        }
    }

    suspend fun pushManagedService(service: ManagedServiceEntity): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            val data = mapOf(
                "id" to service.id.take(80),
                "title" to service.title.take(140),
                "shortTitle" to service.shortTitle.take(50),
                "subtitle" to service.subtitle.take(260),
                "category" to service.category.take(40),
                "startingPriceInr" to service.startingPriceInr.coerceAtLeast(0L),
                "standardPriceInr" to service.standardPriceInr.coerceAtLeast(0L),
                "govtFeeNote" to service.govtFeeNote.take(120),
                "turnaroundLabel" to service.turnaroundLabel.take(60),
                "rating" to service.rating.take(10),
                "popular" to service.popular,
                "featuredTop" to service.featuredTop,
                "isActive" to service.isActive,
                "requiredDocsCsv" to service.requiredDocsCsv.take(1000),
                "updatedAtMillis" to service.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("managed_services").document(service.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "managed_services/${service.id}")
        }
    }

    suspend fun deleteManagedService(serviceId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("managed_services").document(serviceId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "managed_services/$serviceId")
        }
    }

    suspend fun pushProfessional(pro: ProfessionalProfileEntity): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val data = mapOf<String, Any?>(
                "id" to pro.id.take(80),
                "userId" to (pro.accountId?.take(128) ?: uid),
                "name" to pro.name.take(120),
                "role" to ExpertRole.fromKey(pro.role).key,
                "credentials" to pro.credentials.take(140),
                "licenseNumber" to pro.licenseNumber.take(60),
                "experienceYears" to pro.experienceYears.coerceIn(0, 80),
                "practiceArea" to pro.practiceArea.take(200),
                "languagesCsv" to pro.languagesCsv.take(120),
                "rating" to pro.rating.take(10),
                "consultationsDone" to pro.consultationsDone.take(40),
                "city" to pro.city.take(80),
                "phone" to pro.phone.take(30),
                "email" to pro.email.take(160),
                "verificationStatus" to VerificationStatus.fromKey(pro.verificationStatus).key,
                "rejectionReason" to pro.rejectionReason?.take(250),
                "isTicketVerified" to pro.isTicketVerified,
                "isRecommended" to pro.isRecommended,
                "chargesLabel" to pro.chargesLabel.take(100),
                "photoPath" to pro.photoPath.take(250_000),
                "nextAvailable" to pro.nextAvailable.take(80),
                "createdAtMillis" to pro.createdAtMillis,
                "updatedAtMillis" to pro.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("professionals").document(pro.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "professionals/${pro.id}")
        }
    }

    suspend fun deleteProfessional(proId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("professionals").document(proId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "professionals/$proId")
        }
    }

    suspend fun pushDynamicResource(res: DynamicResourceEntity): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            val allowedTypes = listOf(
                "COURSE",
                "FIR_PORTAL",
                "LEGAL_SERVICE",
                "HOME_BANNER",
                "COURT_PORTAL",
                "HIGH_COURT",
                "AIBE_PYQ",
                "AIBE_SYLLABUS",
                "LATEST_JUDGEMENT",
                "SERVICE_BUTTON"
            )
            val safeType = if (res.resourceType in allowedTypes) res.resourceType else "COURSE"
            val data = mapOf(
                "id" to res.id.take(80),
                "resourceType" to safeType,
                "title" to res.title.take(140),
                "subtitle" to res.subtitle.take(260),
                "badge" to res.badge.take(40),
                "targetUrl" to res.targetUrl.take(360),
                "imagePath" to res.imagePath.take(250_000),
                "highlighted" to res.highlighted,
                "createdAtMillis" to res.createdAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("dynamic_resources").document(res.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "dynamic_resources/${res.id}")
        }
    }

    suspend fun deleteDynamicResource(resourceId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("dynamic_resources").document(resourceId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "dynamic_resources/$resourceId")
        }
    }

    suspend fun pushBroadcastNotification(notif: BroadcastNotificationEntity): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val safeAudience = if (notif.audience in listOf("ALL", "PARTNERS", "USERS")) notif.audience else "ALL"
            val safeCategory = if (notif.category in listOf("JUDGEMENT", "NEW_SERVICE", "OFFER", "ALERT")) notif.category else "ALERT"
            val data = mapOf(
                "id" to notif.id.take(80),
                "title" to notif.title.take(140),
                "message" to notif.message.take(600),
                "audience" to safeAudience,
                "category" to safeCategory,
                "actionUrl" to notif.actionUrl.take(360),
                "senderUid" to notif.senderUid.ifBlank { uid }.take(128),
                "createdAtMillis" to notif.createdAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("broadcast_notifications").document(notif.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "broadcast_notifications/${notif.id}")
        }
    }

    suspend fun deleteBroadcastNotification(notificationId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("broadcast_notifications").document(notificationId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "broadcast_notifications/$notificationId")
        }
    }

    suspend fun pushVisitingCard(card: VisitingCardEntity): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val data = mapOf(
                "id" to card.id.take(80),
                "ownerUid" to card.ownerUid.ifBlank { uid }.take(128),
                "fullName" to card.fullName.take(120),
                "designation" to card.designation.take(120),
                "enrollmentNumber" to card.enrollmentNumber.take(60),
                "barCouncilOrFirm" to card.barCouncilOrFirm.take(140),
                "practiceAreas" to card.practiceAreas.take(200),
                "experienceYears" to card.experienceYears.coerceIn(0, 80),
                "cityCourt" to card.cityCourt.take(120),
                "chamberAddress" to card.chamberAddress.take(240),
                "phone" to card.phone.take(30),
                "whatsapp" to card.whatsapp.take(30),
                "email" to card.email.take(160),
                "websiteOrPortal" to card.websiteOrPortal.take(300),
                "photoPath" to card.photoPath.take(250_000),
                "isVerified" to card.isVerified,
                "updatedAtMillis" to card.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("visiting_cards").document(card.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "visiting_cards/${card.id}")
        }
    }

    suspend fun deleteVisitingCard(cardId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("visiting_cards").document(cardId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "visiting_cards/$cardId")
        }
    }

    suspend fun pushClientReview(review: ClientReview): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val data = mapOf(
                "id" to review.id.take(80),
                "userId" to uid,
                "reviewerName" to review.reviewerName.take(100),
                "city" to review.city.take(60),
                "stars" to review.stars.coerceIn(1, 5),
                "reviewText" to review.reviewText.take(500),
                "createdAtMillis" to review.createdAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("client_reviews").document(review.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "client_reviews/${review.id}")
        }
    }

    suspend fun pushServiceApplication(app: ServiceApplication, preserveExistingOwner: Boolean = false): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val ownerUid = if (preserveExistingOwner) {
                runCatching {
                    db.collection("service_applications").document(app.id).get().await().getString("userId")
                }.getOrNull() ?: uid
            } else {
                uid
            }
            val data = mapOf<String, Any?>(
                "id" to app.id.take(80),
                "userId" to ownerUid,
                "serviceId" to app.serviceId.take(80),
                "serviceTitle" to app.serviceTitle.take(160),
                "category" to app.category.take(60),
                "planName" to app.planName.take(140),
                "amountInr" to app.amountInr.coerceAtLeast(0L),
                "businessName" to app.businessName.take(160),
                "applicantName" to app.applicantName.take(120),
                "phone" to app.phone.take(30),
                "state" to app.state.take(80),
                "notes" to app.notes?.take(900),
                "status" to ApplicationStage.fromKey(app.status).key,
                "referenceCode" to app.referenceCode.take(40),
                "assignedAdvocateName" to app.assignedAdvocateName?.take(120),
                "createdAtMillis" to app.createdAtMillis,
                "updatedAtMillis" to app.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("service_applications").document(app.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "service_applications/${app.id}")
        }
    }

    suspend fun deleteServiceApplication(applicationId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("service_applications").document(applicationId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "service_applications/$applicationId")
        }
    }

    suspend fun pushExpertConsultation(consult: ExpertConsultation, preserveExistingOwner: Boolean = false): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val ownerUid = if (preserveExistingOwner) {
                runCatching {
                    db.collection("expert_consultations").document(consult.id).get().await().getString("userId")
                }.getOrNull() ?: uid
            } else {
                uid
            }
            val data = mapOf(
                "id" to consult.id.take(80),
                "userId" to ownerUid,
                "expertType" to consult.expertType.take(40),
                "expertName" to consult.expertName.take(120),
                "practiceArea" to consult.practiceArea.take(200),
                "consultationMode" to if (consult.consultationMode == "VIDEO") "VIDEO" else "AUDIO",
                "scheduledDate" to consult.scheduledDate.take(60),
                "scheduledSlot" to consult.scheduledSlot.take(60),
                "feeInr" to consult.feeInr.coerceAtLeast(0L),
                "topicSummary" to consult.topicSummary.take(600),
                "language" to consult.language.take(60),
                "status" to if (consult.status in listOf("SCHEDULED", "COMPLETED", "CANCELLED")) consult.status else "SCHEDULED",
                "createdAtMillis" to consult.createdAtMillis,
                "updatedAtMillis" to consult.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("expert_consultations").document(consult.id).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "expert_consultations/${consult.id}")
        }
    }

    suspend fun deleteExpertConsultation(consultationId: String): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        if (Firebase.auth.currentUser == null) return Result.success(Unit)
        return try {
            db.collection("expert_consultations").document(consultationId).delete().await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.DELETE, "expert_consultations/$consultationId")
        }
    }

    suspend fun pushUserProfile(profile: UserProfile): Result<Unit> {
        val db = firestore ?: return Result.success(Unit)
        val uid = Firebase.auth.currentUser?.uid ?: return Result.success(Unit)
        return try {
            val data = mapOf<String, Any?>(
                "uid" to uid,
                "fullName" to profile.fullName.take(120),
                "email" to profile.email?.take(160),
                "phone" to profile.phone?.take(30),
                "companyName" to profile.companyName?.take(140),
                "entityType" to profile.entityType.take(40),
                "state" to profile.state?.take(80),
                "gstin" to profile.gstin?.take(30),
                "updatedAtMillis" to profile.updatedAtMillis,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("users").document(uid).set(data).await()
            markSynced()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, FirestoreOperationType.WRITE, "users/$uid")
        }
    }

    // --- SNAPSHOT MAPPERS ---

    private fun DocumentSnapshot.toAppContentConfig(): AppContentConfig? = runCatching {
        AppContentConfig(
            id = 1,
            heroHeadline = getString("heroHeadline") ?: "Your Legal Shield,",
            heroHighlightWord = getString("heroHighlightWord") ?: "Simplified.",
            heroSubtitle = getString("heroSubtitle") ?: "Verified Bar Advocates, CAs & Company Secretaries • 10-Min Connect",
            priorityTag = getString("priorityTag") ?: "PRIORITY DESK",
            priorityTitle = getString("priorityTitle") ?: "Instant Legal & Tax Callback",
            prioritySubtitle = getString("prioritySubtitle") ?: "Free 5-Min Quick Chat • Verified Experts on Call",
            servicesHubTitle = getString("servicesHubTitle") ?: "What do you need help with?",
            servicesHubSubtitle = getString("servicesHubSubtitle") ?: "Instant court, property & compliance desk",
            liveAnnouncement = getString("liveAnnouncement") ?: "",
            academyBannerPath = getString("academyBannerPath") ?: "",
            academyTitle = getString("academyTitle") ?: "VakeelDesk Academy",
            academySubtitle = getString("academySubtitle") ?: "DBRAU BA.LL.B • ₹2,000/mo EMI • Free Hostel",
            buttonConfigJson = getString("buttonConfigJson") ?: "",
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toAppPricingConfig(existing: AppPricingConfig): AppPricingConfig {
        return existing.copy(
            id = 1,
            audioCallFeeInr = getLong("audioCallFeeInr") ?: existing.audioCallFeeInr,
            videoCallFeeInr = getLong("videoCallFeeInr") ?: existing.videoCallFeeInr,
            rentAgreementApiBaseUrl = getString("rentAgreementApiBaseUrl") ?: existing.rentAgreementApiBaseUrl,
            courtsApiBaseUrl = getString("courtsApiBaseUrl") ?: existing.courtsApiBaseUrl,
            razorpayKeyId = getString("razorpayKeyId") ?: existing.razorpayKeyId,
            razorpayPaymentLinkUrl = getString("razorpayPaymentLinkUrl") ?: existing.razorpayPaymentLinkUrl,
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }

    private fun DocumentSnapshot.toManagedService(): ManagedServiceEntity? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        ManagedServiceEntity(
            id = docId,
            title = getString("title") ?: return null,
            shortTitle = getString("shortTitle") ?: (getString("title") ?: "").take(22),
            subtitle = getString("subtitle") ?: "",
            category = getString("category") ?: ServiceCategory.BUSINESS_SETUP.key,
            startingPriceInr = getLong("startingPriceInr") ?: 0L,
            standardPriceInr = getLong("standardPriceInr") ?: 0L,
            govtFeeNote = getString("govtFeeNote") ?: "",
            turnaroundLabel = getString("turnaroundLabel") ?: "2–5 Days",
            rating = getString("rating") ?: "4.9",
            popular = getBoolean("popular") ?: false,
            featuredTop = getBoolean("featuredTop") ?: false,
            isActive = getBoolean("isActive") ?: true,
            requiredDocsCsv = getString("requiredDocsCsv") ?: "",
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toProfessional(): ProfessionalProfileEntity? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        ProfessionalProfileEntity(
            id = docId,
            accountId = getString("userId"),
            name = getString("name") ?: return null,
            role = getString("role") ?: ExpertRole.LAWYER.key,
            credentials = getString("credentials") ?: "",
            licenseNumber = getString("licenseNumber") ?: "",
            experienceYears = (getLong("experienceYears") ?: 5L).toInt(),
            practiceArea = getString("practiceArea") ?: "",
            languagesCsv = getString("languagesCsv") ?: "English,Hindi",
            rating = getString("rating") ?: "4.9",
            consultationsDone = getString("consultationsDone") ?: "Verified",
            city = getString("city") ?: "Delhi NCR",
            phone = getString("phone") ?: "",
            email = getString("email") ?: "",
            verificationStatus = getString("verificationStatus") ?: VerificationStatus.APPROVED.key,
            rejectionReason = getString("rejectionReason"),
            isTicketVerified = getBoolean("isTicketVerified") ?: false,
            isRecommended = getBoolean("isRecommended") ?: true,
            chargesLabel = getString("chargesLabel") ?: "Audio ₹99 • Video ₹499",
            photoPath = getString("photoPath") ?: "",
            nextAvailable = getString("nextAvailable") ?: "Available Today",
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis(),
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toDynamicResource(): DynamicResourceEntity? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        DynamicResourceEntity(
            id = docId,
            resourceType = getString("resourceType") ?: "COURSE",
            title = getString("title") ?: return null,
            subtitle = getString("subtitle") ?: "",
            badge = getString("badge") ?: "OFFICIAL",
            targetUrl = getString("targetUrl") ?: "",
            imagePath = getString("imagePath") ?: "",
            highlighted = getBoolean("highlighted") ?: false,
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toClientReview(): ClientReview? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        ClientReview(
            id = docId,
            reviewerName = getString("reviewerName") ?: return null,
            city = getString("city") ?: "India",
            stars = (getLong("stars") ?: 5L).toInt().coerceIn(1, 5),
            reviewText = getString("reviewText") ?: return null,
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toServiceApplication(): ServiceApplication? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        ServiceApplication(
            id = docId,
            serviceId = getString("serviceId") ?: "",
            serviceTitle = getString("serviceTitle") ?: return null,
            category = getString("category") ?: ServiceCategory.COURT_PERSONAL.key,
            planName = getString("planName") ?: "",
            amountInr = getLong("amountInr") ?: 0L,
            businessName = getString("businessName") ?: "",
            applicantName = getString("applicantName") ?: "",
            phone = getString("phone") ?: "",
            state = getString("state") ?: "",
            notes = getString("notes"),
            status = getString("status") ?: ApplicationStage.SUBMITTED.key,
            referenceCode = getString("referenceCode") ?: "",
            assignedAdvocateName = getString("assignedAdvocateName"),
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis(),
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toExpertConsultation(): ExpertConsultation? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        ExpertConsultation(
            id = docId,
            expertType = getString("expertType") ?: ExpertRole.LAWYER.key,
            expertName = getString("expertName") ?: return null,
            practiceArea = getString("practiceArea") ?: "",
            consultationMode = getString("consultationMode") ?: "AUDIO",
            scheduledDate = getString("scheduledDate") ?: "",
            scheduledSlot = getString("scheduledSlot") ?: "",
            feeInr = getLong("feeInr") ?: 99L,
            topicSummary = getString("topicSummary") ?: "",
            language = getString("language") ?: "Hindi / English",
            status = getString("status") ?: "SCHEDULED",
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis(),
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toVisitingCard(): VisitingCardEntity? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        VisitingCardEntity(
            id = docId,
            ownerUid = getString("ownerUid") ?: "",
            fullName = getString("fullName") ?: return null,
            designation = getString("designation") ?: "ADVOCATE & LEGAL CONSULTANT",
            enrollmentNumber = getString("enrollmentNumber") ?: "",
            barCouncilOrFirm = getString("barCouncilOrFirm") ?: "",
            practiceAreas = getString("practiceAreas") ?: "",
            experienceYears = (getLong("experienceYears") ?: 5L).toInt().coerceIn(0, 80),
            cityCourt = getString("cityCourt") ?: "",
            chamberAddress = getString("chamberAddress") ?: "",
            phone = getString("phone") ?: "",
            whatsapp = getString("whatsapp") ?: "",
            email = getString("email") ?: "",
            websiteOrPortal = getString("websiteOrPortal") ?: "",
            photoPath = getString("photoPath") ?: "",
            isVerified = getBoolean("isVerified") ?: false,
            updatedAtMillis = getLong("updatedAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun DocumentSnapshot.toBroadcastNotification(): BroadcastNotificationEntity? = runCatching {
        val docId = getString("id")?.takeIf { it.isNotBlank() } ?: id
        BroadcastNotificationEntity(
            id = docId,
            title = getString("title") ?: return null,
            message = getString("message") ?: "",
            audience = getString("audience") ?: "ALL",
            category = getString("category") ?: "ALERT",
            actionUrl = getString("actionUrl") ?: "",
            senderUid = getString("senderUid") ?: "",
            createdAtMillis = getLong("createdAtMillis") ?: System.currentTimeMillis()
        )
    }.getOrNull()

    private fun markPublicSynced() {
        _status.value = _status.value.copy(
            isPublicCatalogSynced = true,
            lastSyncedAtMillis = System.currentTimeMillis(),
            lastError = null
        )
    }

    private fun markSynced() {
        _status.value = _status.value.copy(
            isConnected = true,
            isPublicCatalogSynced = true,
            lastSyncedAtMillis = System.currentTimeMillis(),
            lastError = null
        )
    }

    private fun stopPublicListeners() {
        publicRegistrations.forEach { runCatching { it.remove() } }
        publicRegistrations.clear()
    }

    private fun stopPrivateListeners() {
        privateRegistrations.forEach { runCatching { it.remove() } }
        privateRegistrations.clear()
        startedForUid = null
        startedAsAdmin = false
    }

    private fun stopAllListeners() {
        stopPublicListeners()
        stopPrivateListeners()
    }

    private fun recordListenerError(error: Exception, op: FirestoreOperationType, path: String) {
        val diagnostic = buildFirestoreErrorJson(error, op, path)
        Log.e(TAG, "Firestore listener error: $diagnostic", error)
        _status.value = _status.value.copy(lastError = error.localizedMessage ?: "Cloud sync error")
    }

    private fun <T> handleFirestoreError(
        error: Exception,
        operationType: FirestoreOperationType,
        path: String?
    ): Result<T> {
        val json = buildFirestoreErrorJson(error, operationType, path)
        Log.e(TAG, "Firestore Error: $json", error)
        _status.value = _status.value.copy(lastError = error.localizedMessage ?: "Cloud sync failed")
        return Result.failure(RuntimeException(json, error))
    }

    private fun buildFirestoreErrorJson(
        error: Exception,
        operationType: FirestoreOperationType,
        path: String?
    ): String {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        val providerArray = JSONArray()
        user?.providerData?.forEach { info ->
            providerArray.put(
                JSONObject().apply {
                    put("providerId", info.providerId)
                    put("displayName", info.displayName)
                    put("email", info.email)
                    put("photoUrl", info.photoUrl?.toString())
                }
            )
        }
        return JSONObject().apply {
            put("error", error.message ?: "Unknown Firestore error")
            put("operationType", operationType.name.lowercase())
            put("path", path)
            put("authInfo", JSONObject().apply {
                put("userId", user?.uid)
                put("email", user?.email)
                put("emailVerified", user?.isEmailVerified)
                put("isAnonymous", user?.isAnonymous)
                put("providerInfo", providerArray)
            })
        }.toString()
    }

    companion object {
        private const val TAG = "FirestoreCloudSync"
    }
}
