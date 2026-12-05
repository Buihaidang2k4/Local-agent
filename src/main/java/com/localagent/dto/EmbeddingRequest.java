package com.localagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class EmbeddingRequest {
    @NotBlank
    @Size(max = 30000)
    String text;
}
