package com.genai.java.spring.dockermodelrunner;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/docker-model-runner/chat")
public class DockerModelRunner {

    private final static String DEFAULT_SYSTEM_PROMPT = "You are very good at generating professional twitter (X) post."
            + "Make sure posts are concise informative and keep them professional."
            + "Keep posts friendly and professional.";

    public ChatClient chatClient;

    public DockerModelRunner(@Qualifier("dockerModelRunnerChatClient") ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    @PostMapping("/twitterX-post-generator")
    public ChatClientResponse generateTwitterXPost(@RequestBody String message){
        ChatOptions chatOptions = ChatOptions.builder()
                .model("ai/qwen3-vl")  // uses local docker desktop llm model
                .maxTokens(500)
                .temperature(0.7) // friendly and not too strict while giving response to prompts
                .topP(0.1)
                .build();
        return chatClient.prompt()
                .system(DEFAULT_SYSTEM_PROMPT)
                .options(chatOptions)
                .user(message)
                .call()
                .chatClientResponse();

    }


}
