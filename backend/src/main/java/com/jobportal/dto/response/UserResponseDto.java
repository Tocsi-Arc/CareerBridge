package com.jobportal.dto.response;

import com.jobportal.model.enums.Role;
import java.time.LocalDateTime;

public record UserResponseDto(
        Long id,
        String fullName,
        String email,
        Role role,
        LocalDateTime createdAt) {
}
