package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.FileResponse;
import com.localagent.dto.PageResponse;
import com.localagent.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** Kho tài liệu dùng chung cho mọi đoạn chat. */
@RestController
@RequestMapping("${base.api}" + ApiPath.KNOWLEDGE)
@RequiredArgsConstructor
public class KnowledgeController {

    private final AttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileResponse uploadKnowledgeDocument(@RequestPart("file") MultipartFile file) {
        return attachmentService.uploadKnowledgeDocument(file);
    }

    @GetMapping
    public PageResponse<FileResponse> listKnowledgeDocuments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        return PageResponse.fromPage(
                attachmentService.listKnowledgeDocuments(PageResponse.toPageable(page, size)), document -> document);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKnowledgeDocument(@PathVariable String id) {
        attachmentService.deleteAttachment(id);
    }
}
