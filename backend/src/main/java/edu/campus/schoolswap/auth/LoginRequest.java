package edu.campus.schoolswap.auth;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank String username,
        @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED) @NotBlank String password) { }
