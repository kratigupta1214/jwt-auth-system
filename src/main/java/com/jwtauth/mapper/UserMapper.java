package com.jwtauth.mapper;

import com.jwtauth.dto.response.UserResponse;
import com.jwtauth.entity.User;
import org.springframework.stereotype.Component;

/**
 * Maps between User entities and DTOs.
 */
@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        if (user == null) {
            return null;
        }
        return UserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
