package com.localagent.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.tika.Tika;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextExtractorTest {

    private final TextExtractor extractor = new TextExtractor(1000, "vie+eng");

    private static byte[] createPdfBytes(String line, int lines) throws Exception {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(new PDType1Font(Standard14Fonts.FontName.HELVETICA), 10);
                content.newLineAtOffset(20, 750);
                for (int i = 0; i < lines; i++) {
                    content.showText(line);
                    content.newLineAtOffset(0, -12);
                }
                content.endText();
            }
            document.save(out);
            return out.toByteArray();
        }
    }

    @Test
    void readsPdf() throws Exception {
        assertTrue(extractor.extractText("a.pdf", createPdfBytes("Warehouse code KX-4471", 1)).contains("KX-4471"));
    }

    @Test
    void readsRtfLikeTheTikaFacade() throws Exception {
        byte[] rtf = "{\\rtf1\\ansi Ma so kho la KX-4471.\\par}".getBytes(StandardCharsets.US_ASCII);
        String facade = new Tika().parseToString(new ByteArrayInputStream(rtf));
        assertTrue(facade.contains("KX-4471"), "facade: " + facade);
        assertTrue(extractor.extractText("a.rtf", rtf).contains("KX-4471"));
    }

    @Test
    void rejectsTooLongDocument() throws Exception {
        byte[] bytes = createPdfBytes("0123456789 0123456789 0123456789 0123456789", 50);
        ResponseStatusException error =
                assertThrows(ResponseStatusException.class, () -> extractor.extractText("a.pdf", bytes));
        assertTrue(error.getReason().startsWith("Tệp quá dài"), error.getReason());
    }
}
