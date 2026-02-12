package com.exam.controller;

import com.exam.entity.Role;
import com.exam.entity.User;
import com.exam.entity.UserRole;
import com.exam.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor


public class UserController {
    private final UserService userService;

    @PostMapping()
    public ResponseEntity<?> createUser(@Valid @RequestBody User user ,BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return new ResponseEntity<>(bindingResult.getFieldError().getDefaultMessage(), HttpStatus.BAD_REQUEST);
        }
        Set<UserRole> roles = new HashSet<>();
        Role role = new Role();
        role.setRoleId(2L);
        role.setRoleName("NORMAL");
        UserRole userRole = new UserRole();
        userRole.setUser(user);
        userRole.setRole(role);
        roles.add(userRole);
        return new ResponseEntity<>(userService.createUser(user, roles), HttpStatus.CREATED);
    }

    @GetMapping("/{username}")
    public ResponseEntity<?> getUser(@PathVariable String username) {
        User byUsername = userService.findByUsername(username);
        if (byUsername == null) {
            return new ResponseEntity<>("User not found",HttpStatus.NOT_FOUND);
        }
        else return new ResponseEntity<>(byUsername, HttpStatus.OK);
    }
    @DeleteMapping("/{username}")
    public ResponseEntity<?> deleteUser(@PathVariable String username) {
        User byUsername = userService.findByUsername(username);
        if (byUsername == null) {
            return new ResponseEntity<>("User not found",HttpStatus.NOT_FOUND);
        }else{
            userService.deleteByUsername(username);
            return new ResponseEntity<>("User deleted successfully",HttpStatus.OK);
        }
    }
}
