package com.wovenreviews.preflight.domain.user.dto;

import com.wovenreviews.preflight.domain.user.User;
import com.wovenreviews.preflight.domain.user.UserRole;
import java.time.Instant;
import java.util.UUID;

public record UserResponse(UUID id, String name, String email, UserRole role, Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(), user.getName(), user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
