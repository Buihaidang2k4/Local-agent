package com.localagent.controller;

import com.localagent.common.ApiPath;
import com.localagent.dto.BranchRequest;
import com.localagent.dto.ConversationResponse;
import com.localagent.dto.MessagePageResponse;
import com.localagent.dto.PageResponse;
import com.localagent.dto.RenameRequest;
import com.localagent.service.ConversationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("${base.api}" + ApiPath.CONVERSATIONS)
@RequiredArgsConstructor
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    public PageResponse<ConversationResponse> listConversations(
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        return PageResponse.fromPage(
                conversationService.listConversations(query, PageResponse.toPageable(page, size)),
                ConversationResponse::fromConversation);
    }

    @GetMapping("/{id}" + ApiPath.MESSAGES)
    public MessagePageResponse getConversationMessages(
            @PathVariable String id,
            @RequestParam(required = false) Integer before,
            @RequestParam(defaultValue = "50") int size) {

        return MessagePageResponse.slice(conversationService.getConversationMessages(id), before, size);
    }

    @PatchMapping("/{id}")
    public ConversationResponse renameConversation(@PathVariable String id, @Valid @RequestBody RenameRequest request) {
        return ConversationResponse.fromConversation(conversationService.renameConversation(id, request.getTitle()));
    }

    @PostMapping("/{id}" + ApiPath.BRANCHES)
    @ResponseStatus(HttpStatus.CREATED)
    public ConversationResponse createBranchConversation(
            @PathVariable String id,
            @Valid @RequestBody(required = false) BranchRequest request) {

        String title = request == null ? null : request.getTitle();
        return ConversationResponse.fromConversation(conversationService.createBranchConversation(id, title));
    }

    @GetMapping("/{id}" + ApiPath.BRANCHES)
    public PageResponse<ConversationResponse> listBranchConversations(
            @PathVariable String id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "30") int size) {

        return PageResponse.fromPage(
                conversationService.listBranchConversations(id, PageResponse.toPageable(page, size)),
                ConversationResponse::fromConversation);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteConversation(@PathVariable String id) {
        conversationService.deleteConversation(id);
    }
}
