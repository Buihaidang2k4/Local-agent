package com.localagent.service;

import java.text.Normalizer;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Nhận ra các câu yêu cầu ghi nhớ trong tin nhắn. */
public final class MemoryCommandParser {

    /** Câu mở đầu yêu cầu ghi nhớ rõ ràng. "hãy nhớ lại..." là hỏi chuyện cũ nên không tính. */
    private static final Pattern COMMAND = Pattern.compile(
            "^\\s*(?:(?:hãy|xin|bạn)\\s+)?(?:ghi\\s+nhớ|nhớ(?=\\s+(?:rằng|là|giúp|giùm|hộ))|hãy\\s+nhớ(?!\\s+lại)|remember\\s+that|remember(?=:))"
                    // Đại từ chỉ được bỏ khi đi sau "giúp": trong "nhớ rằng tôi..." nó thuộc nội dung
                    + "(?:\\s+(?:giúp|giùm|hộ)(?:\\s+(?:tôi|mình|em|anh|chị))?)?(?:\\s+(?:rằng|là))?[\\s:,]+(.+)$",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE | Pattern.DOTALL);

    private static final Pattern REMEMBER_WORD = Pattern.compile(
            "(?<!\\p{L})(?:nhớ|remember)(?!\\p{L})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private MemoryCommandParser() {
    }

    /** Tin nhắn có nói đến việc nhớ không, ở bất kỳ vị trí nào. */
    public static boolean mentionsRemembering(String message) {
        return REMEMBER_WORD.matcher(Normalizer.normalize(message, Normalizer.Form.NFC)).find();
    }

    /** Phần cần nhớ nếu tin nhắn là lệnh ghi nhớ. */
    public static Optional<String> extractMemoryCommand(String message) {
        String text = Normalizer.normalize(message, Normalizer.Form.NFC).strip();
        Matcher matcher = COMMAND.matcher(text);
        return !text.endsWith("?") && matcher.matches() ? Optional.of(matcher.group(1).strip()) : Optional.empty();
    }
}
