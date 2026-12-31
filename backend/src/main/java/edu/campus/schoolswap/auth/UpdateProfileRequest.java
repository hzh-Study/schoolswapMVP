package edu.campus.schoolswap.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

public record UpdateProfileRequest(
        @Schema(description = "新昵称，最多 40 字", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 40) String displayName,
        @Schema(description = "中国大陆手机号", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Pattern(regexp = "1[3-9]\\d{9}") String phone) { }
