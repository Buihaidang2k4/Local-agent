package com.localagent.service;

import com.localagent.dto.ChatResponse;
import reactor.core.publisher.Flux;

import java.util.List;

/** Trò chuyện với model: ghép lịch sử, tệp, trí nhớ và công cụ cho mỗi câu hỏi. */
public interface ChatService {

    /** Trả lời một lần, đủ cả câu. */
    ChatResponse generateReply(String message, String conversationId, List<String> fileIds);

    /** Trả lời từng đoạn một. */
    Flux<String> streamReply(String message, String conversationId, List<String> fileIds);
}
