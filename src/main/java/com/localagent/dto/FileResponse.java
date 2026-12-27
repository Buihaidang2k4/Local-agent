package com.localagent.dto;

import com.localagent.model.Attachment;

/** partial: tệp dài hơn mức gửi nguyên được, model chỉ đọc các đoạn liên quan đến câu hỏi. */
public record FileResponse(String id, String name, long size, int chars, boolean partial) {

    public static FileResponse fromAttachment(Attachment file, int contextChars) {
        int chars = file.getContent().length();
        return new FileResponse(file.getId(), file.getName(), file.getSize(), chars, chars > contextChars);
    }
}
