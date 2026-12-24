package com.example.ai_roaster.roaster

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerationConfig
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InvalidAPIKeyException
import com.google.firebase.ai.type.PromptBlockedException
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ResponseStoppedException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ServiceDisabledException
import com.google.firebase.ai.type.RequestOptions
import kotlinx.coroutines.delay
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.InetSocketAddress
import java.net.Socket

object Safe {

    fun safeModel(
        modelName: String,
        systemInstruction: Content? = null,
        generationConfig: GenerationConfig? = null
    ): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = modelName,
            systemInstruction = systemInstruction,
            generationConfig = generationConfig,
            requestOptions = RequestOptions(30000L)
        )

    suspend fun checkNetwork() = withContext(Dispatchers.IO) {
        try {
            val socket = Socket()
            socket.connect(InetSocketAddress("8.8.8.8", 53), 1500)
            socket.close()
        } catch (e: Exception) {
            throw IOException("Offline")
        }
    }

    sealed interface AiError {
        val message: String
        val retry: Boolean
    }
    data class Temporary(override val message: String) : AiError { override val retry = true }
    data class Permanent(override val message: String) : AiError { override val retry = false }

    fun Throwable.toAiError(): AiError = when {
        this is IOException || cause is IOException ->
            Temporary("No internet. Connect and tap Retry.")
        this is QuotaExceededException -> Temporary("Too many people are using this right now. Trying again…")
        this is ServerException -> Temporary("The AI is busy. Trying again…")
        this is RequestTimeoutException -> Temporary("This is taking too long. Check your internet.")
        this is PromptBlockedException -> Permanent("That request was blocked. Try different words.")
        this is ResponseStoppedException -> Permanent("The AI stopped before finishing. Try again.")
        this is InvalidAPIKeyException || this is ServiceDisabledException ->
            Permanent("The app isn't set up correctly. Please update it.")
        else -> Permanent("Something went wrong. Tap Retry.")
    }

    suspend fun <T> withRetry(times: Int = 3, block: suspend () -> T): T {
        var wait = 1_000L
        repeat(times - 1) {
            try {
                return block()
            } catch (e: Throwable) {
                if (e is CancellationException || !e.toAiError().retry) throw e
                delay((wait + Random.nextLong(250)).milliseconds)
                wait *= 2
            }
        }
        return block()
    }
}
