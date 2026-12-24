package com.example.tasklock.ai

interface AIVerificationEngine {

    fun verify(
        taskName: String,
        taskType: String
    ): AIVerificationResult
}