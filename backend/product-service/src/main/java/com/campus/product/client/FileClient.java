package com.campus.product.client;

import com.campus.product.dto.FileInfoResponse;

public interface FileClient {
    FileInfoResponse getInfo(String url);
}
