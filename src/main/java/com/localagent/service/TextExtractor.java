package com.localagent.service;

import org.apache.tika.exception.TikaException;
import org.apache.tika.metadata.Metadata;
import org.apache.tika.metadata.TikaCoreProperties;
import org.apache.tika.Tika;
import org.apache.tika.exception.WriteLimitReachedException;
import org.apache.tika.io.TikaInputStream;
import org.apache.tika.parser.AutoDetectParser;
import org.apache.tika.parser.ParseContext;
import org.apache.tika.parser.Parser;
import org.apache.tika.parser.ocr.TesseractOCRConfig;
import org.apache.tika.sax.BodyContentHandler;
import org.apache.tika.sax.WriteOutContentHandler;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;

/** Lấy phần chữ của một tệp. */
@Component
public class TextExtractor {

    private final Tika tika = new Tika();
    private final Parser parser = new AutoDetectParser();
    private final int maxChars;
    private final String ocrLanguage;

    public TextExtractor(@Value("${agent.files.max-chars}") int maxChars,
                         @Value("${agent.files.ocr-language}") String ocrLanguage) {
        this.maxChars = maxChars;
        this.ocrLanguage = ocrLanguage;
    }

    public String extractText(String name, byte[] bytes) {
        String text = decodeUtf8(bytes);
        if (text == null) {
            text = parseDocument(name, bytes);
        }
        // PostgreSQL không lưu được ký tự NUL
        text = text.replace("\u0000", "").replace("\r\n", "\n").strip();
        if (text.isEmpty()) {
            throw unreadableFileError("Không đọc được chữ trong tệp. Ảnh PNG, JPG thì tải lên trực tiếp; PDF quét cần cài Tesseract OCR");
        }
        if (text.length() > maxChars) {
            throw fileTooLongError();
        }
        return text;
    }

    /** Tệp chữ thuần (mã nguồn, log, csv...) đọc thẳng để không bị đoán nhầm bảng mã. */
    private String decodeUtf8(byte[] bytes) {
        // PDF không nén cũng là UTF-8 hợp lệ nhưng phải đọc bằng parser
        if (tika.detect(bytes).equals("application/pdf") || hasPrefix(bytes, "{\\rtf")) {
            return null;
        }
        try {
            String text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            if (text.indexOf('\0') >= 0) {
                return null;
            }
            return text.startsWith("\uFEFF") ? text.substring(1) : text;
        } catch (CharacterCodingException e) {
            return null;
        }
    }

    private boolean hasPrefix(byte[] bytes, String prefix) {
        return new String(bytes, 0, Math.min(bytes.length, prefix.length()), StandardCharsets.US_ASCII)
                .equals(prefix);
    }

    private String parseDocument(String name, byte[] bytes) {
        Metadata metadata = new Metadata();
        metadata.set(TikaCoreProperties.RESOURCE_NAME_KEY, name);
        // Lấy dư một ký tự để biết tệp có vượt giới hạn không
        WriteOutContentHandler text = new WriteOutContentHandler(maxChars + 1);
        TesseractOCRConfig ocr = new TesseractOCRConfig();
        ocr.setLanguage(ocrLanguage);
        ParseContext context = new ParseContext();
        context.set(TesseractOCRConfig.class, ocr);
        context.set(Parser.class, parser);
        try (InputStream input = TikaInputStream.get(bytes)) {
            parser.parse(input, new BodyContentHandler(text), metadata, context);
            return text.toString();
        } catch (IOException | TikaException | SAXException e) {
            if (WriteLimitReachedException.isWriteLimitReached(e)) {
                // Chạm giới hạn: phải báo lỗi ngay, nếu không strip() có thể làm tệp bị cắt trông như vừa đủ
                throw fileTooLongError();
            }
            throw unreadableFileError("Không đọc được tệp: tệp hỏng, có mật khẩu hoặc định dạng không hỗ trợ");
        }
    }

    private ResponseStatusException fileTooLongError() {
        return unreadableFileError("Tệp quá dài: tối đa " + maxChars + " ký tự");
    }

    private ResponseStatusException unreadableFileError(String reason) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_CONTENT, reason);
    }
}
