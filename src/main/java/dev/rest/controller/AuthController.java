package dev.rest.controller;

import dev.rest.dto.LoginRequest;
import dev.rest.dto.SignupRequest;
import dev.rest.entity.User;
import dev.rest.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Tag(name = "Auth", description = "회원가입/로그인")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "로그인",
            description = "테스트 계정1: kim_dev / kim1234, 테스트2: lee_code / lee1234, 테스트3: park_tech / park1234"
    )
    @PostMapping("/login")
    public ResponseEntity<EntityModel<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        User user = authService.login(request);

        AuthResponse response = new AuthResponse(user.getId(), user.getUsername(), "로그인 성공");

        EntityModel<AuthResponse> entityModel = EntityModel.of(response);
        entityModel.add(Link.of("/api/products").withRel("products"));
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        return ResponseEntity.ok(entityModel);
    }

    @Operation(
            summary = "회원가입",
            description = "username(아이디), password(비밀번호), email 입력으로 신규 계정 생성"
    )
    @PostMapping("/signup")
    public ResponseEntity<EntityModel<AuthResponse>> signup(@Valid @RequestBody SignupRequest request) {
        User user = authService.signup(request);

        AuthResponse response = new AuthResponse(user.getId(), user.getUsername(), "회원가입 성공");

        EntityModel<AuthResponse> entityModel = EntityModel.of(response);
        entityModel.add(linkTo(methodOn(AuthController.class).login(null)).withRel("login"));
        entityModel.add(Link.of("/swagger-ui/index.html").withRel("profile"));

        return ResponseEntity.created(
                linkTo(methodOn(AuthController.class).login(null)).toUri()
        ).body(entityModel);
    }
}
