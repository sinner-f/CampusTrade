package com.campus.admin.service;

import com.campus.admin.entity.AdminOperationLog;
import com.campus.admin.mapper.AdminOperationLogMapper;
import java.time.LocalDateTime;

public final class AdminLogSupport {
    private AdminLogSupport() {
    }

    public static void log(AdminOperationLogMapper mapper, Long adminId, String operationType, String targetType, Long targetId, String content) {
        AdminOperationLog log = new AdminOperationLog();
        log.setAdminId(adminId);
        log.setOperationType(operationType);
        log.setTargetType(targetType);
        log.setTargetId(targetId);
        log.setContent(content);
        log.setCreatedAt(LocalDateTime.now());
        mapper.insert(log);
    }
}
