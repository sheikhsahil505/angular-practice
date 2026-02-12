package com.exam.service.serviceImpl;

import com.exam.entity.User;
import com.exam.entity.UserRole;
import com.exam.repository.RoleRepository;
import com.exam.repository.UserRepository;
import com.exam.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Override
    public ResponseEntity<?> createUser(User user, Set<UserRole> userRoles) {
        User byEmail = userRepository.findByEmail(user.getEmail());
        if (byEmail != null) {
            return new ResponseEntity<>("User already exists", HttpStatus.CONFLICT);
        } else {
            for (UserRole userRole : userRoles) {
                roleRepository.save(userRole.getRole());
            }
//            user.getUserRoles().addAll(userRoles);
            user.setUserRoles(userRoles);
            byEmail = this.userRepository.save(user);


        }
        return new ResponseEntity<>(byEmail, HttpStatus.CREATED);
    }

    @Override
    public User findByUsername(String username) {
        return this.userRepository.findByEmail(username);
    }

    @Override
    public void deleteByUsername(String username) {
        userRepository.delete(findByUsername(username));
    }
}
