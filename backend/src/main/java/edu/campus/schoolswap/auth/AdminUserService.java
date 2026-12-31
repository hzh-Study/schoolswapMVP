package edu.campus.schoolswap.auth;

import edu.campus.schoolswap.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {
    private final UserMapper users;

    public AdminUserService(UserMapper users) { this.users = users; }

    public List<AdminUserView> listUsers(String actorId) {
        requireAdmin(actorId);
        return users.findUsers();
    }

    @Transactional
    public void setStatus(String actorId, String targetId, boolean active) {
        requireAdmin(actorId);
        UserAccount target = users.findByUserIdIncludingDisabled(targetId);
        if (target == null || target.isAdmin()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "USER_NOT_FOUND", "普通用户不存在");
        }
        users.setAccountStatus(targetId, active ? 0 : 1);
    }

    private void requireAdmin(String actorId) {
        UserAccount actor = users.findByUserId(actorId);
        if (actor == null || !actor.isActive()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "LOGIN_REQUIRED", "请先登录");
        }
        if (!actor.isAdmin()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "ADMIN_REQUIRED", "仅管理员可以执行此操作");
        }
    }
}
