package com.guardians.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CsrfFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final OriginValidationFilter originValidationFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(Customizer.withDefaults())
                // 쿠키 기반 CSRF 토큰(XSRF-TOKEN)은 프론트/백엔드가 서로 다른(또는 아직 미확정인)
                // 등록 도메인에 배포되면 프론트 JS가 토큰 쿠키를 읽지 못해 사실상 무력화된다.
                // OriginValidationFilter로 대체한다 - 배포 도메인 구조와 무관하게 동작한다.
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(originValidationFilter, CsrfFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                )
                // Spring Security 인증 체계를 사용하지 않음
                // 실제 인증/권한 처리는 각 컨트롤러의 SessionUtil이 담당
                .authorizeHttpRequests(auth -> auth
                        .anyRequest().permitAll()
                )
                .httpBasic(basic -> basic.disable())
                .formLogin(form -> form.disable())
                .build();
    }
}
