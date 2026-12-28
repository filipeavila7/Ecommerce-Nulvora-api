package com.nulvora.nulvora.ai.config;

import com.nulvora.nulvora.category.service.CategoryToolService;
import com.nulvora.nulvora.product.service.ProductToolsService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class AiConfiguration {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            ProductToolsService productToolsService,
            CategoryToolService categoryToolService,
            @Value("classpath:/prompts/shopping-assistant.st")
            Resource systemPrompt
    ) throws IOException {

        return builder
                .defaultSystem(systemPrompt.getContentAsString(StandardCharsets.UTF_8))
                .defaultTools(
                        productToolsService,
                        categoryToolService
                )
                .build();
    }
}