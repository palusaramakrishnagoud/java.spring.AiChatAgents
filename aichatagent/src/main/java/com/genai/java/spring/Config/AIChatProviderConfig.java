package com.genai.java.spring.Config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.anthropic.AnthropicChatModel;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.huggingface.HuggingfaceChatModel;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AIChatProviderConfig {

    @Bean("anthropicChatClient")
    ChatClient anthropicChatClient(AnthropicChatModel anthropicChatModel, SimpleLoggerAdvisor simpleLoggerAdvisor, SafeGuardAdvisor safeGuardAdvisor) {
        return ChatClient.builder(anthropicChatModel)
                .defaultAdvisors(safeGuardAdvisor,simpleLoggerAdvisor)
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
