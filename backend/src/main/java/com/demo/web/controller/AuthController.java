package com.demo.web.controller;

import com.demo.web.dto.ApiResponse;
import com.demo.web.dto.AuthResponse;
import com.demo.web.dto.ChangePasswordRequest;
import com.demo.web.dto.LoginRequest;
import com.demo.web.dto.RegisterRequest;
import com.demo.web.model.User;
import com.demo.web.security.SecurityUtils;
import com.demo.web.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse> register(@Valid @RequestBody RegisterRequest req) {
        AuthResponse res = userService.register(req);
        return ResponseEntity.ok(ApiResponse.ok("注册成功", res));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@Valid @RequestBody LoginRequest req) {
        AuthResponse res = userService.login(req);
        return ResponseEntity.ok(ApiResponse.ok("登录成功", res));
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse> changePassword(@Valid @RequestBody ChangePasswordRequest req) {
        var up = SecurityUtils.getCurrentUser();
        if (up == null) return ResponseEntity.ok(ApiResponse.error("未登录"));
        userService.changePassword(up.userId(), req.getOldPassword(), req.getNewPassword());
        return ResponseEntity.ok(ApiResponse.ok("密码修改成功"));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> me() {
        var up = SecurityUtils.getCurrentUser();
        if (up == null) {
            return ResponseEntity.ok(ApiResponse.error("未登录"));
        }
        User user = userService.getUserById(up.userId());
        return ResponseEntity.ok(ApiResponse.ok("ok", java.util.Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "role", user.getRole().name(),
            "createdAt", user.getCreatedAt()
        )));
    }
}