package edu.campus.schoolswap.common;

import io.swagger.v3.oas.annotations.media.Schema;

public record ApiError(
        @Schema(description = "稳定错误代码", requiredMode = Schema.RequiredMode.REQUIRED)
        String code,
        @Schema(description = "面向用户的错误说明", requiredMode = Schema.RequiredMode.REQUIRED)
        String message) { }
