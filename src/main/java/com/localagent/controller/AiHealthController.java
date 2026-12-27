package com.localagent.controller;

import com.localagent.common.ApiPath;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("${base.api}")
public class AiHealthController {

    private final ChatClient chatClient;
    private final String chatModel;
    private final String embeddingModel;

    public AiHealthController(
            ChatClient.Builder chatClientBuilder,
            @Value("${spring.ai.ollama.chat.model}") String chatModel,
            @Value("${spring.ai.ollama.embedding.model}") String embeddingModel) {
        this.chatClient = chatClientBuilder.build();
        this.chatModel = chatModel;
        this.embeddingModel = embeddingModel;
    }

    @GetMapping(value = ApiPath.TEST)
    public Map<String, Object> testChatModel() {
        String response = chatClient.prompt()
                .user("Reply with exactly: AI BACKEND READY")
                .call()
                .content();

        return Map.of(
                "status", "UP",
                "model", chatModel,
                "response", response
        );
    }

    @GetMapping(value = ApiPath.MODELS)
    public Map<String, String> listModels() {
        return Map.of(
                "codingModel", chatModel,
                "embeddingModel", embeddingModel
        );
    }
}