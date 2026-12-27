package com.localagent.dto;

import com.localagent.model.Memory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MemoryRequest {
    @NotBlank(message = "Content cannot be blank")
    @Size(max = Memory.MAX_LENGTH, message = "Content is too long")
    String content;
}
