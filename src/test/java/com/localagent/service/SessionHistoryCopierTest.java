package com.localagent.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.DefaultSessionService;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.InMemorySessionRepository;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Chat con của một đoạn đã được tóm tắt phải thấy đúng những gì chat cha thấy. */
class SessionHistoryCopierTest {

    private final SessionService sessions = DefaultSessionService.builder()
            .sessionRepository(InMemorySessionRepository.builder().build())
            .build();

    @Test
    void keepsSummaryWhenBranchingACompactedChat() {
        sessions.create(CreateSessionRequest.builder().id("parent").build());
        for (int i = 0; i < 4; i++) {
            append("parent", new UserMessage("hỏi " + i));
            append("parent", new AssistantMessage("đáp " + i));
        }
        sessions.compact("parent", request -> true, WindowCompactionStrategy.builder()
                .lastTurns(1)
                .summarizer(request -> List.of(new UserMessage("Tóm tắt giúp"), new AssistantMessage("bản tóm tắt")))
                .build());

        new SessionHistoryCopier(sessions).copyHistory("parent", "child");

        List<String> modelView = texts("child", EventFilter.active());
        assertEquals(texts("parent", EventFilter.active()), modelView);
        assertTrue(modelView.contains("bản tóm tắt") && !modelView.contains("hỏi 0"), modelView.toString());
        // Bản tóm tắt vẫn phải được đánh dấu để giao diện không hiện nó như tin nhắn thật
        assertEquals(2, sessions.getEvents("child", EventFilter.all()).stream().filter(SessionEvent::isSynthetic).count());
    }

    private void append(String sessionId, org.springframework.ai.chat.messages.Message message) {
        sessions.appendEvent(SessionEvent.builder().sessionId(sessionId).message(message).build());
    }

    private List<String> texts(String sessionId, EventFilter filter) {
        return sessions.getEvents(sessionId, filter).stream()
                .filter(SessionEvent::hasMessage)
                .map(event -> event.getMessage().getText())
                .toList();
    }
}
