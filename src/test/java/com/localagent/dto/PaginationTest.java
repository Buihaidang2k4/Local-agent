package com.localagent.dto;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PaginationTest {

    private static final List<MessageResponse> ALL = IntStream.range(0, 7)
            .mapToObj(i -> new MessageResponse("user", "m" + i))
            .toList();

    @Test
    void walksFromNewestToOldest() {
        MessagePageResponse newest = MessagePageResponse.slice(ALL, null, 3);
        assertEquals("m4", newest.items().getFirst().content());
        assertEquals(4, newest.nextBefore());

        MessagePageResponse oldest = MessagePageResponse.slice(ALL, 1, 3);
        assertEquals(List.of("m0"), oldest.items().stream().map(MessageResponse::content).toList());
        assertNull(oldest.nextBefore());
    }

    @Test
    void clampsBadParameters() {
        assertEquals(1, PageResponse.toPageable(-5, 0).getPageSize());
        assertEquals(100, PageResponse.toPageable(0, 100000).getPageSize());
        assertTrue(MessagePageResponse.slice(ALL, -1, 3).items().isEmpty());
        assertEquals(7, MessagePageResponse.slice(ALL, 999, 100).items().size());
    }
}
