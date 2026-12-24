package com.example.tasklock.ai

enum class AIVerificationStatus {
    VERIFIED,
    NOT_VERIFIED,
    INSUFFICIENT_EVIDENCE
}

data class AIVerificationResult(
    val status: AIVerificationStatus,
    val confidence: Float,
    val message: String
)