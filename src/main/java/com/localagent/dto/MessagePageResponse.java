package com.localagent.dto;

import java.util.List;

/**
 * Một đoạn lịch sử chat, cũ trước mới sau. nextBefore dùng để lấy đoạn cũ hơn, null khi đã hết.
 * Tính từ đầu đoạn chat nên tin mới đến không làm lệch các đoạn.
 */
public record MessagePageResponse(List<MessageResponse> items, Integer nextBefore, int total) {

    public static MessagePageResponse slice(List<MessageResponse> all, Integer before, int size) {
        int end = before == null ? all.size() : Math.clamp(before, 0, all.size());
        int start = Math.max(0, end - PageResponse.clampSize(size));
        return new MessagePageResponse(List.copyOf(all.subList(start, end)), start > 0 ? start : null, all.size());
    }
}
