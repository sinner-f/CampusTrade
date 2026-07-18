package com.campus.message.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.common.security.GatewayHeaderValidator;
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
    private final GatewayHeaderValidator gatewayHeaders;

    public MessageController(MessageService messageService,
                             @Value("${security.internal-token}") String internalToken) {
        this.messageService = messageService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @GetMapping
    public Result<PageResult<MessageResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long conversationId,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "20") long size
    ) {
        return Result.success(messageService.listMessages(conversationId, gatewayHeaders.requireUser(userId, internalToken), page, size));
    }

    @PostMapping
    public Result<MessageResponse> send(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long conversationId,
        @RequestBody MessageSendRequest request
    ) {
        return Result.success(messageService.send(conversationId, gatewayHeaders.requireUser(userId, internalToken), request.getContent()));
    }
}
