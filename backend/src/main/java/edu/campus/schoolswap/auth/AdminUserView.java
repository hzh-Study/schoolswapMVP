package edu.campus.schoolswap.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record AdminUserView(
        @Schema(description = "用户业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String userId,
        @Schema(description = "登录用户名", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,
        @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED)
        String displayName,
        @Schema(description = "联系电话", requiredMode = Schema.RequiredMode.REQUIRED)
        String phone,
        @Schema(description = "账号角色：USER 或 ADMIN", allowableValues = {"USER", "ADMIN"}, requiredMode = Schema.RequiredMode.REQUIRED)
        String role,
        @Schema(description = "账号是否启用", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean active) { }
