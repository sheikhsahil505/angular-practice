package com.exam.service;

import com.exam.entity.User;
import com.exam.entity.UserRole;
import org.springframework.http.ResponseEntity;

import java.util.Set;

public interface UserService {
     ResponseEntity<?> createUser(User user, Set<UserRole> userRoles);

     User findByUsername(String username);

     void deleteByUsername(String username);
}
