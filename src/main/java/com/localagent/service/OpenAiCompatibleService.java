package com.localagent.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import tools.jackson.databind.node.ObjectNode;

/** Cổng tương thích OpenAI, chuyển tiếp yêu cầu sang Ollama. */
public interface OpenAiCompatibleService {

    ResponseEntity<?> requestChatCompletion(ObjectNode request);

    ResponseEntity<StreamingResponseBody> streamChatCompletions(
            ObjectNode request
    );

    Object listModels();
}
