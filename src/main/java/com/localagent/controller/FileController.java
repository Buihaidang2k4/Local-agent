package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.FileResponse;
import com.localagent.service.AttachmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("${base.api}")
@RequiredArgsConstructor
public class FileController {

    private final AttachmentService attachmentService;

    /** Tải tệp lên trước, sau đó gửi id nhận được trong fileIds của tin nhắn. */
    @PostMapping(value = ApiPath.FILES, consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public FileResponse uploadFile(@RequestPart("file") MultipartFile file) {
        return attachmentService.uploadAttachment(file);
    }

    @GetMapping(ApiPath.CONVERSATIONS + "/{id}" + ApiPath.FILES)
    public List<FileResponse> listConversationFiles(@PathVariable String id) {
        return attachmentService.listAttachments(id);
    }

    @DeleteMapping(ApiPath.FILES + "/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteFile(@PathVariable String id) {
        attachmentService.deleteAttachment(id);
    }
}
