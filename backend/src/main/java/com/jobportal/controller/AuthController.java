package com.jobportal.controller;

import com.jobportal.config.SessionConstants;
import com.jobportal.dto.request.LoginRequestDto;
import com.jobportal.dto.request.RegisterRequestDto;
import com.jobportal.dto.response.UserResponseDto;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(
            @Valid @RequestBody RegisterRequestDto request,
            HttpServletRequest httpRequest) {
        UserResponseDto created = authService.register(request);
        createFreshSession(httpRequest, created);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponseDto> login(
            @Valid @RequestBody LoginRequestDto request,
            HttpServletRequest httpRequest) {
        UserResponseDto user = authService.login(request);
        createFreshSession(httpRequest, user);
        return ResponseEntity.ok(user);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDto> me(HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(false);
        if (session == null || !(session.getAttribute(SessionConstants.USER_ID) instanceof Long userId)) {
            throw new UnauthorizedException("Not authenticated");
        }
        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }

    private void createFreshSession(HttpServletRequest request, UserResponseDto user) {
        HttpSession oldSession = request.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = request.getSession(true);
        newSession.setAttribute(SessionConstants.USER_ID, user.id());
        newSession.setAttribute(SessionConstants.USER_ROLE, user.role());
    }
}
