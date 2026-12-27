package com.localagent.service.impl;

import com.localagent.service.EmbeddingService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EmbeddingServiceImpl implements EmbeddingService {
    EmbeddingModel embeddingModel;

    @Override
    public List<Double> embedText(String text) {

        float[] vector = embeddingModel.embed(text);

        return IntStream
                .range(0, vector.length)
                .mapToObj(i -> (double) vector[i])
                .toList();
    }

    @Override
    public int getEmbeddingDimensions() {
        return embeddingModel.dimensions();
    }
}
