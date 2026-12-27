package com.localagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RenameRequest {
    @NotBlank(message = "Title cannot be blank")
    @Size(max = 100, message = "Title is too long")
    String title;
}
