package com.example.task_management.dto;

import com.example.task_management.model.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.Size;

public class UserRequestDTO {
    @NotBlank(message="Name is required")
    @Size(min = 3, message = "Name must contain at least 3 characters")
    private String name;
    @NotBlank(message="Email is required")
    @Email(message="enter a valid mail")
    private String email;

    //constructors
    public UserRequestDTO(){

    }
    public UserRequestDTO(String name,String email){
        this.name=name;
        this.email=email;
    }

    //getters and setters
    public String getName(){
        return name;
    }
    public void setName(String name){
        this.name=name;
    }

    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        this.email=email;
    }


}
