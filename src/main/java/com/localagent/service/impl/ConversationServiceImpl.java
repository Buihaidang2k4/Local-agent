package com.localagent.service.impl;

import com.localagent.service.AttachmentService;
import com.localagent.service.ConversationService;
import com.localagent.service.SessionHistoryCopier;
import com.localagent.model.Conversation;
import com.localagent.repository.ConversationRepository;
import com.localagent.dto.MessageResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.messages.MessageType;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository repository;
    private final SessionService sessionService;
    private final SessionHistoryCopier historyCopier;
    private final AttachmentService attachmentService;

    @Override
    @Transactional
    public Conversation createBranchConversation(String parentId, String title) {
        Conversation parent = findConversationOrThrow(parentId);
        Conversation child = repository.save(new Conversation(
                UUID.randomUUID().toString(),
                title == null || title.isBlank() ? parent.getTitle() : title,
                parent));
        historyCopier.copyHistory(parentId, child.getId());
        attachmentService.copyAttachments(parentId, child.getId());
        return child;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Conversation> listConversations(String query, Pageable pageable) {
        return query == null || query.isBlank()
                ? repository.findAllByOrderByUpdatedAtDesc(pageable)
                : repository.findByTitleContainingIgnoreCaseOrderByUpdatedAtDesc(query.strip(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MessageResponse> getConversationMessages(String id) {
        findConversationOrThrow(id);
        if (sessionService.findById(id) == null) {
            return List.of();
        }
        return sessionService.getEvents(id, EventFilter.all()).stream()
                .filter(event -> event.hasMessage() && !event.isSynthetic())
                .map(SessionEvent::getMessage)
                .filter(message -> message.getMessageType() == MessageType.USER
                        || message.getMessageType() == MessageType.ASSISTANT)
                .filter(message -> message.getText() != null && !message.getText().isBlank())
                .map(message -> new MessageResponse(message.getMessageType().getValue(), message.getText()))
                .toList();
    }

    @Override
    @Transactional
    public Conversation renameConversation(String id, String title) {
        Conversation conversation = findConversationOrThrow(id);
        conversation.changeTitle(title.strip());
        return conversation;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Conversation> listBranchConversations(String parentId, Pageable pageable) {
        findConversationOrThrow(parentId);
        return repository.findByParentIdOrderByCreatedAt(parentId, pageable);
    }

    @Override
    @Transactional
    public void deleteConversation(String id) {
        deleteConversationWithBranches(findConversationOrThrow(id));
    }

    private void deleteConversationWithBranches(Conversation conversation) {
        repository.findByParentIdOrderByCreatedAt(conversation.getId())
                .forEach(this::deleteConversationWithBranches);
        sessionService.delete(conversation.getId());
        attachmentService.deleteConversationAttachments(conversation.getId());
        repository.delete(conversation);
    }

    private Conversation findConversationOrThrow(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));
    }
}
