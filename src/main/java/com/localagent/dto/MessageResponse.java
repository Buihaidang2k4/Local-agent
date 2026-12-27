package com.localagent.dto;

/** Một tin nhắn để giao diện hiển thị; role là "user" hoặc "assistant". */
public record MessageResponse(String role, String content) {
}
