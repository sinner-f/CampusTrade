package com.campus.admin.service.impl;

import com.campus.admin.client.UserClient;
import com.campus.admin.dto.UserSummaryResponse;
import com.campus.admin.mapper.AdminOperationLogMapper;
import com.campus.admin.service.AdminUserService;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import org.springframework.stereotype.Service;

import static com.campus.admin.service.AdminLogSupport.log;

@Service
public class AdminUserServiceImpl implements AdminUserService {
    private final UserClient userClient;
    private final AdminOperationLogMapper logMapper;

    public AdminUserServiceImpl(UserClient userClient, AdminOperationLogMapper logMapper) {
        this.userClient = userClient;
        this.logMapper = logMapper;
    }

    @Override
    public PageResult<UserSummaryResponse> list(String keyword, String status, long page, long size) {
        return userClient.list(keyword, status, page, size);
    }

    @Override
    public void ban(Long adminId, Long userId) {
        if (adminId != null && adminId.equals(userId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "管理员不能封禁自己");
        }
        userClient.updateStatus(userId, "BANNED");
        log(logMapper, adminId, "BAN_USER", "USER", userId, "封禁用户");
    }

    @Override
    public void unban(Long adminId, Long userId) {
        userClient.updateStatus(userId, "NORMAL");
        log(logMapper, adminId, "UNBAN_USER", "USER", userId, "解封用户");
    }
}
