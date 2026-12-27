package com.localagent.tool;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Thử với một máy chủ giả trả kết quả giống SearXNG, không cần mạng. */
class WebSearchToolsTest {

    @Test
    void sendsTheQueryAndKeepsTheFirstFiveResults() throws IOException {
        String results = IntStream.range(0, 8)
                .mapToObj(i -> "{\"title\":\"T%d\",\"url\":\"https://example.com/%d\",\"content\":\"%s\"}"
                        .formatted(i, i, "x".repeat(500)))
                .collect(Collectors.joining(","))
                .replaceFirst("x{500}", "USD 25,690.00; GBP 32,303.07; giá 25.690,50; năm 2,025 và 1,000");
        byte[] body = ("{\"results\":[" + results + "]}").getBytes(StandardCharsets.UTF_8);
        AtomicReference<String> requested = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/search", exchange -> {
            requested.set(exchange.getRequestURI().getRawQuery());
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, body.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        try {
            String host = server.getAddress().getAddress().getHostAddress();
            String url = "http://" + (host.contains(":") ? "[" + host + "]" : host) + ":" + server.getAddress().getPort();

            String answer = new WebSearchTools(url).searchWeb("giá vàng & bạc");

            assertEquals("q=gi%C3%A1%20v%C3%A0ng%20%26%20b%E1%BA%A1c&format=json", requested.get());
            assertTrue(answer.contains("https://example.com/4"), answer);
            assertFalse(answer.contains("https://example.com/5"), answer);
            assertFalse(answer.contains("x".repeat(301)), "snippet is not shortened");
            // Chỉ số chắc chắn theo kiểu Anh mới bị đổi, số kiểu Việt và số mơ hồ giữ nguyên
            assertTrue(answer.contains("USD 25690; GBP 32303.07; giá 25.690,50; năm 2,025 và 1,000"), answer);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void saysSoWhenTheSearchServerIsDown() {
        WebSearchTools tools = new WebSearchTools("http://127.0.0.1:1");
        assertEquals("Web search is not working right now.", tools.searchWeb("gì đó"));
    }

    @Test
    void isOffWithoutAnAddress() {
        assertFalse(new WebSearchTools("").isSearchConfigured());
    }
}
