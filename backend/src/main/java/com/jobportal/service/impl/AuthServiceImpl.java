package com.jobportal.service.impl;

import com.jobportal.dto.request.LoginRequestDto;
import com.jobportal.dto.request.RegisterRequestDto;
import com.jobportal.dto.response.UserResponseDto;
import com.jobportal.exception.DuplicateResourceException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.model.User;
import com.jobportal.model.enums.Role;
import com.jobportal.repository.UserRepository;
import com.jobportal.service.AuthService;
import com.jobportal.util.PasswordEncoderUtil;
import java.util.Locale;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    public AuthServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public UserResponseDto register(RegisterRequestDto request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account with this email already exists");
        }

        User user = new User();
        user.setFullName(request.fullName().trim());
        user.setEmail(normalizedEmail);
        user.setPasswordHash(PasswordEncoderUtil.hash(request.password()));
        user.setRole(Role.APPLICANT);

        User saved = userRepository.save(user);
        return toDto(saved);
    }

    @Override
    public UserResponseDto login(LoginRequestDto request) {
        String normalizedEmail = request.email().trim().toLowerCase(Locale.ROOT);
        User user = userRepository.findByEmail(normalizedEmail)
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        if (!PasswordEncoderUtil.matches(request.password(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        return toDto(user);
    }

    @Override
    public UserResponseDto getCurrentUser(Long userId) {
        if (userId == null) {
            throw new UnauthorizedException("Not authenticated");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UnauthorizedException("User session is no longer valid"));
        return toDto(user);
    }

    private UserResponseDto toDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt());
    }
}
