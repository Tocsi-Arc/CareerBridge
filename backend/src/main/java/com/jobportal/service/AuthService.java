package com.jobportal.service;

import com.jobportal.dto.request.LoginRequestDto;
import com.jobportal.dto.request.RegisterRequestDto;
import com.jobportal.dto.response.UserResponseDto;

public interface AuthService {

    UserResponseDto register(RegisterRequestDto request);

    UserResponseDto login(LoginRequestDto request);

    UserResponseDto getCurrentUser(Long userId);
}
