package dev.rest.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

    @NotBlank
    @Schema(description = "사용자 아이디", example = "kim_dev")
    String username,

    @NotBlank
    @Schema(description = "비밀번호", example = "kim1234")
    String password

) {}
