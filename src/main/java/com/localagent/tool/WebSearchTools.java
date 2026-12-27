package com.localagent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.regex.Pattern;

/** Tìm kiếm web qua SearXNG tự host. */
@Component
public class WebSearchTools {

    private static final int RESULTS = 5;
    private static final int SNIPPET = 300;
    /** Số kiểu Anh có cả dấu phẩy hàng nghìn lẫn phần thập phân, ví dụ 25,690.00. */
    private static final Pattern ENGLISH_NUMBER = Pattern.compile("(?<![\\d.,])\\d{1,3}(?:,\\d{3})+\\.\\d+(?![\\d.,]*\\d)");

    private final String url;

    public WebSearchTools(@Value("${agent.tools.searxng-url:}") String url) {
        this.url = url.strip();
    }

    public boolean isSearchConfigured() {
        return !url.isEmpty();
    }

    @Tool(description = "Search the web. Always use it for anything that can change over time, such as the latest "
            + "versions or releases, prices, news or weather, and for facts you are unsure about.")
    public String searchWeb(@ToolParam(description = "Search keywords") String query) {
        try {
            JsonNode body = WebClient.create(url).get()
                    .uri("/search?q={query}&format=json", query)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block(Duration.ofSeconds(15));
            StringBuilder result = new StringBuilder();
            int count = 0;
            for (JsonNode item : body.path("results")) {
                String snippet = simplifyNumbers(item.path("content").asString(""));
                result.append(item.path("title").asString("")).append('\n')
                        .append(item.path("url").asString("")).append('\n')
                        .append(snippet, 0, Math.min(snippet.length(), SNIPPET)).append("\n\n");
                if (++count == RESULTS) {
                    break;
                }
            }
            // Model nhỏ làm theo lời dặn đặt ngay sau dữ liệu tốt hơn lời dặn trong system prompt
            return count == 0 ? "No results."
                    : result.append("Finish your answer with the URL of the result you relied on.").toString();
        } catch (RuntimeException e) {
            return "Web search is not working right now.";
        }
    }

    /**
     * Model hay đọc "25,690.00" theo kiểu Việt thành 25 triệu, nên đổi thành "25690": bỏ dấu phẩy
     * hàng nghìn và phần thập phân toàn số 0.
     */
    private static String simplifyNumbers(String text) {
        return ENGLISH_NUMBER.matcher(text)
                .replaceAll(number -> number.group().replace(",", "").replaceFirst("\\.0+$", ""));
    }
}
