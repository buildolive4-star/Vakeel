package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ComplianceTask
import com.example.data.ExpertConsultation
import com.example.data.ExpertSpecialist
import com.example.data.LegalServiceItem
import com.example.data.ServiceApplication
import com.example.data.ServicePlan
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.VakilsearchRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class VakilsearchViewModel(
    private val repository: VakilsearchRepository
) : ViewModel() {

    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    private val _feedback = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val feedback: SharedFlow<String> = _feedback.asSharedFlow()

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
                    _feedback.tryEmit("Consultation booked with ${expert.name}")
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
                onSuccess = { _feedback.tryEmit("Business profile saved") },
                onFailure = { err -> _feedback.tryEmit(err.message ?: "Could not save profile") }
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
