package com.jobportal.config;

import com.jobportal.exception.ForbiddenException;
import com.jobportal.exception.UnauthorizedException;
import com.jobportal.model.enums.Role;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute(SessionConstants.USER_ID) == null) {
            throw new UnauthorizedException("Please log in to continue");
        }

        String path = request.getRequestURI();
        if (path.startsWith("/api/admin")) {
            Object roleAttr = session.getAttribute(SessionConstants.USER_ROLE);
            if (!(roleAttr instanceof Role role) || role != Role.ADMIN) {
                throw new ForbiddenException("Admin access is required");
            }
        }

        return true;
    }
}
