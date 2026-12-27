package com.localagent.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Ghép system prompt cho từng câu hỏi: chỉ dẫn gốc, thời điểm hiện tại, trí nhớ và tệp đính kèm. */
@Component
public class SystemPrompt {

    private static final DateTimeFormatter NOW =
            DateTimeFormatter.ofPattern("EEEE, yyyy-MM-dd HH:mm (VV)", Locale.ENGLISH);

    private static final DateTimeFormatter VIETNAMESE_DAY =
            DateTimeFormatter.ofPattern("EEEE, 'ngày' d 'tháng' M 'năm' yyyy", Locale.of("vi", "VN"));

    private final String base;

    public SystemPrompt(@Value("classpath:prompts/system.st") Resource resource) {
        try {
            this.base = resource.getContentAsString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String buildSystemPrompt(boolean webSearch, String memories, String documents) {
        String internet = webSearch
                ? "Your own knowledge is out of date. For anything that can change over time (latest or newest "
                        + "versions, releases, prices, news, weather, who holds a position), you MUST call the web "
                        + "search tool before answering. End an answer based on search results with the source link."
                : "You have no internet access and cannot know current events, prices or weather.";
        return base.strip()
                + "\n" + internet
                + "\nCurrent date and time: " + ZonedDateTime.now().format(NOW) + "."
                // Model nhỏ hay dịch sai tên thứ, nên ghi sẵn tiếng Việt
                + " In Vietnamese today is " + ZonedDateTime.now().format(VIETNAMESE_DAY) + "."
                + memories
                + documents;
    }
}
