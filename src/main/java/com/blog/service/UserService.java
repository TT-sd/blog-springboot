package com.blog.service;

import com.blog.entity.User;
import com.blog.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserService {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    User register(String username, String password, String email);
    List<User> listAll();
    User findById(Integer id);
    long count();
    boolean deleteUser(Integer id);
    boolean updateRole(String username, String role);
    boolean changePassword(Integer userId, String oldPassword, String newPassword);
    boolean updateAvatar(Integer userId, String avatarPath);
}
