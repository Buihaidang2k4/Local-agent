package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.ChatRequest;
import com.localagent.dto.ChatResponse;
import com.localagent.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import java.util.UUID;

@RestController
@RequestMapping("${base.api}")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ChatController {
    ChatService chatService;

    private static final String CONVERSATION_HEADER = "X-Conversation-Id";

    @PostMapping(value = ApiPath.CHAT)
    public ResponseEntity<ChatResponse> sendChatMessage(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok()
                .body(chatService.generateReply(request.getMessage(), resolveConversationId(request), request.getFileIds()));
    }

    @PostMapping(
            value = ApiPath.CHAT + ApiPath.CHATSTEAM,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public ResponseEntity<Flux<String>> streamChatMessage(
            @Valid @RequestBody ChatRequest request) {

        String conversationId = resolveConversationId(request);
        return ResponseEntity.ok()
                .header(CONVERSATION_HEADER, conversationId)
                .body(chatService.streamReply(request.getMessage(), conversationId, request.getFileIds()));
    }

    private String resolveConversationId(ChatRequest request) {
        String id = request.getConversationId();
        return id == null || id.isBlank() ? UUID.randomUUID().toString() : id;
    }
}
