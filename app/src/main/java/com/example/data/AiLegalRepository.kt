package com.example.data

import android.util.Log
import com.example.BuildConfig
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

enum class AiLanguageMode(val label: String, val instructionHint: String) {
    AUTO("Auto (हिंदी / EN)", "Reply in the exact same language as the user's question (Hindi Devanagari if they ask in Hindi, Hinglish if they ask in Hinglish, or English if they ask in English)."),
    HINDI("हिंदी", "Reply clearly and politely in natural Hindi (Devanagari script) with simple everyday legal terms."),
    ENGLISH("English", "Reply clearly and professionally in concise Indian English.")
}

enum class RecommendedSpecialist(val tag: String, val title: String, val subtitle: String, val ctaLabel: String) {
    ADVOCATE("ADVOCATE", "Bar-Verified Advocate", "Consult a specialist advocate for court strategy & notices", "Find Advocate"),
    CA("CA", "Chartered Accountant (CA)", "GST, Income Tax, Audit & Business compliance", "Consult CA"),
    CS("CS", "Company Secretary (CS)", "MCA, ROC, Company Incorporation & Board filings", "Consult CS"),
    COURT_MARRIAGE("COURT_MARRIAGE", "Court Marriage Desk", "Arya Samaj, Nikah, Special Marriage Act & Tatkal (₹101)", "Open Marriage Desk"),
    RENT_AGREEMENT("RENT_AGREEMENT", "Rent Agreement Desk", "E-Stamp Rent Agreement for Delhi NCR & UP (₹499)", "Draft Rent Agreement"),
    CHALLAN("CHALLAN", "Vehicle & Challan Desk", "E-Court, Lok Adalat & Virtual Court settlement (₹299+)", "Settle Challan"),
    EMERGENCY("EMERGENCY", "Emergency Legal Help", "Priority Advocate Callback & Indian Govt Helplines", "Emergency Help")
}

data class AiChatTurn(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val recommendedSpecialist: RecommendedSpecialist? = null,
    val isStreaming: Boolean = false
)

/**
 * Firebase AI Logic (Gemini) repository for VakeelDesk's AI Legal Assistant
 * and AI Legal Document Drafting engine, with automatic fallback to the
 * GitHub-injected GEMINI_API_KEY (BuildConfig.GEMINI_API_KEY) when Firebase
 * AI Logic is unavailable on sideloaded builds.
 */
class AiLegalRepository {

    companion object {
        private const val TAG = "AiLegalRepository"
        private const val PRIMARY_MODEL = "gemini-4-hydrogen"
        private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"
        private val DIRECT_REST_MODELS = listOf("gemini-2.5-flash", "gemini-2.0-flash")
        private const val PRIMARY_TIMEOUT_MS = 25_000L
        private const val FALLBACK_TIMEOUT_MS = 35_000L

        private val ASSISTANT_SYSTEM_INSTRUCTION = """
            You are VakeelDesk AI Legal Assistant, an expert Indian legal information & guidance assistant.
            Capabilities:
            1. Answer legal questions clearly under Indian law (Bharatiya Nyaya Sanhita / BNS, BNSS, CPC, Family Law, Property & Rent Law, Consumer Protection Act, Motor Vehicles Act, Tax/GST/Company Law).
            2. Explain step-by-step legal procedures in simple, structured bullet points (Documents needed, Where to file, Typical timeline, Rights & precautions).
            3. Recommend the single best specialist desk for the user's situation.
            4. Keep responses concise, structured, practical, and easy to read on a mobile screen.
            5. Include a brief 1-line reminder that this is legal information and a verified Advocate/CA/CS should review formal filings.
            6. At the VERY END of your response, on a new line, output EXACTLY one machine tag choosing the single most relevant specialist:
               [SPECIALIST: ADVOCATE] or [SPECIALIST: CA] or [SPECIALIST: CS] or [SPECIALIST: COURT_MARRIAGE] or [SPECIALIST: RENT_AGREEMENT] or [SPECIALIST: CHALLAN] or [SPECIALIST: EMERGENCY]
        """.trimIndent()

        private val DOC_GENERATOR_SYSTEM_INSTRUCTION = """
            You are a senior Indian legal draftsman for VakeelDesk.
            Draft clean, legally structured, ready-to-review Indian legal documents (Rent Agreement, Affidavit, Power of Attorney, Legal Notice, NDA, or General Agreement) using the exact party names, dates, amounts, city/state, and terms provided.
            Format with clear numbered clauses, headings, execution/signature blocks, and witness lines.
            Do NOT invent fake Aadhaar/PAN numbers; use [To Be Filled] placeholders where details are missing.
            Output plain, clean text suitable for copying, printing, or sharing via WhatsApp/Email (avoid markdown code fences).
        """.trimIndent()

        private val SPECIALIST_TAG_REGEX = Regex("""\[SPECIALIST:\s*([A-Z_]+)\s*\]""")

        fun parseSpecialistAndCleanText(raw: String): Pair<String, RecommendedSpecialist?> {
            val match = SPECIALIST_TAG_REGEX.find(raw)
            val specialist = match?.groupValues?.getOrNull(1)?.let { tag ->
                RecommendedSpecialist.entries.firstOrNull { it.tag == tag }
            }
            val cleaned = raw.replace(SPECIALIST_TAG_REGEX, "").trimEnd()
            return cleaned to specialist
        }

        private fun resolveDirectGeminiApiKey(): String {
            val raw = BuildConfig.GEMINI_API_KEY.trim()
            if (raw.isEmpty() || raw.startsWith("YOUR_", ignoreCase = true)) return ""
            return raw
        }
    }

    private val primaryChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                temperature = 0.45f
                maxOutputTokens = 1400
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content { text(ASSISTANT_SYSTEM_INSTRUCTION) }
        )
    }

    private val fallbackChatModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                temperature = 0.45f
                maxOutputTokens = 1400
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(ASSISTANT_SYSTEM_INSTRUCTION) }
        )
    }

    private val primaryDocModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = PRIMARY_MODEL,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.LOW
                }
            },
            systemInstruction = content { text(DOC_GENERATOR_SYSTEM_INSTRUCTION) }
        )
    }

    private val fallbackDocModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = FALLBACK_MODEL,
            generationConfig = generationConfig {
                temperature = 0.35f
                maxOutputTokens = 2048
                thinkingConfig = thinkingConfig {
                    thinkingLevel = ThinkingLevel.MINIMAL
                }
            },
            systemInstruction = content { text(DOC_GENERATOR_SYSTEM_INSTRUCTION) }
        )
    }

    private fun shouldFallbackFirebaseModel(error: Throwable): Boolean = when (error) {
        is TimeoutCancellationException,
        is RequestTimeoutException,
        is QuotaExceededException -> true
        is ServerException -> {
            val msg = error.message.orEmpty()
            msg.contains("429") || msg.contains("503") || msg.contains("504") ||
                msg.contains("overloaded", ignoreCase = true) ||
                msg.contains("unavailable", ignoreCase = true)
        }
        else -> false
    }

    /**
     * Calls Google's Generative Language REST API directly using the GitHub-injected
     * GEMINI_API_KEY via the x-goog-api-key header (never exposing the key in URLs).
     */
    private suspend fun callDirectGeminiRest(
        apiKey: String,
        systemInstruction: String,
        historyTurns: List<AiChatTurn>,
        prompt: String,
        temperature: Double,
        maxOutputTokens: Int
    ): String = withContext(Dispatchers.IO) {
        var lastError: Throwable? = null
        val contentsArray = JSONArray().apply {
            historyTurns
                .filter { !it.isStreaming && it.text.isNotBlank() }
                .takeLast(8)
                .forEach { turn ->
                    put(
                        JSONObject().apply {
                            put("role", if (turn.isUser) "user" else "model")
                            put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
                        }
                    )
                }
            put(
                JSONObject().apply {
                    put("role", "user")
                    put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                }
            )
        }

        val bodyJson = JSONObject().apply {
            put(
                "system_instruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            put("contents", contentsArray)
            put(
                "generationConfig",
                JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxOutputTokens)
                }
            )
        }.toString()

        for (model in DIRECT_REST_MODELS) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 35_000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                    setRequestProperty("x-goog-api-key", apiKey)
                }
                OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(bodyJson)
                    writer.flush()
                }
                val code = conn.responseCode
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val rawResponse = stream?.let { s ->
                    BufferedReader(InputStreamReader(s, Charsets.UTF_8)).use { it.readText() }
                }.orEmpty()
                conn.disconnect()

                if (code !in 200..299) {
                    val errMsg = runCatching {
                        JSONObject(rawResponse).optJSONObject("error")?.optString("message").orEmpty()
                    }.getOrDefault("")
                    throw IllegalStateException("Gemini API HTTP $code: ${errMsg.ifBlank { rawResponse.take(180) }}")
                }

                val parsed = JSONObject(rawResponse)
                val candidates = parsed.optJSONArray("candidates")
                val firstParts = candidates?.optJSONObject(0)
                    ?.optJSONObject("content")
                    ?.optJSONArray("parts")
                val textOut = buildString {
                    if (firstParts != null) {
                        for (i in 0 until firstParts.length()) {
                            append(firstParts.optJSONObject(i)?.optString("text").orEmpty())
                        }
                    }
                }.trim()
                if (textOut.isBlank()) {
                    throw IllegalStateException("Gemini API returned empty text for model $model.")
                }
                return@withContext textOut
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.w(TAG, "Direct Gemini REST call failed for $model: ${e.message}")
                lastError = e
            }
        }
        throw (lastError ?: IllegalStateException("Direct Gemini API request failed."))
    }

    /**
     * Streams a multi-turn legal assistant response via Firebase AI Logic with automatic
     * failover to secondary Firebase model and then direct GEMINI_API_KEY REST if configured.
     */
    fun streamLegalAnswer(
        historyTurns: List<AiChatTurn>,
        userQuestion: String,
        languageMode: AiLanguageMode
    ): Flow<String> = flow {
        val recentHistory: List<Content> = historyTurns
            .filter { !it.isStreaming && it.text.isNotBlank() }
            .takeLast(8)
            .map { turn ->
                content(role = if (turn.isUser) "user" else "model") {
                    text(turn.text)
                }
            }

        val prompt = buildString {
            appendLine("Language preference: ${languageMode.instructionHint}")
            appendLine()
            append("User legal query: ${userQuestion.trim()}")
        }

        val accumulated = StringBuilder()
        var firebaseError: Throwable? = null
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryChatModel.startChat(history = recentHistory)
                chat.sendMessageStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isEmpty()) {
                throw IllegalStateException("Empty response from primary AI model")
            }
            return@flow
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                firebaseError = e
            } else {
                throw e
            }
        } catch (e: Throwable) {
            firebaseError = e
        }

        if (shouldFallbackFirebaseModel(firebaseError)) {
            try {
                accumulated.clear()
                streamWithFallback(recentHistory, prompt, accumulated) { emit(it) }
                return@flow
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    firebaseError = e
                } else {
                    throw e
                }
            } catch (e: Throwable) {
                firebaseError = e
            }
        }

        val apiKey = resolveDirectGeminiApiKey()
        if (apiKey.isNotEmpty()) {
            Log.i(TAG, "Falling back to direct GEMINI_API_KEY REST call after Firebase AI error: ${firebaseError.message}")
            val directText = callDirectGeminiRest(
                apiKey = apiKey,
                systemInstruction = ASSISTANT_SYSTEM_INSTRUCTION,
                historyTurns = historyTurns,
                prompt = prompt,
                temperature = 0.45,
                maxOutputTokens = 1400
            )
            emit(directText)
        } else {
            throw firebaseError
        }
    }

    private suspend fun streamWithFallback(
        history: List<Content>,
        prompt: String,
        accumulated: StringBuilder,
        emitChunk: suspend (String) -> Unit
    ) {
        withTimeout(FALLBACK_TIMEOUT_MS) {
            val chat = fallbackChatModel.startChat(history = history)
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emitChunk(accumulated.toString())
                }
            }
        }
        if (accumulated.isEmpty()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }
    }

    /**
     * Streams a tailored Indian legal document draft using Firebase AI Logic with
     * automatic failover to secondary Firebase model and direct GEMINI_API_KEY REST.
     */
    fun streamLegalDocumentDraft(
        documentType: String,
        language: String,
        partyOne: String,
        partyTwo: String,
        cityState: String,
        amountOrValue: String,
        effectiveDate: String,
        extraTerms: String
    ): Flow<String> = flow {
        val prompt = buildString {
            appendLine("Draft a complete, legally structured Indian $documentType in $language.")
            appendLine("First Party / Disclosing / Landlord / Sender: $partyOne")
            if (partyTwo.isNotBlank()) {
                appendLine("Second Party / Receiving / Tenant / Recipient: $partyTwo")
            }
            appendLine("City & State / Jurisdiction: $cityState")
            if (amountOrValue.isNotBlank()) {
                appendLine("Amount / Rent / Consideration / Claim Value: $amountOrValue")
            }
            appendLine("Effective Date / Date of Execution: $effectiveDate")
            if (extraTerms.isNotBlank()) {
                appendLine("Specific Facts, Purpose & Custom Clauses: $extraTerms")
            }
            appendLine()
            append("Include proper Indian legal recital, numbered clauses, governing law/jurisdiction, execution block, and 2 witness signature lines.")
        }

        val accumulated = StringBuilder()
        var firebaseError: Throwable? = null
        try {
            withTimeout(PRIMARY_TIMEOUT_MS) {
                primaryDocModel.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        emit(accumulated.toString())
                    }
                }
            }
            if (accumulated.isEmpty()) {
                throw IllegalStateException("Empty document draft returned")
            }
            return@flow
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                firebaseError = e
            } else {
                throw e
            }
        } catch (e: Throwable) {
            firebaseError = e
        }

        if (shouldFallbackFirebaseModel(firebaseError)) {
            try {
                accumulated.clear()
                withTimeout(FALLBACK_TIMEOUT_MS) {
                    fallbackDocModel.generateContentStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            emit(accumulated.toString())
                        }
                    }
                }
                if (accumulated.isNotEmpty()) return@flow
            } catch (e: CancellationException) {
                if (e is TimeoutCancellationException) {
                    firebaseError = e
                } else {
                    throw e
                }
            } catch (e: Throwable) {
                firebaseError = e
            }
        }

        val apiKey = resolveDirectGeminiApiKey()
        if (apiKey.isNotEmpty()) {
            Log.i(TAG, "Falling back to direct GEMINI_API_KEY REST call for doc draft after Firebase AI error: ${firebaseError.message}")
            val directDraft = callDirectGeminiRest(
                apiKey = apiKey,
                systemInstruction = DOC_GENERATOR_SYSTEM_INSTRUCTION,
                historyTurns = emptyList(),
                prompt = prompt,
                temperature = 0.35,
                maxOutputTokens = 2048
            )
            emit(directDraft)
        } else {
            throw firebaseError
        }
    }
}
