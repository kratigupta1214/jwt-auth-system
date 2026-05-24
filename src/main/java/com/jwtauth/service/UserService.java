package com.jwtauth.service;

import com.jwtauth.dto.response.UserResponse;

import java.util.List;

/**
 * User profile and admin user management operations.
 */
public interface UserService {

    UserResponse getCurrentUser(String email);

    List<UserResponse> getAllUsers();

    UserResponse getUserById(Long id);
}
