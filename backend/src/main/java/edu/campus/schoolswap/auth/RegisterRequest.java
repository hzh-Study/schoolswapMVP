package edu.campus.schoolswap.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterRequest(
        @Schema(description = "登录用户名", example = "student01", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 4, max = 32) @Pattern(regexp = "[A-Za-z0-9_]+") String username,
        @Schema(description = "登录密码，至少 8 位", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(min = 8, max = 72) String password,
        @Schema(description = "校园内展示昵称", example = "小林", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 40) String displayName,
        @Schema(description = "中国大陆手机号", example = "13800138000", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "1[3-9]\\d{9}") String phone) { }
