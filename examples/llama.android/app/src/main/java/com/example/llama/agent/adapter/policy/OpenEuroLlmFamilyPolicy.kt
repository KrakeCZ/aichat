package com.example.llama.agent.adapter.policy

import com.example.llama.agent.adapter.CapabilitySource
import com.example.llama.agent.adapter.CoTTagCatalog
import com.example.llama.agent.adapter.CoTTagSpec
import com.example.llama.agent.adapter.EffortMechanism
import com.example.llama.agent.adapter.ModelFamily
import com.example.llama.agent.adapter.ModelIdentityProfile

/**
 * Semantic policy for the OpenEuroLLM / Prelude family (e.g. prelude-base, prelude-long,
 * prelude-sft/dpo/instruct).
 *
 * Although Prelude uses Qwen3-compatible compute architecture, it has its own 262k
 * SentencePiece BPE vocabulary with Gemma-style special tokens (<bos>=1, <eos>=2,
 * <tool_call>=11, </tool_call>=12) and no Qwen <|im_start|>/<|im_end|> tokens.
 * Base checkpoints have no chat template and must default to clean raw completion
 * without Qwen3 <think> parsing or hidden agent prompt injection.
 */
class OpenEuroLlmFamilyPolicy : FamilySemanticPolicy {
    override val familyName: String = "OpenEuroLLM Prelude"
    override val primaryFamily: ModelFamily = ModelFamily.OPENEUROLLM
    override val supportedCotTags: List<CoTTagSpec> = CoTTagCatalog.OPENEUROLLM_TAGS
    override val defaultToolMarkupFormat: ToolMarkupFormat = ToolMarkupFormat.XML_TOOL_CALL

    override fun resolvePreferredEffortMechanism(identity: ModelIdentityProfile): EffortMechanism {
        if (identity.isBaseWithoutTemplate) {
            return EffortMechanism.NONE
        }
        val hasVerifiedSignal = identity.reasoningEffortSignal.source == CapabilitySource.VERIFIED ||
            identity.thinkingToggleSignal.source == CapabilitySource.VERIFIED
        if (hasVerifiedSignal && identity.effortMechanism == EffortMechanism.NONE) {
            return EffortMechanism.NONE
        }
        return when {
            identity.reasoningEffortSignal.supported -> EffortMechanism.NATIVE_REASONING_EFFORT
            identity.thinkingToggleSignal.supported -> EffortMechanism.ENABLE_THINKING_SWITCH
            else -> EffortMechanism.NONE
        }
    }

    override fun supportsToolCalling(identity: ModelIdentityProfile): Boolean {
        return !identity.isBaseWithoutTemplate
    }

    override fun buildRuntimeSpec(identity: ModelIdentityProfile): FamilyRuntimeSpec {
        if (identity.isBaseWithoutTemplate) {
            return FamilyRuntimeSpec(
                primaryFamily = primaryFamily,
                familyName = familyName,
                cotRules = emptyList(),
                effortMechanism = EffortMechanism.NONE,
                toolMarkupFormat = defaultToolMarkupFormat,
                allowNativeTools = false,
                keepThinkingOnToolResult = false,
                preferUserInjectedSystem = false,
                supportsParallelToolCalls = false,
                detectedChatFormat = identity.detectedChatFormat
            )
        }
        return super.buildRuntimeSpec(identity)
    }
}
