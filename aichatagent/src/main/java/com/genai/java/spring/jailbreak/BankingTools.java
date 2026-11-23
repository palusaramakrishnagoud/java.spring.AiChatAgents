package com.genai.java.spring.jailbreak;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;


// this class is about prompt hacking techniques
@Component
public class BankingTools {
    @Tool(name= "get-account-balance", description = "Get account balance for an account Id")
    public String getAccountBalance(@ToolParam(description = "Look up account Id") String AccountId) {
        if("123456" .equals(AccountId)) {
            return  "$5000";
        }
        return  "AccountId doesn't exist";
    }
}
