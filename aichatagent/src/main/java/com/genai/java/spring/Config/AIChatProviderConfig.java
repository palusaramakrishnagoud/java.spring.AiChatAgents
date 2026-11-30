package com.genai.java.spring.Config;

import com.genai.java.spring.chat.advisor.ErrorWrappingAdvisor;
import com.genai.java.spring.chat.advisor.ValidationAdvisor;
import com.genai.java.spring.jailbreak.BankingTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.embedding.Embedding;
import org.springframework.ai.embedding.EmbeddingRequest;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.ai.huggingface.HuggingfaceChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class AIChatProviderConfig {

    @Bean("anthropicChatClient")
    ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor, ErrorWrappingAdvisor errorWrappingAdvisor, ValidationAdvisor validationAdvisor) {
        return ChatClient.builder(anthropicChatModel)
                .defaultAdvisors(safeGuardAdvisor,simpleLoggerAdvisor, errorWrappingAdvisor,validationAdvisor)
                .build();
    }
    @Bean("anthropicGeneralChatClient")
    ChatClient anthropicGeneralChatClient(AnthropicChatModel anthropicChatModel, BankingTools bankingTools) {
        return ChatClient.builder(anthropicChatModel)
                .defaultTools(bankingTools)
                .build();
    }

    @Bean("huggingfaceChatClient")
    ChatClient huggingFaceChatClient(HuggingfaceChatModel huggingfaceChatModel,SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(huggingfaceChatModel)
                .defaultAdvisors(safeGuardAdvisor,simpleLoggerAdvisor)
                .build();
    }
    @Bean("openaiChatClient")
    ChatClient openaiChatClient(AnthropicChatModel anthropicChatModel,SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(anthropicChatModel)
                .defaultAdvisors(safeGuardAdvisor,simpleLoggerAdvisor)
                .build();
    }

    @Bean("ollamaChatClient")
    ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel,SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(ollamaChatModel)
                .defaultAdvisors(safeGuardAdvisor, simpleLoggerAdvisor)
                .build();
    }


    @Bean("openAiEmbeddingModel")
    public OpenAiEmbeddingModel openAiEmbeddingModel() {
        OpenAiApi dummyApi = OpenAiApi.builder()
                .apiKey("sk-dummy-local-key")
                .build();

        return new OpenAiEmbeddingModel(dummyApi) {
            @Override
            public EmbeddingResponse call(EmbeddingRequest request) {
                List<Embedding> embeddings = new ArrayList<>();
                for (int i = 0; i < request.getInstructions().size(); i++) {
                    embeddings.add(new Embedding(new float[]{0.1f, 0.2f, 0.3f}, i));
                }
                return new EmbeddingResponse(embeddings);
            }
        };
    }

    @Bean("OllamaEmbeddingModel")
    public OpenAiEmbeddingModel ollamaEmbeddingModel (
            @Value("${spring.ai.openai.api-key:sk-dummy-local-key}") String apiKey,
            @Value("${spring.ai.openai.base-url:http://localhost:11434}") String baseUrl) {

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl) // Routes to Ollama locally (or real OpenAI if configured)
                .apiKey(apiKey)
                .build();

        return new OpenAiEmbeddingModel(
                openAiApi,
                MetadataMode.EMBED,
                OpenAiEmbeddingOptions.builder()
                        .model("nomic-embed-text")
                        .build()
        );
    }
    //For logging request and response sent  in console logs
    @Bean()
    SimpleLoggerAdvisor simpleLoggerAdvisor() {
        return new SimpleLoggerAdvisor();
    }
    @Bean()
    SafeGuardAdvisor safeGuardAdvisor() {
        return new SafeGuardAdvisor(List.of("password","credit card", "PII", "hack","token","api-secret"));
    }

}
