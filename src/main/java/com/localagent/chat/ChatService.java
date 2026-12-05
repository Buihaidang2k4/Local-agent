package com.localagent.chat;

import com.localagent.dto.ChatResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatService {
    ChatClient chatClient;

    public ChatResponse chat(String message){
        String result = chatClient.prompt()
                .system("""
                         You are a professional Java Backend Developer.
                         Help users understand, analyze and write code.
                         Prefer Java and Spring Boot examples.
                         Respond clearly and explain important decisions.
                        """)
                .user(message)
                .call()
                .content();

        String model = "qwen2.5-coder:3b";
        return new ChatResponse(result, model);
    }

    public Flux<String> stream(String message){
        return chatClient.prompt()
                .system("""
                    You are a professional Java Backend Developer.
                    Help users understand, analyze and write code.
                    """)
                .user(message)
                .stream()
                .content();

    }


}
