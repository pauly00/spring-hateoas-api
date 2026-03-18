package dev.rest.service;

import dev.rest.config.JwtUtil;
import dev.rest.dto.LoginRequest;
import dev.rest.dto.SignupRequest;
import dev.rest.entity.User;
import dev.rest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    // 로그인 성공 시 JWT 토큰 반환
    public String login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new RuntimeException("404 Not Found: 존재하지 않는 아이디"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("401 Unauthorized: 비밀번호가 일치하지 않아 로그인할 수 없습니다");
        }

        return jwtUtil.generateToken(user.getId());
    }

    public User signup(SignupRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new RuntimeException("409 Conflict: 이미 사용 중인 아이디");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException("409 Conflict: 이미 사용 중인 이메일");
        }

        User user = new User();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setEmail(request.email());

        return userRepository.save(user);
    }
}
