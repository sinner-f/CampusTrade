package com.campus.product.client;

import com.campus.product.dto.UserInternalResponse;

public interface UserClient {
    UserInternalResponse getUser(Long userId);
}
