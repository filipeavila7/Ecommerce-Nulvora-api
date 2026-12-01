package com.nulvora.nulvora.user.mapper;

import com.nulvora.nulvora.user.dto.request.UserRequest;
import com.nulvora.nulvora.user.dto.request.UserSuperAdminRequest;
import com.nulvora.nulvora.user.dto.response.UserResponse;
import com.nulvora.nulvora.user.dto.response.UserSuperAdminResponse;
import com.nulvora.nulvora.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import com.nulvora.nulvora.upload.utils.MediaUtils;

@Mapper(componentModel = "spring")
public interface UserMapper {
    User toEntity(UserRequest request);

    @Mapping(
            target = "profileImageUrl",
            expression = "java(MediaUtils.toPublicUrl(user.getProfile().getProfileUrlImg()))"
    )
    UserResponse toUserResponse(User user);

    @Mapping(
            target = "profileImageUrl",
            expression = "java(MediaUtils.toPublicUrl(user.getProfile().getProfileUrlImg()))"
    )
    @Mapping(source = "userRole", target = "role")
    UserSuperAdminResponse toSuperUserResponse(User user);

    @Mapping(source = "userRole", target = "role")
    User toSuperEntity(UserSuperAdminRequest request);
}
