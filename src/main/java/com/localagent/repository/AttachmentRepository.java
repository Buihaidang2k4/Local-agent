package com.localagent.repository;

import com.localagent.model.Attachment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;

public interface AttachmentRepository extends JpaRepository<Attachment, String> {

    List<Attachment> findByConversationIdOrderByCreatedAt(String conversationId);

    void deleteByConversationId(String conversationId);

    void deleteByConversationIdIsNullAndKnowledgeIsNullAndCreatedAtBefore(Instant time);

    List<Attachment> findByKnowledgeTrueOrderByCreatedAt();

    Page<Attachment> findByKnowledgeTrueOrderByCreatedAtDesc(Pageable pageable);
}
