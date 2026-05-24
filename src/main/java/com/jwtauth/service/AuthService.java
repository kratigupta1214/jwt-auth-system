package com.jwtauth.service;

import com.jwtauth.dto.request.LoginRequest;
import com.jwtauth.dto.request.RegisterRequest;
import com.jwtauth.dto.response.AuthResponse;

/**
 * Authentication operations: registration and login.
 */
public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
