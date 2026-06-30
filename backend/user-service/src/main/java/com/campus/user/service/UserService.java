package com.campus.user.service;

import com.campus.user.dto.UserCreateRequest;
import com.campus.user.dto.UserInternalResponse;
import com.campus.user.dto.UserPublicResponse;
import com.campus.user.dto.UserUpdateRequest;

public interface UserService {
    UserInternalResponse createUser(UserCreateRequest request);
    UserPublicResponse getPublicProfile(Long userId);
    UserInternalResponse getInternalProfile(Long userId);
    UserInternalResponse getByAccount(String account);
    UserPublicResponse updateProfile(Long userId, UserUpdateRequest request);
    UserInternalResponse updateStatus(Long userId, String status);
}
