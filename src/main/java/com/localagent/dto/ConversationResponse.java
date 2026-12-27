package com.localagent.dto;

import com.localagent.model.Conversation;
import java.time.Instant;

public record ConversationResponse(
        String conversationId,
        String parentId,
        String title,
        Instant createdAt,
        Instant updatedAt) {

    public static ConversationResponse fromConversation(Conversation conversation) {
        return new ConversationResponse(
                conversation.getId(),
                conversation.getParentId(),
                conversation.getTitle(),
                conversation.getCreatedAt(),
                conversation.getUpdatedAt());
    }
}
