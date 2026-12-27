package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.EmbeddingRequest;
import com.localagent.dto.EmbeddingResult;
import com.localagent.service.EmbeddingService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("${base.api}")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class EmbeddingController {
    EmbeddingService embeddingService;

    @NonFinal
    @Value("${spring.ai.ollama.embedding.model}")
    String embeddingModel;

    @PostMapping(value = ApiPath.EMBEDDING)
    public EmbeddingResult createEmbedding(
            @RequestBody EmbeddingRequest request) {

        List<Double> vector =
                embeddingService.embedText(request.getText());
        return new EmbeddingResult(
                vector,
                vector.size(),
                embeddingModel
        );
    }


}
