package com.example.task_management.controller;

import com.example.task_management.dto.UserRequestDTO;
import com.example.task_management.dto.UserResponseDTO;
import com.example.task_management.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    public UserController(UserService userService){
        this.userService=userService;
    }

    //create user
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDTO addUser(
            @Valid @RequestBody UserRequestDTO request){
        return userService.addUser(request);
    }

    //get all users
    @GetMapping
    public Collection<UserResponseDTO> getAllUsers(){
        return userService.getAllUsers();
    }

    //get user by id
    @GetMapping("/{id}")
    public UserResponseDTO getUserById(@PathVariable Integer id){
        return userService.getUserById(id);
    }

    //update user
    @PutMapping("/{id}")
    public UserResponseDTO updateUser(
            @PathVariable Integer id,
            @Valid @RequestBody UserRequestDTO request
    ){
        return userService.updateUser(id,request);
    }

    //delete user
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@PathVariable Integer id){
        userService.deleteUser(id);
    }

}
