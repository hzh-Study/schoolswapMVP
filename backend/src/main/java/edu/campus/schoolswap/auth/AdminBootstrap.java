package edu.campus.schoolswap.auth;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class AdminBootstrap implements ApplicationRunner {
    private final UserMapper users;
    private final String username;
    private final String password;

    public AdminBootstrap(UserMapper users,
                          @Value("${app.admin.username:}") String username,
                          @Value("${app.admin.password:}") String password) {
        this.users = users;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (username.isBlank() || password.isBlank() || users.findByUsername(username) != null) return;
        users.insertWithRole(UUID.randomUUID().toString(), username,
                new BCryptPasswordEncoder().encode(password), "系统管理员", "", 1);
    }
}
