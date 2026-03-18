package dev.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record SignupRequest(

    @NotBlank
    @Schema(description = "사용자 아이디", example = "new_user")
    String username,

    @NotBlank
    @Schema(description = "비밀번호", example = "pass1234")
    String password,

    @NotBlank
    @Email
    @Schema(description = "이메일", example = "newuser@fisa.com")
    String email

) {}
