package com.example.day1_challenge.day4

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.example.day1_challenge.day4.Prompts.Style
import com.example.day1_challenge.day7.Safe

data class RoastUiState(
    val selectedStyle: Style = Style.EXAMPLES,
    val roast: String? = null,
    val fix: String? = null,
    val score: Int? = null,
    val plainReply: String? = null,
    val isStreaming: Boolean = false,
    val error: String? = null
)

class RoastViewModel : ViewModel() {
    private val models = mapOf(
        Style.PLAIN to Prompts.modelFor(Style.PLAIN),
        Style.PERSONA to Prompts.modelFor(Style.PERSONA),
        Style.EXAMPLES to Prompts.modelFor(Style.EXAMPLES)
    )

    private val _uiState = MutableStateFlow(RoastUiState())
    val uiState = _uiState.asStateFlow()

    fun updateStyle(style: Style) {
        _uiState.value = _uiState.value.copy(selectedStyle = style)
    }

    fun roastCode(code: String) {
        if (code.isBlank()) return
        val style = _uiState.value.selectedStyle
        val model = models[style] ?: return

        _uiState.value = _uiState.value.copy(
            isStreaming = true,
            roast = null,
            fix = null,
            score = null,
            plainReply = null,
            error = null
        )

        val prompt = if (style != Style.EXAMPLES) {
            "$code\n\n(Please rate this out of 10 and include 'Score: X/10' in your response)"
        } else {
            code
        }

        viewModelScope.launch {
            try {
                var fullReply = ""
                Safe.withRetry {
                    Safe.checkNetwork()
                    if (fullReply.isNotEmpty()) {
                        return@withRetry
                    }
                    model.generateContentStream(prompt).collect { chunk ->
                        val text = chunk.text.orEmpty()
                        if (text.isNotEmpty()) {
                            fullReply += text
                            parseReply(fullReply)
                        }
                    }
                }
            } catch (e: Exception) {
                val aiError = with(Safe) { e.toAiError() }
                _uiState.value = _uiState.value.copy(error = aiError.message)
            } finally {
                _uiState.value = _uiState.value.copy(isStreaming = false)
            }
        }
    }

    private fun parseReply(fullReply: String) {
        val roastIdx = fullReply.indexOf("Roast:")
        val fixIdx = fullReply.indexOf("Fix:")
        val scoreIdx = fullReply.indexOf("Score:")

        var parsedScore: Int? = null
        if (scoreIdx != -1) {
            val scoreStr = fullReply.substring(scoreIdx + 6).trim().takeWhile { it.isDigit() }
            parsedScore = scoreStr.toIntOrNull()
        } else {
            val match = Regex("(\\d+)/10").find(fullReply)
            if (match != null) {
                parsedScore = match.groupValues[1].toIntOrNull()
            }
        }

        if (roastIdx != -1 && fixIdx != -1) {
            val roastEnd = fixIdx
            val fixEnd = if (scoreIdx != -1 && scoreIdx > fixIdx) scoreIdx else fullReply.length

            val roast = fullReply.substring(roastIdx + 6, roastEnd).trim()
            val fix = fullReply.substring(fixIdx + 4, fixEnd).trim()

            _uiState.value = _uiState.value.copy(
                roast = roast,
                fix = fix,
                score = parsedScore,
                plainReply = null
            )
        } else {
            _uiState.value = _uiState.value.copy(
                plainReply = fullReply,
                roast = null,
                fix = null,
                score = parsedScore
            )
        }
    }
}