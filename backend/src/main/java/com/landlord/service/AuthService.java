package com.landlord.service;

import com.landlord.dto.LoginResponse;
import com.landlord.entity.User;
import com.landlord.repository.UserRepository;
import com.landlord.security.JwtUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {
    private final UserRepository userRepo;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder encoder;

    public AuthService(UserRepository userRepo, JwtUtil jwtUtil, PasswordEncoder encoder) {
        this.userRepo = userRepo;
        this.jwtUtil = jwtUtil;
        this.encoder = encoder;
    }

    public LoginResponse login(Map<String, String> body) {
        String username = body.get("username");
        String password = body.get("password");
        User user = userRepo.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("用户名或密码错误"));
        if (!encoder.matches(password, user.getPassword()))
            throw new RuntimeException("用户名或密码错误");
        String token = jwtUtil.generateToken(username);
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole(), user.getRoomId());
    }

    public void changePassword(String currentUsername, Map<String, String> body) {
        User user = userRepo.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        String oldPw = body.get("oldPassword");
        String newPw = body.get("newPassword");
        if (!encoder.matches(oldPw, user.getPassword()))
            throw new RuntimeException("当前密码错误");
        user.setPassword(encoder.encode(newPw));
        userRepo.save(user);
    }

    public LoginResponse changeUsername(String currentUsername, Map<String, String> body) {
        User user = userRepo.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("用户不存在"));
        String newUsername = body.get("newUsername");
        if (userRepo.existsByUsername(newUsername))
            throw new RuntimeException("用户名已存在");
        user.setUsername(newUsername);
        userRepo.save(user);
        String token = jwtUtil.generateToken(newUsername);
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole(), user.getRoomId());
    }
}
