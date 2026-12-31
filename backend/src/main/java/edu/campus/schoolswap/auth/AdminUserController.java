package edu.campus.schoolswap.auth;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@Tag(name = "用户管理", description = "预置管理员的账号管理操作")
public class AdminUserController {
    private final AdminUserService adminUsers;

    public AdminUserController(AdminUserService adminUsers) { this.adminUsers = adminUsers; }

    @GetMapping
    @Operation(summary = "查看用户列表")
    public List<AdminUserView> list(HttpSession session) {
        return adminUsers.listUsers((String) session.getAttribute("userId"));
    }

    @PutMapping("/{userId}/status")
    @Operation(summary = "停用或恢复普通用户账号")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setStatus(@PathVariable String userId, @Valid @RequestBody SetAccountStatusRequest request,
                          HttpSession session) {
        adminUsers.setStatus((String) session.getAttribute("userId"), userId, request.active());
    }
}
