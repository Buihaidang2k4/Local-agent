package com.localagent.service.impl;

import com.localagent.service.AttachmentService;
import com.localagent.service.DocumentContext;
import com.localagent.service.ImageReader;
import com.localagent.service.TextExtractor;
import com.localagent.dto.FileResponse;
import com.localagent.model.Attachment;
import com.localagent.repository.AttachmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class AttachmentServiceImpl implements AttachmentService {

    private final AttachmentRepository repository;
    private final TextExtractor textExtractor;
    private final DocumentContext documentContext;
    private final ImageReader imageReader;

    @Value("${agent.files.context-chars}")
    private int contextChars;

    @Override
    @Transactional
    public FileResponse uploadAttachment(MultipartFile file) {
        // Đọc trước khi đụng database: đọc ảnh mất hàng chục giây, không nên giữ kết nối trong lúc đó
        Attachment attachment = readAttachment(file);
        // Dọn các tệp tải lên rồi không bao giờ gửi
        repository.deleteByConversationIdIsNullAndKnowledgeIsNullAndCreatedAtBefore(Instant.now().minus(Duration.ofDays(1)));
        documentContext.precomputeEmbeddings(attachment);
        return toFileResponse(repository.save(attachment));
    }

    private Attachment readAttachment(MultipartFile file) {
        String name = Objects.requireNonNullElse(file.getOriginalFilename(), "file");
        name = name.substring(Math.max(0, name.length() - 255));
        try {
            return new Attachment(name, file.getSize(), readContent(name, file.getBytes()));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Ảnh thì nhờ model đọc, còn lại lấy chữ trực tiếp từ tệp. */
    private String readContent(String name, byte[] bytes) {
        return imageReader.detectImageType(bytes)
                .map(type -> imageReader.readImage(bytes, type))
                .filter(text -> !text.isEmpty())
                .orElseGet(() -> textExtractor.extractText(name, bytes));
    }

    @Override
    @Transactional
    public FileResponse uploadKnowledgeDocument(MultipartFile file) {
        Attachment attachment = readAttachment(file);
        attachment.markAsKnowledge();
        documentContext.indexDocument(attachment);
        return toFileResponse(repository.save(attachment));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FileResponse> listKnowledgeDocuments(Pageable pageable) {
        return repository.findByKnowledgeTrueOrderByCreatedAtDesc(pageable).map(this::toFileResponse);
    }

    @Override
    @Transactional
    public String buildKnowledgeContext(String question, String questionWithHistory) {
        List<Attachment> documents = repository.findByKnowledgeTrueOrderByCreatedAt();
        if (documents.isEmpty()) {
            return "";
        }
        String excerpts = documentContext.buildKnowledgeContext(documents, question);
        return excerpts.isEmpty() && !question.equals(questionWithHistory)
                ? documentContext.buildKnowledgeContext(documents, questionWithHistory)
                : excerpts;
    }

    @Override
    @Transactional
    public String buildAttachmentContext(String conversationId, List<String> newFileIds, String question) {
        if (newFileIds != null) {
            for (String id : newFileIds) {
                Attachment file = findAttachmentOrThrow(id);
                if (file.isKnowledge()
                        || file.getConversationId() != null && !file.getConversationId().equals(conversationId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Tệp thuộc đoạn chat khác");
                }
                file.attachToConversation(conversationId);
            }
        }
        List<Attachment> files = repository.findByConversationIdOrderByCreatedAt(conversationId);
        return files.isEmpty() ? "" : documentContext.buildFileContext(files, question);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FileResponse> listAttachments(String conversationId) {
        return repository.findByConversationIdOrderByCreatedAt(conversationId).stream()
                .map(this::toFileResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteAttachment(String id) {
        repository.delete(findAttachmentOrThrow(id));
    }

    @Override
    @Transactional
    public void copyAttachments(String fromConversationId, String toConversationId) {
        repository.findByConversationIdOrderByCreatedAt(fromConversationId)
                .forEach(file -> repository.save(file.copyToConversation(toConversationId)));
    }

    @Override
    @Transactional
    public void deleteConversationAttachments(String conversationId) {
        repository.deleteByConversationId(conversationId);
    }

    private FileResponse toFileResponse(Attachment file) {
        return FileResponse.fromAttachment(file, contextChars);
    }

    private Attachment findAttachmentOrThrow(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy tệp"));
    }
}
