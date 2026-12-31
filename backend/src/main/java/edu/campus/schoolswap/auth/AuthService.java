package edu.campus.schoolswap.auth;

import edu.campus.schoolswap.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class AuthService {
    private final UserMapper users;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserMapper users) { this.users = users; }

    @Transactional
    public UserProfile register(RegisterRequest request) {
        if (users.findByUsername(request.username()) != null) {
            throw new ApiException(HttpStatus.CONFLICT, "USERNAME_TAKEN", "用户名已被使用");
        }
        String userId = UUID.randomUUID().toString();
        users.insert(userId, request.username(), passwordEncoder.encode(request.password()),
                request.displayName().trim(), request.phone());
        return UserProfile.from(users.findByUserId(userId));
    }

    public UserAccount authenticate(String username, String password) {
        UserAccount user = users.findByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.passwordHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "INVALID_CREDENTIALS", "用户名或密码错误");
        }
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "账号已停用");
        }
        return user;
    }

    public UserProfile profile(String userId) {
        UserAccount user = users.findByUserId(userId);
        if (user == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "SESSION_INVALID", "登录状态已失效");
        }
        if (!user.isActive()) throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "账号已停用");
        return UserProfile.from(user);
    }

    @Transactional
    public UserProfile updateProfile(String userId, UpdateProfileRequest request) {
        UserAccount current = users.findByUserId(userId);
        if (current == null || !current.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ACCOUNT_DISABLED", "账号不可用");
        }
        if (current.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN_PROFILE_READ_ONLY", "管理员资料由部署配置维护");
        }
        users.updateProfile(userId, request.displayName().trim(), request.phone());
        return profile(userId);
    }
}
