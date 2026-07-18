package com.campus.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.report.client.MessageClient;
import com.campus.report.client.ProductClient;
import com.campus.report.client.UserClient;
import com.campus.report.dto.ReportCreateRequest;
import com.campus.report.dto.ReportResponse;
import com.campus.report.dto.ReportStatusUpdateRequest;
import com.campus.report.entity.Report;
import com.campus.report.mapper.ReportMapper;
import com.campus.report.service.ReportService;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ReportServiceImpl implements ReportService {
    private static final Set<String> TARGET_TYPES = Set.of("PRODUCT", "MESSAGE", "USER");
    private static final Set<String> HANDLE_STATUSES = Set.of("RESOLVED", "REJECTED");

    private final ReportMapper reportMapper;
    private final ProductClient productClient;
    private final UserClient userClient;
    private final MessageClient messageClient;

    public ReportServiceImpl(ReportMapper reportMapper,
                             ProductClient productClient,
                             UserClient userClient,
                             MessageClient messageClient) {
        this.reportMapper = reportMapper;
        this.productClient = productClient;
        this.userClient = userClient;
        this.messageClient = messageClient;
    }

    @Override
    @Transactional
    public Long submit(Long reporterId, ReportCreateRequest request) {
        requireLogin(reporterId);
        validateCreate(request);
        ensureTargetExists(request.getTargetType(), request.getTargetId());
        Report existing = reportMapper.selectOne(new LambdaQueryWrapper<Report>()
            .eq(Report::getReporterId, reporterId)
            .eq(Report::getTargetType, request.getTargetType())
            .eq(Report::getTargetId, request.getTargetId())
            .eq(Report::getStatus, "PENDING")
            .last("LIMIT 1"));
        if (existing != null) {
            throw new BusinessException(ResultCode.CONFLICT, "请勿重复提交待处理举报");
        }

        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(request.getTargetType());
        report.setTargetId(request.getTargetId());
        report.setReason(request.getReason().trim());
        report.setStatus("PENDING");
        report.setCreatedAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        reportMapper.insert(report);
        return report.getId();
    }

    @Override
    public PageResult<ReportResponse> myReports(Long reporterId, long page, long size) {
        requireLogin(reporterId);
        Page<Report> result = reportMapper.selectPage(Page.of(normalPage(page), normalSize(size)),
            new LambdaQueryWrapper<Report>()
                .eq(Report::getReporterId, reporterId)
                .orderByDesc(Report::getCreatedAt));
        return toPage(result);
    }

    @Override
    public PageResult<ReportResponse> list(String status, String targetType, long page, long size) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(Report::getStatus, status);
        }
        if (StringUtils.hasText(targetType)) {
            wrapper.eq(Report::getTargetType, targetType);
        }
        wrapper.orderByDesc(Report::getCreatedAt);
        return toPage(reportMapper.selectPage(Page.of(normalPage(page), normalSize(size)), wrapper));
    }

    @Override
    public ReportResponse detail(Long reportId) {
        return toResponse(requireReport(reportId));
    }

    @Override
    @Transactional
    public void updateStatus(Long reportId, Long handlerId, ReportStatusUpdateRequest request) {
        Report report = requireReport(reportId);
        if (request == null || !HANDLE_STATUSES.contains(request.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "举报处理状态不合法");
        }
        if (!"PENDING".equals(report.getStatus())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "只有待处理举报可以变更状态");
        }
        String handleResult = request.getHandleResult() == null ? "" : request.getHandleResult().trim();
        if (!StringUtils.hasText(handleResult)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "处理结果不能为空");
        }
        report.setStatus(request.getStatus());
        report.setHandleResult(handleResult);
        report.setHandlerId(handlerId != null ? handlerId : request.getHandlerId());
        report.setHandledAt(LocalDateTime.now());
        report.setUpdatedAt(LocalDateTime.now());
        reportMapper.updateById(report);
    }

    private void validateCreate(ReportCreateRequest request) {
        if (request == null || !TARGET_TYPES.contains(request.getTargetType())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "举报目标类型不合法");
        }
        if (request.getTargetId() == null || request.getTargetId() <= 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "举报目标不能为空");
        }
        String reason = request.getReason() == null ? "" : request.getReason().trim();
        if (reason.length() < 5 || reason.length() > 255) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "举报原因需为 5-255 个字符");
        }
    }

    private void ensureTargetExists(String targetType, Long targetId) {
        boolean exists = switch (targetType) {
            case "PRODUCT" -> productClient.exists(targetId);
            case "MESSAGE" -> messageClient.exists(targetId);
            case "USER" -> userClient.exists(targetId);
            default -> false;
        };
        if (!exists) {
            throw new BusinessException(ResultCode.NOT_FOUND, "举报目标不存在");
        }
    }

    private Report requireReport(Long reportId) {
        Report report = reportMapper.selectById(reportId);
        if (report == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "举报不存在");
        }
        return report;
    }

    private void requireLogin(Long reporterId) {
        if (reporterId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "请先登录");
        }
    }

    private long normalPage(long page) {
        return Math.max(1, page);
    }

    private long normalSize(long size) {
        return Math.min(50, Math.max(1, size));
    }

    private PageResult<ReportResponse> toPage(Page<Report> page) {
        return PageResult.of(page.getRecords().stream().map(this::toResponse).toList(), page.getCurrent(), page.getSize(), page.getTotal());
    }

    private ReportResponse toResponse(Report report) {
        ReportResponse response = new ReportResponse();
        response.setId(report.getId());
        response.setReporterId(report.getReporterId());
        response.setTargetType(report.getTargetType());
        response.setTargetId(report.getTargetId());
        response.setReason(report.getReason());
        response.setStatus(report.getStatus());
        response.setHandleResult(report.getHandleResult());
        response.setHandlerId(report.getHandlerId());
        response.setHandledAt(report.getHandledAt());
        response.setCreatedAt(report.getCreatedAt());
        response.setUpdatedAt(report.getUpdatedAt());
        return response;
    }
}
