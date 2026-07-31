package com.guardians.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

/**
 * 쿠키 기반 CSRF 토큰(CookieCsrfTokenRepository)은 프론트/백엔드가 서로 다른(또는 아직 미확정인)
 * 등록 도메인에 배포되면 프론트 JS가 토큰 쿠키 값을 읽을 수 없어 사실상 무력화된다.
 * 대신 상태 변경 요청(POST/PUT/PATCH/DELETE)의 Origin(없으면 Referer)을 CorsConfig와 같은
 * 허용 origin 목록과 대조한다 - 배포 도메인 구조가 어떻게 정해지든 동일하게 동작한다.
 */
@Component
public class OriginValidationFilter extends OncePerRequestFilter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS");

    private final List<String> allowedOrigins;

    public OriginValidationFilter(@Value("${app.cors.allowed-origins:http://localhost:5173}") String allowedOriginsProperty) {
        this.allowedOrigins = Arrays.stream(allowedOriginsProperty.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (SAFE_METHODS.contains(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String origin = resolveOrigin(request);
        if (origin == null || !allowedOrigins.contains(origin)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Origin not allowed");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String resolveOrigin(HttpServletRequest request) {
        String origin = request.getHeader("Origin");
        if (origin != null) {
            return origin;
        }

        String referer = request.getHeader("Referer");
        if (referer == null) {
            return null;
        }

        try {
            URI uri = URI.create(referer);
            return uri.getScheme() + "://" + uri.getAuthority();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
