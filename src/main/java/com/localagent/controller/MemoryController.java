package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.MemoryRequest;
import com.localagent.dto.PageResponse;
import com.localagent.model.Memory;
import com.localagent.service.MemoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Xem, thêm, xóa trí nhớ dài hạn. */
@RestController
@RequestMapping("${base.api}" + ApiPath.MEMORIES)
@RequiredArgsConstructor
public class MemoryController {

    private final MemoryService memoryService;

    @GetMapping
    public PageResponse<Memory> listMemories(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        return PageResponse.fromPage(memoryService.listMemories(PageResponse.toPageable(page, size)), memory -> memory);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addMemory(@Valid @RequestBody MemoryRequest request) {
        memoryService.saveMemory(request.getContent());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMemory(@PathVariable String id) {
        memoryService.deleteMemory(id);
    }
}
