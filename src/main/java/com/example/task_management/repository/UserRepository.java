package com.example.task_management.repository;

import com.example.task_management.model.User;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@Repository
public class UserRepository{
    private final Map<Integer,User> users=new HashMap<>();
    private Integer nextId=1;

    //save user
    public User save(User user){
        if(user.getId()==null){
            user.setId(nextId++);
        }
        users.put(user.getId(),user);
        return user;
    }

    //read --- find user by id
    public User findById(Integer id){
        return users.get(id);
    }

    //read -- get all users
    public Collection<User> findAll(){
        return users.values();
    }

    //delete
    public boolean deleteById(Integer id){
        return users.remove(id)!=null;
    }

    //find user byy email
    public User findByEmail(String email){
        return users.values().stream().filter(
                user-> user.getEmail().equalsIgnoreCase(email)
        ).findFirst().orElse(null);
    }

}