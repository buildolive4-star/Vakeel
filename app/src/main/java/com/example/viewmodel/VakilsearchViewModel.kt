package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountRole
import com.example.data.ActiveSession
import com.example.data.AppContentConfig
import com.example.data.AppPricingConfig
import com.example.data.BroadcastNotificationEntity
import com.example.data.CaCsServiceItem
import com.example.data.ClientReview
import com.example.data.CloudSyncStatus
import com.example.data.ComplianceTask
import com.example.data.CourtLevel
import com.example.data.DirectoryAdvocate
import com.example.data.DynamicResourceEntity
import com.example.data.EciSearchRequest
import com.example.data.EciSearchResultItem
import com.example.data.EsahayakArticleItem
import com.example.data.EsahayakCertificateResult
import com.example.data.EsahayakJurisdictionItem
import com.example.data.EsahayakOrderRecord
import com.example.data.EsahayakStampInput
import com.example.data.EsahayakStampRecord
import com.example.data.EsahayakStateAvailability
import com.example.data.EsahayakValidationResult
import com.example.data.EsahayakWalletStatus
import com.example.data.ExpertConsultation
import com.example.data.ExpertRole
import com.example.data.ExpertSpecialist
import com.example.data.GoogleSignInHelper
import com.example.data.LegalServiceItem
import com.example.data.ManagedServiceEntity
import com.example.data.ProfessionalProfileEntity
import com.example.data.RentAgreementApiRequest
import com.example.data.ServiceApplication
import com.example.data.ServiceCategory
import com.example.data.ServicePlan
import com.example.data.TrackedCaseEntity
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.UserProfile
import com.example.data.VakilsearchAssetLoader
import com.example.data.VakilsearchRepository
import com.example.data.VerificationStatus
import com.example.data.VisitingCardEntity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VakilsearchViewModel(
    private val repository: VakilsearchRepository,
    private val appContext: Context
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _feedback = MutableSharedFlow<String>(extraBufferCapacity = 6)
    val feedback: SharedFlow<String> = _feedback.asSharedFlow()

    private val _caCsCatalog = MutableStateFlow<List<CaCsServiceItem>>(emptyList())
    val caCsCatalog: StateFlow<List<CaCsServiceItem>> = _caCsCatalog.asStateFlow()

    private val _directoryAdvocates = MutableStateFlow<List<DirectoryAdvocate>>(emptyList())
    val directoryAdvocates: StateFlow<List<DirectoryAdvocate>> = _directoryAdvocates.asStateFlow()

    private val _eciSearchResults = MutableStateFlow<List<EciSearchResultItem>>(emptyList())
    val eciSearchResults: StateFlow<List<EciSearchResultItem>> = _eciSearchResults.asStateFlow()

    private val _eciLastMessage = MutableStateFlow<String?>(null)
    val eciLastMessage: StateFlow<String?> = _eciLastMessage.asStateFlow()

    private val _esahayakState = MutableStateFlow(EsahayakStampUiState())
    val esahayakState: StateFlow<EsahayakStampUiState> = _esahayakState.asStateFlow()

    val cloudSyncStatus: StateFlow<CloudSyncStatus> =
        repository.observeCloudSyncStatus()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = CloudSyncStatus()
            )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            repository.startCloudSync()
        }
        viewModelScope.launch {
            _caCsCatalog.value = VakilsearchAssetLoader.loadCaCsCatalog(appContext)
        }
        viewModelScope.launch {
            _directoryAdvocates.value = VakilsearchAssetLoader.loadDirectoryAdvocates(appContext)
        }
    }

    override fun onCleared() {
        repository.stopCloudSync()
        super.onCleared()
    }

    fun refreshCloudSyncAndPushCatalog(pushAdminCatalog: Boolean = false) {
        viewModelScope.launch {
            _busy.value = true
            repository.refreshCloudSync()
            if (pushAdminCatalog) {
                val res = repository.pushAllLocalAdminCatalogToCloud()
                _busy.value = false
                res.fold(
                    onSuccess = { count ->
                        _feedback.tryEmit("Live Cloud Sync complete! $count items synced to User App.")
                    },
                    onFailure = { err ->
                        _feedback.tryEmit(err.message ?: "Cloud push requires Main Admin Google Sign-In.")
                    }
                )
            } else {
                _busy.value = false
                _feedback.tryEmit("Synced latest live updates from VakeelDesk Cloud.")
            }
        }
    }

    val activeSessionState: StateFlow<UiState<ActiveSession?>> =
        repository.observeActiveSession()
            .map<ActiveSession?, UiState<ActiveSession?>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load session"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val hasAdminAccount: StateFlow<Boolean> =
        repository.observeHasAdminAccount()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = false
            )

    val adminAccounts: StateFlow<List<UserAccount>> =
        repository.observeAdminAccounts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val savedGoogleAccounts: StateFlow<List<UserAccount>> =
        repository.observeGoogleAccounts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val pricingConfig: StateFlow<AppPricingConfig> =
        repository.observePricingConfig()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = AppPricingConfig()
            )

    val contentConfig: StateFlow<AppContentConfig> =
        repository.observeContentConfig()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = AppContentConfig()
            )

    val dynamicResources: StateFlow<List<DynamicResourceEntity>> =
        repository.observeDynamicResources()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val broadcastNotifications: StateFlow<List<BroadcastNotificationEntity>> =
        repository.observeBroadcastNotifications()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val visitingCards: StateFlow<List<VisitingCardEntity>> =
        repository.observeVisitingCards()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val activeServices: StateFlow<List<LegalServiceItem>> =
        repository.observeActiveServices()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val allManagedServices: StateFlow<List<ManagedServiceEntity>> =
        repository.observeAllManagedServiceEntities()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val approvedExperts: StateFlow<List<ExpertSpecialist>> =
        repository.observeApprovedExperts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val allProfessionals: StateFlow<List<ProfessionalProfileEntity>> =
        repository.observeAllProfessionals()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val currentProfessionalProfile: StateFlow<ProfessionalProfileEntity?> =
        repository.observeActiveSession()
            .flatMapLatest { session ->
                val accId = session?.accountId
                if (accId != null && session.role == "PROFESSIONAL") {
                    repository.observeProfessionalForAccount(accId)
                } else {
                    flowOf(null)
                }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = null
            )

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile()
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load profile"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val applicationsState: StateFlow<UiState<List<ServiceApplication>>> =
        repository.observeApplications()
            .map<List<ServiceApplication>, UiState<List<ServiceApplication>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load applications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val consultationsState: StateFlow<UiState<List<ExpertConsultation>>> =
        repository.observeConsultations()
            .map<List<ExpertConsultation>, UiState<List<ExpertConsultation>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load consultations"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val compliancesState: StateFlow<UiState<List<ComplianceTask>>> =
        repository.observeCompliances()
            .map<List<ComplianceTask>, UiState<List<ComplianceTask>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load compliance tasks"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    val reviews: StateFlow<List<ClientReview>> =
        repository.observeReviews()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = emptyList()
            )

    val trackedCasesState: StateFlow<UiState<List<TrackedCaseEntity>>> =
        repository.observeTrackedCases()
            .map<List<TrackedCaseEntity>, UiState<List<TrackedCaseEntity>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(UiState.Error(error.localizedMessage ?: "Failed to load tracked cases"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    // --- AUTH ACTIONS ---
    fun login(email: String, password: String, onError: (String) -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.login(email, password)
            _busy.value = false
            result.fold(
                onSuccess = { session ->
                    _feedback.tryEmit("Welcome back, ${session.displayName}")
                },
                onFailure = { err ->
                    onError(err.message ?: "Sign in failed")
                }
            )
        }
    }

    fun registerClient(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.registerClient(fullName, email, phone, password)
            _busy.value = false
            result.fold(
                onSuccess = { session ->
                    _feedback.tryEmit("VakeelDesk account created for ${session.displayName}")
                },
                onFailure = { err -> onError(err.message ?: "Registration failed") }
            )
        }
    }

    fun registerProfessional(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        expertRole: ExpertRole,
        licenseNumber: String,
        credentials: String,
        experienceYears: Int,
        practiceArea: String,
        city: String,
        languages: String,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.registerProfessional(
                fullName = fullName,
                email = email,
                phone = phone,
                password = password,
                expertRole = expertRole,
                licenseNumber = licenseNumber,
                credentials = credentials,
                experienceYears = experienceYears,
                practiceArea = practiceArea,
                city = city,
                languages = languages
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Registered! Your ADV/CA/CS profile is submitted for Admin verification.")
                },
                onFailure = { err -> onError(err.message ?: "Registration failed") }
            )
        }
    }

    fun claimFirstAdmin(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.claimFirstAdmin(fullName, email, phone, password)
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Main Admin activated! You can now manage pricing, experts & Co-Admins.")
                },
                onFailure = { err -> onError(err.message ?: "Main Admin setup failed") }
            )
        }
    }

    fun signInWithGoogle(
        fullName: String,
        email: String,
        preferredRole: AccountRole = AccountRole.CLIENT,
        phone: String = "",
        expertRole: ExpertRole = ExpertRole.LAWYER,
        licenseNumber: String = "",
        city: String = "Delhi NCR",
        verifiedByGoogle: Boolean = false,
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.signInWithGoogleAccount(
                fullName = fullName,
                email = email,
                preferredRole = preferredRole,
                phone = phone,
                expertRole = expertRole,
                licenseNumber = licenseNumber,
                city = city,
                verifiedByGoogle = verifiedByGoogle
            )
            _busy.value = false
            result.fold(
                onSuccess = { session ->
                    if (verifiedByGoogle) {
                        repository.refreshCloudSync()
                    }
                    val roleNote = when (AccountRole.fromKey(session.role)) {
                        AccountRole.ADMIN -> "Signed in directly as Main Admin (${session.displayName}) • Live Cloud Sync Active"
                        AccountRole.PROFESSIONAL -> "Signed in with Google as ${session.displayName} (Partner)"
                        else -> "Signed in with Google as ${session.displayName} • Live Cloud Sync Active"
                    }
                    _feedback.tryEmit(roleNote)
                },
                onFailure = { err -> onError(err.message ?: "Google sign-in failed") }
            )
        }
    }

    fun adminCreateCoAdmin(
        fullName: String,
        password: String,
        email: String = "",
        phone: String = "",
        onError: (String) -> Unit = {},
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.createCoAdmin(fullName, password, email, phone)
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Co-Admin '${fullName.trim()}' created successfully.")
                    onSuccess()
                },
                onFailure = { err -> onError(err.message ?: "Could not create Co-Admin") }
            )
        }
    }

    fun adminDeleteCoAdmin(accountId: String) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.deleteCoAdmin(accountId)
            _busy.value = false
            result.fold(
                onSuccess = { _feedback.tryEmit("Co-Admin access removed.") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not remove Co-Admin") }
            )
        }
    }

    fun continueAsGuest() {
        viewModelScope.launch {
            repository.continueAsGuest()
        }
    }

    fun logout() {
        viewModelScope.launch {
            GoogleSignInHelper.clearCredentialStateSafely(appContext)
            repository.logout()
            _feedback.tryEmit("Signed out of VakeelDesk")
        }
    }

    // --- ADMIN ACTIONS ---
    fun adminUpdateService(
        id: String,
        title: String,
        startingPriceInr: Long,
        standardPriceInr: Long,
        turnaroundLabel: String,
        isActive: Boolean,
        requiredDocsCsv: String = "",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminUpdateService(
                id = id,
                title = title,
                startingPriceInr = startingPriceInr,
                standardPriceInr = standardPriceInr,
                turnaroundLabel = turnaroundLabel,
                isActive = isActive,
                requiredDocsCsv = requiredDocsCsv
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " (Synced live to User App!)" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("Service pricing & documents updated!$syncNote")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Update failed") }
            )
        }
    }

    fun adminAddService(
        title: String,
        subtitle: String,
        category: ServiceCategory,
        startingPriceInr: Long,
        standardPriceInr: Long,
        govtFeeNote: String,
        turnaroundLabel: String,
        requiredDocsCsv: String = "",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminAddService(
                title = title,
                subtitle = subtitle,
                category = category,
                startingPriceInr = startingPriceInr,
                standardPriceInr = standardPriceInr,
                govtFeeNote = govtFeeNote,
                turnaroundLabel = turnaroundLabel,
                requiredDocsCsv = requiredDocsCsv
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " (Live in User App!)" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("New service published!$syncNote")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not add service") }
            )
        }
    }

    fun adminUpdatePricingConfig(
        audioCallFeeInr: Long,
        videoCallFeeInr: Long,
        rentAgreementApiBaseUrl: String,
        courtsApiBaseUrl: String = "",
        courtsApiKey: String = "",
        esahayakStampApiKey: String = "",
        razorpayKeyId: String = "",
        razorpayPaymentLinkUrl: String = ""
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminUpdatePricingConfig(
                audioCallFeeInr = audioCallFeeInr,
                videoCallFeeInr = videoCallFeeInr,
                rentAgreementApiBaseUrl = rentAgreementApiBaseUrl,
                courtsApiBaseUrl = courtsApiBaseUrl,
                courtsApiKey = courtsApiKey,
                esahayakStampApiKey = esahayakStampApiKey,
                razorpayKeyId = razorpayKeyId,
                razorpayPaymentLinkUrl = razorpayPaymentLinkUrl
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " (Synced live to User App!)" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("Callback fees & API config saved!$syncNote")
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Save failed") }
            )
        }
    }

    fun adminSetProfessionalVerification(
        professionalId: String,
        status: VerificationStatus,
        reason: String? = null
    ) {
        viewModelScope.launch {
            val result = repository.adminUpdateProfessionalVerification(professionalId, status, reason)
            result.fold(
                onSuccess = {
                    val label = when (status) {
                        VerificationStatus.APPROVED -> "Verified & approved — now live in Consult!"
                        VerificationStatus.REJECTED -> "Professional application rejected"
                        VerificationStatus.PENDING -> "Moved back to pending review"
                    }
                    _feedback.tryEmit(label)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Action failed") }
            )
        }
    }

    fun adminSetProfessionalTicketVerified(
        professionalId: String,
        isTicketVerified: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.adminUpdateProfessionalTicketVerified(professionalId, isTicketVerified)
            result.fold(
                onSuccess = {
                    val label = if (isTicketVerified) {
                        "Added to Verified Ticket Advocates spotlight"
                    } else {
                        "Removed from Verified Ticket Advocates spotlight"
                    }
                    _feedback.tryEmit(label)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Action failed") }
            )
        }
    }

    fun adminSetProfessionalRecommended(
        professionalId: String,
        isRecommended: Boolean
    ) {
        viewModelScope.launch {
            val result = repository.adminUpdateProfessionalRecommended(professionalId, isRecommended)
            result.fold(
                onSuccess = {
                    val label = if (isRecommended) {
                        "Added to Home Recommended Experts slider"
                    } else {
                        "Removed from Home Recommended Experts slider"
                    }
                    _feedback.tryEmit(label)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Action failed") }
            )
        }
    }

    fun adminSaveExpertProfile(
        id: String? = null,
        name: String,
        role: ExpertRole,
        credentials: String,
        licenseNumber: String,
        experienceYears: Int,
        practiceArea: String,
        languagesCsv: String,
        city: String,
        phone: String,
        email: String,
        chargesLabel: String,
        photoPath: String,
        nextAvailable: String,
        isRecommended: Boolean,
        isTicketVerified: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminSaveExpertProfile(
                id = id,
                name = name,
                role = role,
                credentials = credentials,
                licenseNumber = licenseNumber,
                experienceYears = experienceYears,
                practiceArea = practiceArea,
                languagesCsv = languagesCsv,
                city = city,
                phone = phone,
                email = email,
                chargesLabel = chargesLabel,
                photoPath = photoPath,
                nextAvailable = nextAvailable,
                isRecommended = isRecommended,
                isTicketVerified = isTicketVerified
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Verified Expert profile published!")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not save expert") }
            )
        }
    }

    fun adminDeleteExpertProfile(professionalId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.adminDeleteExpertProfile(professionalId)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Expert profile removed")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun adminDeleteService(serviceId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.adminDeleteService(serviceId)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Service removed")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun adminSaveContentConfig(config: AppContentConfig, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminSaveContentConfig(config)
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " (Synced live to User App!)" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("User app content & banners updated!$syncNote")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Save failed") }
            )
        }
    }

    fun adminSaveDynamicResource(
        id: String? = null,
        resourceType: String,
        title: String,
        subtitle: String,
        badge: String,
        targetUrl: String,
        imagePath: String,
        highlighted: Boolean,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminSaveDynamicResource(
                id = id,
                resourceType = resourceType,
                title = title,
                subtitle = subtitle,
                badge = badge,
                targetUrl = targetUrl,
                imagePath = imagePath,
                highlighted = highlighted
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " (Synced live to User App!)" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("Published to User Panel!$syncNote")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not publish") }
            )
        }
    }

    fun adminDeleteDynamicResource(resourceId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.adminDeleteDynamicResource(resourceId)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Item removed")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun adminSendBroadcastNotification(
        title: String,
        message: String,
        audience: String,
        category: String,
        actionUrl: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.adminSendBroadcastNotification(title, message, audience, category, actionUrl)
            _busy.value = false
            result.fold(
                onSuccess = {
                    val syncNote = if (repository.isCloudConnected()) " & delivered live!" else " (Saved locally — Connect Google to sync live)"
                    _feedback.tryEmit("Broadcast notification sent$syncNote")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Failed to send notification") }
            )
        }
    }

    fun adminDeleteBroadcastNotification(notificationId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.adminDeleteBroadcastNotification(notificationId)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Notification deleted")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun saveVisitingCard(
        id: String? = null,
        fullName: String,
        designation: String,
        enrollmentNumber: String,
        barCouncilOrFirm: String,
        practiceAreas: String,
        experienceYears: Int,
        cityCourt: String,
        chamberAddress: String,
        phone: String,
        whatsapp: String,
        email: String,
        websiteOrPortal: String,
        photoPath: String,
        onSaved: (VisitingCardEntity) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.saveVisitingCard(
                id = id,
                fullName = fullName,
                designation = designation,
                enrollmentNumber = enrollmentNumber,
                barCouncilOrFirm = barCouncilOrFirm,
                practiceAreas = practiceAreas,
                experienceYears = experienceYears,
                cityCourt = cityCourt,
                chamberAddress = chamberAddress,
                phone = phone,
                whatsapp = whatsapp,
                email = email,
                websiteOrPortal = websiteOrPortal,
                photoPath = photoPath
            )
            _busy.value = false
            result.fold(
                onSuccess = { saved ->
                    val syncNote = if (repository.isCloudConnected()) " & synced live!" else " (Saved on device)"
                    _feedback.tryEmit("Digital Visiting Card saved$syncNote")
                    onSaved(saved)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not save visiting card") }
            )
        }
    }

    fun deleteVisitingCard(cardId: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val result = repository.deleteVisitingCard(cardId)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Visiting card deleted")
                    onDone()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    // --- TOP 3 FEATURED SUBMISSIONS ---
    fun submitCourtMarriage(
        brideName: String,
        groomName: String,
        marriageType: String,
        preferredDate: String,
        city: String,
        state: String,
        phone: String,
        notes: String?,
        feeInr: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitCourtMarriage(
                brideName, groomName, marriageType, preferredDate, city, state, phone, notes, feeInr
            )
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("Court Marriage request booked! Tracking ID: $srn")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Booking failed") }
            )
        }
    }

    fun submitRentAgreement(
        landlordName: String,
        tenantName: String,
        propertyAddress: String,
        city: String,
        state: String,
        monthlyRentInr: Long,
        securityDepositInr: Long,
        tenureMonths: Int,
        stampDutyInr: Long,
        phone: String,
        serviceFeeInr: Long,
        extraRequest: RentAgreementApiRequest? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitRentAgreement(
                landlordName, tenantName, propertyAddress, city, state,
                monthlyRentInr, securityDepositInr, tenureMonths, stampDutyInr, phone, serviceFeeInr, extraRequest
            )
            _busy.value = false
            result.fold(
                onSuccess = { (srn, sync) ->
                    val statusTag = if (sync.syncedWithApi) "API Synced" else "Draft Saved"
                    _feedback.tryEmit("Rent Agreement $statusTag • ID: $srn")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Submission failed") }
            )
        }
    }

    fun submitVehicleChallan(
        vehicleNumber: String,
        challanNumber: String?,
        challanType: String,
        estimatedFineInr: Long,
        applicantName: String,
        state: String,
        phone: String,
        notes: String?,
        serviceFeeInr: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitVehicleChallan(
                vehicleNumber, challanNumber, challanType, estimatedFineInr,
                applicantName, state, phone, notes, serviceFeeInr
            )
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("Challan request submitted! Tracking ID: $srn")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Submission failed") }
            )
        }
    }

    // --- STANDARD SERVICE, CONSULTATION & COMPLIANCE ACTIONS ---
    fun submitServiceApplication(
        service: LegalServiceItem,
        plan: ServicePlan,
        businessName: String,
        applicantName: String,
        phone: String,
        state: String,
        notes: String?,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitApplication(
                service = service,
                plan = plan,
                businessName = businessName,
                applicantName = applicantName,
                phone = phone,
                state = state,
                notes = notes
            )
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("Application submitted! Tracking ID: $srn")
                    onSuccess(srn)
                },
                onFailure = { err ->
                    _feedback.tryEmit(err.message ?: "Unable to submit application")
                }
            )
        }
    }

    fun advanceApplicationStage(application: ServiceApplication) {
        val nextStage = when (application.status) {
            "SUBMITTED" -> "DOCS_VERIFICATION"
            "DOCS_VERIFICATION" -> "GOVT_FILING"
            "GOVT_FILING" -> "COMPLETED"
            else -> return
        }
        viewModelScope.launch {
            val result = repository.updateApplicationStatus(application.id, nextStage)
            result.fold(
                onSuccess = { _feedback.tryEmit("Application moved to ${nextStage.replace('_', ' ')}") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Update failed") }
            )
        }
    }

    fun cancelApplication(applicationId: String) {
        viewModelScope.launch {
            val result = repository.updateApplicationStatus(applicationId, "CANCELLED")
            result.fold(
                onSuccess = { _feedback.tryEmit("Application cancelled") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Cancellation failed") }
            )
        }
    }

    fun deleteApplication(applicationId: String) {
        viewModelScope.launch {
            val result = repository.deleteApplication(applicationId)
            result.fold(
                onSuccess = { _feedback.tryEmit("Application removed") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun bookExpertConsultation(
        expert: ExpertSpecialist,
        mode: String,
        scheduledDate: String,
        scheduledSlot: String,
        language: String,
        topicSummary: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.bookConsultation(
                expert = expert,
                mode = mode,
                scheduledDate = scheduledDate,
                scheduledSlot = scheduledSlot,
                language = language,
                topicSummary = topicSummary
            )
            _busy.value = false
            result.fold(
                onSuccess = {
                    val fee = if (mode == "AUDIO") expert.audioFeeInr else expert.videoFeeInr
                    _feedback.tryEmit("${if (mode == "AUDIO") "Audio" else "Video"} Callback (₹$fee) booked with ${expert.name}")
                    onSuccess()
                },
                onFailure = { err ->
                    _feedback.tryEmit(err.message ?: "Booking failed")
                }
            )
        }
    }

    fun updateConsultationStatus(consultationId: String, newStatus: String) {
        viewModelScope.launch {
            val result = repository.updateConsultationStatus(consultationId, newStatus)
            result.fold(
                onSuccess = {
                    val label = if (newStatus == "COMPLETED") "marked completed" else "cancelled"
                    _feedback.tryEmit("Consultation $label")
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Update failed") }
            )
        }
    }

    fun deleteConsultation(consultationId: String) {
        viewModelScope.launch {
            val result = repository.deleteConsultation(consultationId)
            result.fold(
                onSuccess = { _feedback.tryEmit("Consultation booking deleted") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun rescheduleConsultation(consultationId: String, newDate: String, newSlot: String) {
        viewModelScope.launch {
            val result = repository.rescheduleConsultation(consultationId, newDate, newSlot)
            result.fold(
                onSuccess = { _feedback.tryEmit("Rescheduled to $newDate, $newSlot") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Reschedule failed") }
            )
        }
    }

    fun addComplianceTask(
        title: String,
        category: String,
        dueDateLabel: String,
        priority: String,
        notes: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.addComplianceTask(title, category, dueDateLabel, priority, notes)
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Compliance reminder added")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not add task") }
            )
        }
    }

    fun toggleComplianceTask(task: ComplianceTask) {
        viewModelScope.launch {
            val result = repository.toggleComplianceCompleted(task.id, !task.completed)
            result.onFailure { err ->
                _feedback.tryEmit(err.message ?: "Could not update task")
            }
        }
    }

    fun deleteComplianceTask(taskId: String) {
        viewModelScope.launch {
            val result = repository.deleteComplianceTask(taskId)
            result.fold(
                onSuccess = { _feedback.tryEmit("Compliance task deleted") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun saveBusinessProfile(
        fullName: String,
        email: String?,
        phone: String?,
        companyName: String?,
        entityType: String,
        state: String?,
        gstin: String?
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.saveUserProfile(
                fullName = fullName,
                email = email,
                phone = phone,
                companyName = companyName,
                entityType = entityType,
                state = state,
                gstin = gstin
            )
            _busy.value = false
            result.fold(
                onSuccess = { _feedback.tryEmit("Profile saved") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not save profile") }
            )
        }
    }

    fun trackRequestByReference(referenceCode: String, onResult: (ServiceApplication?) -> Unit) {
        viewModelScope.launch {
            val found = repository.findApplicationByReference(referenceCode)
            onResult(found)
        }
    }

    fun acceptClientLead(applicationId: String, advocateName: String) {
        viewModelScope.launch {
            val result = repository.acceptApplicationLead(applicationId, advocateName)
            result.fold(
                onSuccess = { _feedback.tryEmit("Case accepted! Client status moved to Docs Verification.") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not accept case") }
            )
        }
    }

    fun submitCaCsBooking(
        service: CaCsServiceItem,
        clientName: String,
        phone: String,
        city: String,
        attachedDocs: List<String> = emptyList(),
        paymentRef: String = "",
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitCaCsBooking(service, clientName, phone, city, attachedDocs, paymentRef)
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("${service.name} booked! Tracking ID: $srn")
                    onSuccess(srn)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Booking failed") }
            )
        }
    }

    fun submitLawCourseAdmission(
        studentName: String,
        fatherName: String,
        phone: String,
        email: String,
        cityState: String,
        courseName: String,
        qualification: String,
        emiRequired: Boolean,
        hostelRequired: Boolean,
        attachedDocs: List<String>,
        registrationFeeInr: Long,
        paymentRef: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitLawCourseAdmission(
                studentName = studentName,
                fatherName = fatherName,
                phone = phone,
                email = email,
                cityState = cityState,
                courseName = courseName,
                qualification = qualification,
                emiRequired = emiRequired,
                hostelRequired = hostelRequired,
                attachedDocs = attachedDocs,
                registrationFeeInr = registrationFeeInr,
                paymentRef = paymentRef
            )
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("Law Course Registration Confirmed! Admission ID: $srn")
                    onSuccess(srn)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Admission submission failed") }
            )
        }
    }

    fun fetchCourtCaseFromApi(
        courtLevel: CourtLevel,
        cnrOrCaseNumber: String,
        onDone: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.fetchAndTrackCourtCase(courtLevel, cnrOrCaseNumber)
            _busy.value = false
            result.fold(
                onSuccess = { lookup ->
                    _eciSearchResults.value = lookup.results
                    _eciLastMessage.value = lookup.note
                    _feedback.tryEmit(lookup.note)
                    onDone(lookup.note)
                },
                onFailure = { err ->
                    val msg = err.message ?: "Court case lookup failed"
                    _eciLastMessage.value = msg
                    _feedback.tryEmit(msg)
                    onDone(msg)
                }
            )
        }
    }

    fun executeEciSearch(request: EciSearchRequest, onDone: (String) -> Unit = {}) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.executeEciCourtSearch(request, autoTrackFirst = false)
            _busy.value = false
            result.fold(
                onSuccess = { lookup ->
                    _eciSearchResults.value = lookup.results
                    _eciLastMessage.value = lookup.note
                    _feedback.tryEmit(lookup.note)
                    onDone(lookup.note)
                },
                onFailure = { err ->
                    val msg = err.message ?: "E-Courts search failed"
                    _eciLastMessage.value = msg
                    _feedback.tryEmit(msg)
                    onDone(msg)
                }
            )
        }
    }

    fun saveEciResultToTracker(courtLevel: CourtLevel, item: EciSearchResultItem) {
        viewModelScope.launch {
            val result = repository.saveEciResultToTracker(courtLevel, item)
            result.fold(
                onSuccess = { _feedback.tryEmit("Case ${item.caseNumber} added to Case Tracker!") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not save case") }
            )
        }
    }

    fun clearEciSearchResults() {
        _eciSearchResults.value = emptyList()
        _eciLastMessage.value = null
    }

    // --- eSahayak Stamp API v2.1.0 Actions ---
    fun refreshEsahayakDashboard() {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, statusMessage = null, errorMessage = null)
            val walletRes = repository.fetchEsahayakWallet()
            val statesRes = repository.fetchEsahayakStatesAvailability(activeOnly = false)
            val ordersRes = repository.listEsahayakStampOrders()
            val firstErr = walletRes.exceptionOrNull() ?: statesRes.exceptionOrNull() ?: ordersRes.exceptionOrNull()
            _esahayakState.value = _esahayakState.value.copy(
                isLoading = false,
                wallet = walletRes.getOrNull() ?: _esahayakState.value.wallet,
                states = statesRes.getOrNull() ?: _esahayakState.value.states,
                orders = ordersRes.getOrNull() ?: _esahayakState.value.orders,
                errorMessage = firstErr?.message,
                statusMessage = if (firstErr == null) "Connected to eSahayak Stamp API v2.1" else null
            )
        }
    }

    fun loadEsahayakStateCatalog(stateCode: String) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(
                isLoading = true,
                selectedStateCode = stateCode,
                articles = emptyList(),
                districts = emptyList(),
                sros = emptyList(),
                errorMessage = null
            )
            val artRes = repository.fetchEsahayakArticles(stateCode)
            val distRes = repository.fetchEsahayakDistricts(stateCode)
            _esahayakState.value = _esahayakState.value.copy(
                isLoading = false,
                articles = artRes.getOrNull().orEmpty(),
                districts = distRes.getOrNull().orEmpty(),
                errorMessage = artRes.exceptionOrNull()?.message
            )
        }
    }

    fun loadEsahayakSros(stateCode: String, districtCode: String) {
        viewModelScope.launch {
            val res = repository.fetchEsahayakSros(stateCode, districtCode)
            _esahayakState.value = _esahayakState.value.copy(
                sros = res.getOrNull().orEmpty(),
                errorMessage = res.exceptionOrNull()?.message
            )
        }
    }

    fun validateEsahayakOrder(stamp: EsahayakStampInput) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null, statusMessage = null)
            val res = repository.validateEsahayakStampOrder(listOf(stamp))
            res.fold(
                onSuccess = { v ->
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        validation = v,
                        statusMessage = v.rawMessage,
                        errorMessage = null
                    )
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
            )
        }
    }

    fun createEsahayakOrder(
        reference: String,
        stamp: EsahayakStampInput,
        acknowledgeWarnings: Boolean = false
    ) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null, statusMessage = null)
            val res = repository.createEsahayakStampOrder(reference, listOf(stamp), acknowledgeWarnings)
            res.fold(
                onSuccess = { order ->
                    val updatedOrders = listOf(order) + _esahayakState.value.orders.filterNot { it.id == order.id }
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        orders = updatedOrders,
                        validation = null,
                        statusMessage = "Order placed (${order.status}) • ID: ${order.id.take(12)}…"
                    )
                    _feedback.tryEmit("eSahayak e-Stamp Order created!")
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        errorMessage = err.message
                    )
                }
            )
        }
    }

    fun refreshEsahayakOrderStamps(orderId: String) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null)
            val res = repository.listEsahayakOrderStamps(orderId)
            res.fold(
                onSuccess = { stamps ->
                    val map = _esahayakState.value.orderStamps.toMutableMap()
                    map[orderId] = stamps
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        orderStamps = map,
                        statusMessage = "Loaded ${stamps.size} stamp(s) for order."
                    )
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun cancelEsahayakOrder(orderId: String) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null)
            val res = repository.cancelEsahayakStampOrder(orderId)
            res.fold(
                onSuccess = {
                    _feedback.tryEmit("eSahayak stamp order cancelled & hold released.")
                    refreshEsahayakDashboard()
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun simulateEsahayakStamp(orderId: String, stampId: String, outcome: String = "verified") {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null)
            val res = repository.simulateEsahayakSandboxStamp(stampId, outcome)
            res.fold(
                onSuccess = { newStatus ->
                    _feedback.tryEmit("Sandbox stamp simulated > $newStatus")
                    refreshEsahayakOrderStamps(orderId)
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun fetchEsahayakCertificate(
        stampId: String,
        format: String = "pdf",
        onReady: (EsahayakCertificateResult) -> Unit = {}
    ) {
        viewModelScope.launch {
            _esahayakState.value = _esahayakState.value.copy(isLoading = true, errorMessage = null)
            val res = repository.getEsahayakCertificate(stampId, format)
            res.fold(
                onSuccess = { cert ->
                    _esahayakState.value = _esahayakState.value.copy(
                        isLoading = false,
                        lastCertificate = cert,
                        statusMessage = "Certificate ready (${cert.certificateNumber ?: cert.status})"
                    )
                    onReady(cert)
                },
                onFailure = { err ->
                    _esahayakState.value = _esahayakState.value.copy(isLoading = false, errorMessage = err.message)
                }
            )
        }
    }

    fun submitMatchEnquiry(
        fullName: String,
        phone: String,
        city: String,
        category: String,
        mode: String,
        urgency: String,
        description: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitMatchEnquiry(fullName, phone, city, category, mode, urgency, description)
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("Expert match initiated! Tracking ID: $srn (10-min assignment)")
                    onSuccess(srn)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Enquiry failed") }
            )
        }
    }

    fun bookDirectoryAdvocate(
        advocate: DirectoryAdvocate,
        mode: String,
        clientName: String,
        phone: String,
        topicSummary: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.bookDirectoryAdvocateConsultation(advocate, mode, clientName, phone, topicSummary)
            _busy.value = false
            result.fold(
                onSuccess = { msg ->
                    _feedback.tryEmit("$msg! Callback within 15 mins.")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Booking failed") }
            )
        }
    }

    fun submitReview(
        reviewerName: String,
        city: String,
        stars: Int,
        reviewText: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitReview(reviewerName, city, stars, reviewText)
            _busy.value = false
            result.fold(
                onSuccess = {
                    _feedback.tryEmit("Thank you! Your review has been published on VakeelDesk.")
                    onSuccess()
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Review submission failed") }
            )
        }
    }

    fun addTrackedCase(
        caseNumber: String,
        caseTitle: String,
        courtName: String,
        caseType: String,
        currentStatus: String,
        nextHearingDate: String,
        latestUpdate: String
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.addTrackedCase(
                caseNumber, caseTitle, courtName, caseType, currentStatus, nextHearingDate, latestUpdate
            )
            _busy.value = false
            result.fold(
                onSuccess = { _feedback.tryEmit("Case $caseNumber added to Case Tracker!") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not add case") }
            )
        }
    }

    fun updateTrackedCaseHearing(
        trackedCase: TrackedCaseEntity,
        newStatus: String,
        newHearingDate: String,
        updateNote: String
    ) {
        viewModelScope.launch {
            val result = repository.updateTrackedCaseHearing(trackedCase, newStatus, newHearingDate, updateNote)
            result.fold(
                onSuccess = { _feedback.tryEmit("Case ${trackedCase.caseNumber} hearing updated!") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not update case") }
            )
        }
    }

    fun toggleTrackedCaseAlerts(trackedCase: TrackedCaseEntity) {
        viewModelScope.launch {
            val next = !trackedCase.alertsEnabled
            val result = repository.toggleTrackedCaseAlerts(trackedCase.id, next)
            result.fold(
                onSuccess = {
                    _feedback.tryEmit(
                        if (next) "Hearing notifications enabled for ${trackedCase.caseNumber}"
                        else "Hearing notifications muted for ${trackedCase.caseNumber}"
                    )
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not toggle alerts") }
            )
        }
    }

    fun deleteTrackedCase(caseId: String) {
        viewModelScope.launch {
            val result = repository.deleteTrackedCase(caseId)
            result.fold(
                onSuccess = { _feedback.tryEmit("Case removed from tracker") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Delete failed") }
            )
        }
    }

    fun submitEmergencyLegalRequest(
        fullName: String,
        phone: String,
        city: String,
        emergencyType: String,
        details: String,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _busy.value = true
            val result = repository.submitEmergencyLegalRequest(fullName, phone, city, emergencyType, details)
            _busy.value = false
            result.fold(
                onSuccess = { srn ->
                    _feedback.tryEmit("SOS Emergency Logged ($srn)! Priority advocate callback in < 5 mins.")
                    onSuccess(srn)
                },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Emergency submission failed") }
            )
        }
    }

    fun clearAllLocalData() {
        viewModelScope.launch {
            val result = repository.clearAllLocalData()
            result.fold(
                onSuccess = { _feedback.tryEmit("All local workspace data cleared") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Reset failed") }
            )
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5000L
    }
}

data class EsahayakStampUiState(
    val isLoading: Boolean = false,
    val wallet: EsahayakWalletStatus? = null,
    val states: List<EsahayakStateAvailability> = emptyList(),
    val selectedStateCode: String = "DL",
    val articles: List<EsahayakArticleItem> = emptyList(),
    val districts: List<EsahayakJurisdictionItem> = emptyList(),
    val sros: List<EsahayakJurisdictionItem> = emptyList(),
    val validation: EsahayakValidationResult? = null,
    val orders: List<EsahayakOrderRecord> = emptyList(),
    val orderStamps: Map<String, List<EsahayakStampRecord>> = emptyMap(),
    val lastCertificate: EsahayakCertificateResult? = null,
    val statusMessage: String? = null,
    val errorMessage: String? = null
)
