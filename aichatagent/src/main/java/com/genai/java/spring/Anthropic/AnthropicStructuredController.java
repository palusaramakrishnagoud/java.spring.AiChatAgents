package com.genai.java.spring.Anthropic;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.ListOutputConverter;
import org.springframework.ai.converter.MapOutputConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.convert.support.DefaultConversionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping ("/api/anthropic/chat")
public class AnthropicStructuredController {

    public ChatClient chatClient;

    public AnthropicStructuredController(@Qualifier("anthropicChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }
        @PostMapping("/structured-list")
        public List<String> structuedList(@RequestBody String message){
            return chatClient.prompt()
                    .user(message)
                    .call()
                    .entity(new ListOutputConverter(new DefaultConversionService())); // DefaultConversionService is passed because of compile time errors due to spring ai version used in this project
        }
    @PostMapping("/structured-map")
    public Map<String, Object> structuedMap(@RequestBody String message){
        return chatClient.prompt()
                .user(message)
                .call()
                .entity(new MapOutputConverter());
    }
}
