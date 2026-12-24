package com.example.tasklock.ai

class BasicAIVerificationEngine : AIVerificationEngine {

    override fun verify(
        taskName: String,
        taskType: String
    ): AIVerificationResult {

        return AIVerificationResult(
            status = AIVerificationStatus.INSUFFICIENT_EVIDENCE,
            confidence = 0f,
            message = "AI verification has not collected enough evidence."
        )
    }
}