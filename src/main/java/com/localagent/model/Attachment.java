package com.localagent.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/** Tệp người dùng gửi lên. Chỉ lưu phần chữ đọc được, không lưu tệp gốc. */
@Entity
@Table(name = "attachment", indexes = @Index(columnList = "conversation_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attachment {

    @Id
    @Column(length = 36)
    private String id;

    /** Để trống từ lúc tải lên cho đến khi gửi kèm tin nhắn đầu tiên. */
    @Column(name = "conversation_id", length = 36)
    private String conversationId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private long size;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    /** Vector của các đoạn trong content, chỉ tính khi tệp quá dài để gửi nguyên. */
    @Column(name = "chunk_embeddings")
    private byte[] embeddings;

    /** true: tài liệu trong kho dùng chung cho mọi đoạn chat; để trống với tệp đính kèm thường. */
    @Column(name = "knowledge")
    private Boolean knowledge;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Attachment(String name, long size, String content) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.size = size;
        this.content = content;
        this.createdAt = Instant.now();
    }

    public Attachment copyToConversation(String conversationId) {
        Attachment copy = new Attachment(name, size, content);
        copy.conversationId = conversationId;
        copy.embeddings = embeddings;
        copy.createdAt = createdAt;
        return copy;
    }

    public void markAsKnowledge() {
        this.knowledge = true;
    }

    public boolean isKnowledge() {
        return Boolean.TRUE.equals(knowledge);
    }

    public void attachToConversation(String conversationId) {
        this.conversationId = conversationId;
    }

    public void cacheEmbeddings(byte[] embeddings) {
        this.embeddings = embeddings;
    }
}
