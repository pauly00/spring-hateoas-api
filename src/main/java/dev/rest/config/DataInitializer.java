package dev.rest.config;

import dev.rest.entity.User;
import dev.rest.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;

// 앱 시작 시 초기 유저의 placeholder 비밀번호를 BCrypt 해시로 교체
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String PLACEHOLDER = "$2a$10$placeholder";

    // username → 초기 비밀번호 매핑
    private static final Map<String, String> INITIAL_PASSWORDS = Map.of(
            "kim_dev",   "kim1234",
            "lee_code",  "lee1234",
            "park_tech", "park1234"
    );

    @Override
    public void run(ApplicationArguments args) {
        INITIAL_PASSWORDS.forEach((username, rawPassword) ->
                userRepository.findByUsername(username).ifPresent(user -> {
                    if (PLACEHOLDER.equals(user.getPassword())) {
                        user.setPassword(passwordEncoder.encode(rawPassword));
                        userRepository.save(user);
                    }
                })
        );
    }
}
