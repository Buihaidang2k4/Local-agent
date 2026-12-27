package com.localagent.service;

import com.localagent.model.Memory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Trí nhớ dài hạn dùng chung cho mọi đoạn chat. */
public interface MemoryService {

    boolean saveMemoryFromMessage(String message);

    /** Lưu một điều cần nhớ, bỏ qua nếu đã có. */
    void saveMemory(String content);

    Page<Memory> listMemories(Pageable pageable);

    void deleteMemory(String id);

    /** Đoạn thêm vào system prompt, ưu tiên điều mới nhất; chuỗi rỗng nếu chưa nhớ gì. */
    String buildMemoryPrompt();
}
