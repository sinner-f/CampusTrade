package com.campus.admin.service;

import com.campus.admin.dto.UserSummaryResponse;
import com.campus.common.result.PageResult;

public interface AdminUserService {
    PageResult<UserSummaryResponse> list(String keyword, String status, long page, long size);
    void ban(Long adminId, Long userId);
    void unban(Long adminId, Long userId);
}
