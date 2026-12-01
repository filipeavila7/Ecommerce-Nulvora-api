package com.nulvora.nulvora.user.dto.response;

import com.nulvora.nulvora.user.entity.UserRole;

public record UserSuperAdminResponse(
        Long id,
        String name,
        String profileImageUrl,
        UserRole role
) {
}
