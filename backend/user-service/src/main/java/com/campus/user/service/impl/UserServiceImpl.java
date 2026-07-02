package com.campus.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.common.exception.BusinessException;
import com.campus.common.result.PageResult;
import com.campus.common.result.ResultCode;
import com.campus.user.dto.UserCreateRequest;
import com.campus.user.dto.UserInternalResponse;
import com.campus.user.dto.UserPublicResponse;
import com.campus.user.dto.UserUpdateRequest;
import com.campus.user.entity.User;
import com.campus.user.mapper.UserMapper;
import com.campus.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class UserServiceImpl implements UserService {
    private final UserMapper userMapper;

    public UserServiceImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public UserInternalResponse createUser(UserCreateRequest request) {
        if (!StringUtils.hasText(request.getEmail()) && !StringUtils.hasText(request.getPhone())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "邮箱或手机号至少填写一个");
        }
        if (findByAccountValue(request.getEmail()) != null || findByAccountValue(request.getPhone()) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "账号已存在");
        }

        User user = new User();
        user.setEmail(blankToNull(request.getEmail()));
        user.setPhone(blankToNull(request.getPhone()));
        user.setPasswordHash(request.getPasswordHash());
        user.setNickname(request.getNickname());
        user.setAvatar(request.getAvatar());
        user.setContact(request.getContact());
        user.setRole(StringUtils.hasText(request.getRole()) ? request.getRole() : "USER");
        user.setStatus("NORMAL");
        user.setRegisterType(StringUtils.hasText(request.getRegisterType()) ? request.getRegisterType() : inferRegisterType(request));
        userMapper.insert(user);
        return toInternal(user);
    }

    @Override
    public UserPublicResponse getPublicProfile(Long userId) {
        return toPublic(requireUser(userId));
    }

    @Override
    public UserInternalResponse getInternalProfile(Long userId) {
        return toInternal(requireUser(userId));
    }

    @Override
    public UserInternalResponse getByAccount(String account) {
        User user = findByAccountValue(account);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return toInternal(user);
    }

    @Override
    public PageResult<UserInternalResponse> listUsers(String keyword, String status, long page, long size) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(status)) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(User::getEmail, keyword)
                .or()
                .like(User::getPhone, keyword)
                .or()
                .like(User::getNickname, keyword));
        }
        wrapper.orderByDesc(User::getCreatedAt);
        Page<User> result = userMapper.selectPage(Page.of(Math.max(1, page), Math.min(50, Math.max(1, size))), wrapper);
        return PageResult.of(result.getRecords().stream().map(this::toInternal).toList(), result.getCurrent(), result.getSize(), result.getTotal());
    }

    @Override
    public UserPublicResponse updateProfile(Long userId, UserUpdateRequest request) {
        User user = requireUser(userId);
        if (StringUtils.hasText(request.getNickname())) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatar() != null) {
            user.setAvatar(request.getAvatar());
        }
        if (request.getContact() != null) {
            user.setContact(request.getContact());
        }
        userMapper.updateById(user);
        return toPublic(user);
    }

    @Override
    public UserInternalResponse updateStatus(Long userId, String status) {
        if (!"NORMAL".equals(status) && !"BANNED".equals(status) && !"DELETED".equals(status) && !"CANCELLED".equals(status)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户状态不合法");
        }
        User user = requireUser(userId);
        user.setStatus("DELETED".equals(status) ? "CANCELLED" : status);
        userMapper.updateById(user);
        return toInternal(user);
    }

    private User requireUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return user;
    }

    private User findByAccountValue(String account) {
        if (!StringUtils.hasText(account)) {
            return null;
        }
        return userMapper.selectOne(new LambdaQueryWrapper<User>()
            .eq(User::getEmail, account)
            .or()
            .eq(User::getPhone, account)
            .last("LIMIT 1"));
    }

    private UserPublicResponse toPublic(User user) {
        UserPublicResponse response = new UserPublicResponse();
        response.setId(user.getId());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private UserInternalResponse toInternal(User user) {
        UserInternalResponse response = new UserInternalResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setPasswordHash(user.getPasswordHash());
        response.setNickname(user.getNickname());
        response.setAvatar(user.getAvatar());
        response.setContact(user.getContact());
        response.setRole(user.getRole());
        response.setStatus(user.getStatus());
        response.setCreatedAt(user.getCreatedAt());
        response.setUpdatedAt(user.getUpdatedAt());
        return response;
    }

    private String inferRegisterType(UserCreateRequest request) {
        return StringUtils.hasText(request.getEmail()) ? "EMAIL" : "PHONE";
    }

    private String blankToNull(String value) {
        return StringUtils.hasText(value) ? value : null;
    }
}
