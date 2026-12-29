package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiChatTurn
import com.example.data.AiLanguageMode
import com.example.data.AiLegalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class AiAssistantUiState(
    val messages: List<AiChatTurn> = emptyList(),
    val languageMode: AiLanguageMode = AiLanguageMode.AUTO,
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

data class AiDocDraftUiState(
    val generatedText: String = "",
    val isGenerating: Boolean = false,
    val errorMessage: String? = null
)

class AiLegalViewModel(
    private val repository: AiLegalRepository = AiLegalRepository()
) : ViewModel() {

    private val _assistantState = MutableStateFlow(AiAssistantUiState())
    val assistantState: StateFlow<AiAssistantUiState> = _assistantState.asStateFlow()

    private val _docDraftState = MutableStateFlow(AiDocDraftUiState())
    val docDraftState: StateFlow<AiDocDraftUiState> = _docDraftState.asStateFlow()

    private var chatJob: Job? = null
    private var docJob: Job? = null

    fun setLanguageMode(mode: AiLanguageMode) {
        _assistantState.update { it.copy(languageMode = mode) }
    }

    fun clearChat() {
        chatJob?.cancel()
        _assistantState.update {
            it.copy(messages = emptyList(), isGenerating = false, errorMessage = null)
        }
    }

    fun askLegalQuestion(rawQuestion: String) {
        val question = rawQuestion.trim()
        if (question.isEmpty() || _assistantState.value.isGenerating) return

        val historyBefore = _assistantState.value.messages
        val langMode = _assistantState.value.languageMode
        val userTurn = AiChatTurn(
            id = UUID.randomUUID().toString(),
            isUser = true,
            text = question
        )
        val assistantTurnId = UUID.randomUUID().toString()
        val placeholderAssistant = AiChatTurn(
            id = assistantTurnId,
            isUser = false,
            text = "",
            isStreaming = true
        )

        _assistantState.update {
            it.copy(
                messages = it.messages + userTurn + placeholderAssistant,
                isGenerating = true,
                errorMessage = null
            )
        }

        chatJob?.cancel()
        chatJob = viewModelScope.launch {
            try {
                var latestRaw = ""
                repository.streamLegalAnswer(
                    historyTurns = historyBefore,
                    userQuestion = question,
                    languageMode = langMode
                ).collect { chunkedText ->
                    latestRaw = chunkedText
                    val (cleanText, specialist) = AiLegalRepository.parseSpecialistAndCleanText(chunkedText)
                    _assistantState.update { state ->
                        state.copy(
                            messages = state.messages.map { turn ->
                                if (turn.id == assistantTurnId) {
                                    turn.copy(
                                        text = cleanText,
                                        recommendedSpecialist = specialist,
                                        isStreaming = true
                                    )
                                } else turn
                            }
                        )
                    }
                }
                val (finalText, finalSpec) = AiLegalRepository.parseSpecialistAndCleanText(latestRaw)
                _assistantState.update { state ->
                    state.copy(
                        isGenerating = false,
                        messages = state.messages.map { turn ->
                            if (turn.id == assistantTurnId) {
                                turn.copy(
                                    text = finalText,
                                    recommendedSpecialist = finalSpec,
                                    isStreaming = false
                                )
                            } else turn
                        }
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e("AiLegalViewModel", "AI Legal Assistant request failed", e)
                val rawErr = e.localizedMessage.orEmpty()
                val friendlyError = when {
                    rawErr.contains("Default FirebaseApp is not initialized", ignoreCase = true) ->
                        "AI Legal Assistant is temporarily unavailable right now. Please try again shortly or consult a verified advocate directly."
                    rawErr.contains("App Check", ignoreCase = true) ||
                        rawErr.contains("attestation", ignoreCase = true) ->
                        "AI security verification failed ($rawErr). Please install the latest VakeelDesk APK with Google Play Services active and retry."
                    rawErr.isNotBlank() -> rawErr
                    else -> "Could not reach VakeelDesk AI. Check your internet connection and try again."
                }
                _assistantState.update { state ->
                    state.copy(
                        isGenerating = false,
                        errorMessage = friendlyError,
                        messages = state.messages.filterNot { it.id == assistantTurnId && it.text.isBlank() }
                            .map { if (it.id == assistantTurnId) it.copy(isStreaming = false) else it }
                    )
                }
            }
        }
    }

    fun generateDocumentWithAi(
        documentType: String,
        language: String,
        partyOne: String,
        partyTwo: String,
        cityState: String,
        amountOrValue: String,
        effectiveDate: String,
        extraTerms: String
    ) {
        if (_docDraftState.value.isGenerating) return
        _docDraftState.value = AiDocDraftUiState(generatedText = "", isGenerating = true, errorMessage = null)

        docJob?.cancel()
        docJob = viewModelScope.launch {
            try {
                repository.streamLegalDocumentDraft(
                    documentType = documentType,
                    language = language,
                    partyOne = partyOne,
                    partyTwo = partyTwo,
                    cityState = cityState,
                    amountOrValue = amountOrValue,
                    effectiveDate = effectiveDate,
                    extraTerms = extraTerms
                ).collect { streamed ->
                    _docDraftState.update {
                        it.copy(generatedText = streamed, isGenerating = true, errorMessage = null)
                    }
                }
                _docDraftState.update { it.copy(isGenerating = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e("AiLegalViewModel", "AI Document Draft request failed", e)
                val rawErr = e.localizedMessage.orEmpty()
                val friendlyError = when {
                    rawErr.contains("Default FirebaseApp is not initialized", ignoreCase = true) ->
                        "AI Draft Generator is temporarily unavailable right now. You can browse ready templates above or retry shortly."
                    rawErr.contains("App Check", ignoreCase = true) ||
                        rawErr.contains("attestation", ignoreCase = true) ->
                        "AI security verification failed ($rawErr). Please install the latest VakeelDesk APK with Google Play Services active and retry."
                    rawErr.isNotBlank() -> rawErr
                    else -> "Could not generate AI draft. Check internet connectivity and retry."
                }
                _docDraftState.update {
                    it.copy(isGenerating = false, errorMessage = friendlyError)
                }
            }
        }
    }

    fun setDirectDraftText(text: String) {
        docJob?.cancel()
        _docDraftState.value = AiDocDraftUiState(generatedText = text, isGenerating = false, errorMessage = null)
    }

    fun clearDocDraft() {
        docJob?.cancel()
        _docDraftState.value = AiDocDraftUiState()
    }
}
