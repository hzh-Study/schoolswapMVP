package edu.campus.schoolswap.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record UserProfile(
        @Schema(description = "用户业务 ID", requiredMode = Schema.RequiredMode.REQUIRED)
        String userId,
        @Schema(description = "登录用户名", requiredMode = Schema.RequiredMode.REQUIRED)
        String username,
        @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED)
        String displayName,
        @Schema(description = "联系电话；管理员账号可为空", requiredMode = Schema.RequiredMode.NOT_REQUIRED)
        String phone,
        @Schema(description = "账号角色：USER 或 ADMIN", allowableValues = {"USER", "ADMIN"}, requiredMode = Schema.RequiredMode.REQUIRED)
        String role) {
    static UserProfile from(UserAccount user) {
        return new UserProfile(user.userId(), user.username(), user.displayName(), user.phone(),
                user.isAdmin() ? "ADMIN" : "USER");
    }
}
