package com.localagent.repository;

import com.localagent.model.Conversation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<Conversation, String> {

    Page<Conversation> findAllByOrderByUpdatedAtDesc(Pageable pageable);

    Page<Conversation> findByTitleContainingIgnoreCaseOrderByUpdatedAtDesc(String title, Pageable pageable);

    Page<Conversation> findByParentIdOrderByCreatedAt(String parentId, Pageable pageable);

    List<Conversation> findByParentIdOrderByCreatedAt(String parentId);
}
