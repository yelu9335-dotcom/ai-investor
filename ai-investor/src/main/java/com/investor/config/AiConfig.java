package com.investor.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AiConfig {

    @Value("classpath:prompts/system.st")
    private Resource systemPrompt;

    @Bean
    public ChatClient chatClient(StockTools stockTools, ChatClient.Builder builder) {
        return builder.defaultTools(stockTools)
                .defaultSystem(systemPrompt)
                .build();
    }

}