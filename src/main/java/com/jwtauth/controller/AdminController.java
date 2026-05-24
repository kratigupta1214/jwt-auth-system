package com.jwtauth.controller;

import com.jwtauth.dto.response.ApiResponse;
import com.jwtauth.dto.response.UserResponse;
import com.jwtauth.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Admin-only endpoints protected by ROLE_ADMIN.
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final UserService userService;

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard() {
        List<UserResponse> users = userService.getAllUsers();
        long adminCount = users.stream().filter(u -> u.getRole().name().equals("ADMIN")).count();
        long userCount = users.size() - adminCount;

        Map<String, Object> stats = Map.of(
                "totalUsers", users.size(),
                "adminCount", adminCount,
                "userCount", userCount,
                "message", "Welcome to the admin dashboard"
        );
        return ResponseEntity.ok(ApiResponse.success("Dashboard data", stats));
    }

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(ApiResponse.success("All users retrieved", users));
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success("User retrieved", user));
    }
}
