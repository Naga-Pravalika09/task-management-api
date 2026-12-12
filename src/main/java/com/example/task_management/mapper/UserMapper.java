
package com.example.task_management.mapper;

import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Converts a User entity into a UserResponseDTO.
    public UserResponseDTO toResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
