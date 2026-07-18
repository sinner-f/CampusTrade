package com.campus.message.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.security.GatewayHeaderValidator;
import com.campus.common.result.PageResult;
import com.campus.common.result.Result;
import com.campus.message.client.ProductClient;
import com.campus.message.client.UserClient;
import com.campus.message.dto.ConversationCreateRequest;
import com.campus.message.dto.ConversationResponse;
import com.campus.message.dto.ProductSummaryResponse;
import com.campus.message.entity.Conversation;
import com.campus.message.service.ConversationService;
import com.campus.message.service.MessageService;
import com.campus.message.service.impl.ConversationResponseAssembler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    private final ConversationService conversationService;
    private final MessageService messageService;
    private final ProductClient productClient;
    private final UserClient userClient;
    private final GatewayHeaderValidator gatewayHeaders;

    public ConversationController(
        ConversationService conversationService,
        MessageService messageService,
        ProductClient productClient,
        UserClient userClient,
        @Value("${security.internal-token}") String internalToken
    ) {
        this.conversationService = conversationService;
        this.messageService = messageService;
        this.productClient = productClient;
        this.userClient = userClient;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping
    public Result<ConversationResponse> create(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestBody ConversationCreateRequest request
    ) {
        userId = gatewayHeaders.requireUser(userId, internalToken);
        Conversation conversation = conversationService.createOrGet(userId, request.getProductId(), request.getSellerId());
        ProductSummaryResponse product = productClient.getProduct(conversation.getProductId());
        Long otherUserId = userId.equals(conversation.getBuyerId()) ? conversation.getSellerId() : conversation.getBuyerId();
        return Result.success(ConversationResponseAssembler.toResponse(conversation, userId, product, userClient.getUser(otherUserId)));
    }

    @GetMapping
    public Result<PageResult<ConversationResponse>> list(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam(defaultValue = "1") long page,
        @RequestParam(defaultValue = "10") long size
    ) {
        return Result.success(conversationService.listConversations(gatewayHeaders.requireUser(userId, internalToken), page, size));
    }

    @PutMapping("/{conversationId}/read")
    public Result<Void> markRead(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @PathVariable Long conversationId
    ) {
        messageService.markRead(conversationId, gatewayHeaders.requireUser(userId, internalToken));
        return Result.success(null);
    }
}
