package com.campus.message.controller;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.message.entity.MessageRecord;
import com.campus.message.mapper.MessageMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/messages")
public class InternalMessageController {
    private final MessageMapper messageMapper;
    private final String internalToken;

    public InternalMessageController(MessageMapper messageMapper,
                                     @Value("${security.internal-token}") String internalToken) {
        this.messageMapper = messageMapper;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @GetMapping("/{messageId}")
    public Result<MessageRecord> detail(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @PathVariable Long messageId
    ) {
        checkToken(token);
        MessageRecord message = messageMapper.selectById(messageId);
        if (message == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "消息不存在");
        }
        return Result.success(message);
    }

    private void checkToken(String token) {
        if (!StringUtils.hasText(token) || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "内部访问令牌无效");
        }
    }
}
