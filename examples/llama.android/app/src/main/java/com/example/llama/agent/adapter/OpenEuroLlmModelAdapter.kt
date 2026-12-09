package com.example.llama.agent.adapter

import com.arm.aichat.ThinkingProfile
import com.example.llama.agent.adapter.policy.FamilySemanticPolicy
import com.example.llama.agent.adapter.policy.OpenEuroLlmFamilyPolicy

/**
 * Dedicated isolated model adapter for the OpenEuroLLM / Prelude family.
 * Keeps compute architecture (Qwen3) strictly separated from Prelude's own
 * vocabulary, special tokens, and base/instruct communication protocols.
 */
class OpenEuroLlmModelAdapter : BaseModelAdapter() {
    override val familyName: String = "OpenEuroLLM Prelude"
    override val familyPolicy: FamilySemanticPolicy = OpenEuroLlmFamilyPolicy()

    override fun buildFamilyGuidance(
        toolsEnabled: Boolean,
        thinkingProfile: ThinkingProfile,
        supportsNativeThinkingControl: Boolean
    ): String = ""
}
