package com.localagent.chat;

import com.localagent.constants.ApiPath;
import com.localagent.dto.ChatRequest;
import com.localagent.dto.ChatResponse;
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

@RestController
@RequestMapping("${base.api}")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ChatController {
    ChatService chatService;

    @PostMapping(value = ApiPath.CHAT)
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok()
                .body(chatService.chat(request.getMessage()));
    }

    @PostMapping(
            value = ApiPath.CHAT + ApiPath.CHATSTEAM,
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    public Flux<String> stream(
            @Valid @RequestBody ChatRequest request) {

        return chatService.stream(request.getMessage());
    }
}
