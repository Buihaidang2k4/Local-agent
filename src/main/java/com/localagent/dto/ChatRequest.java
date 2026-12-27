package com.localagent.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ChatRequest {
    @NotBlank(message = "Message cannot be blank")
    @Size(max = 20000, message = "Message is too long")
    String message;

    /** Bỏ trống để bắt đầu đoạn chat mới; gửi lại giá trị đã nhận để hỏi tiếp. */
    @Size(max = 36, message = "Conversation id is too long")
    String conversationId;

    /** Id các tệp mới gửi kèm; tệp đã gửi trước đó trong đoạn chat tự được dùng lại. */
    @Size(max = 5, message = "Too many files")
    List<String> fileIds;
}
