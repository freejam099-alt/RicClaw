package com.ric.claw.lib.ai.provider.providers.openai

import kotlinx.coroutines.flow.Flow
import com.ric.claw.lib.ai.provider.ProviderSetting
import com.ric.claw.lib.ai.provider.TextGenerationResult
import com.ric.claw.lib.ai.provider.TextGenerationParams
import com.ric.claw.lib.ai.ui.StreamChunk
import com.ric.claw.lib.ai.ui.UIMessage

interface OpenAIImpl {
    suspend fun generateText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): TextGenerationResult

    suspend fun streamText(
        providerSetting: ProviderSetting.OpenAI,
        messages: List<UIMessage>,
        params: TextGenerationParams,
    ): Flow<StreamChunk>
}
