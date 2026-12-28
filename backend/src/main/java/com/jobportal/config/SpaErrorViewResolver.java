package com.jobportal.config;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.springframework.boot.autoconfigure.web.servlet.error.ErrorViewResolver;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.ModelAndView;

/**
 * Serves React's index.html for client-side routes when frontend assets are bundled into static/.
 */
@Component
public class SpaErrorViewResolver implements ErrorViewResolver {

    @Override
    public ModelAndView resolveErrorView(HttpServletRequest request, HttpStatus status, Map<String, Object> model) {
        String path = request.getRequestURI();
        if (status == HttpStatus.NOT_FOUND && path != null && !path.startsWith("/api")) {
            Resource indexResource = new ClassPathResource("static/index.html");
            if (indexResource.exists()) {
                return new ModelAndView("forward:/index.html");
            }
        }
        return null;
    }
}
