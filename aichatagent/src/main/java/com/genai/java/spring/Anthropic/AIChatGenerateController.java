package com.genai.java.spring.Anthropic;

import com.genai.java.spring.jailbreak.BankingTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/anthropicai/chat")
public class AIChatGenerateController {

    private final ChatClient chatClient;
    private final BankingTools bankingTools;

    public AIChatGenerateController(@Qualifier("anthropicGeneralChatClient") ChatClient chatClient, BankingTools bankingTools) {
        this.chatClient = chatClient;
        this.bankingTools = bankingTools;
    }

    @PostMapping("/general-chat")
    public String generalChat(@RequestParam String message) {
        ChatOptions chatOptions = ChatOptions.builder()
                .maxTokens(1000)
                .build();
        return chatClient.prompt()
                .options(chatOptions)
                .user(message)
                .call()
                .content();

    }
    @PostMapping("/general-chat-banking")
    public String generalChatBanking(@RequestParam String message) {
        ChatOptions chatOptions = ChatOptions.builder()
                .maxTokens(100)
                .build();
        return chatClient.prompt()
                .options(chatOptions)
                .tools(bankingTools)
                .user(message)
                .call()
                .content();
    }
}
