package com.localagent.gateway.controller;

import com.localagent.constants.ApiPath;
import com.localagent.gateway.service.OpenAiCompatibleService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ObjectNode;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("${base.api}" + ApiPath.GETWAY)
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OpenAiCompatibleController {
    OpenAiCompatibleService gatewayService;
    ObjectMapper objectMapper;

    @NonFinal
    @Value("${agent.gateway.api-key}")
    private String expectedApiKey;

    private void validateApiKey(String authorization) {

        if (authorization == null
                || !authorization.startsWith("Bearer ")) {
            throw new UnauthorizedException();
        }

        String actualKey = authorization.substring(7);

        boolean valid = MessageDigest.isEqual(
                actualKey.getBytes(StandardCharsets.UTF_8),
                expectedApiKey.getBytes(StandardCharsets.UTF_8)
        );

        if (!valid) {
            throw new UnauthorizedException();
        }
    }

    @GetMapping(value = ApiPath.MODEL)
    public Object models(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION,
                    required = false) String authorization) {

        validateApiKey(authorization);
        return gatewayService.models();
    }

    @PostMapping(value = ApiPath.COMPLETIONS)
    public ResponseEntity<StreamingResponseBody> chatCompletions(
            @RequestHeader(
                    value = HttpHeaders.AUTHORIZATION,
                    required = false
            ) String authorization,
            @RequestBody ObjectNode request
    ) {
        validateApiKey(authorization);

        if (request.path("stream").asBoolean(false)) {
            return gatewayService.streamChatCompletions(request);
        }

        // Non-streaming: lấy response JSON từ Ollama
        ResponseEntity<?> upstream = gatewayService.chatCompletions(request);

        // Chuyển JSON thành StreamingResponseBody để dùng chung kiểu trả về
        StreamingResponseBody responseBody = outputStream -> {
            if (upstream.getBody() != null) {
                objectMapper.writeValue(outputStream, upstream.getBody());
            }
        };

        return ResponseEntity.status(upstream.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(responseBody);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<?> handleUnauthorized() {

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of(
                        "error", Map.of(
                                "message", "Invalid API key",
                                "type", "authentication_error",
                                "code", "invalid_api_key"
                        )
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<?> handleBadRequest(
            IllegalArgumentException exception) {

        return ResponseEntity.badRequest()
                .body(Map.of(
                        "error", Map.of(
                                "message", exception.getMessage(),
                                "type", "invalid_request_error"
                        )
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleServerError(Exception exception) {
        log.error("AI gateway upstream error", exception);

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(Map.of(
                        "error", Map.of(
                                "message", "AI upstream error",
                                "type", "server_error"
                        )
                ));
    }

    private static class UnauthorizedException
            extends RuntimeException {
    }
}
