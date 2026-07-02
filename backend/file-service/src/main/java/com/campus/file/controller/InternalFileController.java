package com.campus.file.controller;



import org.springframework.beans.factory.annotation.Value;
import com.campus.common.security.SecuritySecretValidator;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.file.dto.FileInfoResponse;
import com.campus.file.service.FileStorageService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/v1/files")
public class InternalFileController {
    private final FileStorageService fileStorageService;
    private final String internalToken;

    public InternalFileController(
        FileStorageService fileStorageService,
        @Value("${security.internal-token}") String internalToken
    ) {
        this.fileStorageService = fileStorageService;
        this.internalToken = SecuritySecretValidator.requireInternalToken(internalToken);
    }

    @GetMapping("/info")
    public Result<FileInfoResponse> info(
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String token,
        @RequestParam String url
    ) {
        checkInternalToken(token);
        if (!StringUtils.hasText(url)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件 URL 不能为空");
        }
        return Result.success(fileStorageService.getInfo(url));
    }

    private void checkInternalToken(String token) {
        if (!StringUtils.hasText(token) || !internalToken.equals(token)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "内部访问令牌无效");
        }
    }
}
