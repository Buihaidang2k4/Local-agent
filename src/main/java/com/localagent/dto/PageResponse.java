package com.localagent.dto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.function.Function;

/** Một trang của danh sách; page bắt đầu từ 0. */
public record PageResponse<T>(List<T> items, int page, int size, long totalElements, int totalPages) {

    private static final int MAX_SIZE = 100;

    /** Tham số sai được đưa về khoảng hợp lệ để không ai lấy cả bảng trong một lần. */
    public static Pageable toPageable(int page, int size) {
        return PageRequest.of(Math.max(page, 0), clampSize(size));
    }

    public static int clampSize(int size) {
        return Math.clamp(size, 1, MAX_SIZE);
    }

    public static <E, T> PageResponse<T> fromPage(Page<E> page, Function<E, T> mapper) {
        return new PageResponse<>(page.getContent().stream().map(mapper).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages());
    }
}
