package edu.campus.schoolswap.auth;

import io.swagger.v3.oas.annotations.media.Schema;

public record SetAccountStatusRequest(
        @Schema(description = "是否启用该账号", requiredMode = Schema.RequiredMode.REQUIRED)
        boolean active) { }
