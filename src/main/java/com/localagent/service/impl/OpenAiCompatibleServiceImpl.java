package com.localagent.service.impl;

import com.localagent.service.OpenAiCompatibleService;
import com.localagent.common.ApiPath;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import reactor.core.publisher.Flux;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;


@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class OpenAiCompatibleServiceImpl implements OpenAiCompatibleService {
    private static final String OLLAMA_OPENAI_COMPLETIONS_PATH = "/v1" + ApiPath.COMPLETIONS;

    WebClient ollamaWebClient;

    @NonFinal
    @Value("${agent.gateway.public-model}")
    private String publicModel;

    @NonFinal
    @Value("${agent.gateway.upstream-model}")
    private String upstreamModel;

    private void prepareUpstreamRequest(ObjectNode request) {
        String requestedModel = request.path("model").asString("");

        if (!publicModel.equals(requestedModel)
                && !upstreamModel.equals(requestedModel)) {
            throw new IllegalArgumentException(
                    "Unsupported model: " + requestedModel
            );
        }

        request.put("model", upstreamModel);
    }

    @Override
    public ResponseEntity<?> requestChatCompletion(ObjectNode request) {
        prepareUpstreamRequest(request);

        ResponseEntity<JsonNode> upstream = ollamaWebClient.post()
                .uri(OLLAMA_OPENAI_COMPLETIONS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .retrieve()
                .toEntity(JsonNode.class)
                .block();

        if (upstream == null || upstream.getBody() == null) {
            throw new IllegalStateException("Ollama returned empty response");
        }

        return ResponseEntity.status(upstream.getStatusCode())
                .contentType(MediaType.APPLICATION_JSON)
                .body(upstream.getBody());
    }

    @Override
    public ResponseEntity<StreamingResponseBody> streamChatCompletions(
            ObjectNode request
    ) {
        prepareUpstreamRequest(request);

        Flux<DataBuffer> upstreamStream = ollamaWebClient.post()
                .uri(OLLAMA_OPENAI_COMPLETIONS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.TEXT_EVENT_STREAM)
                .bodyValue(request)
                .retrieve()
                .bodyToFlux(DataBuffer.class);

        StreamingResponseBody responseBody = outputStream -> {
            try (Stream<DataBuffer> stream = upstreamStream.toStream()) {
                stream.forEach(dataBuffer -> {
                    try {
                        byte[] bytes = new byte[dataBuffer.readableByteCount()];

                        dataBuffer.read(bytes);

                        outputStream.write(bytes);
                        outputStream.flush();

                    } catch (Exception exception) {
                        throw new RuntimeException(
                                "Failed to forward Ollama stream",
                                exception
                        );
                    } finally {
                        DataBufferUtils.release(dataBuffer);
                    }
                });
            }
        };

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_EVENT_STREAM)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache")
                .header(HttpHeaders.CONNECTION, "keep-alive")
                .header("X-Accel-Buffering", "no")
                .body(responseBody);
    }

    @Override
    public Object listModels() {
        return Map.of(
                "object", "list",
                "data", List.of(
                        Map.of(
                                "id", publicModel,
                                "object", "model",
                                "created", 0,
                                "owned_by", "local-agent"
                        )
                )
        );
    }
}
