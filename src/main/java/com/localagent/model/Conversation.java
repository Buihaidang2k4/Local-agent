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

/** Thông tin một đoạn chat. Nội dung tin nhắn do Spring AI Session lưu, cùng id. */
@Entity
@Table(name = "conversation", indexes = @Index(columnList = "parent_id"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversation {

    private static final int TITLE_LENGTH = 100;

    @Id
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = TITLE_LENGTH)
    private String title;

    /** Chat cha, để trống nếu là chat gốc. */
    @Column(name = "parent_id", length = 36)
    private String parentId;

    /** Chủ sở hữu, để trống cho đến khi có auth. */
    @Column(name = "owner_id", length = 64)
    private String ownerId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Conversation(String id, String firstMessage) {
        this.id = id;
        String text = firstMessage.strip();
        this.title = text.substring(0, Math.min(text.length(), TITLE_LENGTH));
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    /** Chat con rẽ nhánh từ chat cha, cùng chủ sở hữu. */
    public Conversation(String id, String title, Conversation parent) {
        this(id, title);
        this.parentId = parent.id;
        this.ownerId = parent.ownerId;
    }

    public void changeTitle(String title) {
        this.title = title;
    }

    public void markUpdated() {
        this.updatedAt = Instant.now();
    }
}
