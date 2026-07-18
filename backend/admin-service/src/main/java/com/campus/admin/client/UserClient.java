package com.campus.admin.client;

import com.campus.common.result.PageResult;
import com.campus.admin.dto.UserSummaryResponse;

public interface UserClient {
    PageResult<UserSummaryResponse> list(String keyword, String status, long page, long size);
    UserSummaryResponse getUser(Long userId);
    void updateStatus(Long userId, String status);
}
