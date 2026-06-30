package com.campus.file.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.ResultCode;
import com.campus.file.dto.FileInfoResponse;
import com.campus.file.dto.FileUploadResponse;
import com.campus.file.entity.FileRecord;
import com.campus.file.mapper.FileRecordMapper;
import com.campus.file.properties.FileStorageProperties;
import com.campus.file.service.FileStorageService;
import com.campus.file.util.FileNameUtils;
import com.campus.file.util.FileTypeValidator;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class LocalFileStorageServiceImpl implements FileStorageService {
    private final FileRecordMapper fileRecordMapper;
    private final FileStorageProperties properties;

    public LocalFileStorageServiceImpl(FileRecordMapper fileRecordMapper, FileStorageProperties properties) {
        this.fileRecordMapper = fileRecordMapper;
        this.properties = properties;
    }

    @Override
    public FileUploadResponse store(MultipartFile file, String type, Long uploaderId) {
        if (uploaderId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能上传空文件");
        }
        if (file.getSize() > properties.getMaxSizeBytes()) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件大小不能超过 5MB");
        }
        String fileType = toFileType(type);
        String extension = FileTypeValidator.validateImage(file.getOriginalFilename(), file.getContentType());
        String storedName = FileNameUtils.uuidName(extension);
        Path relativeDir = relativeDirectory(type);
        Path root = Path.of(properties.getUploadRoot()).toAbsolutePath().normalize();
        Path targetDir = root.resolve(relativeDir).normalize();
        Path targetPath = targetDir.resolve(storedName).normalize();
        if (!targetPath.startsWith(root)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "文件路径不合法");
        }

        try {
            Files.createDirectories(targetDir);
            file.transferTo(targetPath);
        } catch (IOException ex) {
            throw new BusinessException(ResultCode.SYSTEM_ERROR, "文件保存失败");
        }

        String url = "/uploads/" + relativeDir.resolve(storedName).toString().replace('\\', '/');
        FileRecord record = new FileRecord();
        record.setUploaderId(uploaderId);
        record.setFileType(fileType);
        record.setOriginalName(file.getOriginalFilename());
        record.setStoredName(storedName);
        record.setUrl(url);
        record.setLocalPath(targetPath.toString());
        record.setSizeBytes(file.getSize());
        record.setContentType(file.getContentType());
        record.setStatus("NORMAL");
        record.setCreatedAt(LocalDateTime.now());
        fileRecordMapper.insert(record);

        FileUploadResponse response = new FileUploadResponse();
        response.setUrl(url);
        response.setFilename(storedName);
        response.setSize(file.getSize());
        response.setContentType(file.getContentType());
        return response;
    }

    @Override
    public FileInfoResponse getInfo(String url) {
        FileRecord record = fileRecordMapper.selectOne(new LambdaQueryWrapper<FileRecord>()
            .eq(FileRecord::getUrl, url)
            .eq(FileRecord::getStatus, "NORMAL")
            .last("LIMIT 1"));
        if (record == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文件不存在");
        }
        return toResponse(record);
    }

    private String toFileType(String type) {
        if ("product".equals(type)) {
            return "PRODUCT_IMAGE";
        }
        if ("avatar".equals(type)) {
            return "AVATAR";
        }
        throw new BusinessException(ResultCode.BAD_REQUEST, "上传类型不支持");
    }

    private Path relativeDirectory(String type) {
        if ("avatar".equals(type)) {
            return Path.of("avatars");
        }
        LocalDate today = LocalDate.now();
        return Path.of("products", String.valueOf(today.getYear()), "%02d".formatted(today.getMonthValue()));
    }

    private FileInfoResponse toResponse(FileRecord record) {
        FileInfoResponse response = new FileInfoResponse();
        response.setId(record.getId());
        response.setUploaderId(record.getUploaderId());
        response.setFileType(record.getFileType());
        response.setOriginalName(record.getOriginalName());
        response.setStoredName(record.getStoredName());
        response.setUrl(record.getUrl());
        response.setSize(record.getSizeBytes());
        response.setContentType(record.getContentType());
        response.setStatus(record.getStatus());
        response.setCreatedAt(record.getCreatedAt());
        return response;
    }
}
