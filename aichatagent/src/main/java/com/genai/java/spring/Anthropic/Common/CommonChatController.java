package com.genai.java.spring.Anthropic.Common;

import com.knuddels.jtokkit.Encodings;
import com.knuddels.jtokkit.api.Encoding;
import com.knuddels.jtokkit.api.EncodingRegistry;
import com.knuddels.jtokkit.api.EncodingType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

/*
 This class is about generative AI and LLM work flow
 */
@RestController
@RequestMapping("/api/anthropicai/chat")
public class CommonChatController {
    private static final Logger log = LoggerFactory.getLogger(CommonChatController.class);

    private final ChatClient chatClient;

    public record ChatReply(String answer) {}

    public CommonChatController(@Qualifier("anthropicGeneralChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @PostMapping("")
    public ChatReply generalChat(@RequestBody String message) {
        ChatClientResponse chatClientResponse = chatClient.prompt()
                .user(message)
                .call()
                .chatClientResponse();

        logTokenInfo(message, chatClientResponse);

        String answer = chatClientResponse.chatResponse()
                .getResult()
                .getOutput()
                .getText();

        return new ChatReply(answer);
    }

    private void logTokenInfo(String message, ChatClientResponse chatClientResponse) {
        EncodingRegistry registry = Encodings.newDefaultEncodingRegistry();
        Encoding encoding = registry.getEncoding(EncodingType.CL100K_BASE);
        int estimatedPromptTokens = encoding.countTokens(message);

        ChatResponse chatResponse = chatClientResponse.chatResponse();
        if (chatResponse != null && chatResponse.getMetadata() != null) {
            Usage usage = chatResponse.getMetadata().getUsage();
            if (usage != null) {
                log.info("Tokens -> Estimated Prompt: {}, Actual Prompt: {}, Completion: {}, Total: {}",
                        estimatedPromptTokens,
                        usage.getPromptTokens(),
                        usage.getCompletionTokens(),
                        usage.getTotalTokens());
            }
        }
    }
}