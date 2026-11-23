package com.genai.java.spring.chat.advisor;

import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAroundAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisorChain;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

@Component
public class ValidationAdvisor implements CallAroundAdvisor, StreamAroundAdvisor {

    public static final int MAX_CHARS = 10;

    @Override
    public AdvisedResponse aroundCall(AdvisedRequest advisedRequest, CallAroundAdvisorChain chain) {
        validateInput(advisedRequest);
        AdvisedResponse advisedResponse = chain.nextAroundCall(advisedRequest);
        validateOutput(advisedResponse);
        return advisedResponse;
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest advisedRequest, StreamAroundAdvisorChain chain) {
        validateInput(advisedRequest);
        return chain.nextAroundStream(advisedRequest);
    }

    private void validateInput(AdvisedRequest advisedRequest) {
        String input = advisedRequest.userText();
        if (input != null && input.length() > MAX_CHARS) {
            throw new IllegalArgumentException("Prompt is too long: exceeds limit of " + MAX_CHARS + " characters!");
        }
    }

    private void validateOutput(AdvisedResponse advisedResponse) {
        ChatResponse chatResponse = advisedResponse.response();
        if (chatResponse == null || chatResponse.getResult() == null || chatResponse.getResult().getOutput() == null) {
            throw new IllegalArgumentException("LLM response is null or empty");
        }
        String output = chatResponse.getResult().getOutput().getText();
        if (output == null || output.trim().isEmpty()) {
            throw new IllegalArgumentException("LLM output text is empty");
        }
    }

    @Override
    public String getName() {
        return "ValidationAdvisor";
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
