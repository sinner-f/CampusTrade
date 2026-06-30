package com.campus.file.service;

import com.campus.common.exception.BusinessException;
import com.campus.file.dto.FileUploadResponse;
import com.campus.file.entity.FileRecord;
import com.campus.file.mapper.FileRecordMapper;
import com.campus.file.properties.FileStorageProperties;
import com.campus.file.service.impl.LocalFileStorageServiceImpl;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class LocalFileStorageServiceImplTest {
    @TempDir
    Path uploadRoot;

    @Test
    void storesProductImageUnderYearMonthDirectoryAndReturnsUploadsUrl() throws Exception {
        FileRecordMapper mapper = mock(FileRecordMapper.class);
        LocalFileStorageServiceImpl service = service(mapper);
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "unsafe/desk.jpg",
            "image/jpeg",
            new byte[]{1, 2, 3}
        );

        FileUploadResponse response = service.store(file, "product", 18L);

        assertThat(response.getUrl()).matches("^/uploads/products/\\d{4}/\\d{2}/[0-9a-f\\-]{36}\\.jpg$");
        assertThat(response.getFilename()).endsWith(".jpg");
        assertThat(response.getSize()).isEqualTo(3L);
        assertThat(response.getContentType()).isEqualTo("image/jpeg");
        assertThat(Files.exists(uploadRoot.resolve(response.getUrl().substring("/uploads/".length())))).isTrue();
        verify(mapper).insert(any(FileRecord.class));
    }

    @Test
    void rejectsEmptyFile() {
        LocalFileStorageServiceImpl service = service(mock(FileRecordMapper.class));
        MockMultipartFile file = new MockMultipartFile("file", "empty.jpg", "image/jpeg", new byte[0]);

        assertThatThrownBy(() -> service.store(file, "product", 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("空文件");
    }

    @Test
    void rejectsFilesLargerThanFiveMb() {
        LocalFileStorageServiceImpl service = service(mock(FileRecordMapper.class));
        MockMultipartFile file = new MockMultipartFile(
            "file",
            "large.jpg",
            "image/jpeg",
            new byte[(5 * 1024 * 1024) + 1]
        );

        assertThatThrownBy(() -> service.store(file, "product", 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("大小");
    }

    @Test
    void rejectsUnknownUploadType() {
        LocalFileStorageServiceImpl service = service(mock(FileRecordMapper.class));
        MockMultipartFile file = new MockMultipartFile("file", "avatar.jpg", "image/jpeg", new byte[]{1});

        assertThatThrownBy(() -> service.store(file, "banner", 18L))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("上传类型");
    }

    private LocalFileStorageServiceImpl service(FileRecordMapper mapper) {
        FileStorageProperties properties = new FileStorageProperties();
        properties.setUploadRoot(uploadRoot.toString());
        return new LocalFileStorageServiceImpl(mapper, properties);
    }
}
