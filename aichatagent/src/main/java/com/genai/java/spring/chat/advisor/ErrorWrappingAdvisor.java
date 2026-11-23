package com.genai.java.spring.chat.advisor;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.genai.java.spring.Anthropic.dto.response.SummarizationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ErrorWrappingAdvisor implements CallAdvisor {

    private static final Logger log = LoggerFactory.getLogger(ErrorWrappingAdvisor.class);
    private final ObjectMapper objectMapper;

    public ErrorWrappingAdvisor(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAroundAdvisorChain callAroundAdvisorChain) {
        log.info("Request has been received in ErrorWrappingAdvisor from prompts: {}",
                chatClientRequest.prompt().getUserMessage().getText());

        ChatClientResponse chatClientResponse = ((CallAdvisorChain) callAroundAdvisorChain).nextCall(chatClientRequest);
        String messageAssistant = chatClientResponse.chatResponse().getResult().getOutput().getText().trim();

        if (!messageAssistant.startsWith(".json") && !messageAssistant.startsWith("{")) {
            try {
                SummarizationResponse summarizationResponse = new SummarizationResponse(null, null, messageAssistant);
                String jsonContent = objectMapper.writeValueAsString(summarizationResponse);

                ChatResponse wrappedResponse = new ChatResponse(
                        List.of(new Generation(new AssistantMessage(jsonContent))),
                        chatClientResponse.chatResponse().getMetadata()
                );

                return chatClientResponse.mutate()
                        .chatResponse(wrappedResponse)
                        .build();
            } catch (JsonProcessingException e) {
                log.error("Failed to serialize SummarizationResponse", e);
                throw new RuntimeException("Failed to wrap assistant response as JSON", e);
            }
        }

        return chatClientResponse;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return Ordered.LOWEST_PRECEDENCE;
    }
}
