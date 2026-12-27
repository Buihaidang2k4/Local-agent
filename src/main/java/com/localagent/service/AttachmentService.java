package com.localagent.service;

import com.localagent.dto.FileResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** Tệp đính kèm của đoạn chat và kho tài liệu dùng chung. */
public interface AttachmentService {

    FileResponse uploadAttachment(MultipartFile file);

    /** Thêm tài liệu vào kho dùng chung; vector được tính ngay để lúc chat không phải chờ. */
    FileResponse uploadKnowledgeDocument(MultipartFile file);

    Page<FileResponse> listKnowledgeDocuments(Pageable pageable);

    /**
     * Đoạn trích trong kho liên quan đến câu hỏi. Câu hỏi nối thường không tự tìm ra được gì,
     * khi đó thử lại kèm các câu hỏi trước.
     */
    String buildKnowledgeContext(String question, String questionWithHistory);

    /**
     * Gắn các tệp mới vào đoạn chat, rồi trả về phần nội dung cần thêm vào prompt
     * (chuỗi rỗng nếu đoạn chat không có tệp).
     */
    String buildAttachmentContext(String conversationId, List<String> newFileIds, String question);

    List<FileResponse> listAttachments(String conversationId);

    void deleteAttachment(String id);

    void copyAttachments(String fromConversationId, String toConversationId);

    void deleteConversationAttachments(String conversationId);
}
