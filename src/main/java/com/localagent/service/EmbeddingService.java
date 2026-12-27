package com.localagent.service;

import java.util.List;

/** Chuyển chữ thành vector. */
public interface EmbeddingService {

    List<Double> embedText(String text);

    int getEmbeddingDimensions();
}
