package com.localagent.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.session.CreateSessionRequest;
import org.springframework.ai.session.EventFilter;
import org.springframework.ai.session.Session;
import org.springframework.ai.session.SessionEvent;
import org.springframework.ai.session.SessionService;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/** Chép toàn bộ lịch sử tin nhắn từ một đoạn chat sang đoạn chat khác. */
@Component
@RequiredArgsConstructor
public class SessionHistoryCopier {

    private final SessionService sessionService;

    public void copyHistory(String fromId, String toId) {
        Session source = sessionService.findById(fromId);
        if (source == null) {
            return;
        }
        sessionService.create(CreateSessionRequest.builder()
                .id(toId)
                .metadata(source.metadata())
                .build());

        List<SessionEvent> events = sessionService.getEvents(fromId, EventFilter.all());

        // Id sự kiện là khóa chính nên bản chép cần id mới
        Map<String, String> newIds = events.stream()
                .collect(Collectors.toMap(SessionEvent::getId, event -> UUID.randomUUID().toString()));

        for (SessionEvent event : events) {
            SessionEvent.Builder copy = SessionEvent.builder()
                    .id(newIds.get(event.getId()))
                    .sessionId(toId)
                    .timestamp(event.getTimestamp())
                    .type(event.getType())
                    .payload(remapEventIds(event.getPayload(), newIds))
                    .metadata(event.getMetadata());
            // Mốc gom lịch sử (COMPACTION) không chứa tin nhắn
            if (event.hasMessage()) {
                copy.message(event.getMessage());
            }
            sessionService.appendEvent(copy.build());
        }
    }

    /** Mốc gom lịch sử tham chiếu id của các sự kiện khác, phải đổi sang id của bản chép. */
    private Map<String, Object> remapEventIds(Map<String, Object> payload, Map<String, String> newIds) {
        Map<String, Object> result = new HashMap<>(payload);
        result.replaceAll((key, value) -> value instanceof List<?> list
                ? list.stream().map(item -> newIds.containsKey(item) ? newIds.get(item) : item).toList()
                : value);
        return result;
    }
}
