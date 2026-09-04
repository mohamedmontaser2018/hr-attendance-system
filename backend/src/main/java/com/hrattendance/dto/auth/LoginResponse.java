package com.hrattendance.dto.auth;

import java.util.Set;

public record LoginResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String username,
        String fullName,
        Set<String> roles,
        Set<String> permissions
) {
}
