package com.genai.java.spring.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.OpenAiApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DockerAIChatProviderConfig {
    @Bean("dockerModelRunnerChatClient")
    public ChatClient dockerModelRunnerChatClient() {
        // Point OpenAiApi directly to Docker Desktop's local Model Runner endpoint
        OpenAiApi dockerOpenAiApi = OpenAiApi.builder()
                .baseUrl("http://localhost:12434/engines")
                .apiKey("ignored") // Docker Model Runner does not require a real API key
                .build();

        OpenAiChatModel dockerChatModel = OpenAiChatModel.builder()
                .openAiApi(dockerOpenAiApi)
                .defaultOptions(OpenAiChatOptions.builder()
                        .model("ai/qwen3-vl")
                        .build())
                .build();

        return ChatClient.builder(dockerChatModel).build();
    }
}
