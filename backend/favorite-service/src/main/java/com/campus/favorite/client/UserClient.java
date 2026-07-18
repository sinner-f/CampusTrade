package com.campus.favorite.client;

import com.campus.favorite.dto.UserInternalResponse;

public interface UserClient {
    UserInternalResponse getUser(Long userId);
}
