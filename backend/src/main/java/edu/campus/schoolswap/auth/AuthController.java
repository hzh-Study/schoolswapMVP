package edu.campus.schoolswap.auth;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "账号认证", description = "用户注册、登录、退出和个人资料维护")
public class AuthController {
    private final AuthService auth;

    public AuthController(AuthService auth) { this.auth = auth; }

    @PostMapping("/auth/register")
    @Operation(summary = "注册普通用户账号")
    @ResponseStatus(HttpStatus.CREATED)
    public UserProfile register(@Valid @RequestBody RegisterRequest request, HttpSession session) {
        UserProfile user = auth.register(request);
        session.setAttribute("userId", user.userId());
        return user;
    }

    @PostMapping("/auth/login")
    @Operation(summary = "用户登录")
    public UserProfile login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        UserAccount user = auth.authenticate(request.username(), request.password());
        session.setAttribute("userId", user.userId());
        return UserProfile.from(user);
    }

    @PostMapping("/auth/logout")
    @Operation(summary = "退出登录")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpSession session) { session.invalidate(); }

    @GetMapping("/users/me")
    @Operation(summary = "查看当前用户资料")
    public UserProfile me(HttpSession session) {
        return auth.profile((String) session.getAttribute("userId"));
    }

    @PutMapping("/users/me")
    @Operation(summary = "修改当前用户资料")
    public UserProfile updateMe(@Valid @RequestBody UpdateProfileRequest request, HttpSession session) {
        return auth.updateProfile((String) session.getAttribute("userId"), request);
    }
}
