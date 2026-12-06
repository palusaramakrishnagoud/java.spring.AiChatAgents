package com.genai.java.spring.Config;

import com.genai.java.spring.Rag.promptContext.RagConfigData;
import com.genai.java.spring.chat.advisor.ErrorWrappingAdvisor;
import com.genai.java.spring.chat.advisor.ValidationAdvisor;
import com.genai.java.spring.jailbreak.BankingTools;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.MetadataMode;
import org.springframework.ai.huggingface.HuggingfaceChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiEmbeddingModel;
import org.springframework.ai.openai.OpenAiEmbeddingOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AIChatProviderConfig {

    @Bean("anthropicChatClient")
    ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor, ErrorWrappingAdvisor errorWrappingAdvisor, ValidationAdvisor validationAdvisor) {
        return ChatClient.builder(anthropicChatModel)
                .defaultAdvisors(safeGuardAdvisor, simpleLoggerAdvisor, errorWrappingAdvisor, validationAdvisor)
                .build();
    }

    @Bean("anthropicGeneralChatClient")
    ChatClient anthropicGeneralChatClient(AnthropicChatModel anthropicChatModel, BankingTools bankingTools) {
        return ChatClient.builder(anthropicChatModel)
                .defaultTools(bankingTools)
                .build();
    }

    @Bean("huggingfaceChatClient")
    ChatClient huggingFaceChatClient(HuggingfaceChatModel huggingfaceChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(huggingfaceChatModel)
                .defaultAdvisors(safeGuardAdvisor, simpleLoggerAdvisor)
                .build();
    }

    @Bean("openaiChatClient")
    ChatClient openaiChatClient(OpenAiChatModel openAiChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(openAiChatModel)
                .defaultAdvisors(safeGuardAdvisor, simpleLoggerAdvisor)
                .build();
    }

    @Bean("ollamaChatClient")
    ChatClient ollamaChatClient(OllamaChatModel ollamaChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(ollamaChatModel)
                .defaultAdvisors(safeGuardAdvisor, simpleLoggerAdvisor)
                .build();
    }

    @Bean("openAIRAGChatClient")
    ChatClient RagChatClient(OpenAiChatModel openAiChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor,
                             SimpleVectorStore simpleVectorStore, RagConfigData ragConfigData) {
        return ChatClient.builder(openAiChatModel)
                .defaultAdvisors(QuestionAnswerAdvisor.builder(simpleVectorStore)
                        .searchRequest(SearchRequest.builder()
                                .topK(ragConfigData.getTopK())
                                .similarityThreshold(0.0) // Due to limited token not trying to get value from ragConfigData
                                .build()).build(), simpleLoggerAdvisor)
                .build();
    }

    @Bean("OllamaEmbeddingModel")
    public OpenAiEmbeddingModel ollamaEmbeddingModel(
            @Value("${spring.ai.openai.api-key:ignored}") String apiKey,
            @Value("${spring.ai.openai.base-url:http://localhost:12434/engines/llama.cpp}") String baseUrl) {

        OpenAiApi openAiApi = OpenAiApi.builder()
                .baseUrl(baseUrl)
                .apiKey(apiKey)
                .build();

        return new OpenAiEmbeddingModel(
                openAiApi,
                MetadataMode.EMBED,
                OpenAiEmbeddingOptions.builder()
                        .model("ai/nomic-embed-text-v1.5")
                        .build()
        );
    }

    @Bean
    SimpleLoggerAdvisor simpleLoggerAdvisor() {
        return new SimpleLoggerAdvisor();
    }

    @Bean
    SafeGuardAdvisor safeGuardAdvisor() {
        return new SafeGuardAdvisor(List.of("password", "credit card", "PII", "hack", "token", "api-secret"));
    }
}