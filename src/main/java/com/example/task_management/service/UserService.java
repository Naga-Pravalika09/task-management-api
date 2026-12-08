package com.example.task_management.service;


import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.exception.*;
import com.example.task_management.repository.TaskRepository;
import com.example.task_management.model.User;
import com.example.task_management.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Collection;

@Service
public class UserService{
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;
    public UserService(UserRepository userRepository,
                       TaskRepository taskRepository){
        this.userRepository=userRepository;
        this.taskRepository = taskRepository;
    }

    //create user
    public UserResponseDTO addUser(UserRequestDTO request){
        User existingUser=userRepository.findByEmail(request.getEmail());
        if(existingUser!=null){
            throw new DuplicateResourceException("Email already exists");
        }
        User user=new User(null,
                request.getName(),
                request.getEmail()
                );
        User savedUser=userRepository.save(user);
        return convertToResponseDTO(savedUser);
    }

    //get all users
    public Collection<UserResponseDTO> getAllUsers(){
        return userRepository.findAll().stream().
                map(this::convertToResponseDTO).toList();
    }

    //get user by id
    public UserResponseDTO getUserById(Integer id){
        User user=userRepository.findById(id);
        if(user==null){
            throw new ResourceNotFoundException("User not found with ID:"+id);
        }
        return convertToResponseDTO(user);
    }

    //update user
    public UserResponseDTO updateUser(Integer id,UserRequestDTO request){
        User user=userRepository.findById(id);
        if(user==null){
            throw new ResourceNotFoundException("User not found with ID:"+id);
        }
        User existingUser=userRepository.findByEmail(request.getEmail());
        if(existingUser!=null && !existingUser.getId().equals(id)){
            throw new DuplicateResourceException("email already exists");
        }
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        User updatedUser=userRepository.save(user);
        return convertToResponseDTO(updatedUser);
    }



    //delete user
    public void deleteUser(Integer id) {

        // 1. Check whether the user exists
        User user = userRepository.findById(id);

        if (user == null) {
            throw new ResourceNotFoundException(
                    "User not found with ID: " + id
            );
        }

        // 2. Check whether the user has tasks
        boolean hasTasks = taskRepository.existsByUserId(id);

        if (hasTasks) {
            throw new ResourceConflictException(
                    "Cannot delete because the user has existing tasks"
            );
        }

        // 3. Delete the user
        userRepository.deleteById(id);
    }
    //convert model to response dto
    private UserResponseDTO convertToResponseDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail()
        );
    }
}