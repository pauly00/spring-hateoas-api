package dev.rest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 설정
 *
 * [인증 방식 흐름 개요]
 *
 * 1. JWT (현재 실습 방향)
 *    - 로그인 시 서버가 JWT 발급 → 클라이언트가 매 요청마다 헤더에 포함
 *    - Authorization: Bearer {token}
 *    - 서버는 JWT 서명을 검증해서 사용자 식별
 *    - 구현: JwtFilter → SecurityFilterChain에 addFilterBefore() 로 등록
 *
 * 2. OAuth2 (개념)
 *    - 구글/카카오 같은 외부 인증 서버에 인증을 위임하는 방식
 *    - 두 가지 역할로 나뉨:
 *
 *    a) OAuth2 Client (소셜 로그인)
 *       - 사용자가 "구글로 로그인" 버튼 클릭 → 구글에서 인증 → 우리 서버로 토큰 전달
 *       - 의존성: spring-boot-starter-oauth2-client
 *       - 설정 예시:
 *         http.oauth2Login(Customizer.withDefaults());
 *
 *    b) OAuth2 Resource Server (JWT 검증 위임)
 *       - 발급된 JWT를 인증 서버(Authorization Server)에서 검증
 *       - 의존성: spring-boot-starter-oauth2-resource-server
 *       - 설정 예시:
 *         http.oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // 전체 허용 상태
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable) // REST API는 CSRF 불필요
            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll() // 인증 필요 경로(현재는 루트)
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
