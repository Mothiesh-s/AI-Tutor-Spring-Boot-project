package com.example.AI.Tutor.Service;

import com.example.AI.Tutor.Model.User;
import com.example.AI.Tutor.Repo.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;




@Service
public class UserService {

    @Autowired
    UserRepo repo;

    public String save(User user){
        repo.save(user);
        return "success";
    }


}