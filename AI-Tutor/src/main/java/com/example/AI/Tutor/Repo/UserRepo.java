package com.example.AI.Tutor.Repo;

import com.example.AI.Tutor.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepo extends JpaRepository<User,Integer> {
    User findByusername(String username);
}
