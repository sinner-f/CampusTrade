package com.campus.file.controller;


import org.springframework.beans.factory.annotation.Value;
import com.campus.common.constant.SecurityConstants;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.Result;
import com.campus.common.result.ResultCode;
import com.campus.common.security.GatewayHeaderValidator;
import com.campus.file.dto.FileInfoResponse;
import com.campus.file.dto.FileUploadResponse;
import com.campus.file.service.FileStorageService;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/files")
public class FileController {
    private final FileStorageService fileStorageService;
    private final GatewayHeaderValidator gatewayHeaders;

    public FileController(FileStorageService fileStorageService,
                          @Value("${security.internal-token}") String internalToken) {
        this.fileStorageService = fileStorageService;
        this.gatewayHeaders = new GatewayHeaderValidator(internalToken);
    }

    @PostMapping("/upload")
    public Result<FileUploadResponse> upload(
        @RequestHeader(value = SecurityConstants.USER_ID_HEADER, required = false) Long userId,
        @RequestHeader(value = SecurityConstants.INTERNAL_TOKEN_HEADER, required = false) String internalToken,
        @RequestParam("file") MultipartFile file,
        @RequestParam("type") String type
    ) {
        return Result.success(fileStorageService.store(file, type, gatewayHeaders.requireUser(userId, internalToken)));
    }

    @GetMapping("/info")
    public Result<FileInfoResponse> info(@RequestParam String url) {
        if (!StringUtils.hasText(url)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件 URL 不能为空");
        }
        return Result.success(fileStorageService.getInfo(url));
    }
}
