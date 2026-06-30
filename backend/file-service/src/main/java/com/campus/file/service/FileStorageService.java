package com.campus.file.service;

import com.campus.file.dto.FileInfoResponse;
import com.campus.file.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    FileUploadResponse store(MultipartFile file, String type, Long uploaderId);

    FileInfoResponse getInfo(String url);
}
