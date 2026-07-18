package com.campus.message.client;

import com.campus.message.dto.UserInternalResponse;
import java.util.List;

public interface UserClient {
    UserInternalResponse getUser(Long userId);

    List<UserInternalResponse> getUsers(List<Long> userIds);
}
