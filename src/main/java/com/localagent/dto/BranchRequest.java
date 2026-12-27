package com.localagent.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BranchRequest {
    /** Bỏ trống thì lấy tiêu đề của chat cha. */
    @Size(max = 100, message = "Title is too long")
    String title;
}
