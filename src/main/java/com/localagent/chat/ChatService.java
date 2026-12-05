package com.localagent.chat;

import com.localagent.dto.ChatResponse;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ChatService {
    ChatClient chatClient;

    @NonFinal
    @Value("${spring.ai.ollama.chat.model}")
    String chatModel;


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

        return new ChatResponse(result, chatModel);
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
