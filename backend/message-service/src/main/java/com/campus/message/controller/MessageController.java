package com.campus.message.controller;

import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.message.dto.MessageResponse;
import com.campus.message.dto.MessageSendRequest;
import com.campus.message.service.MessageService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/conversations/{conversationId}/messages")
public class MessageController {
    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @GetMapping
    public Result<PageResult<MessageResponse>> list(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @PathVariable Long conversationId,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "20") long size
    ) {
        return Result.success(messageService.listMessages(conversationId, userId, page, size));
    }

    @PostMapping
    public Result<MessageResponse> send(
        @RequestHeader(value = "X-User-Id", required = false) Long userId,
        @PathVariable Long conversationId,
        @RequestBody MessageSendRequest request
    ) {
        return Result.success(messageService.send(conversationId, userId, request.getContent()));
    }
}
